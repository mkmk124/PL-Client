package pi.terrainrestore;
import net.minecraft.*;
import java.util.Set;
/** Render-thread only. Explicit safe settings screens; warnings/loading dialogs remain native. */
public final class MenuMotion {
 private static class_437 screen;
 private static Runnable action;
 private static long start,duration,delay;
 private static boolean entering,committing;
 private static int renderX,renderY;
 private static final long OUT=230_000_000L, IN=300_000_000L, RESUME=440_000_000L, SIDE_OUT=270_000_000L, SIDE_IN=340_000_000L;
 private static final Set<String> VANILLA=Set.of("class_429","class_426","class_4189","class_8219","class_7944","class_5375","class_404","class_458","class_446","class_443","class_440","class_6777","class_445","class_8132","class_447","class_457","class_436","class_5522","class_9807","class_433$class_9804","class_500","class_420","class_422");
 private static boolean dungeon(class_437 s){return s!=null&&s.getClass().getName().startsWith("com.frikinjay.dungeonconfig.client.screen.DungeonConfig");}
 private static boolean fullPause(class_437 s){return s instanceof class_433 p&&p.method_53558();}
 private static boolean enabled(class_310 c){return WorldHome.eligible(c)||(c.field_1687==null && c.method_18506()==null && StartupGlass.finished());}
 private static void enter(class_437 s){screen=s;action=null;entering=true;delay=0;start=System.nanoTime();duration=dungeon(s)?SIDE_IN:IN;}
 public static boolean menu(class_437 s){
  if(s==null)return false;
  if(s instanceof class_442||s instanceof class_526||s instanceof class_525||fullPause(s)||dungeon(s))return true;
  String n=s.getClass().getName();
  if(n.equals("com.kirri.ui.client.GlassSettingsScreen"))return true;
  if(n.startsWith("net.minecraft.")&&VANILLA.contains(n.substring(14)))return true;
  if(n.startsWith("com.terraformersmc.modmenu.gui."))return true;
  if(n.startsWith("com.seibel.distanthorizons.common.wrappers.gui.classicConfig.")||n.equals("com.seibel.distanthorizons.common.wrappers.gui.DhScreen")||n.equals("com.seibel.distanthorizons.common.wrappers.gui.MinecraftScreen"))return true;
  return n.equals("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen")||
   n.equals("me.flashyreese.mods.reeses_sodium_options.client.gui.SodiumVideoOptionsScreen")||
   n.equals("net.irisshaders.iris.gui.screen.ShaderPackScreen")||
   n.equals("dev.isxander.yacl3.gui.YACLScreen")||
   n.equals("me.shedaniel.clothconfig2.gui.ClothConfigScreen")||
   n.equals("me.shedaniel.clothconfig2.gui.GlobalizedClothConfigScreen")||
   (n.equals("pi.terrainrestore.ArchiveScreen")||n.equals("pi.terrainrestore.DiscordScreen"))||n.equals("com.rhintypler.client.HighSpecNoticeScreen");
 }
 public static boolean defer(class_310 c,Runnable next,boolean resume){
  if(committing||!enabled(c)||!menu(c.field_1755))return false;
  if(screen==c.field_1755&&action!=null)return true;
  if(resume){HudSlide.resume(c);ProfileMotion.resume(c);} delay=0; screen=c.field_1755; action=next; entering=false; start=System.nanoTime(); duration=resume?RESUME:dungeon(screen)?SIDE_OUT:OUT;
  return true;
 }
 public static boolean intercept(class_310 c,class_437 target){
  if(committing)return false;
  class_437 from=c.field_1755;
  if(from==target)return false;ProfileIsland.close();InventoryMotion.change(c,from,target);
  if(!(screen==from&&action!=null))ProfileMorph.begin(c,from,target);
  if(enabled(c)){
   if(from==null&&fullPause(target)){enter(target);delay=HudSlide.begin(c);System.out.println("[PI Menu Motion] gameplay -> pause menu entry");return false;}
   if(fullPause(from)&&target==null)return defer(c,()->c.method_1507(null),true);
   if(menu(from)&&menu(target))return defer(c,()->c.method_1507(target),false);
  }
  clear();return false;
 }
 private static void clear(){screen=null;action=null;entering=false;delay=0;}
 private static double time(){return Math.max(0,Math.min(1,(System.nanoTime()-start-delay)/(double)duration));}
 public static boolean blocked(class_310 c){return (Transitions.quitVisual()&&c.field_1755 instanceof class_442)||(screen!=null&&screen==c.field_1755&&enabled(c));}
 public static boolean holdMouse(class_310 c){return !committing&&action!=null&&screen==c.field_1755&&fullPause(screen)&&enabled(c);}
 public static int offset(){return renderY;}
 public static int offsetX(){return renderX;}
 public static int clipY(int y,int h){return Math.max(0,Math.min(h,y+renderY));}
 public static int clipX(int x,int w){return Math.max(0,Math.min(w,x+renderX));}
 public static void tick(class_310 c){
  if(screen==null)return;
  if(!blocked(c)){clear();return;}
  if(time()<1)return;
  if(entering){clear();return;}
  Runnable next=action;class_437 old=screen;long elapsed=System.nanoTime()-start;clear();
  if(next==null)return;
  committing=true;
  try{next.run();}finally{committing=false;}
  System.out.println("[PI Menu Motion] "+old.getClass().getSimpleName()+" -> "+(c.field_1755==null?"gameplay":c.field_1755.getClass().getSimpleName())+" exit="+(dungeon(old)?"right":"down")+" elapsed="+elapsed/1_000_000.0+" ms");
  if(enabled(c)&&c.field_1755!=old&&menu(c.field_1755))enter(c.field_1755);
 }
 public static void render(class_437 s,class_332 ctx,int mx,int my,float delta){
  class_310 c=class_310.method_1551();
  if(screen!=s||!blocked(c)){s.method_25394(ctx,mx,my,delta);return;}
  double t=time(), q=t-1;
  double k=dungeon(s)?(entering?-q*q*q:t*t*t):(entering?-2.0*q*q*q-q*q:2.15*t*t*t-1.15*t*t);
  boolean side=dungeon(s);
  int dx=side?(int)Math.round(k*(ctx.method_51421()+24)):0;
  int dy=side?0:(int)Math.round(k*(ctx.method_51443()+24));
  var matrices=ctx.method_51448();ctx.method_51452();matrices.method_22903();
  renderX=dx;renderY=dy;
  try{matrices.method_46416(dx,dy,0);s.method_25394(ctx,-10000,-10000,delta);ctx.method_51452();}
  finally{renderX=0;renderY=0;matrices.method_22909();}
 }
 public static void fixedBegin(class_332 ctx){if(renderX!=0||renderY!=0){ctx.method_51452();ctx.method_51448().method_22903();ctx.method_51448().method_46416(-renderX,-renderY,0);}}
 public static void fixedEnd(class_332 ctx){if(renderX!=0||renderY!=0){ctx.method_51452();ctx.method_51448().method_22909();}}
}
