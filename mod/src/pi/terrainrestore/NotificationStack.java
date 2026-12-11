package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
/** One screen-space notification island for DM, social and gameplay events.
 * Bounded, private, time-on-screen scheduling; no private message text on disk. */
public final class NotificationStack {
 private static final int CAP=64,ROW=25,MAX_ROWS=3;
 private static final long LIFE=5_000_000_000L,DM_PREVIEW_LIFE=45_000_000_000L;
 private static final ArrayList<Notice> notices=new ArrayList<>();
 private static final HoverSpring height=new HoverSpring(),reveal=new HoverSpring();
 private static long lastFrame;
 private static int overflow;
 private static String account="";
 private static final class Notice{
  final long id,created;final boolean dm;final int color,priority;final String title;
  ProfileAchievements.Award award;
  String detail;long displayed,lastVisible;double exposure;
  Notice(long id,boolean dm,String title,String detail,int color,int priority){this.id=id;this.dm=dm;this.title=title;this.detail=detail;this.color=color;this.priority=priority;created=System.nanoTime();}
 }
 private static void sync(){
  var p=DiscordProfile.profile();String id=p==null?"":p.id();
  if(!id.equals(account)){clear();account=id;}
 }
 public static void clear(){notices.clear();overflow=0;height.reset();reveal.reset();lastFrame=0;}
 public static void clearDm(){notices.removeIf(n->n.dm);}
 public static void removeDm(long id){notices.removeIf(n->n.dm&&n.id==id);}
 private static boolean allowed(){return !account.isEmpty()&&SocialExtras.notifications()&&DiscordPresence.statusCode()!=4;}
 private static void add(Notice n){
  sync();if(!allowed())return;
  if(notices.size()>=CAP){overflow=Math.min(999999,overflow+1);return;}
  notices.add(n);
 }
 public static void event(String title,String detail,int color){event(title,detail,color,null);}
 public static void event(String title,String detail,int color,ProfileAchievements.Award award){
  int priority=title.equals("Low health")?3:0;
  Notice notice=new Notice(0,false,title,detail,color,priority);notice.award=award;add(notice);
 }
 public static void dm(long id,String title,String detail){add(new Notice(id,true,title,detail,0xFF8895FF,2));}
 public static void tick(){
  sync();if(!allowed()){clear();return;}
  if(!DiscordPresence.dmReady()||!DirectMessages.enabled())clearDm();
  long now=System.nanoTime();
  for(Notice n:notices)if(n.dm&&now-n.created>DM_PREVIEW_LIFE)n.detail="New direct message";
 }
 private static double clamp(double a,double lo,double hi){return Math.max(lo,Math.min(hi,a));}
 public static boolean draw(class_310 c,class_332 ctx,int anchorX,int anchorY,int cardW,int cardH){
  sync();if(!allowed()){clear();return false;}
  long now=System.nanoTime();
  int sw=ctx.method_51421(),sh=ctx.method_51443(),top=anchorY+cardH+4;
  int width=Math.min(Math.max(150,cardW),sw-16);
  // Reserve the bottom HUD area and never fill more than a third of the screen.
  int space=Math.min(sh-top-(c.field_1755==null?55:8),Math.max(34,sh/3));
  if(width<90||space<31){lastFrame=0;return false;}
  // Expire only notifications actually shown for their full duration.
  notices.removeIf(n->n.exposure>=LIFE);
  if(notices.isEmpty()&&overflow>0){
   int n=overflow;overflow=0;
   notices.add(new Notice(0,false,"Notification summary",n+" additional alerts",0xFFB5BAC1,0));
  }
  if(notices.isEmpty()){height.reset();reveal.reset();lastFrame=0;return false;}
  int rows=Math.min(MAX_ROWS,Math.max(1,(space-9)/ROW));
  int count=notices.size();
  boolean extra=count>rows||overflow>0;
  if(extra&&rows>1&&9+rows*ROW+15>space)rows--;
  final int capacity=rows;
  // Do not reorder an already-visible batch except to allow one urgent health alert.
  var ordered=new ArrayList<>(notices);
  ordered.sort(Comparator.comparingInt((Notice n)->n.priority==3?0:n.displayed>0?1:n.priority==2?2:3).thenComparingLong(n->n.created));
  var visible=ordered.subList(0,Math.min(capacity,ordered.size()));
  int remaining=Math.max(0,count-visible.size())+overflow;
  int footer=remaining>0&&9+visible.size()*ROW+15<=space?15:0;
  // Small viewports retain the count in the first title line instead.
  int target=9+visible.size()*ROW+footer;
  double dt=lastFrame==0?1.0/60:clamp((now-lastFrame)/1e9,.001,.1);
  lastFrame=now;
  if(height.value<=.01)height.value=target;
  height.step(target,dt);reveal.step(1,dt);
  int drawH=(int)Math.round(clamp(height.value,24,Math.min(space,target+5)));
  int left=Math.max(8,Math.min(sw-width-8,anchorX));
  float scale=(float)clamp(reveal.value,.025,1.04);
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  try{
   m.method_46416(left+width/2f,top,0);m.method_22905(scale,Math.min(scale,drawH/(float)target),1);m.method_46416(-width/2f,0,0);
   if(!LiquidGlass.draw(ctx,0,0,width,target,10,-10000,-10000,0))DiscordGlass.draw(ctx,0,0,width,target,10,0);
   int y=5;
   for(int i=0;i<visible.size();i++){
    Notice n=visible.get(i);
    if(n.displayed==0)n.displayed=now;
    // Count only consecutive rendered frames; time hidden behind menus or F3 does not count.
    if(n.lastVisible>0&&now-n.lastVisible<250_000_000L)n.exposure+=now-n.lastVisible;
    n.lastVisible=now;
    if(i>0)ctx.method_25294(9,y-2,width-9,y-1,0x25FFFFFF);
    SoftGlow.draw(ctx,12,y+11,15,n.color,.58f);
    if(n.award!=null)n.award.draw(ctx,4,y+2);else DiscordProfile.rounded(ctx,9,y+7,6,6,3,n.color);
    String suffix=i==0&&remaining>0&&footer==0?" +"+remaining:"";
    String title=DiscordProfile.fit(c.field_1772,n.title,width-27-c.field_1772.method_1727(suffix))+suffix;
    ctx.method_51433(c.field_1772,title,23,y+1,0xFFFFFFFF,false);
    ctx.method_51433(c.field_1772,DiscordProfile.fit(c.field_1772,n.detail,width-28),23,y+12,0xFFCED0D2,false);
    y+=ROW;
   }
   if(footer>0){ctx.method_25294(9,y-1,width-9,y,0x25FFFFFF);ctx.method_25300(c.field_1772,"+"+remaining+" more notifications",width/2,y+4,0xFFCDD4E5);}
   ctx.method_51452();
  }finally{m.method_22909();}
  return true;
 }
}
