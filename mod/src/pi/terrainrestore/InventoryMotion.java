package pi.terrainrestore;
import net.minecraft.*;
import pi.terrainrestore.mixin.InventoryBounds;
/** Shared profile-to-inventory visual; no server or slot state is changed. */
public final class InventoryMotion {
 private static final long OPEN=220_000_000L,CLOSE=150_000_000L;
 private static class_437 current;
 private static long start,closed;
 private static boolean drawing,kirriFrame;
 private static final boolean KIRRI_PRESENT=net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("kirrisui");
 private static java.lang.reflect.Field kirriContainers;
 private static boolean checkedKirri;
 private static boolean kirri(){
  if(!KIRRI_PRESENT)return false;
  try{
   if(!checkedKirri){checkedKirri=true;kirriContainers=Class.forName("com.kirri.ui.client.UiConfig").getField("containers");}
   return kirriContainers!=null&&kirriContainers.getBoolean(null);
  }catch(ReflectiveOperationException|LinkageError ex){return false;}
 }
 public static boolean externalTheme(){return drawing&&kirriFrame;}
 private static Rect last;
 private static float lastScale=.76f;
 private record Rect(int x,int y,int w,int h,int hx,int hy,float hs){}
 public static boolean inventory(class_437 s){return s instanceof class_490||s instanceof class_481;}
 public static boolean enabled(class_437 s){return inventory(s)&&WorldHome.eligible(class_310.method_1551());}
 public static boolean drawing(){return drawing;}
 public static boolean blocked(class_310 c){return enabled(c.field_1755)&&((current==c.field_1755&&System.nanoTime()-start<OPEN)||CreativeSlide.active(c.field_1755));}
 public static void change(class_310 c,class_437 from,class_437 to){
  if(!WorldHome.eligible(c)){current=null;last=null;closed=0;CreativeSlide.clear();return;}
  if(inventory(to)){
   if(!inventory(from)||current==null){start=System.nanoTime();lastScale=(float)ProfileMotion.currentScale();System.out.println("[PI Inventory] shared panel opening");}
   current=to;closed=0;CreativeSlide.clear();
  }else if(inventory(from)){
   if(to==null&&last!=null&&DiscordProfile.profile()!=null&&!c.field_1690.field_1842){closed=System.nanoTime();System.out.println("[PI Inventory] shared panel closing");}
   else{closed=0;last=null;}
   current=null;CreativeSlide.clear();
  }else if(to!=null){closed=0;last=null;}
 }
 private static double clamp(double t){return Math.max(0,Math.min(1,t));}
 private static double smooth(double t){t=clamp(t);return t*t*(3-2*t);}
 private static double ease(double t){t=clamp(t);double q=t-1;return 1+1.35*q*q+2.35*q*q*q;}
 private static int mix(double a,double b,double t){return (int)Math.round(a+(b-a)*t);}
 private static int color(int a,int b,double t){int o=0;for(int s=0;s<=24;s+=8)o|=mix((a>>>s)&255,(b>>>s)&255,t)<<s;return o;}
 private static float homeScale(int w){return (float)Math.min(1,Math.max(44,w/2-158)/(double)ProfileMotion.WIDTH)*.76f;}
 private static Rect bounds(class_437 s,class_332 ctx){
  InventoryBounds b=(InventoryBounds)s;int sw=ctx.method_51421(),sh=ctx.method_51443();
  int x=b.pi$x(),y=b.pi$y(),w=b.pi$w(),h=b.pi$h();
  int tabs=s instanceof class_481?28:0;
  int left=Math.max(2,x-7),right=Math.min(sw-2,x+w+7);
  float scale=.76f;
  int top=Math.max(2,y-tabs-5),bottom=Math.min(sh-2,y+h+tabs+5);
  return new Rect(left,top,Math.max(1,right-left),Math.max(1,bottom-top),left+3,top+3,scale);
 }
 private static void profile(class_310 c,class_332 ctx,int x,int y,float scale,float opacity){
  if(DiscordProfile.profile()==null||opacity<=.02f)return;
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  try{m.method_46416(x,y,0);m.method_22905(scale,scale,1);
   if(ProfileIsland.docked())DiscordProfile.dockAvatar(ctx,c.field_1772,ProfileMotion.WIDTH-30,13,20,opacity);
   else DiscordProfile.drawContents(ctx,c.field_1772,0,0,ProfileMotion.WIDTH,opacity);
   ctx.method_51452();
  }finally{m.method_22909();}
 }
 private static void shell(class_332 ctx,Rect r,int radius,int tint,boolean border){
  if(border){DiscordProfile.rounded(ctx,r.x,r.y,r.w,r.h,radius,0xFF393A3D);if(r.w>2&&r.h>2)DiscordProfile.rounded(ctx,r.x+1,r.y+1,r.w-2,r.h-2,Math.max(1,radius-1),tint);}
  else DiscordProfile.rounded(ctx,r.x,r.y,r.w,r.h,radius,tint);
 }
 private static Rect pose(Rect r,class_332 ctx,double q){
  float sc=homeScale(ctx.method_51421());
  int w=mix(ProfileMotion.WIDTH*sc,r.w,q),h=mix(46*sc,r.h,q);
  int origin=ProfileIsland.docked()?Math.max(22,Math.round(ProfileIsland.PEEK*.76f))-Math.max(42,Math.round(ProfileMotion.WIDTH*sc)):8;
  return new Rect(mix(origin,r.x,q),mix(8,r.y,q),Math.max(1,w),Math.max(1,h),mix(origin,r.hx,q),mix(8,r.hy,q),(float)(sc+(r.hs-sc)*q));
 }
 public static boolean render(class_310 c,class_437 s,class_332 ctx,int mx,int my,float delta){
  if(!enabled(s))return false;
  if(current!=s){current=s;start=System.nanoTime();}
  double t=clamp((System.nanoTime()-start)/(double)OPEN),q=ease(t);
  boolean linked=DiscordProfile.profile()!=null;
  Rect r=bounds(s,ctx);last=r;kirriFrame=kirri();
  Rect a=linked?pose(r,ctx,q):r;
  // Own the dim backdrop once; the original container background call is skipped only in this render.
  ctx.method_25294(0,0,ctx.method_51421(),ctx.method_51443(),color(0x00000000,kirriFrame?0x30000000:0x68000000,smooth(t)));
  // Continuous optical backing includes the profile header, tabs and inventory.
  // Kirri retains ownership of the native item wells and icons.
  if(!LiquidGlass.draw(ctx,a.x,a.y,a.w,a.h,mix(9,12,clamp(q)),mx,my,0))
   DiscordGlass.draw(ctx,a.x,a.y,a.w,a.h,mix(9,12,clamp(q)),0);
  boolean sliding=CreativeSlide.active(s);
  boolean clip=linked&&t<1;
  if(!clip||t>(kirriFrame?.38:.08)){
   if(clip){ctx.method_51452();ctx.method_44379(Math.max(0,a.x),Math.max(0,a.y),Math.min(ctx.method_51421(),a.x+a.w),Math.min(ctx.method_51443(),a.y+a.h));}
   var m=ctx.method_51448();m.method_22903();
   if(clip&&!kirriFrame){m.method_46416(a.x,a.y,0);m.method_22905(a.w/(float)r.w,a.h/(float)r.h,1);m.method_46416(-r.x,-r.y,0);}
   drawing=true;
   try{s.method_25394(ctx,t<1||sliding?-10000:mx,t<1||sliding?-10000:my,delta);ctx.method_51452();}
   finally{drawing=false;m.method_22909();if(clip)ctx.method_44380();}
  }
  profile(c,ctx,a.hx,a.hy,a.hs,(float)(1-smooth(t/.38)));
  return true;
 }
 public static boolean hud(class_310 c,class_332 ctx){
  if(closed==0||last==null||!WorldHome.eligible(c)||c.field_1755!=null||c.field_1690.field_1842||DiscordProfile.profile()==null)return false;
  double t=clamp((System.nanoTime()-closed)/(double)CLOSE);
  if(t>=1){closed=0;last=null;return false;}
  Rect a=pose(last,ctx,Math.max(0,1-ease(t)));
  if(!LiquidGlass.draw(ctx,a.x,a.y,a.w,a.h,mix(12,9,t),-10000,-10000,0))DiscordGlass.draw(ctx,a.x,a.y,a.w,a.h,mix(12,9,t),0);
  profile(c,ctx,a.hx,a.hy,a.hs,(float)smooth((t-.45)/.55));
  return true;
 }
 private static final boolean HAS_INVENTORY_SKIN=InventoryMotion.class.getResource("/assets/pi_terrainrestore/textures/gui/container/inventory.png")!=null;
 public static class_2960 theme(class_2960 id){
  if(!HAS_INVENTORY_SKIN||externalTheme())return id;String p=id.method_12832();
  if(p.equals("textures/gui/container/inventory.png")||p.equals("textures/gui/container/creative_inventory/tab_items.png")||p.equals("textures/gui/container/creative_inventory/tab_item_search.png")||p.equals("textures/gui/container/creative_inventory/tab_inventory.png")||p.startsWith("container/creative_inventory/"))return class_2960.method_60655("pi_terrainrestore",p);
  return id;
 }
}