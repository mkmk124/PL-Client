package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import pi.terrainrestore.WorldHome; import pi.terrainrestore.Transitions;
@Mixin(value=class_442.class,remap=false)
public abstract class NativeHome extends class_437 {
 protected NativeHome(class_2561 title){super(title);}
 @Inject(method="method_25402(DDI)Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$account(double x,double y,int button,CallbackInfoReturnable<Boolean> cir){if(pi.terrainrestore.ProfileIsland.click(field_22787,(class_437)(Object)this,x,y,button))cir.setReturnValue(true);}
 @Inject(method="method_25421()Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$pause(CallbackInfoReturnable<Boolean> cir){if(WorldHome.retained(field_22787))cir.setReturnValue(true);}
 @Inject(method="method_57728(Lnet/minecraft/class_332;F)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$background(class_332 ctx,float delta,CallbackInfo ci){
  if(Transitions.quitBackdrop(ctx,field_22787,(class_437)(Object)this)){ci.cancel();return;}
  if(field_22787.field_1687==null&&pi.terrainrestore.StartupGlass.pending()){pi.terrainrestore.StartupGlass.titleBackdrop(ctx,field_22787);ci.cancel();return;}
  if(Transitions.background(ctx,field_22787)){ci.cancel();return;} if(field_22787.field_1687==null){pi.terrainrestore.MenuMotion.fixedBegin(ctx);try{pi.terrainrestore.MenuLandscape.draw(ctx,1);}finally{pi.terrainrestore.MenuMotion.fixedEnd(ctx);}ci.cancel();return;} if(WorldHome.retained(field_22787)){pi.terrainrestore.MenuMotion.fixedBegin(ctx);try{ctx.method_25294(0,0,field_22789,field_22790,0x36000000);}finally{pi.terrainrestore.MenuMotion.fixedEnd(ctx);}ci.cancel();}
 }
 @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/class_8519;method_51453(Lnet/minecraft/class_332;ILnet/minecraft/class_327;I)V"),require=1,remap=false)
 private void pl$omitVanillaSplash(class_8519 splash,class_332 ctx,int width,class_327 font,int color){}
 @Shadow private class_4399 field_2592;
 @Unique private class_4185 pi$playButton;
 @Inject(method="method_25426()V",at=@At("HEAD"),require=1,remap=false)
 private void pi$resetLayout(CallbackInfo ci){pi$playButton=null;}
 // Vanilla constructs the notification panel even when method_2253 prevents its initialization.
 // Remove the unused object before the title screen can be reactivated or closed.
 @Inject(method="method_25426()V",at=@At("TAIL"),require=1,remap=false)
 private void pi$notificationLifecycle(CallbackInfo ci){
  if(WorldHome.retained(field_22787)&&field_2592!=null){field_2592=null;System.out.println("[PI World Home] uninitialized Realms notification panel discarded; retained title can reopen safely");}
 }
 @Inject(method="method_49589()V",at=@At("TAIL"),require=1,remap=false)
 private void pi$reopened(CallbackInfo ci){if(WorldHome.retained(field_22787))System.out.println("[PI World Home] retained title reactivated");}
 // Wait until the first actual render: all vanilla init and mod screen-init callbacks have finished.
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$layout(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){if(Transitions.quitBackdrop(ctx,field_22787,(class_437)(Object)this)){ci.cancel();return;}if(Transitions.startup(field_22787,(class_437)(Object)this)){Transitions.splash(ctx,field_22787);ci.cancel();return;}
  if(pi$playButton!=null&&method_25396().contains(pi$playButton))return;
  for(var widget:method_25396()){
   if(widget instanceof class_4185 b&&b.method_25369().equals(class_2561.method_43471("menu.singleplayer"))){
    pi$playButton=b;b.method_25355(class_2561.method_43470("Play"));
    System.out.println("[PI World Home] single Play button opens world list");
    break;
   }
  }
 }
 @Inject(method="method_19861(Lnet/minecraft/class_4185;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$single(class_4185 b,CallbackInfo ci){if(WorldHome.retained(field_22787)){WorldHome.navigate(field_22787,"worlds");ci.cancel();}}
 // Multiplayer uses the original title button: browsing servers does not disconnect the local world.
 @Inject(method="method_41198(Lnet/minecraft/class_4185;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$realms(class_4185 b,CallbackInfo ci){if(WorldHome.retained(field_22787)){WorldHome.navigate(field_22787,"realms");ci.cancel();}}
 @Inject(method="method_2253()Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$notification(CallbackInfoReturnable<Boolean> cir){if(WorldHome.retained(field_22787))cir.setReturnValue(false);}
}
