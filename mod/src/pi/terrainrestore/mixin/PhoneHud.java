package pi.terrainrestore.mixin;
import net.minecraft.*;
import pi.terrainrestore.StrangerPhoneScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=class_329.class,remap=false)
public class PhoneHud {
 @Inject(method="method_1753",at=@At("RETURN"),require=1,remap=false)
 private void pl$textBanner(class_332 ctx,class_9779 ticks,CallbackInfo ci){
  if(class_310.method_1551().field_1755==null)StrangerPhoneScreen.drawBanner(ctx);
 }
}