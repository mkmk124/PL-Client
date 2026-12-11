package pi.terrainrestore;
import net.minecraft.*;
import pi.terrainrestore.mixin.PauseAccess;
import pi.terrainrestore.mixin.TitleAccess; import pi.terrainrestore.mixin.LiveSessionAccess;
public final class WorldHome {
 public static volatile class_1132 suspended;
 private static class_638 world,resumeWorld; private static volatile class_34 savedSummary;
 private static class_433 parent;
 private static volatile long resumeStart;
 public static boolean eligible(class_310 c){return c!=null&&c.method_1496()&&c.field_1687!=null&&c.field_1724!=null&&c.field_1724.method_5805()&&c.method_1562()!=null&&c.method_1576()!=null&&!c.method_1576().method_3860();}
 public static boolean retained(class_310 c){return eligible(c)&&suspended==c.method_1576()&&world==c.field_1687;}
 public static void open(class_433 from,class_310 c){
  if(!eligible(c))return;
  DuoEncounter.suspend();
  parent=from;world=c.field_1687;suspended=c.method_1576();resumeStart=0; Transitions.newHome(c); snapshotSummary(c);
  System.out.println("[PI World Home] actual title screen requested; same world retained; game mode unchanged");
  c.method_1507(new class_442(false)); c.method_1483().method_4880(); System.out.println("[PI World Home] audio resumed independently of world simulation");
 }
 public static void resume(class_310 c){
  if(!retained(c))return;
  if(MenuMotion.defer(c,()->resume(c),true))return;
  ProfileAchievements.resumed();HomeHand.resume(c);Transitions.release(c); savedSummary=null; resumeWorld=world;resumeStart=System.nanoTime();suspended=null;parent=null;world=null;
  c.method_1507(null);c.field_1729.method_1612();
 }
 public static void navigate(class_310 c,String target){
  if(!retained(c)||parent==null)return;
  if(MenuMotion.defer(c,()->navigate(c,target),false))return;
  if(target.equals("worlds")){c.method_1507(new class_526(c.field_1755));return;}
  if(target.equals("multiplayer")&&c.field_1755 instanceof class_442 title){((TitleAccess)title).pi$multiplayer(null);return;}
  Transitions.beginExit(c); var old=parent;
  System.out.println("[PI World Home] saving retained world before "+target);
  // Invoke vanilla singleplayer disconnect flow; this preserves FastQuit's normal hooks.
  ((PauseAccess)old).pi$nativeDisconnect();
  if(c.field_1687!=null){System.err.println("[PI World Home] disconnect not complete; target deferred");return;}
  reset();class_442 title=c.field_1755 instanceof class_442 t?t:new class_442(false);
  switch(target){
   case "worlds":c.method_1507(new class_526(title));break;
   case "multiplayer":((TitleAccess)title).pi$multiplayer(null);break;
   case "realms":((TitleAccess)title).pi$realms(null);break;
   default:c.method_1507(title);
  }
 }
 public static boolean unload(class_310 c){
  if(!retained(c)||parent==null)return c.field_1687==null;
  Transitions.beginExit(c); var old=parent;
  ((PauseAccess)old).pi$nativeDisconnect();
  if(c.field_1687!=null){System.err.println("[PI World Home] unload not complete");return false;}
  reset();return true;
 }
 private static void snapshotSummary(class_310 c){
  savedSummary=null;
  try{
   var session=((LiveSessionAccess)c.method_1576()).pi$session();
   class_34 a=session.method_29584(session.method_54545());
   savedSummary=new class_34(a.method_35505(),a.method_29586(),a.method_248(),a.method_255(),true,a.method_45554(),a.method_27020());
   System.out.println("[PI World Home] cached live save summary without opening second lock");
  }catch(Exception e){System.err.println("[PI World Home] summary snapshot failed: "+e);}
 }
 public static class_34 metadata(){return retained(class_310.method_1551())?savedSummary:null;}
 public static void frame(class_310 c){
  if(resumeStart!=0&&c.field_1755==null&&c.field_1687==resumeWorld&&!c.method_1493()){
   System.out.println("[PI World Home] Resume to rendered frame="+((System.nanoTime()-resumeStart)/1_000_000.0)+" ms; same world=true");resumeStart=0;resumeWorld=null;
  }
 }
 public static void reset(){HomeHand.reset();savedSummary=null;suspended=null;parent=null;world=null;resumeStart=0;resumeWorld=null;}
}