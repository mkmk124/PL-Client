package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.StartupWorld;
@Mixin(value=class_437.class,remap=false)
public class StartupKeys {
 @Inject(method="method_25404(III)Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$pin(int key,int scan,int mods,CallbackInfoReturnable<Boolean> cir){
  if(key==80&&(mods&2)!=0&&StartupWorld.pinHovered(class_310.method_1551()))cir.setReturnValue(true);
 }
}