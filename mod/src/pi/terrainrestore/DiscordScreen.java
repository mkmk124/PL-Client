package pi.terrainrestore;
import net.minecraft.*;
/** Full-size Discord social settings using the same optical surfaces as the island. */
public final class DiscordScreen extends class_437 {
 private final class_437 parent;
 private final DiscordDuo duo=new DiscordDuo();
 private class_4185 connect,done,worldPlayers;
 private int x,y,w,h,bodyY,bodyH;
 private boolean widgetsOnly;
 private boolean linkedLast;
 public DiscordScreen(class_437 parent){super(class_2561.method_43470("Discord"));this.parent=parent;}
 @Override protected void method_25426(){
  w=Math.min(326,field_22789-16);
  int dock=DiscordDuo.compactDock(field_22789,field_22790,w);
  h=Math.min(302,field_22790-dock-12);
  x=(field_22789-w)/2;y=(field_22790-dock-h)/2;
  bodyY=y+(h>=212?30:20);bodyH=y+h-29-bodyY;
  int bw=(w-20)/2;
  connect=method_37063(new DiscordActionButton(x+7,y+h-24,bw,"Sign in with Discord",1,b->{
   if(DiscordProfile.authorizing())DiscordProfile.cancelSignIn();
   else if(!DiscordProfile.busy())field_22787.method_1507(new DiscordConfirmScreen(this,false));
  }));
  done=method_37063(new DiscordActionButton(x+w-bw-7,y+h-24,bw,"Done",0,b->method_25419()));
  worldPlayers=method_37063(new DiscordActionButton(x+7,y+h-24,bw,"World players",1,b->field_22787.method_1507(new WorldPeersScreen(this))));
  linkedLast=DiscordProfile.profile()!=null;
  SocialPanel.openAccount();
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  duo.draw(ctx,field_22787,w,mx,my);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  DiscordOptionsButton.wordmark(ctx,x+6,y+4,116,17,1);
  if(w>245)ctx.method_51433(field_22793,"SOCIAL SETTINGS",x+w-91,y+9,0xFFCED0D2,false);
  boolean linked=DiscordProfile.profile()!=null;
  if(linked!=linkedLast){linkedLast=linked;SocialPanel.openAccount();}
  if(linked){
   // No nested profile slab: the account is the header of the single glass panel.
   DiscordProfile.drawContents(ctx,field_22793,x+7,bodyY,Math.max(104,w-14),1);
   SocialPanel.draw(field_22787,ctx,x+3,bodyY,w-6,bodyH,mx,my);
  }else{
   ProfileIsland.unlinked(ctx,field_22793,x+8,bodyY+4,w-16,46);
   ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,DiscordProfile.status(),w-24),x+12,bodyY+60,0xFFB5BAC1,false);
   SocialPanel.close();
  }
  boolean needsConnect=!linked||!DiscordPresence.granted()||DiscordProfile.authorizing();
  connect.field_22764=needsConnect;
  connect.field_22763=DiscordProfile.authorizing()||(!DiscordProfile.busy()&&needsConnect);
  connect.method_25355(class_2561.method_43470(DiscordProfile.authorizing()?"Cancel sign-in":DiscordProfile.busy()?"Connecting...":linked?"Enable live status":"Sign in with Discord"));
  worldPlayers.field_22764=!needsConnect&&field_22787.field_1687!=null;worldPlayers.field_22763=worldPlayers.field_22764;
  boolean split=needsConnect||worldPlayers.field_22764;
  done.method_46421(split?x+w-(w-20)/2-7:x+7);
  done.method_25358(split?(w-20)/2:w-14);
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25402(double mx,double my,int button){
  if(MenuMotion.blocked(field_22787))return true;
  if(duo.click(field_22787,mx,my,button))return true;
  if(button==0&&DiscordProfile.profile()!=null&&SocialPanel.click(field_22787,this,mx,my))return true;
  return super.method_25402(mx,my,button);
 }
 @Override public void method_25432(){duo.leave(field_22787);super.method_25432();}
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){SocialPanel.close();field_22787.method_1507(parent);}
}
