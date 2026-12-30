package com.timetraveler;

import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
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

    public TimeTraveler(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::addToTabs);
        MinecraftForge.EVENT_BUS.addListener(this::commands);
    }

    private void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(STRANGE_CLOCK.get());
            event.accept(METAL_FRAME.get());
            event.accept(TIME_CORE.get());
            event.accept(TEMPORAL_REACTOR.get());
        }
    }

    private void commands(RegisterCommandsEvent event) {
        ResetCommand.register(event.getDispatcher());
    }
}
