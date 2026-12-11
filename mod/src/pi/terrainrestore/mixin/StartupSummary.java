package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.StartupWorld;
@Mixin(value=class_34.class,remap=false)
public abstract class StartupSummary {
 @Shadow public abstract String method_248();
 @Inject(method="method_54552()Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$resumable(CallbackInfoReturnable<Boolean> cir){if(StartupWorld.inList()&&StartupWorld.loaded(method_248()))cir.setReturnValue(true);}
 @Inject(method="method_27429()Lnet/minecraft/class_2561;",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$label(CallbackInfoReturnable<class_2561> cir){
  if(!StartupWorld.inList())return;
  if(StartupWorld.loaded(method_248()))cir.setReturnValue(class_2561.method_43470(StartupWorld.preferred(method_248())?"Preloaded | Ready to play":"Retained | Ready to play"));
  else if(StartupWorld.preferred(method_248()))cir.setReturnValue(class_2561.method_43470("Preferred startup world - restart to preload"));
 }
}