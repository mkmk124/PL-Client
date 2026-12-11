package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import pi.terrainrestore.*;
@Mixin(value=class_339.class,remap=false)
public abstract class JellyHover implements GuideOutline.Target {
 @Unique private GuideOutline.Box pi$guideFace;
 @Override public GuideOutline.Box pl$guideFace(){return pi$guideFace;}
 @Shadow protected boolean field_22762;
 @Shadow public boolean field_22763;
 @Shadow protected abstract void method_48579(class_332 ctx,int mx,int my,float delta);
 @Unique private HoverTransform pi$hover;
 @Unique private static final class_2960 pi$gear=class_2960.method_60654("pi_terrainrestore:textures/gui/dungeon_gear.png");
 @Unique private static final class_2960 pi$normal=class_2960.method_60656("widget/button");
 @Unique private static final class_2960 pi$highlighted=class_2960.method_60656("widget/button_highlighted");
 @Unique private static final class_2960 pi$disabled=class_2960.method_60656("widget/button_disabled");
 @Unique private static boolean pi$gearLogged;
 @Unique private static final class_2960 pi$locked=class_2960.method_60654("pi_terrainrestore:textures/gui/difficulty_locked.png");
 @Unique private static final class_2960 pi$unlocked=class_2960.method_60654("pi_terrainrestore:textures/gui/difficulty_unlocked.png");
 @Unique private void pi$drawWidget(class_339 widget,class_332 ctx,int mx,int my,float delta){
  if(widget instanceof class_8209 tab&&class_310.method_1551().field_1755 instanceof class_525&&ctx.method_51421()>=500&&ctx.method_51443()>=220){
   int tx=tab.method_46426(),ty=tab.method_46427(),tw=tab.method_25368(),th=tab.method_25364();
   if(!KirriTheme.button(ctx,tx,ty,tw,th,tab.method_49611()||tab.method_25367(),true))DiscordGlass.draw(ctx,tx,ty,tw,th,7,tab.method_25367()?1:0);
   ctx.method_25300(class_310.method_1551().field_1772,tab.method_25369().getString(),tx+tw/2,ty+(th-8)/2,0xFFFFFFFF);
   return;
  }
  if(!(widget instanceof class_347)&&!widget.getClass().getName().equals("com.frikinjay.dungeonconfig.client.TitleButton")){
   method_48579(ctx,mx,my,delta);return;
  }
  int x=widget.method_46426(),y=widget.method_46427(),w=widget.method_25368(),h=widget.method_25364();
  // Standard vanilla sprite request is intercepted by Kirri exactly like other buttons.
  ctx.method_52706(!field_22763?pi$disabled:widget.method_25367()?pi$highlighted:pi$normal,x,y,w,h);
  int size=Math.min(w,h)-8;
  if(size>0){
   ctx.method_51452();ctx.method_51422(1,1,1,field_22763?1:.45f);
   try{ctx.method_25293(widget instanceof class_347 lock?(lock.method_1896()?pi$locked:pi$unlocked):pi$gear,x+(w-size)/2,y+(h-size)/2,size,size,0f,0f,128,128,128,128);ctx.method_51452();}
   finally{ctx.method_51422(1,1,1,1);}
  }
  if(!pi$gearLogged){pi$gearLogged=true;System.out.println("[PI Dungeon Configs] native themed gear button active");}
 }
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_339;method_48579(Lnet/minecraft/class_332;IIF)V"),require=1,remap=false)
 private void pi$render(class_339 widget,class_332 ctx,int mx,int my,float delta){
  var s=class_310.method_1551().field_1755;
  if(widget instanceof KotoPeek || !(widget instanceof class_4264)||!HoverTransform.screenSupported(s)){pi$drawWidget(widget,ctx,mx,my,delta);return;}
  if(pi$hover==null)pi$hover=new HoverTransform();
  boolean pushed=pi$hover.begin(ctx,s,field_22763&&field_22762,widget.method_46426(),widget.method_46427(),widget.method_25368(),widget.method_25364(),mx,my);
  if(s instanceof class_442 && pushed){
   pi$guideFace=GuideOutline.rendered(ctx,widget.method_46426(),widget.method_46427(),widget.method_25368(),widget.method_25364(),6);
  }else pi$guideFace=null;
  try{pi$drawWidget(widget,ctx,mx,my,delta);}finally{if(pushed)HoverTransform.end(ctx);}
 }
}