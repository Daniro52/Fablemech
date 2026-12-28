package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.blockentity.AshLilyBlockEntity;
import com.fablemech.blockentity.ChimebellBlockEntity;
import com.fablemech.blockentity.CopperVeinBlockEntity;
import com.fablemech.blockentity.FireflyLanternBlockEntity;
import com.fablemech.blockentity.FlywheelBlockEntity;
import com.fablemech.blockentity.GardenAutomatonBlockEntity;
import com.fablemech.blockentity.GlimmerPodBlockEntity;
import com.fablemech.blockentity.GlowbloomBlockEntity;
import com.fablemech.blockentity.HeartFlowerBlockEntity;
import com.fablemech.blockentity.LightvineBlockEntity;
import com.fablemech.blockentity.ResonatorBlockEntity;
import com.fablemech.blockentity.RootPipeBlockEntity;
import com.fablemech.blockentity.StorySpinnerBlockEntity;
import com.fablemech.blockentity.TulipMillBlockEntity;
import com.fablemech.blockentity.WindmillBlockEntity;
import com.fablemech.blockentity.WorkshopCoreBlockEntity;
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

    // ---- Hum machines (M2) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindmillBlockEntity>> WINDMILL =
            BLOCK_ENTITIES.register("windmill", () ->
                    BlockEntityType.Builder.of(WindmillBlockEntity::new, ModBlocks.WINDMILL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlywheelBlockEntity>> FLYWHEEL =
            BLOCK_ENTITIES.register("flywheel", () ->
                    BlockEntityType.Builder.of(FlywheelBlockEntity::new, ModBlocks.FLYWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperVeinBlockEntity>> COPPER_VEIN =
            BLOCK_ENTITIES.register("copper_vein", () ->
                    BlockEntityType.Builder.of(CopperVeinBlockEntity::new, ModBlocks.COPPER_VEIN.get()).build(null));

    // ---- Radiance machines (M3) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResonatorBlockEntity>> RESONATOR =
            BLOCK_ENTITIES.register("resonator", () ->
                    BlockEntityType.Builder.of(ResonatorBlockEntity::new, ModBlocks.RESONATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GlimmerPodBlockEntity>> GLIMMER_POD =
            BLOCK_ENTITIES.register("glimmer_pod", () ->
                    BlockEntityType.Builder.of(GlimmerPodBlockEntity::new, ModBlocks.GLIMMER_POD.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightvineBlockEntity>> LIGHTVINE =
            BLOCK_ENTITIES.register("lightvine", () ->
                    BlockEntityType.Builder.of(LightvineBlockEntity::new, ModBlocks.LIGHTVINE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireflyLanternBlockEntity>> FIREFLY_LANTERN =
            BLOCK_ENTITIES.register("firefly_lantern", () ->
                    BlockEntityType.Builder.of(FireflyLanternBlockEntity::new, ModBlocks.FIREFLY_LANTERN.get()).build(null));

    // ---- Tulip Mill (M4) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TulipMillBlockEntity>> TULIP_MILL =
            BLOCK_ENTITIES.register("tulip_mill", () ->
                    BlockEntityType.Builder.of(TulipMillBlockEntity::new, ModBlocks.TULIP_MILL.get()).build(null));

    // ---- Logistics (M5) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RootPipeBlockEntity>> ROOT_PIPE =
            BLOCK_ENTITIES.register("root_pipe", () ->
                    BlockEntityType.Builder.of(RootPipeBlockEntity::new, ModBlocks.ROOT_PIPE.get()).build(null));

    // ---- Garden Automaton (M6) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GardenAutomatonBlockEntity>> GARDEN_AUTOMATON =
            BLOCK_ENTITIES.register("garden_automaton", () ->
                    BlockEntityType.Builder.of(GardenAutomatonBlockEntity::new, ModBlocks.GARDEN_AUTOMATON.get()).build(null));

    // ---- Story Spinner (M7) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorySpinnerBlockEntity>> STORY_SPINNER =
            BLOCK_ENTITIES.register("story_spinner", () ->
                    BlockEntityType.Builder.of(StorySpinnerBlockEntity::new, ModBlocks.STORY_SPINNER.get()).build(null));

    // ---- Magic flowers (M3) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GlowbloomBlockEntity>> GLOWBLOOM =
            BLOCK_ENTITIES.register("glowbloom", () ->
                    BlockEntityType.Builder.of(GlowbloomBlockEntity::new, ModBlocks.GLOWBLOOM.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChimebellBlockEntity>> CHIMEBELL =
            BLOCK_ENTITIES.register("chimebell", () ->
                    BlockEntityType.Builder.of(ChimebellBlockEntity::new, ModBlocks.CHIMEBELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AshLilyBlockEntity>> ASH_LILY =
            BLOCK_ENTITIES.register("ash_lily", () ->
                    BlockEntityType.Builder.of(AshLilyBlockEntity::new, ModBlocks.ASH_LILY.get()).build(null));

    // ---- Forgotten Workshop arena (M9) ----
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkshopCoreBlockEntity>> WORKSHOP_CORE =
            BLOCK_ENTITIES.register("workshop_core", () ->
                    BlockEntityType.Builder.of(WorkshopCoreBlockEntity::new, ModBlocks.WORKSHOP_CORE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeartFlowerBlockEntity>> HEART_FLOWER =
            BLOCK_ENTITIES.register("heart_flower", () ->
                    BlockEntityType.Builder.of(HeartFlowerBlockEntity::new, ModBlocks.HEART_FLOWER.get()).build(null));

    private ModBlockEntities() {
    }
}
