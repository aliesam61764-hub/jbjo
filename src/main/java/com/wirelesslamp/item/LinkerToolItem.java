package com.wirelesslamp.item;

import com.wirelesslamp.WirelessLampMod;
import com.wirelesslamp.block.CeilingLampBlock;
import com.wirelesslamp.block.WallSwitchBlock;
import com.wirelesslamp.block.entity.WallSwitchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LinkerToolItem extends Item {
    private static final String SELECTED_SWITCH_KEY = "SelectedSwitch";

    public LinkerToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockState state = level.getBlockState(pos);

        // Step 1: Click a Wall Switch to select it
        if (state.is(WirelessLampMod.WALL_SWITCH)) {
            if (!level.isClientSide()) {
                CompoundTag tag = new CompoundTag();
                tag.putLong(SELECTED_SWITCH_KEY, pos.asLong());
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.7f, 1.2f);
                player.displayClientMessage(
                        Component.translatable("message.wireless_lamp.switch_selected", pos.getX(), pos.getY(), pos.getZ()),
                        true
                );
            }
            return InteractionResult.SUCCESS;
        }

        // Step 2: Click a Ceiling Lamp to link or unlink it to the selected switch
        if (state.is(WirelessLampMod.CEILING_LAMP)) {
            if (!level.isClientSide()) {
                CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                if (data == null || !data.copyTag().contains(SELECTED_SWITCH_KEY)) {
                    player.displayClientMessage(Component.translatable("message.wireless_lamp.no_switch_selected"), true);
                    return InteractionResult.FAIL;
                }

                long packedSwitch = data.copyTag().getLongOr(SELECTED_SWITCH_KEY, 0L);
                BlockPos switchPos = BlockPos.of(packedSwitch);
                if (!level.isLoaded(switchPos)) {
                    player.displayClientMessage(Component.translatable("message.wireless_lamp.switch_unloaded"), true);
                    return InteractionResult.FAIL;
                }

                BlockEntity be = level.getBlockEntity(switchPos);
                if (!(be instanceof WallSwitchBlockEntity switchBe)) {
                    player.displayClientMessage(Component.translatable("message.wireless_lamp.switch_missing"), true);
                    stack.remove(DataComponents.CUSTOM_DATA);
                    return InteractionResult.FAIL;
                }

                boolean linked = switchBe.toggleLampLink(pos);
                if (linked) {
                    // Sync the newly linked lamp immediately with the switch's ON/OFF state
                    BlockState switchState = level.getBlockState(switchPos);
                    if (switchState.is(WirelessLampMod.WALL_SWITCH)) {
                        boolean switchLit = switchState.getValue(WallSwitchBlock.LIT);
                        level.setBlock(pos, state.setValue(CeilingLampBlock.LIT, switchLit), Block.UPDATE_ALL);
                    }
                    level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6f, 1.35f);
                    player.displayClientMessage(
                            Component.translatable("message.wireless_lamp.lamp_linked", switchBe.getLinkedCount()),
                            true
                    );
                } else {
                    level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 1.2f);
                    player.displayClientMessage(Component.translatable("message.wireless_lamp.lamp_unlinked"), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && stack.has(DataComponents.CUSTOM_DATA)) {
            if (!level.isClientSide()) {
                stack.remove(DataComponents.CUSTOM_DATA);
                player.displayClientMessage(Component.translatable("message.wireless_lamp.selection_cleared"), true);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
