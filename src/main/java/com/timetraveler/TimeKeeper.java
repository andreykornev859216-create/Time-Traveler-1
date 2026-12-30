package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Хранитель времени: четыре стадии по мере потери здоровья. */
public class TimeKeeper extends WitherSkeleton {
    private final ServerBossEvent bossBar = new ServerBossEvent(
            Component.translatable("entity.timetraveler.time_keeper"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
    private boolean copiesMade = false;
    private boolean arenaChanged = false;
    private int timer = 0;

    public TimeKeeper(EntityType<? extends TimeKeeper> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createKeeperAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    private int phase() {
        float part = getHealth() / getMaxHealth();
        return part > 0.75F ? 1 : part > 0.5F ? 2 : part > 0.25F ? 3 : 4;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossBar.setProgress(getHealth() / getMaxHealth());
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        timer++;
        int phase = phase();
        LivingEntity target = getTarget();
        // 1: телепортация к цели (действует на всех стадиях)
        if (timer % 120 == 0 && target != null) {
            double x = target.getX() + (random.nextDouble() - 0.5D) * 6.0D;
            double z = target.getZ() + (random.nextDouble() - 0.5D) * 6.0D;
            if (randomTeleport(x, target.getY(), z, true)) {
                playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            }
        }
        // 2: замедление времени
        if (phase >= 2 && timer % 160 == 0) {
            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(this) < 24 * 24) {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 0));
                }
            }
        }
        // 3: копии игроков
        if (phase >= 3 && !copiesMade) {
            copiesMade = true;
            makeCopies(server);
        }
        // 4: временная катастрофа
        if (phase == 4) {
            if (!arenaChanged) {
                arenaChanged = true;
                changeArena(server);
            }
            if (timer % 70 == 0 && target != null) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
                if (bolt != null) {
                    // бьёт рядом, чтобы можно было увернуться
                    bolt.moveTo(target.getX() + random.nextInt(7) - 3, target.getY(),
                            target.getZ() + random.nextInt(7) - 3);
                    server.addFreshEntity(bolt);
                }
            }
        }
    }

    private void makeCopies(ServerLevel server) {
        for (ServerPlayer player : server.players()) {
            if (player.distanceToSqr(this) > 32 * 32 || player.isSpectator()) {
                continue;
            }
            Zombie copy = EntityType.ZOMBIE.spawn(server, blockPosition(), MobSpawnType.MOB_SUMMONED);
            if (copy == null) {
                continue;
            }
            ItemStack head = new ItemStack(Items.PLAYER_HEAD);
            head.set(DataComponents.PROFILE, new ResolvableProfile(player.getGameProfile()));
            copy.setBaby(false);
            copy.setItemSlot(EquipmentSlot.HEAD, head);
            copy.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
            copy.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copy());
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                copy.setDropChance(slot, 0.0F); // копии не дублируют вещи игрока
            }
            copy.setCustomName(player.getName());
            copy.setTarget(player);
        }
    }

    /** Меняет только природную землю и камень, постройки не трогает. */
    private void changeArena(ServerLevel server) {
        BlockPos center = blockPosition();
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                if (x * x + z * z > 100 || random.nextInt(3) != 0) {
                    continue;
                }
                BlockPos pos = new BlockPos(center.getX() + x, 0, center.getZ() + z);
                pos = pos.above(server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        pos.getX(), pos.getZ()) - 1);
                BlockState state = server.getBlockState(pos);
                if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
                        || state.is(BlockTags.BASE_STONE_OVERWORLD)) {
                    server.setBlockAndUpdate(pos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                }
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        spawnAtLocation(new ItemStack(TimeTraveler.HEART_OF_TIME.get()));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("copiesMade", copiesMade);
        tag.putBoolean("arenaChanged", arenaChanged);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        copiesMade = tag.getBoolean("copiesMade");
        arenaChanged = tag.getBoolean("arenaChanged");
    }
}
