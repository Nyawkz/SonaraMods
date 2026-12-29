package dev.sonara.arcanecombat.client;
import com.mojang.blaze3d.platform.InputConstants;
import dev.sonara.arcanecombat.ArcaneCombat;
import dev.sonara.arcanecombat.network.CastAbilityPayload;
import dev.sonara.arcanecombat.state.ArcaneState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid=ArcaneCombat.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class ArcaneClientEvents {
    private static boolean abilityMode;
    private static InputConstants.Key[] originalHotbarKeys;
    private ArcaneClientEvents(){}
    @SubscribeEvent public static void onClientTick(ClientTickEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null){if(abilityMode)setAbilityMode(false);return;}
        while(ArcaneClientRegistration.OPEN_BELT.consumeClick())if(mc.screen==null)mc.setScreen(new RuneBeltScreen());
        while(ArcaneClientRegistration.TOGGLE_MODE.consumeClick()){
            long window=mc.getWindow().getWindow();
            boolean shift=GLFW.glfwGetKey(window,GLFW.GLFW_KEY_LEFT_SHIFT)==GLFW.GLFW_PRESS||GLFW.glfwGetKey(window,GLFW.GLFW_KEY_RIGHT_SHIFT)==GLFW.GLFW_PRESS;
            if(shift)setAbilityMode(false);
            else if(ArcaneState.beltEquipped())setAbilityMode(!abilityMode);
            else mc.player.displayClientMessage(Component.translatable("message.arcanecombat.need_belt"),true);
        }
        if(abilityMode&&!ArcaneState.beltEquipped())setAbilityMode(false);
        for(int i=0;i<ArcaneClientRegistration.CAST_KEYS.length;i++){
            KeyMapping key=ArcaneClientRegistration.CAST_KEYS[i];
            while(key.consumeClick())if(abilityMode)PacketDistributor.sendToServer(new CastAbilityPayload(i));
        }
    }
    private static void setAbilityMode(boolean enabled){
        if(abilityMode==enabled)return;
        Minecraft mc=Minecraft.getInstance();abilityMode=enabled;
        if(mc.options!=null){
            if(enabled){
                originalHotbarKeys=new InputConstants.Key[mc.options.keyHotbarSlots.length];
                for(int i=0;i<mc.options.keyHotbarSlots.length;i++){originalHotbarKeys[i]=mc.options.keyHotbarSlots[i].getKey();mc.options.keyHotbarSlots[i].setKey(InputConstants.UNKNOWN);}
            }else if(originalHotbarKeys!=null){
                for(int i=0;i<Math.min(originalHotbarKeys.length,mc.options.keyHotbarSlots.length);i++)mc.options.keyHotbarSlots[i].setKey(originalHotbarKeys[i]);
                originalHotbarKeys=null;
            }
            KeyMapping.resetMapping();
        }
        if(mc.player!=null)mc.player.displayClientMessage(Component.translatable(enabled?"message.arcanecombat.mode_enabled":"message.arcanecombat.mode_disabled"),true);
    }
    @SubscribeEvent public static void onHudRender(RenderGuiEvent.Post event){
        if(!abilityMode)return;
        Minecraft mc=Minecraft.getInstance();if(mc.player==null)return;
        var g=event.getGuiGraphics();int center=mc.getWindow().getGuiScaledWidth()/2;int y=mc.getWindow().getGuiScaledHeight()-29;
        g.fill(center-93,y-4,center+93,y+23,0xE6101721);g.fill(center-91,y-2,center+91,y+21,0xFF29394A);
        for(int i=0;i<9;i++){
            int x=center-90+i*20;g.fill(x,y,x+18,y+18,0xFF101923);
            String rune=ArcaneState.rune(i/3);
            if(!rune.isBlank()){
                ResourceLocation texture=ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID,"textures/gui/"+rune+"_"+((i%3)+1)+".png");
                g.blit(texture,x+1,y+1,0,0,16,16,16,16);
            }else g.fill(x+5,y+5,x+13,y+13,0xFF536171);
            g.drawString(mc.font,Integer.toString(i+1),x+1,y-9,0xFFE7F1FA,false);
        }
        g.drawCenteredString(mc.font,"ARCANE MODE  •  SHIFT+G: EXIT",center,y-22,0xFFE9D5A2);
    }
}
