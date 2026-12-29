package dev.sonara.bizarre.registry;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,SonarasBizarreAdventure.MOD_ID);
    public static final Supplier<CreativeModeTab> DISKS=CREATIVE_TABS.register("disks",()->CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.sonaras_bizarre_adventure.disks"))
        .icon(()->new ItemStack(ModItems.STAR_PLATINUM_DISK.get()))
        .displayItems((params,output)->{
            output.accept(ModItems.EMPTY_DISK.get()); output.accept(ModItems.STAR_PLATINUM_DISK.get());
            output.accept(ModItems.THE_WORLD_DISK.get()); output.accept(ModItems.WHITESNAKE_DISK.get());
            output.accept(ModItems.C_MOON_DISK.get()); output.accept(ModItems.HIEROPHANT_GREEN_DISK.get());
        }).build());
    private ModCreativeTabs(){}
}
