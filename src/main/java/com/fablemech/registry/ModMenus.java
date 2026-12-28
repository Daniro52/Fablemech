package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.menu.GnomeFilterMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Menu type registry.
 */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Fablemech.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<GnomeFilterMenu>> GNOME_FILTER = MENUS.register(
            "gnome_filter", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new GnomeFilterMenu(id, inv, buf)));

    private ModMenus() {
    }
}
