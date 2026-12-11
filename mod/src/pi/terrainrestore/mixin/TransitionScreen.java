package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.Transitions;
import pi.terrainrestore.MenuMotion;
@Mixin(value=class_437.class,remap=false)
public class TransitionScreen {
 @org.spongepowered.asm.mixin.Unique private static final class_2960 pl$worldTile=class_2960.method_60656("textures/gui/inworld_menu_background.png");
 @Inject(method="method_47413(Lnet/minecraft/class_332;IIF)V",at=@At("RETURN"),require=1,remap=false)
 private void pl$officeTransition(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
  pi.terrainrestore.OfficeScreen.afterMenuRender((class_437)(Object)this,ctx);
 }
 @Inject(method="method_57728(Lnet/minecraft/class_332;F)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$panorama(class_332 ctx,float delta,CallbackInfo ci){
  var c=class_310.method_1551();var s=(class_437)(Object)this;
  if(Transitions.quitBackdrop(ctx,c,s)){ci.cancel();return;}
  if(c.field_1687==null&&(s instanceof class_442||Transitions.progress(s))&&(pi.terrainrestore.StartupGlass.pending()||Transitions.startup(c,s))){
   pi.terrainrestore.StartupGlass.titleBackdrop(ctx,c);ci.cancel();return;
  }
  if(!Transitions.background(ctx,c)){
   MenuMotion.fixedBegin(ctx);
   try{pi.terrainrestore.MenuLandscape.draw(ctx,1);}finally{MenuMotion.fixedEnd(ctx);}
  }
  ci.cancel();
 }
 @Inject(method="method_57737",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private static void pl$menuTile(class_332 ctx,class_2960 texture,int x,int y,float u,float v,int width,int height,CallbackInfo ci){
  if(texture.equals(class_437.field_49511)||texture.equals(pl$worldTile)){
   ctx.method_25296(x,y,x+width,y+height,0x15141c24,0x38101720);
   ci.cancel();
  }
 }
 @Inject(method="method_25420(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$loadingBackground(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
  if(Transitions.creationLoadingBackdrop(ctx,class_310.method_1551(),(class_437)(Object)this))ci.cancel();
 }
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_437;method_25420(Lnet/minecraft/class_332;IIF)V",shift=At.Shift.AFTER),require=1,remap=false)
 private void pi$worldCards(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){
  if((Object)this instanceof pi.terrainrestore.WorldLibraryView view)view.pi$feature(ctx,mx,my);
 }
 @Inject(method="method_47413(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$cover(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
  var c=class_310.method_1551();var screen=(class_437)(Object)this;
  if(Transitions.quitVisual()){Transitions.capture(c,ctx);if(Transitions.quitBackdrop(ctx,c,screen)){ci.cancel();return;}}
  if(Transitions.startup(c,screen)){Transitions.splash(ctx,c);ci.cancel();return;}
  if(Transitions.preparingCreation(ctx,c,screen)){ci.cancel();return;}
  if(Transitions.saveScreen(ctx,c,screen)){ci.cancel();return;}
  Transitions.capture(c,ctx);
  if(Transitions.quitBackdrop(ctx,c,screen)){ci.cancel();return;}
 }
 @Redirect(method="method_47413(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_437;method_25394(Lnet/minecraft/class_332;IIF)V"),require=1,remap=false)
 private void pi$motion(class_437 s,class_332 ctx,int x,int y,float delta){if(pi.terrainrestore.InventoryMotion.render(class_310.method_1551(),s,ctx,x,y,delta))return;MenuMotion.render(s,ctx,x,y,delta);pi.terrainrestore.ProfileMotion.screen(class_310.method_1551(),s,ctx,x,y);pi.terrainrestore.StartupGlass.reveal(ctx,class_310.method_1551(),s);}
 @Inject(method="method_57735(Lnet/minecraft/class_332;)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$fixedStart(class_332 ctx,CallbackInfo ci){MenuMotion.fixedBegin(ctx);}
 @Inject(method="method_57735(Lnet/minecraft/class_332;)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$fixedEnd(class_332 ctx,CallbackInfo ci){MenuMotion.fixedEnd(ctx);}
}