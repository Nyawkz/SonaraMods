package dev.sonara.arcanecombat.client;
import com.mojang.blaze3d.platform.InputConstants;
import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid=ArcaneCombat.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ArcaneClientRegistration {
    public static final String CATEGORY="key.categories.arcanecombat";
    public static final KeyMapping OPEN_BELT=new KeyMapping("key.arcanecombat.open_belt",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_H,CATEGORY);
    public static final KeyMapping TOGGLE_MODE=new KeyMapping("key.arcanecombat.toggle_mode",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_G,CATEGORY);
    public static final KeyMapping[] CAST_KEYS=new KeyMapping[9];
    static{for(int i=0;i<9;i++)CAST_KEYS[i]=new KeyMapping("key.arcanecombat.cast_"+(i+1),InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_1+i,CATEGORY);}
    @SubscribeEvent public static void registerScreens(RegisterMenuScreensEvent event){
        event.register(dev.sonara.arcanecombat.registry.ArcaneMenus.RUNE_BELT.get(),RuneBeltScreen::new);
    }
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event){
        event.register(OPEN_BELT);event.register(TOGGLE_MODE);for(KeyMapping key:CAST_KEYS)event.register(key);
    }
    private ArcaneClientRegistration(){}
}
