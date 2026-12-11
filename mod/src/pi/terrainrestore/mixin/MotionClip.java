package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import pi.terrainrestore.MenuMotion;
@Mixin(value=class_332.class,remap=false)
public class MotionClip {
 @ModifyVariable(method="method_44379(IIII)V",at=@At("HEAD"),argsOnly=true,ordinal=0,require=1,remap=false)
 private int pi$left(int x){return MenuMotion.offsetX()==0?x:MenuMotion.clipX(x,((class_332)(Object)this).method_51421());}
 @ModifyVariable(method="method_44379(IIII)V",at=@At("HEAD"),argsOnly=true,ordinal=1,require=1,remap=false)
 private int pi$top(int y){return MenuMotion.offset()==0?y:MenuMotion.clipY(y,((class_332)(Object)this).method_51443());}
 @ModifyVariable(method="method_44379(IIII)V",at=@At("HEAD"),argsOnly=true,ordinal=2,require=1,remap=false)
 private int pi$right(int x){return MenuMotion.offsetX()==0?x:MenuMotion.clipX(x,((class_332)(Object)this).method_51421());}
 @ModifyVariable(method="method_44379(IIII)V",at=@At("HEAD"),argsOnly=true,ordinal=3,require=1,remap=false)
 private int pi$bottom(int y){return MenuMotion.offset()==0?y:MenuMotion.clipY(y,((class_332)(Object)this).method_51443());}
}
