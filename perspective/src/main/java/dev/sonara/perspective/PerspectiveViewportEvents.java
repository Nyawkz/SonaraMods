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
import java.lang.reflect.Method;
import java.util.UUID;

@EventBusSubscriber(modid=PerspectiveMod.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class PerspectiveViewportEvents {
    private static final Method CAMERA_POSITION_SETTER=findCameraPositionSetter();
    private static Vec3 smoothedPosition;
    private static UUID trackedEntity;
    private static String trackedPreset;
    private PerspectiveViewportEvents(){}
    private static Method findCameraPositionSetter(){
        for(Method method:Camera.class.getDeclaredMethods()){
            Class<?>[] p=method.getParameterTypes();
            if(method.getReturnType()==void.class&&p.length==3&&p[0]==double.class&&p[1]==double.class&&p[2]==double.class){
                try{method.setAccessible(true);return method;}catch(RuntimeException ignored){return null;}
            }
        }
        return null;
    }
    private static void setCameraPosition(Camera camera,Vec3 position){
        if(CAMERA_POSITION_SETTER==null)return;
        try{CAMERA_POSITION_SETTER.invoke(camera,position.x,position.y,position.z);}
        catch(ReflectiveOperationException ignored){}
    }
    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event){
        Preset preset=PerspectiveController.current();
        if(preset==null||!preset.customCamera||preset.firstPerson)return;
        Camera camera=event.getCamera();
        Entity entity=camera.getEntity();
        if(entity==null)return;

        float partial=(float)event.getPartialTick();
        Vec3 anchor=entity.getEyePosition(partial);
        float playerYaw=entity.getViewYRot(partial);
        double radians=Math.toRadians(playerYaw);
        Vec3 forward=new Vec3(-Math.sin(radians),0,Math.cos(radians));
        Vec3 right=new Vec3(Math.cos(radians),0,Math.sin(radians));
        Vec3 desired=anchor.add(right.x*preset.x+forward.x*preset.z,preset.y,right.z*preset.x+forward.z*preset.z);

        BlockHitResult hit=entity.level().clip(new ClipContext(anchor,desired,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,entity));
        if(hit.getType()!=HitResult.Type.MISS){
            Vec3 direction=desired.subtract(anchor).normalize();
            desired=hit.getLocation().subtract(direction.scale(0.35));
        }

        UUID entityId=entity.getUUID();
        if(smoothedPosition==null||!entityId.equals(trackedEntity)||!preset.id.equals(trackedPreset)
                ||smoothedPosition.distanceToSqr(desired)>144.0){
            smoothedPosition=desired;
            trackedEntity=entityId;
            trackedPreset=preset.id;
        }else{
            smoothedPosition=smoothedPosition.lerp(desired,0.38);
        }
        Vec3 cameraPosition=smoothedPosition;
        setCameraPosition(camera,cameraPosition);

        float yaw,pitch;
        if(preset.lookAtPlayer){
            Vec3 target=entity.getPosition(partial).add(0,entity.getBbHeight()*0.5,0);
            Vec3 delta=target.subtract(cameraPosition);
            double horizontal=Math.sqrt(delta.x*delta.x+delta.z*delta.z);
            yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
            pitch=(float)Math.toDegrees(Math.atan2(-delta.y,horizontal));
        }else{
            yaw=playerYaw+preset.yaw;
            pitch=entity.getViewXRot(partial)+preset.pitch;
        }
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
