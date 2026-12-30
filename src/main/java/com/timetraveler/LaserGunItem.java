package com.timetraveler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Луч до 32 блоков, сквозь стены не проходит. */
public class LaserGunItem extends Item {
    public LaserGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Vec3 start = player.getEyePosition();
            Vec3 end = start.add(player.getLookAngle().scale(32));
            HitResult wall = level.clip(new ClipContext(start, end,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            end = wall.getLocation();
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                    new AABB(start, end).inflate(1.0D),
                    entity -> entity instanceof LivingEntity && entity.isAlive() && entity != player);
            if (hit != null) {
                hit.getEntity().hurt(player.damageSources().playerAttack(player), 10.0F);
                end = hit.getLocation();
            }
            Vec3 step = end.subtract(start);
            int points = (int) (step.length() * 2);
            for (int i = 2; i < points; i++) {
                Vec3 point = start.add(step.scale((double) i / points));
                server.sendParticles(ParticleTypes.END_ROD, point.x, point.y - 0.15D, point.z,
                        1, 0, 0, 0, 0);
            }
            player.getCooldowns().addCooldown(this, 15);
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                    SoundSource.PLAYERS, 0.8F, 2.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
