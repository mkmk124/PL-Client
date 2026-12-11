package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=class_442.class,remap=false)
public class FloatingLogo {
 @org.spongepowered.asm.mixin.Unique private static final class_2960 pl$titleWordmark=class_2960.method_60654("pi_terrainrestore:intro/title.png");
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_8020;method_48209(Lnet/minecraft/class_332;IF)V"),require=1,remap=false)
 private void pi$floatLogo(class_8020 logo,class_332 ctx,int width,float alpha){
  double phase=(System.nanoTime()%5_200_000_000L)/5_200_000_000.0*2*Math.PI;
  float y=(float)(1.6*Math.sin(phase));
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  try{
   m.method_46416(0,y,0);
   int w=Math.max(1,Math.min(190,width-14)),h=Math.max(1,Math.round(w*87f/413f));
   com.mojang.blaze3d.systems.RenderSystem.enableBlend();
   com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
   ctx.method_51422(1,1,1,alpha);
   ctx.method_25293(pl$titleWordmark,(width-w)/2,25,w,h,96,27,413,87,600,132);
   ctx.method_51452();
  }finally{ctx.method_51422(1,1,1,1);m.method_22909();}
 }
}
