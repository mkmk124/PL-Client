package pi.terrainrestore;
import net.minecraft.*;
import java.lang.reflect.*;
/** Optional runtime compatibility with the separately installed Kirri's UI mod.
 * Calls its public rendering entry points; no Kirri code or assets are bundled. */
public final class KirriTheme {
 private static boolean checked,failed,logged,passiveLogged;
 private static Method sprite,ensure,ready,glass,darkTint,lightTint,opacity;
 private static Field menus,hud,containers,dark;
 private static boolean init(){
  if(failed)return false;
  if(checked)return sprite!=null;
  checked=true;
  if(!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("kirrisui"))return false;
  try{
   Class<?> config=Class.forName("com.kirri.ui.client.UiConfig");
   Class<?> skin=Class.forName("com.kirri.ui.client.Skin");
   Class<?> gfx=Class.forName("com.kirri.ui.client.Gfx");
   Class<?> tint=Class.forName("com.kirri.ui.client.Tint");
   ensure=config.getMethod("ensure");menus=config.getField("menus");hud=config.getField("hud");containers=config.getField("containers");dark=config.getField("dark");
   opacity=config.getMethod("opacity");
   sprite=skin.getMethod("sprite",class_332.class,String.class,int.class,int.class,int.class,int.class,int.class);
   ready=gfx.getMethod("ready");
   glass=gfx.getMethod("glass",class_332.class,float.class,float.class,float.class,float.class,float.class,int.class,float.class);
   darkTint=tint.getMethod("dark",float.class);lightTint=tint.getMethod("light",float.class);
   return true;
  }catch(ReflectiveOperationException|LinkageError e){fail(e);return false;}
 }
 private static void fail(Throwable e){failed=true;System.out.println("[PI Kirri Support] unavailable; using PI glass: "+e.getClass().getSimpleName());}
 private static boolean active() throws ReflectiveOperationException {
  if(!init())return false;
  ensure.invoke(null);
  var screen=class_310.method_1551().field_1755;
  boolean on=screen==null?hud.getBoolean(null):screen instanceof class_465?containers.getBoolean(null):menus.getBoolean(null);
  return on&&Boolean.TRUE.equals(ready.invoke(null));
 }
 private static void report(){if(!logged){logged=true;System.out.println("[PI Kirri Support] native Kirri renderer active for Discord surfaces");}}
 public static boolean worldRows(){
  try{return active();}catch(ReflectiveOperationException|RuntimeException|LinkageError e){fail(e);return false;}
 }
 public static boolean button(class_332 ctx,int x,int y,int w,int h,boolean highlighted,boolean enabled){
  if(w<3||h<3)return false;
  try{
   if(!active()||!menus.getBoolean(null))return false;
   String id=!enabled?"widget/button_disabled":highlighted?"widget/button_highlighted":"widget/button";
   boolean ok=Boolean.TRUE.equals(sprite.invoke(null,ctx,id,x,y,0,w,h));
   if(ok)report();return ok;
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){fail(e);return false;}
 }
 public static boolean surface(class_332 ctx,int x,int y,int w,int h,int radius,float hover){
  if(w<3||h<3)return false;
  try{
   if(!active())return false;
   // For menu surfaces, use the same material as the actual menu widgets.
   // Passive panels must never enter the widget hover renderer.
   // HUD/container-only mode uses Kirri's public rounded glass primitive.
   float frost=((Number)opacity.invoke(null)).floatValue();
   float tint=Math.max(.08f,Math.min(.70f,.18f+.36f*frost));
   int color=((Number)(dark.getBoolean(null)?darkTint:lightTint).invoke(null,tint)).intValue();
   glass.invoke(null,ctx,(float)x,(float)y,(float)w,(float)h,(float)radius,color,1.2f);
   report();if(!passiveLogged){passiveLogged=true;System.out.println("[PI Kirri Support] passive glass surface active; independent of widget hover");}return true;
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){fail(e);return false;}
 }
}
