package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import pi.terrainrestore.InventoryMotion;
@Mixin(value=class_490.class,remap=false)
public class SurvivalInventoryTheme {
 @ModifyArg(method="method_2389(Lnet/minecraft/class_332;FII)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_25302(Lnet/minecraft/class_2960;IIIIII)V"),index=0,require=1,remap=false)
 private class_2960 pi$theme(class_2960 id){return InventoryMotion.drawing()?InventoryMotion.theme(id):id;}
 @ModifyArg(method="method_2388(Lnet/minecraft/class_332;II)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)I"),index=4,require=1,remap=false)
 private int pi$text(int color){return (InventoryMotion.drawing()&&!InventoryMotion.externalTheme())?0xFFE3E3E5:color;}
}