package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_8089.class,remap=false)
public abstract class CreationTabs {
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$sidebar(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){
  var c=class_310.method_1551();
  if(!(c.field_1755 instanceof class_525)||ctx.method_51421()<500||ctx.method_51443()<220)return;
  for(var child:((class_8089)(Object)this).method_25396())if(child instanceof class_8209 tab)tab.method_25394(ctx,mx,my,delta);
  ci.cancel();
 }
}