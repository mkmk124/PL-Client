package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.DuoVoices;
@Mixin(value=class_4041.class,remap=false)
public class RigbyJaw {
 @Unique private class_630 pl$jaw;
 @ModifyArg(method="method_31999",at=@At(value="INVOKE",target="Lnet/minecraft/class_5607;method_32110(Lnet/minecraft/class_5609;II)Lnet/minecraft/class_5607;"),index=0,remap=false)
 private static class_5609 pl$add(class_5609 data){
  data.method_32111().method_32116("head").method_32116("nose").method_32117("pl_jaw",class_5606.method_32108().method_32101(21,0).method_32097(-1.5f,-.45f,-2.8f,3,1,3),class_5603.method_32090(1,4.0f,-5.2f));
  return data;
 }
 @Inject(method="<init>",at=@At("RETURN"),remap=false)
 private void pl$bind(class_630 root,CallbackInfo ci){
  var parent=root.method_32086("head").method_32086("nose");
  if(parent.method_41919("pl_jaw")){pl$jaw=parent.method_32086("pl_jaw");pl$jaw.field_3665=false;}
 }
 @Inject(method="method_18332(Lnet/minecraft/class_4019;FFFFF)V",at=@At("RETURN"),remap=false)
 private void pl$sing(class_4019 mob,float limb,float stride,float age,float yaw,float pitch,CallbackInfo ci){
  if(pl$jaw==null)return;
  float amplitude=DuoVoices.mouth(mob);
  pl$jaw.field_3665=amplitude>.018f;pl$jaw.field_3654=amplitude*.85f;
 }
}
