package com.wirelesslamp.block.entity;

import com.mojang.serialization.Codec;
import com.wirelesslamp.WirelessLampMod;
import com.wirelesslamp.block.CeilingLampBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WallSwitchBlockEntity extends BlockEntity {
    private static final String LINKED_LAMPS_KEY = "LinkedLamps";
    private static final Codec<List<Long>> POS_LIST_CODEC = Codec.LONG.listOf();

    private final List<BlockPos> linkedLamps = new ArrayList<>();

    public WallSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(WirelessLampMod.WALL_SWITCH_BLOCK_ENTITY, pos, state);
    }

    /**
     * Toggles a lamp link on or off.
     * @return true if the lamp is now linked, false if it was unlinked.
     */
    public boolean toggleLampLink(BlockPos lampPos) {
        BlockPos immutable = lampPos.immutable();
        if (linkedLamps.contains(immutable)) {
            linkedLamps.remove(immutable);
            setChanged();
            return false;
        } else {
            linkedLamps.add(immutable);
            setChanged();
            return true;
        }
    }

    public int getLinkedCount() {
        return linkedLamps.size();
    }

    public void setLinkedLampsLit(Level level, boolean lit) {
        boolean changed = false;
        Iterator<BlockPos> it = linkedLamps.iterator();
        while (it.hasNext()) {
            BlockPos lampPos = it.next();
            if (!level.isLoaded(lampPos)) {
                continue;
            }
            BlockState lampState = level.getBlockState(lampPos);
            if (lampState.getBlock() instanceof CeilingLampBlock) {
                if (lampState.getValue(CeilingLampBlock.LIT) != lit) {
                    level.setBlock(lampPos, lampState.setValue(CeilingLampBlock.LIT, lit), Block.UPDATE_ALL);
                }
            } else {
                // Remove broken or replaced lamps automatically
                it.remove();
                changed = true;
            }
        }
        if (changed) {
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        List<Long> packed = new ArrayList<>(linkedLamps.size());
        for (BlockPos pos : linkedLamps) {
            packed.add(pos.asLong());
        }
        output.store(LINKED_LAMPS_KEY, POS_LIST_CODEC, packed);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        linkedLamps.clear();
        input.read(LINKED_LAMPS_KEY, POS_LIST_CODEC).ifPresent(list -> {
            for (Long value : list) {
                linkedLamps.add(BlockPos.of(value));
            }
        });
    }
}
