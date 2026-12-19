package com.wirelesslamp;

import com.wirelesslamp.block.CeilingLampBlock;
import com.wirelesslamp.block.WallSwitchBlock;
import com.wirelesslamp.block.entity.WallSwitchBlockEntity;
import com.wirelesslamp.item.LinkerToolItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WirelessLampMod implements ModInitializer {
    public static final String MOD_ID = "wireless_lamp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<Block> CEILING_LAMP_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, id("ceiling_lamp"));
    public static final ResourceKey<Item> CEILING_LAMP_ITEM_KEY = ResourceKey.create(Registries.ITEM, id("ceiling_lamp"));

    public static final ResourceKey<Block> WALL_SWITCH_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, id("wall_switch"));
    public static final ResourceKey<Item> WALL_SWITCH_ITEM_KEY = ResourceKey.create(Registries.ITEM, id("wall_switch"));

    public static final ResourceKey<Item> LINKER_TOOL_KEY = ResourceKey.create(Registries.ITEM, id("linker_tool"));

    public static final Block CEILING_LAMP = Registry.register(
            BuiltInRegistries.BLOCK,
            CEILING_LAMP_BLOCK_KEY,
            new CeilingLampBlock(
                    BlockBehaviour.Properties.of()
                            .setId(CEILING_LAMP_BLOCK_KEY)
                            .mapColor(MapColor.SNOW)
                            .strength(0.6f)
                            .sound(SoundType.GLASS)
                            .lightLevel(state -> state.getValue(CeilingLampBlock.LIT) ? 15 : 0)
                            .noOcclusion()
            )
    );

    public static final Block WALL_SWITCH = Registry.register(
            BuiltInRegistries.BLOCK,
            WALL_SWITCH_BLOCK_KEY,
            new WallSwitchBlock(
                    BlockBehaviour.Properties.of()
                            .setId(WALL_SWITCH_BLOCK_KEY)
                            .mapColor(MapColor.SNOW)
                            .strength(0.5f)
                            .sound(SoundType.STONE)
                            .noOcclusion()
            )
    );

    public static final BlockEntityType<WallSwitchBlockEntity> WALL_SWITCH_BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            id("wall_switch_block_entity"),
            FabricBlockEntityTypeBuilder.create(WallSwitchBlockEntity::new, WALL_SWITCH).build()
    );

    public static final Item CEILING_LAMP_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            CEILING_LAMP_ITEM_KEY,
            new BlockItem(CEILING_LAMP, new Item.Properties().useBlockDescriptionPrefix().setId(CEILING_LAMP_ITEM_KEY))
    );

    public static final Item WALL_SWITCH_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            WALL_SWITCH_ITEM_KEY,
            new BlockItem(WALL_SWITCH, new Item.Properties().useBlockDescriptionPrefix().setId(WALL_SWITCH_ITEM_KEY))
    );

    public static final Item LINKER_TOOL = Registry.register(
            BuiltInRegistries.ITEM,
            LINKER_TOOL_KEY,
            new LinkerToolItem(new Item.Properties().setId(LINKER_TOOL_KEY).stacksTo(1))
    );

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
            output.accept(WALL_SWITCH_ITEM);
            output.accept(CEILING_LAMP_ITEM);
            output.accept(LINKER_TOOL);
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(WALL_SWITCH_ITEM);
            output.accept(CEILING_LAMP_ITEM);
        });

        LOGGER.info("Wireless Lamp mod initialized for Minecraft 26.2!");
    }
}
