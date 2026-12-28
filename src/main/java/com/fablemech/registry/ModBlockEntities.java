package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.blockentity.CopperVeinBlockEntity;
import com.fablemech.blockentity.FlywheelBlockEntity;
import com.fablemech.blockentity.WindmillBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block entity registry for Fablemech.
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Fablemech.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindmillBlockEntity>> WINDMILL =
            BLOCK_ENTITIES.register("windmill", () ->
                    BlockEntityType.Builder.of(WindmillBlockEntity::new, ModBlocks.WINDMILL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlywheelBlockEntity>> FLYWHEEL =
            BLOCK_ENTITIES.register("flywheel", () ->
                    BlockEntityType.Builder.of(FlywheelBlockEntity::new, ModBlocks.FLYWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperVeinBlockEntity>> COPPER_VEIN =
            BLOCK_ENTITIES.register("copper_vein", () ->
                    BlockEntityType.Builder.of(CopperVeinBlockEntity::new, ModBlocks.COPPER_VEIN.get()).build(null));

    private ModBlockEntities() {
    }
}
