package dev.sonara.bizarre.client.renderer;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.data.StandVisibilityCache;
import dev.sonara.bizarre.client.ModModelLayers;
import dev.sonara.bizarre.client.model.StandModel;
import dev.sonara.bizarre.entity.StandEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
public final class StandRenderer extends LivingEntityRenderer<StandEntity,StandModel> {
 public StandRenderer(EntityRendererProvider.Context context){super(context,new StandModel(context.bakeLayer(ModModelLayers.STAND)),0.28f);}
 @Override public ResourceLocation getTextureLocation(StandEntity entity){return ResourceLocation.fromNamespaceAndPath(SonarasBizarreAdventure.MOD_ID,"textures/entity/stands/"+entity.getStandId()+".png");}
 @Override public boolean shouldRender(StandEntity entity,Frustum frustum,double camX,double camY,double camZ){
  Minecraft mc=Minecraft.getInstance();
  if(mc.player==null)return false;
  return (entity.isOwnedBy(mc.player)||StandVisibilityCache.canSeeStands(mc.player.getUUID()))
      &&super.shouldRender(entity,frustum,camX,camY,camZ);
 }
 @Override protected boolean shouldShowName(StandEntity entity){return false;}
}
