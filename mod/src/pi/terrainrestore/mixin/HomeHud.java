package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_329.class,remap=false)
public class HomeHud {
 @Unique private boolean pi$translated;
 @Inject(method="method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$hide(class_332 ctx,class_9779 tick,CallbackInfo ci){var c=class_310.method_1551();if(c.field_1755!=null&&WorldHome.retained(c))ci.cancel();}
 @Inject(method="method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$profile(class_332 ctx,class_9779 tick,CallbackInfo ci){if(!InventoryMotion.hud(class_310.method_1551(),ctx))ProfileMotion.hud(class_310.method_1551(),ctx);}
 @Inject(method="method_55805(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$bottomStart(class_332 ctx,class_9779 tick,CallbackInfo ci){
  var c=class_310.method_1551();pi$translated=false;
  int dy=HudSlide.offset(c);
  if(HudSlide.hidden(c)){ci.cancel();return;}
  if(dy==0)return;
  ctx.method_51452();ctx.method_51448().method_22903();ctx.method_51448().method_46416(0,dy,0);pi$translated=true;
 }
 @Inject(method="method_55805(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$bottomEnd(class_332 ctx,class_9779 tick,CallbackInfo ci){
  if(pi$translated){try{ctx.method_51452();}finally{ctx.method_51448().method_22909();pi$translated=false;}}
 }
}
