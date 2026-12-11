package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(targets="net.minecraft.class_528$class_4272",remap=false)
public abstract class StartupEntry {
 @Shadow @Final private class_34 field_19138;
 @Shadow @Final private class_528 field_19135;
 @Unique private boolean pi$themed;
 @Unique private final HoverSpring pi$rowHover=new HoverSpring();
 @Unique private long pi$rowFrame;
 @Inject(method="method_25343(Lnet/minecraft/class_332;IIIIIIIZF)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$hover(class_332 ctx,int index,int y,int x,int width,int height,int mx,int my,boolean hovered,float delta,CallbackInfo ci){  if(hovered)StartupWorld.hover(field_19138.method_248());
  long now=System.nanoTime();double dt=pi$rowFrame==0?1.0/60:Math.min(.1,Math.max(0,(now-pi$rowFrame)/1e9));pi$rowFrame=now;
  pi$rowHover.step(hovered?1:0,dt);
  boolean selected=field_19135.method_25334()==(Object)this;
  pi$themed=width>55&&height>=32&&KirriTheme.surface(ctx,x-2,y-2,width+4,height+2,7,0);
  if(pi$themed&&(selected||hovered)){
   float q=(float)Math.max(0,Math.min(1,pi$rowHover.value));
   int a=selected?160:(int)(30+q*65);
   ctx.method_25294(x-2,y+5,x-1,y+height-5,(a<<24)|0xE2E5E8);
  }
 }
 @ModifyArg(method="method_25343(Lnet/minecraft/class_332;IIIIIIIZF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I",ordinal=1),index=4,require=1,remap=false)
 private int pi$metaColor(int color){return pi$themed?0xFFCED0D2:color;}
 @ModifyArg(method="method_25343(Lnet/minecraft/class_332;IIIIIIIZF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)I"),index=4,require=1,remap=false)
 private int pi$detailColor(int color){return pi$themed?0xFFCED0D2:color;}
 @Inject(method="method_20164()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$play(CallbackInfo ci){
  var c=class_310.method_1551();String name=field_19138.method_248();
  if(StartupWorld.loaded(name)){System.out.println("[PI World Home] direct resume from world list");WorldHome.resume(c);ci.cancel();return;}
  if(field_19138.method_54552()&&(WorldHome.retained(c)||(StartupWorld.pinned()!=null&&!StartupWorld.preferred(name)))){StartupWorld.switchWorld(c,field_19138);ci.cancel();}
 }
 @Inject(method={"method_20169()V","method_20171()V","method_20173()V","method_33685()V"},at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$manage(CallbackInfo ci){var c=class_310.method_1551();if(WorldHome.retained(c)){StartupWorld.manage(c);ci.cancel();}}
 @Inject(method="method_25343(Lnet/minecraft/class_332;IIIIIIIZF)V",at=@At("TAIL"),require=1,remap=false)
 private void pi$preferredOutline(class_332 ctx,int index,int y,int x,int width,int height,int mx,int my,boolean hovered,float delta,CallbackInfo ci){
  if(width<4||height<4)return;
  String name=field_19138.method_248();
  boolean ready=StartupWorld.loaded(name),loading=StartupWorld.loading(name);
  if(ready||loading||StartupWorld.preferred(name)){
   // A narrow animated status rail at the right edge, never covers the world icon or title.
   int railX=x+width-4,railY=y+3,railH=Math.max(1,height-6);
   ctx.method_25294(railX,railY,railX+2,railY+railH,0x44333C38);
   double t=(System.nanoTime()%1_600_000_000L)/1_600_000_000.0;
   int color=ready?0xFF23A559:0xFFFFC83D;
   int seg=ready?railH:Math.max(3,railH/3);
   int pos=loading?(int)((railH-seg)*(.5-.5*Math.cos(t*2*Math.PI))):0;
   int alpha=ready?(int)(168+72*(.5+.5*Math.sin(t*2*Math.PI))):255;
   ctx.method_25294(railX,railY+pos,railX+2,railY+pos+seg,(alpha<<24)|(color&0xFFFFFF));
  }
  if(pi$themed||!StartupWorld.preferred(name))return;
  int color=0xFFFFC83D;
  ctx.method_25294(x,y,x+width,y+1,color);
  ctx.method_25294(x,y+height-1,x+width,y+height,color);
  ctx.method_25294(x,y,x+1,y+height,color);
  ctx.method_25294(x+width-1,y,x+width,y+height,color);
 }
}