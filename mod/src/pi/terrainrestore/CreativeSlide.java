package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
import pi.terrainrestore.mixin.InventoryBounds;
/** Visual-only page snapshots; the original handler remains the source of truth. */
public final class CreativeSlide {
 private static final long DURATION=150_000_000L;
 private static class_481 owner;
 private static List<class_1799> oldPage;
 private static long start;
 private static int direction;
 private static boolean pending;
 private static boolean grid(class_481 s){
  var slots=s.method_17577().field_7761;if(slots.size()<45)return false;
  for(int i=0;i<45;i++){var slot=slots.get(i);if(slot.field_7873!=9+i%9*18||slot.field_7872!=18+i/9*18)return false;}
  return true;
 }
 public static void before(class_481 s,class_1761 previous,class_1761 target){
  if(previous==null||previous==target||class_310.method_1551().field_1755!=s||!InventoryMotion.enabled(s)||!grid(s)||!s.method_17577().method_34255().method_7960()){clear();return;}
  var page=new ArrayList<class_1799>(45);for(int i=0;i<45;i++)page.add(s.method_17577().field_7761.get(i).method_7677().method_7972());
  var tabs=class_7706.method_47335();direction=tabs.indexOf(target)>=tabs.indexOf(previous)?1:-1;
  owner=s;oldPage=page;pending=true;
 }
 public static void after(class_481 s){
  if(!pending||owner!=s)return;pending=false;if(!grid(s)){clear();return;}
  start=System.nanoTime();System.out.println("[PI Inventory] creative page slide direction="+direction);
 }
 public static boolean active(class_437 s){if(owner!=s||oldPage==null||pending)return false;if(System.nanoTime()-start>=DURATION){clear();return false;}return true;}
 public static void clear(){owner=null;oldPage=null;pending=false;start=0;}
 public static boolean draw(class_465<?> screen,class_332 ctx,class_1735 slot){
  if(!(screen instanceof class_481 s)||!active(s)||!grid(s))return false;
  int index=s.method_17577().field_7761.indexOf(slot);if(index<0||index>=45)return false;
  if(index!=0)return true;
  double t=Math.max(0,Math.min(1,(System.nanoTime()-start)/(double)DURATION));double q=1-Math.pow(1-t,3);
  int oldDx=(int)Math.round(-direction*162*q),newDx=oldDx+direction*162;
  InventoryBounds b=(InventoryBounds)s;
  ctx.method_51452();ctx.method_44379(b.pi$x()+8,b.pi$y()+17,b.pi$x()+170,b.pi$y()+107);
  var m=ctx.method_51448();m.method_22903();
  try{
   m.method_46416(0,0,100);
   var font=class_310.method_1551().field_1772;
   for(int i=0;i<45;i++){
    int x=9+i%9*18,y=18+i/9*18;
    item(ctx,font,oldPage.get(i),x+oldDx,y);
    item(ctx,font,s.method_17577().field_7761.get(i).method_7677(),x+newDx,y);
   }
   ctx.method_51452();
  }finally{m.method_22909();ctx.method_44380();}
  return true;
 }
 private static void item(class_332 ctx,class_327 font,class_1799 item,int x,int y){
  if(item.method_7960()||x+16<=8||x>=170)return;
  ctx.method_51427(item,x,y);ctx.method_51431(font,item,x,y);
 }
}