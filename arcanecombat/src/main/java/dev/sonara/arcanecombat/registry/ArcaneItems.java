package dev.sonara.arcanecombat.registry;
import dev.sonara.arcanecombat.ArcaneCombat;
import dev.sonara.arcanecombat.item.RuneBeltItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class ArcaneItems {
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ArcaneCombat.MOD_ID);
    public static final Supplier<Item> RUNE_BELT=ITEMS.register("rune_belt",()->new RuneBeltItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> EMBER_RUNE=ITEMS.registerSimpleItem("ember_rune",new Item.Properties().stacksTo(16));
    public static final Supplier<Item> FROST_RUNE=ITEMS.registerSimpleItem("frost_rune",new Item.Properties().stacksTo(16));
    public static final Supplier<Item> GALE_RUNE=ITEMS.registerSimpleItem("gale_rune",new Item.Properties().stacksTo(16));
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ArcaneCombat.MOD_ID);
    static {
        CREATIVE_TABS.register("arcanecombat",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.arcanecombat"))
            .icon(()->new ItemStack(RUNE_BELT.get()))
            .displayItems((parameters,output)->{output.accept(RUNE_BELT.get());output.accept(EMBER_RUNE.get());output.accept(FROST_RUNE.get());output.accept(GALE_RUNE.get());}).build());
    }
    public static Item runeItem(String id) {
        return switch(id){case "ember"->EMBER_RUNE.get();case "frost"->FROST_RUNE.get();case "gale"->GALE_RUNE.get();default->null;};
    }
    private ArcaneItems(){}
}
