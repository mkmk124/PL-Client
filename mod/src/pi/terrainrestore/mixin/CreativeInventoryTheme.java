package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_481.class,remap=false)
public class CreativeInventoryTheme {
 @Shadow private static class_1761 field_2896;
 @Inject(method="method_2466(Lnet/minecraft/class_1761;)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$before(class_1761 target,CallbackInfo ci){CreativeSlide.before((class_481)(Object)this,field_2896,target);}
 @Inject(method="method_2466(Lnet/minecraft/class_1761;)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$after(class_1761 target,CallbackInfo ci){CreativeSlide.after((class_481)(Object)this);}
 @ModifyArg(method="method_2389(Lnet/minecraft/class_332;FII)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_25302(Lnet/minecraft/class_2960;IIIIII)V"),index=0,require=1,remap=false)
 private class_2960 pi$theme(class_2960 id){return InventoryMotion.drawing()?InventoryMotion.theme(id):id;}
 @ModifyArg(method={"method_2389(Lnet/minecraft/class_332;FII)V","method_2468(Lnet/minecraft/class_332;Lnet/minecraft/class_1761;)V"},at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_52706(Lnet/minecraft/class_2960;IIII)V"),index=0,require=2,remap=false)
 private class_2960 pi$tab(class_2960 id){return InventoryMotion.drawing()?InventoryMotion.theme(id):id;}
 @ModifyArg(method="method_2388(Lnet/minecraft/class_332;II)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)I"),index=4,require=1,remap=false)
 private int pi$text(int color){return (InventoryMotion.drawing()&&!InventoryMotion.externalTheme())?0xFFE3E3E5:color;}
}