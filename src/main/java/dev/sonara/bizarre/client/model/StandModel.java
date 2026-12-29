package dev.sonara.bizarre.client.model;
import dev.sonara.bizarre.entity.StandAnimation;
import dev.sonara.bizarre.entity.StandEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
public final class StandModel extends EntityModel<StandEntity> {
 private final ModelPart root,head,torso,leftArm,rightArm,leftForearm,rightForearm,leftLeg,rightLeg;
 private final ModelPart starCrest,worldCrown,whiteCrown,moonCrescent,greenTendrils;
 public StandModel(ModelPart root){
  super(RenderType::entityCutoutNoCull);this.root=root;head=root.getChild("head");torso=root.getChild("torso");
  leftArm=root.getChild("left_arm");rightArm=root.getChild("right_arm");leftForearm=leftArm.getChild("forearm");rightForearm=rightArm.getChild("forearm");
  leftLeg=root.getChild("left_leg");rightLeg=root.getChild("right_leg");
  starCrest=root.getChild("star_crest");worldCrown=root.getChild("world_crown");whiteCrown=root.getChild("white_crown");moonCrescent=root.getChild("moon_crescent");greenTendrils=root.getChild("green_tendrils");
 }
 public static LayerDefinition createLayer(){
  MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
  PartDefinition torso=root.addOrReplaceChild("torso",CubeListBuilder.create().texOffs(0,30).addBox(-4,-7,-2,8,11,4).texOffs(24,30).addBox(-3,-5,-3,6,6,1),PartPose.offset(0,7,0));
  torso.addOrReplaceChild("abdomen",CubeListBuilder.create().texOffs(0,48).addBox(-2.5f,0,-2.5f,5,4,5),PartPose.offset(0,2,0));
  torso.addOrReplaceChild("collar",CubeListBuilder.create().texOffs(44,30).addBox(-4.5f,-8,-2.5f,9,3,5),PartPose.ZERO);
  torso.addOrReplaceChild("chest_plate",CubeListBuilder.create().texOffs(92,0).addBox(-3.2f,-5,-2.8f,6.4f,5,1.2f).texOffs(92,12).addBox(-1.5f,-4.2f,-3.1f,3,3,0.6f),PartPose.ZERO);
  torso.addOrReplaceChild("waist_guard",CubeListBuilder.create().texOffs(92,22).addBox(-4.2f,2,-2.8f,8.4f,2,5.6f),PartPose.ZERO);
  torso.addOrReplaceChild("back_spine",CubeListBuilder.create().texOffs(110,22).addBox(-1,-6,1.8f,2,9,2.2f),PartPose.ZERO);
  root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-3.5f,-7,-3.5f,7,7,7).texOffs(28,0).addBox(-4,-4,-4,8,2,2).texOffs(48,0).addBox(-1,-10,-1,2,4,2).texOffs(52,8).addBox(-2,-2,-4,4,1,1),PartPose.offset(0,-1,0));
  PartDefinition leftArm=root.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(0,62).addBox(-2,-2,-2,4,8,4).texOffs(18,62).addBox(-2.5f,-2.5f,-2.5f,5,3,5),PartPose.offset(5,2,0));
  leftArm.addOrReplaceChild("upper_armor",CubeListBuilder.create().texOffs(92,34).addBox(-2.7f,-1.5f,-2.7f,5.4f,4,5.4f),PartPose.offset(0,1,0));
  PartDefinition leftForearm=leftArm.addOrReplaceChild("forearm",CubeListBuilder.create().texOffs(38,62).addBox(-1.75f,-1,-1.75f,3.5f,6,3.5f),PartPose.offset(0,5,0));
  leftForearm.addOrReplaceChild("bracer",CubeListBuilder.create().texOffs(92,46).addBox(-2,-1,-2,4,2,4),PartPose.offset(0,2,0));
  leftForearm.addOrReplaceChild("fist",CubeListBuilder.create().texOffs(54,62).addBox(-2,-1,-2,4,3,4),PartPose.offset(0,5,0));
  PartDefinition rightArm=root.addOrReplaceChild("right_arm",CubeListBuilder.create().texOffs(0,62).addBox(-2,-2,-2,4,8,4).texOffs(18,62).addBox(-2.5f,-2.5f,-2.5f,5,3,5),PartPose.offset(-5,2,0));
  rightArm.addOrReplaceChild("upper_armor",CubeListBuilder.create().texOffs(92,34).addBox(-2.7f,-1.5f,-2.7f,5.4f,4,5.4f),PartPose.offset(0,1,0));
  PartDefinition rightForearm=rightArm.addOrReplaceChild("forearm",CubeListBuilder.create().texOffs(38,62).addBox(-1.75f,-1,-1.75f,3.5f,6,3.5f),PartPose.offset(0,5,0));
  rightForearm.addOrReplaceChild("bracer",CubeListBuilder.create().texOffs(92,46).addBox(-2,-1,-2,4,2,4),PartPose.offset(0,2,0));
  rightForearm.addOrReplaceChild("fist",CubeListBuilder.create().texOffs(54,62).addBox(-2,-1,-2,4,3,4),PartPose.offset(0,5,0));
  PartDefinition leftLeg=root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(0,82).addBox(-2,-1,-2,4,7,4).texOffs(18,82).addBox(-2,-1,-2.5f,4,3,5),PartPose.offset(2,13,0));
  leftLeg.addOrReplaceChild("boot",CubeListBuilder.create().texOffs(92,58).addBox(-2.2f,4,-3,4.4f,3,5),PartPose.ZERO);
  leftLeg.addOrReplaceChild("knee",CubeListBuilder.create().texOffs(110,58).addBox(-2.2f,0,-2.5f,4.4f,2,5),PartPose.ZERO);
  PartDefinition rightLeg=root.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(0,82).addBox(-2,-1,-2,4,7,4).texOffs(18,82).addBox(-2,-1,-2.5f,4,3,5),PartPose.offset(-2,13,0));
  rightLeg.addOrReplaceChild("boot",CubeListBuilder.create().texOffs(92,58).addBox(-2.2f,4,-3,4.4f,3,5),PartPose.ZERO);
  rightLeg.addOrReplaceChild("knee",CubeListBuilder.create().texOffs(110,58).addBox(-2.2f,0,-2.5f,4.4f,2,5),PartPose.ZERO);
  root.addOrReplaceChild("left_pauldron",CubeListBuilder.create().texOffs(38,82).addBox(-3,-2,-3,6,4,6),PartPose.offset(5,1,0));
  root.addOrReplaceChild("right_pauldron",CubeListBuilder.create().texOffs(38,82).addBox(-3,-2,-3,6,4,6),PartPose.offset(-5,1,0));
  root.addOrReplaceChild("star_crest",CubeListBuilder.create().texOffs(70,0).addBox(-1,-12,-1,2,5,2).addBox(-4,-7,-1,3,2,2).addBox(1,-7,-1,3,2,2),PartPose.offset(0,4,0));
  root.addOrReplaceChild("world_crown",CubeListBuilder.create().texOffs(70,12).addBox(-4,-9,-3,8,2,6).addBox(-3,-12,-1,2,3,2).addBox(1,-12,-1,2,3,2),PartPose.offset(0,4,0));
  root.addOrReplaceChild("white_crown",CubeListBuilder.create().texOffs(70,24).addBox(-4,-8,-4,8,2,8).addBox(-2,-11,-2,4,3,4),PartPose.offset(0,4,0));
  root.addOrReplaceChild("moon_crescent",CubeListBuilder.create().texOffs(70,40).addBox(-5,-10,-1,2,7,2).addBox(-3,-12,-1,5,2,2).addBox(2,-10,-1,2,5,2),PartPose.offset(0,4,0));
  root.addOrReplaceChild("green_tendrils",CubeListBuilder.create().texOffs(70,56).addBox(-5,-3,1,2,9,2).addBox(3,-3,1,2,9,2).addBox(-1,-8,2,2,8,2),PartPose.offset(0,4,0));
  return LayerDefinition.create(mesh,128,128);
 }
 @Override public void setupAnim(StandEntity entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){
  float t=ageInTicks;head.yRot=(float)Math.sin(t*0.035f)*0.035f;head.xRot=(float)Math.sin(t*0.045f)*0.018f;
  torso.yRot=(float)Math.sin(t*0.06f)*0.018f;torso.xRot=(float)Math.sin(t*0.08f)*0.012f;
  leftArm.xRot=-0.12f+(float)Math.sin(t*0.07f)*0.025f;rightArm.xRot=-0.12f-(float)Math.sin(t*0.07f)*0.025f;
  leftArm.yRot=0.04f;rightArm.yRot=-0.04f;leftForearm.xRot=-0.16f;rightForearm.xRot=-0.16f;
  leftLeg.xRot=(float)Math.sin(t*0.07f)*0.012f;rightLeg.xRot=-leftLeg.xRot;
  String id=entity.getStandId();starCrest.visible=id.equals("star_platinum");worldCrown.visible=id.equals("the_world");whiteCrown.visible=id.equals("whitesnake");moonCrescent.visible=id.equals("c_moon");greenTendrils.visible=id.equals("hierophant_green");
  greenTendrils.yRot=(float)Math.sin(t*0.13f)*0.08f;moonCrescent.zRot=(float)Math.sin(t*0.06f)*0.025f;
  switch(id){
   case "star_platinum"->{leftArm.xRot=-0.2f;rightArm.xRot=-0.2f;leftForearm.xRot=-0.28f;rightForearm.xRot=-0.28f;}
   case "the_world"->{leftArm.xRot=-0.05f;rightArm.xRot=-0.05f;leftArm.yRot=0.16f;rightArm.yRot=-0.16f;torso.xRot=0.025f;}
   case "whitesnake"->{leftArm.xRot=-0.08f;rightArm.xRot=-0.18f;leftForearm.xRot=-0.08f;rightForearm.xRot=-0.22f;head.zRot=0.025f;}
   case "c_moon"->{leftArm.xRot=-0.34f;rightArm.xRot=-0.34f;leftArm.yRot=0.22f;rightArm.yRot=-0.22f;torso.xRot=0.05f;}
   case "hierophant_green"->{leftArm.xRot=-0.38f;rightArm.xRot=-0.38f;leftForearm.xRot=-0.12f;rightForearm.xRot=-0.12f;}
   default->{}
  }
  float p=Math.min(1.0f,entity.getAnimationElapsed()/22.0f);float pulse=(float)Math.sin(Math.PI*p);
  switch(entity.getAnimation()){
   case SUMMON->{leftArm.xRot=-1.5f*pulse;rightArm.xRot=-1.5f*pulse;torso.xRot=-0.12f*pulse;}
   case DISMISS->{leftArm.xRot=-0.4f*pulse;rightArm.xRot=-0.4f*pulse;torso.xRot=0.22f*pulse;}
   case PUNCH->{rightArm.xRot=-2.5f*pulse;rightArm.yRot=-0.2f*pulse;torso.yRot=-0.25f*pulse;}
   case BARRAGE->{float rapid=(float)Math.sin(entity.getAnimationElapsed()*1.9f);rightArm.xRot=-1.8f-(rapid*0.55f);leftArm.xRot=-1.8f+(rapid*0.55f);rightForearm.xRot=-0.4f;leftForearm.xRot=-0.4f;torso.yRot=rapid*0.12f;}
   case HEAVY->{rightArm.xRot=-2.6f*pulse;leftArm.xRot=-0.5f*pulse;torso.xRot=0.28f*pulse;}
   case ABILITY->{leftArm.xRot=-1.25f*pulse;rightArm.xRot=-1.25f*pulse;leftArm.yRot=0.55f*pulse;rightArm.yRot=-0.55f*pulse;}
   case DEFEND->{leftArm.xRot=-1.5f;rightArm.xRot=-1.5f;leftArm.yRot=-0.45f;rightArm.yRot=0.45f;}
   case HURT->{torso.xRot=0.45f*pulse;head.xRot=-0.25f*pulse;}
   case VICTORY->{leftArm.xRot=-2.7f*pulse;rightArm.xRot=-2.7f*pulse;leftArm.yRot=0.35f;rightArm.yRot=-0.35f;}
   default->{}
  }
 }
 @Override public void renderToBuffer(PoseStack poseStack,VertexConsumer buffer,int packedLight,int packedOverlay,int color){root.render(poseStack,buffer,packedLight,packedOverlay,color);}
}
