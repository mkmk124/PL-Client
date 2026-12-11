package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.MenuMotion;
@Mixin(value=class_312.class,remap=false)
public class MotionMouse {
 @Inject(method="method_1612()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$holdGrab(CallbackInfo ci){if(MenuMotion.holdMouse(class_310.method_1551()))ci.cancel();}
 @Inject(method="method_1601(JIII)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$button(long w,int button,int action,int mods,CallbackInfo ci){if(action!=0&&(MenuMotion.blocked(class_310.method_1551())||pi.terrainrestore.InventoryMotion.blocked(class_310.method_1551())))ci.cancel();}
 @Inject(method="method_1601(JIII)V",at=@At("TAIL"),require=1,remap=false)
 private void pi$release(long handle,int button,int action,int mods,CallbackInfo ci){
  var c=class_310.method_1551();var window=c.method_22683();
  if(action!=0||button!=0||handle!=window.method_4490()||!(c.field_1755 instanceof class_442))return;
  var mouse=(class_312)(Object)this;
  double x=mouse.method_1603()*window.method_4486()/Math.max(1,window.method_4480());
  double y=mouse.method_1604()*window.method_4502()/Math.max(1,window.method_4507());
  pi.terrainrestore.ProfileIsland.release(c,c.field_1755,x,y,button);
 }
 @Inject(method="method_1598(JDD)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$scroll(long w,double x,double y,CallbackInfo ci){
 var c=class_310.method_1551();var window=c.method_22683();var mouse=(class_312)(Object)this;
 if(w==window.method_4490()&&!MenuMotion.blocked(c)&&pi.terrainrestore.SocialPanel.scroll(c,mouse.method_1603()*window.method_4486()/Math.max(1,window.method_4480()),mouse.method_1604()*window.method_4502()/Math.max(1,window.method_4507()),y)){ci.cancel();return;}if((MenuMotion.blocked(class_310.method_1551())||pi.terrainrestore.InventoryMotion.blocked(class_310.method_1551())))ci.cancel();}
}
