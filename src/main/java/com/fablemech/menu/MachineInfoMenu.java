package com.fablemech.menu;

import com.fablemech.block.CopperVeinBlock;
import com.fablemech.block.FireflyLanternBlock;
import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.blockentity.CopperVeinBlockEntity;
import com.fablemech.blockentity.FireflyLanternBlockEntity;
import com.fablemech.blockentity.FlywheelBlockEntity;
import com.fablemech.blockentity.GlimmerPodBlockEntity;
import com.fablemech.blockentity.HeartFlowerBlockEntity;
import com.fablemech.blockentity.LightvineBlockEntity;
import com.fablemech.blockentity.ResonatorBlockEntity;
import com.fablemech.blockentity.WindmillBlockEntity;
import com.fablemech.blockentity.WorkshopCoreBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModMenus;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Universal read-only themed status menu for Fablemech energy machines and conduits:
 * Windmill, Flywheel, Copper Vein, Resonator, Glimmer Pod, Firefly Lantern, Heart Flower,
 * Lightvine anchor and Workshop Core. The screen picks bars/labels from the block type.
 */
public class MachineInfoMenu extends FableBaseMenu {
    private final Player player;
    private final BlockPos pos;
    private final int blockId;
    private final Block block;
    private final SimpleContainerData data = new SimpleContainerData(12);

    /** Server-side constructor. */
    public MachineInfoMenu(int id, Inventory inv, BlockPos pos) {
        this(id, inv, pos, BuiltInRegistries.BLOCK.getId(inv.player.level().getBlockState(pos).getBlock()));
        if (!player.level().isClientSide && player.level() instanceof ServerLevel sl) {
            updateData(sl);
        }
    }

    /** Client-side constructor from network data. */
    public MachineInfoMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos(), buf.readVarInt());
    }

    private MachineInfoMenu(int id, Inventory inv, BlockPos pos, int blockId) {
        super(ModMenus.MACHINE_INFO.get(), id);
        this.player = inv.player;
        this.pos = pos;
        this.blockId = blockId;
        this.block = BuiltInRegistries.BLOCK.byId(blockId);
        for (int i = 0; i < 12; i++) {
            data.set(i, 0);
        }
        data.set(4, -1);
        addDataSlots(data);
    }

    public Block getBlock() {
        return block;
    }

    public int getData(int index) {
        return data.get(index);
    }

    private void updateData(ServerLevel level) {
        BlockEntity be = level.getBlockEntity(pos);
        BlockState state = level.getBlockState(pos);
        for (int i = 0; i < 12; i++) {
            data.set(i, 0);
        }
        data.set(4, -1);
        if (be instanceof WindmillBlockEntity w) {
            data.set(0, w.getHumStorage().getHumStored());
            data.set(1, w.getHumStorage().getHumCapacity());
            boolean sky = level.canSeeSky(pos.above());
            data.set(5, sky ? 1 : 0);
            int rate = 0;
            if (sky) {
                rate = FablemechConfig.WINDMILL_HUM_PER_SECOND.get();
                if (pos.getY() > FablemechConfig.WINDMILL_HIGH_ALTITUDE_Y.get()) {
                    rate *= FablemechConfig.WINDMILL_HIGH_ALTITUDE_MULTIPLIER.get();
                }
            }
            data.set(7, rate);
        } else if (be instanceof FlywheelBlockEntity f) {
            data.set(0, f.getHumStorage().getHumStored());
            data.set(1, f.getHumStorage().getHumCapacity());
            data.set(7, FablemechConfig.FLYWHEEL_MAX_TRANSFER.get());
        } else if (be instanceof CopperVeinBlockEntity v) {
            data.set(0, v.getHumStorage().getHumStored());
            data.set(1, v.getHumStorage().getHumCapacity());
            int connections = 0;
            for (Direction d : Direction.values()) {
                if (state.getValue(CopperVeinBlock.propertyFor(d))) {
                    connections++;
                }
            }
            data.set(7, connections);
            data.set(8, FablemechConfig.COPPER_VEIN_TRANSFER_RATE.get());
        } else if (be instanceof ResonatorBlockEntity r) {
            data.set(0, r.getHumStorage().getHumStored());
            data.set(1, r.getHumStorage().getHumCapacity());
            data.set(2, r.getRadianceStorage().getRadianceStored());
            data.set(3, r.getRadianceStorage().getRadianceCapacity());
            int ticks = Math.max(1, FablemechConfig.RESONATOR_TICKS_PER_OPERATION.get());
            data.set(4, Math.round(Math.max(0.0F, Math.min(1.0F, r.getProgress() / ticks)) * 100.0F));
            int bloom = ChunkBloomData.getBloom(level, pos);
            data.set(7, bloom);
            data.set(8, ChunkBloomData.getGray(level, pos));
            data.set(9, bloom < FablemechConfig.BLOOM_WITHERED_THRESHOLD.get() ? 1 : 0);
        } else if (be instanceof GlimmerPodBlockEntity g) {
            data.set(2, g.getRadianceStorage().getRadianceStored());
            data.set(3, g.getRadianceStorage().getRadianceCapacity());
            data.set(7, FablemechConfig.GLIMMER_POD_MAX_TRANSFER.get());
        } else if (be instanceof FireflyLanternBlockEntity l) {
            data.set(2, l.getRadianceStorage().getRadianceStored());
            data.set(3, l.getRadianceStorage().getRadianceCapacity());
            data.set(5, state.getValue(FireflyLanternBlock.LIT) ? 1 : 0);
            data.set(7, FablemechConfig.FIREFLY_LANTERN_TICKS_PER_RADIANCE.get());
        } else if (be instanceof HeartFlowerBlockEntity h) {
            int humCost = FablemechConfig.HEART_FLOWER_HUM_COST.get();
            int radCost = FablemechConfig.HEART_FLOWER_RADIANCE_COST.get();
            data.set(0, h.getHumStorage().getHumStored());
            data.set(1, humCost);
            data.set(2, h.getRadianceStorage().getRadianceStored());
            data.set(3, radCost);
            data.set(5, state.getValue(HeartFlowerBlock.LIT) ? 1 : 0);
            data.set(7, humCost);
            data.set(8, radCost);
        } else if (be instanceof LightvineBlockEntity v) {
            data.set(2, v.getRadianceStorage().getRadianceStored());
            data.set(3, v.getRadianceStorage().getRadianceCapacity());
            data.set(7, v.getLinks().size());
            data.set(8, FablemechConfig.LIGHTVINE_LINKS_PER_ANCHOR.get());
            data.set(5, v.getLinks().isEmpty() ? 0 : 1);
        } else if (be instanceof WorkshopCoreBlockEntity core) {
            data.set(5, core.isActive() ? 1 : 0);
        }
    }

    @Override
    public void broadcastChanges() {
        if (player.level() instanceof ServerLevel sl) {
            updateData(sl);
        }
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockState(pos).getBlock() == block
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public int getBlockId() {
        return blockId;
    }

    public BlockPos getPos() {
        return pos;
    }
}

