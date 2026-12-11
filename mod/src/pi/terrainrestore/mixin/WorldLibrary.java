package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_526.class,remap=false)
public abstract class WorldLibrary extends class_437 implements WorldLibraryView {
 protected WorldLibrary(class_2561 title){super(title);}
 @Shadow private class_528 field_3218;
 @Unique private class_4185 pi$instant;
 @Unique private int pi$x,pi$y,pi$w,pi$h;
 @Unique private boolean pi$featured,pi$wide,pi$manage;
 @Shadow @Final protected class_437 field_3221;
 @Override public boolean pi$hideFeatured(){return !pi$manage&&WorldHome.retained(field_22787)&&field_22789>=310&&field_22790>=242;}
 @Override public void pi$manageMode(boolean mode){pi$manage=mode;}
 @Unique private void pi$toggle(){
  var next=new class_526(field_3221);
  ((WorldLibraryView)(Object)next).pi$manageMode(!pi$manage);
  field_22787.method_1507(next);
 }
 @Inject(method="method_25426()V",at=@At("TAIL"),require=1,remap=false)
 private void pi$layout(CallbackInfo ci){
  pi$featured=pi$hideFeatured();
  pi$instant=null;
  if(!pi$featured){
   if(pi$manage&&field_22789>=310)method_37063(new DiscordActionButton(8,5,92,"Featured view",0,b->pi$toggle()));
   return;
  }
  int sw=field_22789,sh=field_22790;
  pi$wide=sw>=510;
  if(pi$wide){
   int total=Math.min(sw-24,590),left=(sw-total)/2;
   pi$x=left;pi$y=50;pi$w=total-306;pi$h=Math.min(208,sh-112);
   field_3218.method_57714(296,sh-112,48);field_3218.method_46421(left+pi$w+10);
  }else{
   pi$w=Math.min(sw-24,308);pi$x=(sw-pi$w)/2;pi$y=48;pi$h=76;
   field_3218.method_57714(sw,sh-112-80,128);
  }
  pi$instant=method_37063(new DiscordActionButton(pi$x+8,pi$y+pi$h-26,pi$w-80,"Play instantly",1,b->{
   if(WorldHome.retained(field_22787)&&!MenuMotion.blocked(field_22787)){
    System.out.println("[PI World Library] featured instant resume");WorldHome.resume(field_22787);
   }
  }));
  method_37063(new DiscordActionButton(pi$x+pi$w-68,pi$y+pi$h-26,60,"Manage",0,b->pi$toggle()));
 }
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$state(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){
  if(pi$instant!=null)pi$instant.field_22763=WorldHome.retained(field_22787);
 }
 @Override public void pi$feature(class_332 ctx,int mx,int my){
  if(!pi$featured)return;
  var c=field_22787;var meta=WorldHome.metadata();var font=field_22793;
  if(!KirriTheme.surface(ctx,pi$x,pi$y,pi$w,pi$h,10,0))DiscordGlass.draw(ctx,pi$x,pi$y,pi$w,pi$h,10,0);
  if(field_3218.method_25396().isEmpty()){
   int cx=pi$wide?pi$x+pi$w+158:field_22789/2;
   int cy=pi$wide?pi$y+26:148;
   ctx.method_25300(font,"No other worlds",cx,cy,0xFFCED0D2);
  }
  int inset=8;
  int photoH=pi$wide?Math.max(28,pi$h-70):0;
  if(photoH>0){
   if(!Transitions.preview(ctx,pi$x+inset,pi$y+inset,pi$w-2*inset,photoH)){
    ctx.method_25294(pi$x+inset,pi$y+inset,pi$x+pi$w-inset,pi$y+inset+photoH,0x663B6664);
    ctx.method_25300(font,"Retained world",pi$x+pi$w/2,pi$y+inset+photoH/2-4,0xFFDCE4E4);
   }
  }
  int top=pi$y+inset+(photoH>0?photoH+6:0);
  String name=meta==null?"Current world":meta.method_252();
  ctx.method_51433(font,DiscordProfile.fit(font,name,pi$w-16),pi$x+inset,top,0xFFFFFFFF,false);
  double phase=(System.nanoTime()%1_800_000_000L)/1_800_000_000.0;
  int color=((int)(180+65*(.5+.5*Math.sin(phase*Math.PI*2)))<<24)|0x50D28D;
  ctx.method_25294(pi$x+inset,top+14,pi$x+inset+4,top+18,color);
  ctx.method_51433(font,"PRELOADED - READY TO PLAY",pi$x+inset+9,top+12,0xFF9BE5BB,false);
 }
}
