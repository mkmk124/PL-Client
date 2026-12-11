package pi.terrainrestore.mixin;
import net.minecraft.*;
import pi.terrainrestore.StrangerPhone;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=class_918.class,remap=false)
public class PhoneItemModel {
 @Inject(method="method_4019",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pl$phoneShape(class_1799 stack,class_1937 world,class_1309 holder,int seed,CallbackInfoReturnable<class_1087> ci){
  if(StrangerPhone.isPhone(stack)){
   var models=class_310.method_1551().method_1554();
   var model=((FabricBakedModelManager)models).getModel(StrangerPhone.MODEL);
   if(model!=null&&model!=models.method_4744())ci.setReturnValue(model);
  }
 }
}