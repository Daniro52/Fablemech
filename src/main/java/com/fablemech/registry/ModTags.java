package com.fablemech.registry;

import com.fablemech.Fablemech;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Custom tags of Fablemech.
 */
public final class ModTags {
    private ModTags() {
    }

    public static final class Items {
        public static final TagKey<Item> MOTIFS = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "motifs"));

        private Items() {
        }
    }
}
