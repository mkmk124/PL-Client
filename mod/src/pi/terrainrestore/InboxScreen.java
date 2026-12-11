package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
/** Recent DM senders, then friends; no message history is stored here. */
public final class InboxScreen extends class_437{
 private final class_437 parent;
 private final class_4185[] buttons=new class_4185[4];
 private final DirectMessages.Contact[] shown=new DirectMessages.Contact[4];
 private class_4185 prev,next;
 private int x,y,w,h,page;
 private boolean widgetsOnly;
 public InboxScreen(class_437 parent){super(class_2561.method_43470("Discord inbox"));this.parent=parent;}
 @Override protected void method_25426(){
  w=Math.min(320,field_22789-12);h=Math.min(198,field_22790-10);x=(field_22789-w)/2;y=(field_22790-h)/2;
  for(int i=0;i<4;i++){final int n=i;buttons[i]=method_37063(new DiscordActionButton(x+8,y+44+i*25,w-16,"",0,b->{if(shown[n]!=null)field_22787.method_1507(new ReplyScreen(this,shown[n]));}));}
  prev=method_37063(new DiscordActionButton(x+8,y+h-25,30,"<",0,b->page=Math.max(0,page-1)));
  next=method_37063(new DiscordActionButton(x+42,y+h-25,30,">",0,b->page++));
  method_37063(new DiscordActionButton(x+w-70,y+h-25,62,"Back",0,b->method_25419()));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(field_22793,"Discord inbox",x+w/2,y+9,0xFFFFFFFF);
  ctx.method_25300(field_22793,"Recent senders and friends",x+w/2,y+23,0xFFCED0D2);
  DiscordPresence.requestFriends();var list=DirectMessages.contacts();
  int rows=Math.max(1,Math.min(4,(h-70)/25)),pages=Math.max(1,(list.size()+rows-1)/rows);page=Math.min(page,pages-1);
  for(int i=0;i<4;i++){
   boolean valid=i<rows&&page*rows+i<list.size();shown[i]=valid?list.get(page*rows+i):null;
   buttons[i].field_22764=valid;buttons[i].field_22763=valid;
   if(valid)buttons[i].method_25355(class_2561.method_43470(DiscordProfile.fit(field_22793,shown[i].name(),w-28)));
  }
  if(list.isEmpty())ctx.method_25300(field_22793,"No recent senders or friends",x+w/2,y+55,0xFFCED0D2);
  prev.field_22763=page>0;next.field_22763=page+1<pages;
  ctx.method_25300(field_22793,(page+1)+" / "+pages,x+w/2,y+h-18,0xFFCED0D2);
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
