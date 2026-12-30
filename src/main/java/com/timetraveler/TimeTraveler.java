package com.timetraveler;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(TimeTraveler.MODID)
public class TimeTraveler {
    public static final String MODID = "timetraveler";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Block> TIME_MACHINE = BLOCKS.register("time_machine",
            () -> new TimeMachineBlock(BlockBehaviour.Properties.of().strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<Block> VILLAGE_HEART = BLOCKS.register("village_heart",
            () -> new VillageHeartBlock(BlockBehaviour.Properties.of().strength(4.0F, 3600000.0F)
                    .lightLevel(state -> 12).pushReaction(PushReaction.BLOCK).noLootTable()));

    public static final RegistryObject<Item> STRANGE_CLOCK = ITEMS.register("strange_clock",
            () -> new StrangeClockItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> METAL_FRAME = ITEMS.register("metal_frame",
            () -> new ItemNameBlockItem(TIME_MACHINE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TIME_CORE = ITEMS.register("time_core",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TEMPORAL_REACTOR = ITEMS.register("temporal_reactor",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ANCIENT_SEED = ITEMS.register("ancient_seed",
            () -> new AncientSeedItem(new Item.Properties().stacksTo(1)));

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final RegistryObject<EntityType<TimeKeeper>> TIME_KEEPER = ENTITIES.register("time_keeper",
            () -> EntityType.Builder.<TimeKeeper>of(TimeKeeper::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.4F).fireImmune().build("time_keeper"));

    public static final RegistryObject<EntityType<TyrannosaurEntity>> TYRANNOSAUR = ENTITIES.register("tyrannosaur",
            () -> EntityType.Builder.<TyrannosaurEntity>of(TyrannosaurEntity::new, MobCategory.MONSTER)
                    .sized(1.9F, 2.6F).build("tyrannosaur"));
    public static final RegistryObject<EntityType<BrontosaurusEntity>> BRONTOSAURUS = ENTITIES.register("brontosaurus",
            () -> EntityType.Builder.<BrontosaurusEntity>of(BrontosaurusEntity::new, MobCategory.CREATURE)
                    .sized(2.0F, 2.8F).build("brontosaurus"));
    public static final RegistryObject<EntityType<VehicleEntity>> CAR = ENTITIES.register("car",
            () -> EntityType.Builder.<VehicleEntity>of(VehicleEntity::new, MobCategory.MISC)
                    .sized(1.4F, 0.9F).build("car"));
    public static final RegistryObject<EntityType<VehicleEntity>> FLYING_CAR = ENTITIES.register("flying_car",
            () -> EntityType.Builder.<VehicleEntity>of(VehicleEntity::new, MobCategory.MISC)
                    .sized(1.4F, 0.9F).build("flying_car"));

    public static final RegistryObject<Item> WAR_HORN = ITEMS.register("war_horn",
            () -> new WarHornItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> KEEPER_SIGIL = ITEMS.register("keeper_sigil",
            () -> new KeeperSigilItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> HEART_OF_TIME = ITEMS.register("heart_of_time",
            () -> new HeartOfTimeItem(new Item.Properties().stacksTo(1).fireResistant()));

    public static final RegistryObject<Item> LASER_GUN = ITEMS.register("laser_gun",
            () -> new LaserGunItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> KNIGHT_SWORD = ITEMS.register("knight_sword",
            () -> new SwordItem(Tiers.DIAMOND, new Item.Properties()
                    .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 4, -2.4F))));

    public TimeTraveler(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener(this::attributes);
        MinecraftForge.EVENT_BUS.addListener(HeartOfTimeItem::serverTick);
        MinecraftForge.EVENT_BUS.addListener(this::findClock);
        modBus.addListener(this::addToTabs);
        MinecraftForge.EVENT_BUS.addListener(this::commands);
    }

    private void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(STRANGE_CLOCK.get());
            event.accept(METAL_FRAME.get());
            event.accept(TIME_CORE.get());
            event.accept(TEMPORAL_REACTOR.get());
            event.accept(ANCIENT_SEED.get());
            event.accept(KEEPER_SIGIL.get());
            event.accept(HEART_OF_TIME.get());
            event.accept(LASER_GUN.get());
            event.accept(KNIGHT_SWORD.get());
            event.accept(WAR_HORN.get());
        }
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(TIME_KEEPER.get(), TimeKeeper.createKeeperAttributes().build());
        event.put(TYRANNOSAUR.get(), Ravager.createAttributes().build());
        event.put(BRONTOSAURUS.get(), Cow.createAttributes().add(Attributes.MAX_HEALTH, 60.0D).build());
        event.put(CAR.get(), VehicleEntity.createVehicleAttributes().build());
        event.put(FLYING_CAR.get(), VehicleEntity.createVehicleAttributes().build());
    }

    /** Странные часы изредка выпадают из зомби. */
    private void findClock(LivingDropsEvent event) {
        var entity = event.getEntity();
        if (!entity.level().isClientSide && entity instanceof Zombie && entity.getRandom().nextInt(30) == 0) {
            event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(STRANGE_CLOCK.get())));
        }
    }

    private void commands(RegisterCommandsEvent event) {
        ResetCommand.register(event.getDispatcher());
    }
}
