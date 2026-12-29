package dev.sonara.arcanecombat.registry;
import dev.sonara.arcanecombat.ArcaneCombat;
import dev.sonara.arcanecombat.item.RuneBeltItem;
import dev.sonara.arcanecombat.item.SpellItem;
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
 private static Supplier<Item> spell(String id){return ITEMS.register(id,()->new SpellItem(new Item.Properties().stacksTo(1).fireResistant()));}
 public static final Supplier<Item> SPELL_EMPTY=spell("spell_empty");
 public static final Supplier<Item> SPELL_EMBER_1=spell("spell_ember_1"),SPELL_EMBER_2=spell("spell_ember_2"),SPELL_EMBER_3=spell("spell_ember_3");
 public static final Supplier<Item> SPELL_FROST_1=spell("spell_frost_1"),SPELL_FROST_2=spell("spell_frost_2"),SPELL_FROST_3=spell("spell_frost_3");
 public static final Supplier<Item> SPELL_GALE_1=spell("spell_gale_1"),SPELL_GALE_2=spell("spell_gale_2"),SPELL_GALE_3=spell("spell_gale_3");
 public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ArcaneCombat.MOD_ID);
 static{CREATIVE_TABS.register("arcanecombat",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.arcanecombat")).icon(()->new ItemStack(RUNE_BELT.get())).displayItems((p,o)->{o.accept(RUNE_BELT.get());o.accept(EMBER_RUNE.get());o.accept(FROST_RUNE.get());o.accept(GALE_RUNE.get());}).build());}
 public static Item runeItem(String id){return switch(id){case "ember"->EMBER_RUNE.get();case "frost"->FROST_RUNE.get();case "gale"->GALE_RUNE.get();default->null;};}
 public static Item spellItem(String rune,int ability){
  if(ability<1||ability>3)return SPELL_EMPTY.get();
  return switch(rune){
   case "ember"->switch(ability){case 1->SPELL_EMBER_1.get();case 2->SPELL_EMBER_2.get();default->SPELL_EMBER_3.get();};
   case "frost"->switch(ability){case 1->SPELL_FROST_1.get();case 2->SPELL_FROST_2.get();default->SPELL_FROST_3.get();};
   case "gale"->switch(ability){case 1->SPELL_GALE_1.get();case 2->SPELL_GALE_2.get();default->SPELL_GALE_3.get();};
   default->SPELL_EMPTY.get();
  };
 }
 private ArcaneItems(){}
}
