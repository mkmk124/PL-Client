package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.DuoVoices;
@Mixin(value=class_4042.class,remap=false)
public class RigbyTexture {
 @Inject(method="method_18333",at=@At("HEAD"),cancellable=true,remap=false)
 private void pl$texture(class_4019 mob,CallbackInfoReturnable<class_2960> ci){
  if(DuoVoices.marked(mob,1))ci.setReturnValue(DuoVoices.FOX);
 }
}
