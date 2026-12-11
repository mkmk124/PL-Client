package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
public final class FriendRequestsScreen extends class_437 {
 private final class_437 parent;
 private class_342 name;
 private class_4185 send,prev,next;
 private final class_4185[] accept=new class_4185[3],decline=new class_4185[3];
 private final long[] shown=new long[3];
 private int x,y,w,h,page;
 private boolean widgetsOnly;
 public FriendRequestsScreen(class_437 parent){super(class_2561.method_43470("Friend requests"));this.parent=parent;}
 @Override protected void method_25426(){
  w=Math.min(300,field_22789-12);h=Math.min(218,field_22790-10);x=(field_22789-w)/2;y=(field_22790-h)/2;
  name=method_37063(new class_342(field_22793,x+8,y+30,w-78,20,class_2561.method_43470("Discord username")));
  send=method_37063(new DiscordActionButton(x+w-66,y+30,58,"Send",1,b->{String n=name.method_1882().strip();if(!n.isEmpty())DiscordPresence.sendRequest(n);}));
  for(int i=0;i<3;i++){final int index=i;int yy=y+76+i*26;
   accept[i]=method_37063(new DiscordActionButton(x+w-100,yy,43,"Accept",1,b->{if(shown[index]!=0)DiscordPresence.replyRequest(shown[index],true);}));
   decline[i]=method_37063(new DiscordActionButton(x+w-54,yy,46,"Decline",2,b->{if(shown[index]!=0)DiscordPresence.replyRequest(shown[index],false);}));
  }
  prev=method_37063(new DiscordActionButton(x+8,y+h-24,28,"<",0,b->page=Math.max(0,page-1)));
  next=method_37063(new DiscordActionButton(x+40,y+h-24,28,">",0,b->page++));
  method_37063(new DiscordActionButton(x+w-68,y+h-24,60,"Done",0,b->method_25419()));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(field_22793,"Friend requests",x+w/2,y+9,0xFFFFFFFF);
  DiscordPresence.requestFriends();var list=DiscordPresence.requests();
  int rows=Math.max(0,Math.min(3,(h-100)/26)),pages=Math.max(1,(list.size()+Math.max(1,rows)-1)/Math.max(1,rows));page=Math.min(page,pages-1);
  ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,DiscordPresence.requestDetail(),w-16),x+8,y+55,0xFFCED0D2,false);
  boolean ready=DiscordPresence.ready()&&!DiscordPresence.requestPending();
  send.field_22763=ready&&!name.method_1882().isBlank();
  for(int i=0;i<3;i++){
   boolean valid=i<rows&&page*rows+i<list.size();shown[i]=valid?list.get(page*rows+i).id():0;
   accept[i].field_22764=decline[i].field_22764=valid;accept[i].field_22763=decline[i].field_22763=valid&&ready;
   if(valid){var f=list.get(page*rows+i);int yy=y+76+i*26;
    ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,f.name(),w-116),x+8,yy+2,0xFFFFFFFF,false);
    ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,"@"+f.username(),w-116),x+8,yy+12,0xFFCED0D2,false);}
  }
  if(list.isEmpty())ctx.method_51433(field_22793,"No incoming requests",x+8,y+80,0xFFCED0D2,false);
  prev.field_22763=page>0;next.field_22763=page+1<pages;
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
