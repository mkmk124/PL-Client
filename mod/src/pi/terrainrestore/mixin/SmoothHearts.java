package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.HeartMotion;
@Mixin(value=class_329.class,remap=false)
public abstract class SmoothHearts {
 @Redirect(method="method_1760(Lnet/minecraft/class_332;)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_1657;method_6067()F"),require=1,remap=false)
 private float pi$absorption(class_1657 p){return HeartMotion.absorption(p);}
 @Inject(method="method_37298(Lnet/minecraft/class_332;Lnet/minecraft/class_1657;IIIIFIIIZ)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$begin(class_332 ctx,class_1657 p,int x,int y,int rows,int regen,float max,int health,int previous,int absorption,boolean blink,CallbackInfo ci){HeartMotion.begin(p,max,absorption);}
 @Redirect(method="method_37299(Lnet/minecraft/class_332;Lnet/minecraft/class_329$class_6411;IIZZZ)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_52706(Lnet/minecraft/class_2960;IIII)V"),require=1,remap=false)
 private void pi$heart(class_332 ctx,class_2960 id,int x,int y,int w,int h){HeartMotion.sprite(ctx,id,x,y,w,h);}
 @Inject(method="method_37298(Lnet/minecraft/class_332;Lnet/minecraft/class_1657;IIIIFIIIZ)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$finish(class_332 ctx,class_1657 p,int x,int y,int rows,int regen,float max,int health,int previous,int absorption,boolean blink,CallbackInfo ci){HeartMotion.finish(ctx);}
}
