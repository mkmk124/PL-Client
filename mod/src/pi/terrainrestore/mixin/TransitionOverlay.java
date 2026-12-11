package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_425.class,remap=false)
public class TransitionOverlay {
 @Shadow @Final private class_310 field_18217;
 @Shadow @Final private class_4011 field_17767;
 @Shadow private long field_17771;
 @Shadow private long field_18220;
 @Shadow @Final private boolean field_18219;
 @Shadow private float field_17770;
 @Unique private boolean pi$custom;
 @Unique private boolean pi$initialized;
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$begin(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
  if(!pi$initialized){pi$initialized=true;pi$custom=field_18217.field_1687==null&&!StartupGlass.finished();}
 }
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Ljava/util/function/IntSupplier;getAsInt()I"),require=3,remap=false)
 private int pi$color(java.util.function.IntSupplier supplier){
  return StartupGlass.clearColor(field_18217);
 }
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_437;method_25394(Lnet/minecraft/class_332;IIF)V"),require=2,remap=false)
 private void pi$underlay(class_437 s,class_332 ctx,int x,int y,float delta){
  if(pi$custom&&(s instanceof class_442||Transitions.progress(s)))return;
  s.method_25394(ctx,x,y,delta);
 }
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"),require=2,remap=false)
 private void pi$logo(class_332 ctx,class_2960 id,int x,int y,int w,int h,float u,float v,int rw,int rh,int tw,int th){
  // PL draws the complete mark once after the native overlay pass.
 }
 @Inject(method="method_18103(Lnet/minecraft/class_332;IIIIF)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$bar(class_332 ctx,int x,int y,int right,int bottom,float alpha,CallbackInfo ci){ci.cancel();}
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$extend(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
  if(!pi$custom){
   if(field_17767.method_18364().isCompletedExceptionally())return;
   long now=class_156.method_658();
   float alpha=field_18219 && field_18220>=0?Math.clamp((now-field_18220)/500f,0f,1f):1f;
   if(field_17771>=0)alpha*=1f-Math.clamp((now-field_17771)/1000f-1f,0f,1f);
   if(alpha>0){
    MenuLandscape.draw(ctx,alpha);MenuLandscape.mark(ctx,alpha);
    int w=ctx.method_51421(),h=ctx.method_51443(),width=Math.max(2,Math.min(w-8,w/2));
    int left=(w-width)/2,top=(int)(h*.83f);
    ctx.method_25294(left,top,left+width,top+3,DiscordProfile.alpha(0xff263940,alpha));
    ctx.method_25294(left,top,left+Math.round(width*Math.clamp(field_17770,0f,1f)),top+3,DiscordProfile.alpha(0xffc7e9ef,alpha));
   }
   return;
  }
  var s=field_18217.field_1755;
  // Do not cover real warnings or errors when resource reload has completed.
  if(field_17771>=0&&s!=null&&!(s instanceof class_442)&&!Transitions.progress(s))return;
  boolean preferred=field_17771>=0&&Transitions.startup(field_18217,s);
  StartupGlass.draw(ctx,field_18217,!preferred,1,preferred?-1:field_17770);
  if(!preferred)StartupGlass.pacedIntro(ctx,field_18217,field_17767);
 }
}
