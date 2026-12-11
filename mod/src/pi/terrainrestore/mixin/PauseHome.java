package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.WorldHome; import pi.terrainrestore.StartupWorld; import pi.terrainrestore.MenuMotion;
@Mixin(value=class_433.class,remap=false)
public class PauseHome {
 @Shadow private class_4185 field_40792;
 @Inject(method="method_25426()V",at=@At("TAIL"),require=1,remap=false)
 private void pi$label(CallbackInfo ci){if(StartupWorld.pinned()!=null&&field_40792!=null&&WorldHome.eligible(class_310.method_1551()))field_40792.method_25355(class_2561.method_43470("Return to Home"));}
 @Inject(method="method_19836(Lnet/minecraft/class_4185;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$home(class_4185 button,CallbackInfo ci){
  var c=class_310.method_1551();
  if(StartupWorld.pinned()!=null&&WorldHome.eligible(c)){
   var pause=(class_433)(Object)this;pi.terrainrestore.HomeHand.leave(c);
   if(!MenuMotion.defer(c,()->WorldHome.open(pause,c),false))WorldHome.open(pause,c);
   ci.cancel();
  }
 }
}