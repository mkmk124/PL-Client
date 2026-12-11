package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_350.class,remap=false)
public abstract class ClearWorldList {
 @Inject(method="method_44398(Lnet/minecraft/class_332;IIIII)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$selection(class_332 ctx,int y,int width,int height,int outer,int inner,CallbackInfo ci){
  var c=class_310.method_1551();
  if(!((Object)this instanceof class_528)||!(c.field_1755 instanceof class_526))return;
  // Suppress vanilla's black/white square selection only when our glass is enabled.
  if(pi.terrainrestore.KirriTheme.worldRows())ci.cancel();
 }
 @Inject(method="method_57715(Lnet/minecraft/class_332;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$transparentList(class_332 ctx,CallbackInfo ci){
  var c=class_310.method_1551();
  if(!((Object)this instanceof class_528 && c.field_1755 instanceof class_526 && WorldHome.retained(c))){
   var list=(class_350<?>)(Object)this;
   int x=list.method_46426(),y=list.method_46427();
   ctx.method_25296(x,y,x+list.method_25368(),y+list.method_25364(),0x17202b34,0x30121a24);
  }
  ci.cancel();
 }
}