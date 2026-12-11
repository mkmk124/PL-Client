package pi.terrainrestore.mixin;
import net.minecraft.*;
import pi.terrainrestore.StrangerPhone;
import pi.terrainrestore.StrangerPhoneScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=class_759.class,remap=false)
public class PhoneHand {
 @Inject(method="method_3228",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pl$raisedPhone(class_742 player,float delta,float pitch,class_1268 hand,float swing,class_1799 stack,float equip,class_4587 matrices,class_4597 consumers,int light,CallbackInfo ci){
  if(hand==class_1268.field_5808&&class_310.method_1551().field_1755 instanceof StrangerPhoneScreen&&StrangerPhone.isPhone(stack))ci.cancel();
 }
}