package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.DuoVoices;
@Mixin(value=class_882.class,remap=false)
public class MordecaiTexture {
 @Inject(method="method_3892",at=@At("HEAD"),cancellable=true,remap=false)
 private void pl$texture(class_1428 mob,CallbackInfoReturnable<class_2960> ci){
  if(DuoVoices.marked(mob,0))ci.setReturnValue(DuoVoices.BIRD);
 }
}
