package dev.sonara.arcanecombat.registry;

import dev.sonara.arcanecombat.ArcaneCombat;
import dev.sonara.arcanecombat.client.RuneBeltMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class ArcaneMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ArcaneCombat.MOD_ID);
    public static final Supplier<MenuType<RuneBeltMenu>> RUNE_BELT = MENUS.register(
        "rune_belt", () -> new MenuType<>(RuneBeltMenu::new, FeatureFlags.DEFAULT_FLAGS)
    );
    private ArcaneMenus() {}
}
