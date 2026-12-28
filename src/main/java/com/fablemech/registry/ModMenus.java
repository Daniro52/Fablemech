package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.menu.GardenAutomatonMenu;
import com.fablemech.menu.GnomeFilterMenu;
import com.fablemech.menu.MachineInfoMenu;
import com.fablemech.menu.RootPipeMenu;
import com.fablemech.menu.StorySpinnerMenu;
import com.fablemech.menu.TulipMillMenu;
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

    public static final DeferredHolder<MenuType<?>, MenuType<TulipMillMenu>> TULIP_MILL = MENUS.register(
            "tulip_mill", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new TulipMillMenu(id, inv, buf)));

    public static final DeferredHolder<MenuType<?>, MenuType<GardenAutomatonMenu>> GARDEN_AUTOMATON = MENUS.register(
            "garden_automaton", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new GardenAutomatonMenu(id, inv, buf)));

    public static final DeferredHolder<MenuType<?>, MenuType<StorySpinnerMenu>> STORY_SPINNER = MENUS.register(
            "story_spinner", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new StorySpinnerMenu(id, inv, buf)));

    public static final DeferredHolder<MenuType<?>, MenuType<MachineInfoMenu>> MACHINE_INFO = MENUS.register(
            "machine_info", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new MachineInfoMenu(id, inv, buf)));

    public static final DeferredHolder<MenuType<?>, MenuType<RootPipeMenu>> ROOT_PIPE = MENUS.register(
            "root_pipe", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new RootPipeMenu(id, inv, buf)));

    private ModMenus() {
    }
}
