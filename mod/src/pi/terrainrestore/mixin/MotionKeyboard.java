package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.MenuMotion;
@Mixin(value=class_309.class,remap=false)
public class MotionKeyboard {
 @Inject(method="method_1466(JIIII)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$key(long w,int key,int scan,int action,int mods,CallbackInfo ci){var c=class_310.method_1551();if(action==1 && key==290 && w==c.method_22683().method_4490() && pi.terrainrestore.FirstRunTour.open(c)){ci.cancel();return;}if(w==c.method_22683().method_4490()&&!MenuMotion.blocked(c)&&pi.terrainrestore.SocialPanel.key(c,key,action,mods)){ci.cancel();return;}if(action==1&&key==256&&pi.terrainrestore.ProfileIsland.escape(class_310.method_1551())){ci.cancel();return;}if(action!=0&&(MenuMotion.blocked(class_310.method_1551())||pi.terrainrestore.InventoryMotion.blocked(class_310.method_1551())))ci.cancel();}
 @Inject(method="method_1457(JII)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$char(long w,int code,int mods,CallbackInfo ci){var c=class_310.method_1551();if(w==c.method_22683().method_4490()&&!MenuMotion.blocked(c)&&pi.terrainrestore.SocialPanel.character(c,code)){ci.cancel();return;}if((MenuMotion.blocked(class_310.method_1551())||pi.terrainrestore.InventoryMotion.blocked(class_310.method_1551())))ci.cancel();}
}
