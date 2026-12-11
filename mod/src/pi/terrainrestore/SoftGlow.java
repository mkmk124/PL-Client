package pi.terrainrestore;
import net.minecraft.*;
import com.mojang.blaze3d.systems.RenderSystem;
/** Small soft radial light, shared by HUD and Discord status. */
public final class SoftGlow {
 private static final class_2960 TEX=class_2960.method_60654("pi_terrainrestore:textures/gui/soft_glow.png");
 public static void draw(class_332 ctx,float cx,float cy,int size,int rgb,float opacity){
  if(opacity<=.01f||size<2)return;
  if(LiquidGlass.controls(ctx,java.util.List.of(new LiquidGlass.Control(cx-size/2f,cy-size/2f,size,size,size*.5f,opacity,40,rgb)),-10000,-10000))return;
  opacity*=.88f+.12f*(float)Math.sin(System.nanoTime()/1e9*2.15);
  ctx.method_51452();
  RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
  ctx.method_51422((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,Math.min(1,opacity));
  try{ctx.method_25293(TEX,Math.round(cx-size/2f),Math.round(cy-size/2f),size,size,0f,0f,64,64,64,64);ctx.method_51452();}
  finally{ctx.method_51422(1,1,1,1);}
 }
 public static void status(class_332 ctx,int x,int y,int size,int status,float opacity){
  if(status==0||status==3||status==4||status==6)
   draw(ctx,x+size/2f,y+size/2f,Math.max(12,(int)(size*2.15)),DiscordPresence.colorFor(status),.8f*opacity);
 }
}
