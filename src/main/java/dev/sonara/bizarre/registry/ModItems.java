package dev.sonara.bizarre.registry;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.item.StandDiskItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class ModItems {
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(SonarasBizarreAdventure.MOD_ID);
    public static final Supplier<Item> EMPTY_DISK=ITEMS.register("empty_disk",()->new StandDiskItem(null,new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> STAR_PLATINUM_DISK=disk("star_platinum");
    public static final Supplier<Item> THE_WORLD_DISK=disk("the_world");
    public static final Supplier<Item> WHITESNAKE_DISK=disk("whitesnake");
    public static final Supplier<Item> C_MOON_DISK=disk("c_moon");
    public static final Supplier<Item> HIEROPHANT_GREEN_DISK=disk("hierophant_green");
    private static Supplier<Item> disk(String id){return ITEMS.register(id+"_disk",()->new StandDiskItem(id,new Item.Properties().stacksTo(1)));}
    private ModItems(){}
}
