package dev.sonara.perspective;

import dev.sonara.perspective.PerspectiveController.Preset;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid=PerspectiveMod.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class PerspectiveViewportEvents {
    private PerspectiveViewportEvents(){}
    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event){
        Preset preset=PerspectiveController.current();
        if(preset==null||!preset.customCamera||preset.firstPerson)return;
        Camera camera=event.getCamera();
        Entity entity=camera.getEntity();
        if(entity==null)return;
        Vec3 anchor=entity.getEyePosition((float)event.getPartialTick());
        double radians=Math.toRadians(entity.getYRot());
        Vec3 forward=new Vec3(-Math.sin(radians),0,Math.cos(radians));
        Vec3 right=new Vec3(Math.cos(radians),0,Math.sin(radians));
        Vec3 desired=anchor.add(right.x*preset.x+forward.x*preset.z,preset.y,right.z*preset.x+forward.z*preset.z);
        BlockHitResult hit=entity.level().clip(new ClipContext(anchor,desired,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,entity));
        if(hit.getType()!=HitResult.Type.MISS){
            Vec3 direction=desired.subtract(anchor).normalize();
            desired=hit.getLocation().subtract(direction.scale(0.25));
        }
        camera.setPosition(desired.x,desired.y,desired.z);
        float yaw,pitch;
        if(preset.lookAtPlayer){
            Vec3 target=entity.position().add(0,entity.getBbHeight()*0.5,0);
            Vec3 delta=target.subtract(desired);
            double horizontal=Math.sqrt(delta.x*delta.x+delta.z*delta.z);
            yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
            pitch=(float)Math.toDegrees(Math.atan2(-delta.y,horizontal));
        }else{yaw=entity.getYRot()+preset.yaw;pitch=preset.pitch;}
        event.setYaw(yaw);
        event.setPitch(pitch);
        event.setRoll(0);
    }
    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event){
        Preset preset=PerspectiveController.current();
        if(preset!=null&&preset.customFov&&preset.fov>=40&&preset.fov<=110)event.setFOV(preset.fov);
    }
}
