package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.*;
@Mixin(value=class_528.class,remap=false)
public abstract class WorldLibraryFilter {
 @Shadow @Final private class_526 field_3237;
 @Inject(method="method_43453(Ljava/lang/String;Lnet/minecraft/class_34;)Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$onlyOtherWorlds(String query,class_34 summary,CallbackInfoReturnable<Boolean> cir){
  if((Object)field_3237 instanceof WorldLibraryView view&&view.pi$hideFeatured()&&StartupWorld.loaded(summary.method_248()))cir.setReturnValue(false);
 }
}