package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
/** Social UI uses a single shared GPU backdrop for all the internal glass controls. */
public final class SocialPanel {
 private static int tab=0,page=0,x,y,w,h,rows;
 private static boolean visible,searchFocus,onlineOnly;
 private static String query="";
 private static class_437 owner;
 private static boolean filters;
 private static int filteredCount;private static List<DiscordPresence.Friend> visibleFriends=List.of();private static int friendY;
 private static boolean online(DiscordPresence.Friend f){return f.status()==0||f.status()==3||f.status()==4||f.status()==6;}
 private static List<DiscordPresence.Friend> filtered(){
  String q=query.toLowerCase(Locale.ROOT).strip();
  return DiscordPresence.friends().stream().filter(f->!onlineOnly||online(f)).filter(f->q.isEmpty()||f.name().toLowerCase(Locale.ROOT).contains(q)||f.username().toLowerCase(Locale.ROOT).contains(q)).sorted(Comparator.comparing((DiscordPresence.Friend f)->!SocialExtras.favorite(f.id()))).toList();
 }
 private static boolean searching(class_310 c){return visible&&owner==c.field_1755&&tab==0&&filters&&searchFocus;}
 public static boolean key(class_310 c,int key,int action,int mods){
  if(!searching(c)||action==0)return false;
  if(key==256||key==257||key==335||key==258){searchFocus=false;return true;}
  if(key==259){if(!query.isEmpty())query=query.substring(0,query.offsetByCodePoints(query.length(),-1));page=0;return true;}
  if(key==261||(key==65&&(mods&2)!=0)){query="";page=0;return true;}
  return key>=32&&key<=348;
 }
 public static boolean character(class_310 c,int code){
  if(!searching(c))return false;
  if(Character.isValidCodePoint(code)&&!Character.isISOControl(code)&&query.codePointCount(0,query.length())<48){query+=new String(Character.toChars(code));page=0;if(!query.isBlank())ProfileAchievements.award("typed_search");}
  return true;
 }
 public static boolean scroll(class_310 c,double px,double py,double amount){
  if(!visible||owner!=c.field_1755||tab!=0||rows<=0||px<x||px>=x+w||py<y+71||py>=y+h||amount==0)return false;
  int pages=Math.max(1,(filteredCount+rows-1)/rows);
  int oldPage=page;page=Math.max(0,Math.min(pages-1,page+(amount<0?1:-1)));if(page!=oldPage)ProfileAchievements.award("browse_friends");return true;
 }
 private static final String[] TABS={"Friends","Status","Activity","Account"};
 private static final int[] STATUS={0,3,4,5};
 private static final String[] LABELS={"Online","Idle","Do Not Disturb","Invisible"};
 private static final Map<String,HoverSpring> springs=new HashMap<>();
 private static final List<LiquidGlass.Control> controls=new ArrayList<>();
 private static final List<Runnable> foreground=new ArrayList<>();
 private static long last;
 private static double dt;
 private static int mx,my;private static class_332 currentContext;
 public static void close(){visible=false;owner=null;searchFocus=false;query="";page=0;tab=0;springs.clear();last=0;}
 public static void openAccount(){close();tab=3;}
 public static int desiredHeight(int screenHeight){return Math.min(224,Math.max(125,screenHeight-18));}
 private static boolean hit(int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
 private static void control(String id,int x,int y,int w,int h,int radius,int kind,boolean hover){
  var spring=springs.computeIfAbsent(id,k->new HoverSpring());
  spring.step(hover&&hit(x,y,w,h)?1:0,dt);
  float q=(float)Math.max(-.15,Math.min(1.25,spring.value));
  float dx=hover?Math.min(.6f,w*.008f)*q:0,dy=hover?Math.min(.45f,h*.025f)*q:0;
  controls.add(new LiquidGlass.Control(x-dx,y-dy,w+dx*2,h+dy*2,radius,q,kind,0));
 }
 private static void badge(class_332 ctx,int x,int y,int size,int status){
  if(LiquidGlass.controls(ctx,java.util.List.of(new LiquidGlass.Control(x,y,size,size,size*.5f,1,20+status,DiscordPresence.colorFor(status))),-10000,-10000))return;
  SoftGlow.status(ctx,x,y,size,status,1);
  // High resolution fallback texture retains the moon and DND shapes.
  int s=status==0||status==3||status==4||status==6?status:1;
  ctx.method_25293(class_2960.method_60654("pi_terrainrestore:textures/gui/status_"+s+".png"),x,y,size,size,0f,0f,64,64,64,64);
 }
 private static void dot(int x,int y,int size,int status){
  foreground.add(()->badge(currentContext,x,y,size,status));
 }
 private static void left(class_332 ctx,class_327 font,String text,int x,int y,int color){
  foreground.add(()->ctx.method_51433(font,text,x,y,color,false));
 }
 private static void center(class_332 ctx,class_327 font,String text,int x,int y,int color){
  foreground.add(()->ctx.method_25300(font,text,x,y,color));
 }
 private static void finish(class_332 ctx){
  if(!LiquidGlass.controls(ctx,controls,mx,my)){
   for(var q:controls){
    int bx=Math.round(q.x()),by=Math.round(q.y()),bw=Math.round(q.w()),bh=Math.round(q.h());
    int tint=q.kind()>=10?q.color():q.kind()==2?0x664A4B4E:q.kind()==3?0x554F3035:0x443B3C3F;
    DiscordProfile.rounded(ctx,bx,by,bw,bh,Math.round(q.radius()),tint);
   }
  }
  for(var f:foreground)f.run();controls.clear();foreground.clear();
 }
 public static void draw(class_310 c,class_332 ctx,int bx,int by,int bw,int bh,int mouseX,int mouseY){
  visible=bh>=122&&bw>=125;if(!visible)return;
  currentContext=ctx;x=bx;y=by;w=bw;h=bh;mx=mouseX;my=mouseY;owner=c.field_1755;
  long now=System.nanoTime();dt=last==0?1.0/60:Math.min(.1,Math.max(0,(now-last)/1e9));last=now;
  controls.clear();foreground.clear();
  var font=c.field_1772;
  int cx=x+6,cw=w-12,ty=y+48,seg=cw/4,top=y+71,bottom=y+h-7;
  // A single continuous glass track with a raised selected segment.
  control("track",cx,ty,cw,18,8,5,false);
  for(int i=0;i<4;i++){
   int tx=cx+i*seg,ww=i==3?cw-3*seg:seg;
   if(tab==i||hit(tx,ty,ww,18)||springs.containsKey("tab"+i))
    control("tab"+i,tx+2,ty+2,ww-4,14,6,tab==i?2:4,true);
   center(ctx,font,TABS[i],tx+ww/2,ty+5,tab==i?0xFFFFFFFF:0xFFCED0D2);
  }
  if(tab==0){
   DiscordPresence.requestFriends();var all=DiscordPresence.friends();var list=filtered();filteredCount=list.size();filters=bottom-top>=88;
   if(!DiscordPresence.ready()||!DiscordPresence.friendsLoaded()){
    left(ctx,font,DiscordProfile.fit(font,DiscordPresence.friendsDetail(),cw),cx,top+4,0xFFB5BAC1);
    finish(ctx);return;
   }
   long online=all.stream().filter(SocialPanel::online).count();
   left(ctx,font,DiscordProfile.fit(font,online+" online / "+all.size()+" friends",cw),cx,top,0xFFB5BAC1);
   int offset=12;
   if(filters){
    int fw=49,searchW=cw-fw-4,sy=top+12;
    control("search",cx,sy,searchW,17,6,5,false);
    String shown=query.isEmpty()&&!searchFocus?"Search friends...":query+(searchFocus&&((now/500_000_000L)%2==0)?"|":"");
    left(ctx,font,DiscordProfile.fit(font,shown,searchW-8),cx+4,sy+5,query.isEmpty()&&!searchFocus?0xFFB5BAC1:0xFFFFFFFF);
    control("filter",cx+searchW+4,sy,fw,17,6,onlineOnly?2:1,true);
    center(ctx,font,onlineOnly?"Online":"All",cx+searchW+4+fw/2,sy+5,0xFFFFFFFF);
    offset=32;
   }else searchFocus=false;
   rows=Math.max(0,(bottom-top-offset-15)/24);
   int pages=Math.max(1,(list.size()+Math.max(1,rows)-1)/Math.max(1,rows));page=Math.max(0,Math.min(pages-1,page));
   if(list.isEmpty())left(ctx,font,"No matching friends",cx,top+offset+3,0xFFB5BAC1);
   visibleFriends=list.stream().skip((long)page*rows).limit(rows).toList();friendY=top+offset;
   for(int i=0;i<rows&&page*rows+i<list.size();i++){
    var f=list.get(page*rows+i);int ry=top+offset+i*24;
    control("row"+i,cx+1,ry,cw-2,22,8,1,true);
    final int ay=ry;foreground.add(()->SocialExtras.avatar(ctx,f,cx+4,ay+2,18));
    foreground.add(()->badge(ctx,cx+15,ay+12,9,f.status()));
    left(ctx,font,DiscordProfile.fit(font,f.name(),cw-46),cx+26,ry+2,0xFFF1F2F4);
    left(ctx,font,DiscordProfile.fit(font,f.activity().isBlank()?DiscordPresence.labelFor(f.status()):f.activity(),cw-46),cx+26,ry+12,0xFFB5BAC1);
    center(ctx,font,SocialExtras.favorite(f.id())?"*":"+",cx+cw-10,ry+7,SocialExtras.favorite(f.id())?0xFFFFD27B:0xFFCED0D2);
   }
   if(pages>1&&rows>0){int py=bottom-13;
    control("prev",cx,py,22,13,6,page>0?1:4,page>0);
    control("next",cx+cw-22,py,22,13,6,page+1<pages?1:4,page+1<pages);
    center(ctx,font,"<",cx+11,py+3,page>0?0xFFFFFFFF:0xFF8A8C90);
    center(ctx,font,">",cx+cw-11,py+3,page+1<pages?0xFFFFFFFF:0xFF8A8C90);
    center(ctx,font,(page+1)+" / "+pages,x+w/2,py+3,0xFFB5BAC1);
   }
  }else if(tab==1){
   int rh=Math.max(12,Math.min(23,(bottom-top-15)/4));
   for(int i=0;i<4;i++){int ry=top+i*rh;if(ry+rh>bottom-9)break;
    boolean selected=DiscordPresence.statusCode()==STATUS[i];
    control("status"+i,cx+1,ry,cw-2,rh-2,7,selected?2:1,DiscordPresence.ready());
    dot(cx+5,ry+(rh-2)/2-4,8,STATUS[i]);
    left(ctx,font,LABELS[i],cx+18,ry+Math.max(1,(rh-10)/2),DiscordPresence.ready()?0xFFFFFFFF:0xFF9295A5);
    if(selected)left(ctx,font,"*",cx+cw-10,ry+Math.max(1,(rh-10)/2),0xFFA8E5C0);
   }
   String msg=DiscordPresence.statusDetail();
   if(msg.isEmpty())msg=DiscordPresence.ready()?"Changes your Discord availability":DiscordPresence.detail();
   left(ctx,font,DiscordProfile.fit(font,msg,cw),cx,bottom-10,0xFFB5BAC1);
  }else if(tab==2){
   control("requests",cx,top,cw,17,7,1,true);
   center(ctx,font,"Friend requests ("+DiscordPresence.requests().size()+")",x+w/2,top+5,0xFFFFFFFF);
   control("alerts",cx,top+21,cw,17,7,SocialExtras.notifications()?2:1,true);
   center(ctx,font,SocialExtras.notifications()?"Notifications: ON":"Notifications: OFF",x+w/2,top+26,0xFFFFFFFF);
   control("achievements",cx,top+42,cw,17,7,1,true);
   center(ctx,font,"Achievements "+ProfileAchievements.count()+"/"+ProfileAchievements.ALL.size(),x+w/2,top+47,0xFFFFD16C);
   if(bottom-top>=80){control("dm",cx,top+63,cw,17,7,1,true);center(ctx,font,"Direct messages",x+w/2,top+68,0xFFCFD5FF);}
   int ry=top+86;if(ry+12<=bottom)left(ctx,font,"RECENT ACTIVITY",cx,ry,0xFFCED0D2);ry+=13;
   for(var event:SocialExtras.events()){if(ry+19>bottom)break;
    int inset=event.award()==null?0:20;
      if(event.award()!=null)event.award().draw(ctx,cx,ry+1);
      left(ctx,font,DiscordProfile.fit(font,event.title(),cw-inset-4),cx+inset,ry,event.color());
      left(ctx,font,DiscordProfile.fit(font,event.detail(),cw-inset-4),cx+inset,ry+10,0xFFB5BAC1);ry+=23;}
  }else{
   left(ctx,font,DiscordProfile.fit(font,"By Frankly Frank",cw),cx,top+2,0xFFFFD16C);
   int ry=top+16;
   if(bottom-top>=61){
    control("rich",cx,ry,cw,17,7,RichActivity.enabled()?2:1,true);
    center(ctx,font,RichActivity.enabled()?"Rich Presence: ON":"Rich Presence: OFF",x+w/2,ry+5,0xFFFFFFFF);
    left(ctx,font,DiscordProfile.fit(font,DiscordPresence.activityDetail(),cw),cx,ry+21,0xFFB5BAC1);
   }
   if(bottom-top>=76){control("dmAccount",cx,bottom-40,cw,17,7,1,true);center(ctx,font,"Direct messages",x+w/2,bottom-35,0xFFCFD5FF);}
   if(bottom-top>=135&&RichActivity.enabled()){
    var snapshot=RichActivity.preview();
    left(ctx,font,"CURRENT ACTIVITY",cx,top+51,0xFFB5BAC1);
    left(ctx,font,DiscordProfile.fit(font,snapshot.details(),cw),cx,top+63,0xFFF1F2F4);
    if(bottom-top>=110)left(ctx,font,DiscordProfile.fit(font,snapshot.state(),cw),cx,top+75,0xFFB5BAC1);
   }
   ry=bottom-19;control("unlink",cx,ry,cw,19,8,3,true);
   center(ctx,font,"Unlink account",x+w/2,ry+6,0xFFFFCFD1);
  }
  finish(ctx);
 }
 public static boolean click(class_310 c,class_437 parent,double mx,double my){
  if(!visible||mx<x||mx>=x+w||my<y+48||my>=y+h)return false;
  int cx=x+6,cw=w-12,top=y+71,bottom=y+h-7;
  if(my<y+66&&mx>=cx&&mx<cx+cw){tab=Math.min(3,(int)(mx-cx)/Math.max(1,cw/4));searchFocus=false;page=0;springs.clear();ProfileAchievements.award(switch(tab){case 0->"friends_tab";case 1->"status_tab";case 2->"activity";default->"account_tab";});return true;}
  if(tab==0&&filters&&my>=top+12&&my<top+29&&mx>=cx&&mx<cx+cw){
   if(mx>=cx+cw-49){onlineOnly=!onlineOnly;ProfileAchievements.award("filter");if(onlineOnly)ProfileAchievements.award("online_filter");page=0;searchFocus=false;}
   else if(mx<cx+cw-53){searchFocus=true;ProfileAchievements.award("search");}
   return true;
  }
  searchFocus=false;
  if(tab==0&&mx>=cx+cw-23&&mx<cx+cw&&my>=friendY&&my<friendY+visibleFriends.size()*24){
   int index=(int)(my-friendY)/24;SocialExtras.toggleFavorite(visibleFriends.get(index).id());page=0;return true;
  }
  if(tab==0&&DiscordPresence.friendsLoaded()&&mx>=cx&&mx<cx+cw-23&&my>=friendY&&my<friendY+visibleFriends.size()*24){
   int i=(int)(my-friendY)/24;c.method_1507(new ReplyScreen(parent,DirectMessages.contact(visibleFriends.get(i))));return true;
  }
  if(tab==2&&mx>=cx&&mx<cx+cw){
   if(my>=top&&my<top+17)c.method_1507(new FriendRequestsScreen(parent));
   else if(my>=top+21&&my<top+38)SocialExtras.toggleNotifications();
   else if(my>=top+42&&my<top+59){ProfileAchievements.award("gallery");c.method_1507(new AchievementsScreen(parent));}
   else if(bottom-top>=80&&my>=top+63&&my<top+80){ProfileAchievements.award("dm_settings");c.method_1507(new DirectMessageScreen(parent));}
   return true;
  }
  if(tab==0&&rows>0&&my>=bottom-13&&my<bottom){
   int pages=Math.max(1,(filteredCount+rows-1)/rows);
   if(mx>=cx&&mx<cx+22)page=Math.max(0,page-1);else if(mx>=cx+cw-22&&mx<cx+cw){int oldPage=page;page=Math.min(pages-1,page+1);if(page!=oldPage)ProfileAchievements.award("browse_friends");}
  }else if(tab==1&&my>=top&&mx>=cx&&mx<cx+cw){
   int rh=Math.max(12,Math.min(23,(bottom-top-15)/4));int index=(int)(my-top)/rh;
   if(index>=0&&index<4&&top+(index+1)*rh<=bottom-9&&DiscordPresence.ready()&&!DiscordPresence.statusPending())DiscordPresence.setStatus(STATUS[index]);
  }else if(tab==3&&bottom-top>=61&&my>=top+16&&my<top+33&&mx>=cx&&mx<cx+cw){RichActivity.toggle();ProfileAchievements.award(RichActivity.enabled()?"presence_on":"presence_off");
  }else if(tab==3&&bottom-top>=76&&my>=bottom-40&&my<bottom-23&&mx>=cx&&mx<cx+cw){ProfileAchievements.award("dm_settings");c.method_1507(new DirectMessageScreen(parent));}
  else if(tab==3&&my>=bottom-19&&my<bottom&&mx>=cx&&mx<cx+cw){c.method_1507(new DiscordConfirmScreen(parent,true));}
  return true;
 }
}
