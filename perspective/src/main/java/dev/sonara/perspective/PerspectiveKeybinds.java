package dev.sonara.perspective;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid=PerspectiveMod.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
final class PerspectiveKeybindRegistration {
    static final KeyMapping NEXT_CAMERA=new KeyMapping("key.perspective.cycle",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_F5,"key.categories.perspective");
    static final KeyMapping OPEN_SETTINGS=new KeyMapping("key.perspective.open_settings",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_F6,"key.categories.perspective");
    private PerspectiveKeybindRegistration(){}
    @SubscribeEvent static void register(RegisterKeyMappingsEvent event){event.register(NEXT_CAMERA);event.register(OPEN_SETTINGS);}
}

@EventBusSubscriber(modid=PerspectiveMod.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
final class PerspectiveClientTick {
    private static boolean vanillaKeyRemapped;
    private PerspectiveClientTick(){}
    @SubscribeEvent static void tick(ClientTickEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        if(!vanillaKeyRemapped){
            mc.options.keyTogglePerspective.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_F24));
            KeyMapping.resetMapping();
            vanillaKeyRemapped=true;
        }
        while(PerspectiveKeybindRegistration.OPEN_SETTINGS.consumeClick()){
            if(mc.player!=null&&mc.screen==null)mc.setScreen(new PerspectiveScreen(null));
        }
        while(PerspectiveKeybindRegistration.NEXT_CAMERA.consumeClick()){
            if(mc.screen==null&&mc.player!=null)PerspectiveController.next();
        }
    }
}
