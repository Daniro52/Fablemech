package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.entity.GrayKingEntity;
import com.fablemech.entity.WiltedEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Entity types of Fablemech (M9): the Gray King boss and his Wilted husks.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Fablemech.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<GrayKingEntity>> GRAY_KING =
            ENTITY_TYPES.register("gray_king", () -> EntityType.Builder.of(GrayKingEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.6F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("gray_king"));

    public static final DeferredHolder<EntityType<?>, EntityType<WiltedEntity>> WILTED =
            ENTITY_TYPES.register("wilted", () -> EntityType.Builder.of(WiltedEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("wilted"));

    private ModEntities() {
    }

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        // The real values are applied from FablemechConfig in the entity constructors; these are
        // safe defaults for the attribute supplier.
        event.put(GRAY_KING.get(), Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .build());
        event.put(WILTED.get(), Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .build());
    }
}
