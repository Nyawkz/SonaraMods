package dev.sonara.bizarre.client;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid=SonarasBizarreAdventure.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientKeybinds {
    public static final KeyMapping SUMMON_STAND=new KeyMapping("key.sba.summon_stand",GLFW.GLFW_KEY_Q,"key.categories.sba");
    private ClientKeybinds(){}
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event){event.register(SUMMON_STAND);}
}
