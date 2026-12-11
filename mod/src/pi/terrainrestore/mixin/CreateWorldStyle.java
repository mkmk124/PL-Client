package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_525.class,remap=false)
public abstract class CreateWorldStyle extends class_437 implements WorldLibraryView {
 protected CreateWorldStyle(class_2561 title){super(title);}
 @Shadow @Final private class_8132 field_49557;
 @Shadow private class_8089 field_42164;
 @Unique private boolean pi$sidebar(){return field_22789>=500&&field_22790>=220;}
 @Inject(method="method_48640()V",at=@At("TAIL"),require=1,remap=false)
 private void pi$positionTabs(CallbackInfo ci){
  if(!pi$sidebar()||field_42164==null)return;
  int left=(field_22789-340)/2-12;
  int width=Math.min(112,left-8),x=left-width,y=39;
  for(var child:field_42164.method_25396())if(child instanceof class_8209 tab){
   tab.method_25358(width);tab.method_46421(x);tab.method_46419(y);y+=26;
  }
 }
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_25290(Lnet/minecraft/class_2960;IIFFIIII)V"),require=1,remap=false)
 private void pi$footerLine(class_332 ctx,class_2960 texture,int x,int y,float u,float v,int w,int h,int tw,int th){
  if(!pi$sidebar())ctx.method_25290(texture,x,y,u,v,w,h,tw,th);
 }
 @Override public void pi$feature(class_332 ctx,int mx,int my){
  // The actual creation form is live; captured scenery is only a loading backdrop.
  int sw=field_22789,sh=field_22790;
  int top=field_49557.method_48998()+4,bottom=sh-field_49557.method_48994()-5;
  int w=Math.min(sw-16,340),x=(sw-w)/2;
  if(bottom-top<44||w<100)return;
  if(pi$sidebar()){
   int left=x-12,sideW=Math.min(112,left-8),sx0=left-sideW;
   if(!KirriTheme.surface(ctx,sx0-4,9,sideW+8,116,10,0))DiscordGlass.draw(ctx,sx0-4,9,sideW+8,116,10,0);
   ctx.method_25300(field_22793,"Create World",sx0+sideW/2,18,0xFFFFFFFF);
  }
  if(!KirriTheme.surface(ctx,x,top,w,bottom-top,12,0))DiscordGlass.draw(ctx,x,top,w,bottom-top,12,0);
  // Side summary is deliberately only shown where it cannot overlap the native tab form.
  int sx=x+w+12,space=sw-sx-8;
  if(space<142||bottom-top<95)return;
  int sideW=Math.min(188,space),h=Math.min(110,bottom-top);
  if(!KirriTheme.surface(ctx,sx,top,sideW,h,10,0))DiscordGlass.draw(ctx,sx,top,sideW,h,10,0);
  var draft=((class_525)(Object)this).method_48657();
  ctx.method_51433(field_22793,"NEW WORLD",sx+9,top+9,0xFFACD6C1,false);
  ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,draft.method_48715(),sideW-18),sx+9,top+25,0xFFFFFFFF,false);
  ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,draft.method_48721().field_42224.getString()+" / "+draft.method_48722().method_5463().getString(),sideW-18),sx+9,top+41,0xFFCED0D2,false);
  ctx.method_51433(field_22793,WorldHome.retained(field_22787)?"Current world is safe":"Ready to configure",sx+9,top+62,0xFFACD6C1,false);
  if(h>=94)ctx.method_51433(field_22793,"Settings apply on Create",sx+9,top+78,0xFFCED0D2,false);
 }
}
