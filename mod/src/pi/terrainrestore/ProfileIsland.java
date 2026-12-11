package pi.terrainrestore;
import net.minecraft.*;
/** Main-menu account island. Coordinates are in native GUI pixels, never world-space. */
public final class ProfileIsland {
 private static final long MORPH=420_000_000L,CELEBRATE=950_000_000L;
 private static final class_2960 DEFAULT=class_2960.method_60654("pi_terrainrestore:textures/gui/discord_default.png");
 private static class_437 owner;
 private static boolean expanded,initialized,linkedLast;
 private static long changed,celebration;
 private static double fromW,fromH,targetW,targetH;
 private static int x=8,y=8,w,h,buttonY,buttonH,buttonW;
 private static boolean buttonEnabled;
 private static HoverTransform jelly=new HoverTransform();
 private static final HoverSpring gloss=new HoverSpring();
 private static long lastHover;
 private static boolean docked,pressed,dragging,pressedDocked;
 private static double pressX,pressY,pressOffset;
 private static final HoverSpring dockSpring=new HoverSpring();
 public static final int PEEK=30;
 private static GuideOutline.Box renderedFace;
 static GuideOutline.Box guideBounds(){return renderedFace!=null?renderedFace:new GuideOutline.Box(x,y,w,h,10,10);}
 public static boolean docked(){return docked&&DiscordProfile.profile()!=null;}
 private static void cancelDrag(){pressed=false;dragging=false;dockSpring.velocity=0;dockSpring.value=docked?1:0;}
 private static double travel(){return Math.max(12,w+8-PEEK);}
 private static boolean inside(double px,double py){return px>=Math.max(0,x)&&px<x+w&&py>=y&&py<y+h;}
 private static double clamp(double t){return Math.max(0,Math.min(1,t));}
 private static double smooth(double t){t=clamp(t);return t*t*(3-2*t);}
 private static double spring(double t){t=clamp(t);double q=t-1;return 1+1.35*q*q+2.35*q*q*q;}
 private static double anim(double a,double b,long now){return a+(b-a)*spring((now-changed)/(double)MORPH);}
 private static int widthFor(int sw,int preferred){int room=sw/2-158;return Math.min(preferred,Math.max(44,room));}
 public static void close(){cancelDrag();jelly=new HoverTransform();gloss.reset();lastHover=0;SocialPanel.close();expanded=false;owner=null;initialized=false;buttonEnabled=false;}
 public static void signedIn(){docked=false;cancelDrag();celebration=System.nanoTime();expanded=false;System.out.println("[PI Discord Island] new sign-in celebration");}
 public static void defaultAvatar(class_332 ctx,int x,int y,int size){
  DiscordProfile.rounded(ctx,x,y,size,size,size/2,0xFF5865F2);
  ctx.method_25293(DEFAULT,x,y,size,size,0,0,64,64,64,64);
  int d=Math.max(9,size*7/16);
  DiscordProfile.rounded(ctx,x+size-d+2,y+size-d+2,d,d,d/2,0xFF1E1F22);
  DiscordProfile.rounded(ctx,x+size-d+4,y+size-d+4,d-4,d-4,(d-4)/2,0xFF80848E);
  int r=Math.max(2,d/4);DiscordProfile.rounded(ctx,x+size-d/2+2-r/2,y+size-d/2+2-r/2,r,r,r/2,0xFF1E1F22);
 }
 public static void unlinked(class_332 ctx,class_327 font,int x,int y,int w,int h){
  defaultAvatar(ctx,x+6,y+7,32);
  if(w<91)return;
  boolean busy=DiscordProfile.busy();
  ctx.method_51433(font,DiscordProfile.fit(font,busy?"Connecting...":"Link your Discord",w-46),x+44,y+8,0xFFF4F4FA,false);
  ctx.method_51433(font,DiscordProfile.fit(font,busy?(DiscordProfile.authorizing()?"Authorize in browser":"Restoring account"):"Not linked",w-46),x+44,y+20,0xFFB5BAC1,false);
  if(h>=56){
   if(!KirriTheme.button(ctx,x+6,y+h-21,w-12,15,false,!busy))DiscordProfile.rounded(ctx,x+6,y+h-21,w-12,15,5,busy?0xFF343748:0xFF5865F2);
   String label=busy?(DiscordProfile.authorizing()?"Cancel sign-in":"Connecting..."):"Sign in with Discord";
   ctx.method_25300(font,DiscordProfile.fit(font,label,w-18),x+w/2,y+h-17,0xFFFFFFFF);
  }
 }
 public static void render(class_310 c,class_437 screen,class_332 ctx,int mx,int my,double baseScale){
  boolean linked=DiscordProfile.profile()!=null;
  long now=System.nanoTime();
  if(owner!=screen){cancelDrag();jelly=new HoverTransform();gloss.reset();lastHover=0;SocialPanel.close();owner=screen;initialized=false;expanded=false;buttonEnabled=false;}
  int sw=ctx.method_51421();
  int narrow=linked&&expanded?Math.min(sw-16,Math.max(154,widthFor(sw,218))):widthFor(sw,linked?136:184);
  double tw=narrow,th=narrow<91?44:linked?(expanded?SocialPanel.desiredHeight(ctx.method_51443()):46*Math.min(1,narrow/136.0)):66;
  if(linked&&!expanded){tw*=Math.max(.76,baseScale);th*=Math.max(.76,baseScale);}
  if(!initialized){initialized=true;fromW=targetW=tw;fromH=targetH=th;changed=now-MORPH;linkedLast=linked;}
  if(linkedLast!=linked){linkedLast=linked;if(!linked){expanded=false;docked=false;cancelDrag();}fromW=anim(fromW,targetW,now);fromH=anim(fromH,targetH,now);changed=now;}
  double ct=celebration==0?1:clamp((now-celebration)/(double)CELEBRATE);
  boolean celebrating=linked&&ct<1;
  if(celebrating&&ct<.25){tw=widthFor(sw,184);th=tw<91?44:66;}
  if(Math.abs(tw-targetW)>.1||Math.abs(th-targetH)>.1){
   fromW=anim(fromW,targetW,now);fromH=anim(fromH,targetH,now);targetW=tw;targetH=th;changed=now;
  }
  double pulse=celebrating?Math.sin(Math.PI*ct)*3:0;
  w=Math.max(42,(int)Math.round(anim(fromW,targetW,now)+pulse));h=Math.max(32,(int)Math.round(anim(fromH,targetH,now)+pulse));
  y=8;buttonEnabled=false;
  double dt=lastHover==0?1.0/60:Math.min(.1,Math.max(0,(now-lastHover)/1e9));lastHover=now;
  if(pressed&&!MenuMotion.blocked(c)){
   double dx=mx-pressX;
   if(!dragging&&(pressedDocked?dx>5:dx< -5)){dragging=true;expanded=false;SocialPanel.close();}
   if(dragging){dockSpring.value=clamp(pressOffset-dx/travel());dockSpring.velocity=0;}
  }
  if(!dragging)dockSpring.step(docked?1:0,dt);
  double tucked=clamp(dockSpring.value);
  // Retain a visible, identifiable 30-pixel edge handle even at spring overshoot.
  int peek=Math.max(22,(int)Math.round(PEEK*Math.max(.76,baseScale)));
  x=(int)Math.round(8-Math.max(12,w+8-peek)*tucked);
  boolean hover=inside(mx,my);
  gloss.step(hover&&!MenuMotion.blocked(c)?1:0,dt);
  boolean transformed=false;
  // Compact and unlinked islands use exactly the existing icon/button spring.
  // The expanded panel stays still so status and unlink controls retain reliable hit targets.
  if(!expanded&&!pressed&&!docked&&tucked<.02&&now-changed>=MORPH&&!celebrating)transformed=jelly.begin(ctx,screen,hover,x,y,w,h,mx,my);
  else jelly=new HoverTransform();
  try{
  renderedFace=GuideOutline.rendered(ctx,x,y,w,h,10);
  if(celebrating){
   float glow=(float)(Math.sin(Math.PI*ct)*.55);
   for(int i=4;i>=1;i--)DiscordProfile.rounded(ctx,x-i,y-i,w+2*i,h+2*i,9+i,DiscordProfile.alpha(0xFF5865F2,glow/(i+1)));
  }
  if(!LiquidGlass.draw(ctx,x,y,w,h,10,mx,my,(float)gloss.value))DiscordGlass.draw(ctx,x,y,w,h,10,(float)gloss.value);
  if(tucked>.40){
   // Put the account avatar on the trailing visible edge, not the hidden left side.
   int size=Math.max(14,(int)Math.round(20*Math.max(.76,baseScale))),ax=x+w-peek+(peek-size)/2,ay=y+(h-size)/2;
   if(linked)DiscordProfile.dockAvatar(ctx,c.field_1772,ax,ay,size);
   else defaultAvatar(ctx,ax,ay,size);
   // Avatar and status identify the dock; no overlapping text arrow.
   return;
  }
  if(!linked){unlinked(ctx,c.field_1772,x,y,w,h);return;}
  if(w<91){defaultAvatar(ctx,x+6,y+6,30);return;}
  float sc=Math.min(1,w/136f);
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  try{m.method_46416(x,y,0);m.method_22905(sc,sc,1);DiscordProfile.drawContents(ctx,c.field_1772,0,0,136,1);ctx.method_51452();}
  finally{m.method_22909();}
  if(celebrating&&ct<.55&&h>=52){
   ctx.method_25300(c.field_1772,"Account linked!",x+w/2,y+h-13,0xFFA8E5C0);
   for(int i=0;i<5;i++){double a=i*1.256+ct*2;int px=x+w-18+(int)(Math.cos(a)*20*ct),py=y+12+(int)(Math.sin(a)*20*ct);ctx.method_25294(px,py,px+2,py+2,DiscordProfile.alpha(0xFFB8BDFF,(float)(1-ct)));}
  }
  if(expanded&&!celebrating)SocialPanel.draw(c,ctx,x,y,w,h,mx,my);
  }finally{if(transformed)HoverTransform.end(ctx);}
   if(!celebrating)NotificationStack.draw(c,ctx,Math.max(8,x),y,w,h);
 }
 public static boolean click(class_310 c,class_437 s,double mx,double my,int button){
  if(button!=0||owner!=s||!initialized||MenuMotion.blocked(c)||Transitions.startup(c,s)||Transitions.quitVisual())return false;
  if(inside(mx,my)&&(docked||dockSpring.value>.02||!expanded||my<y+46)){
   pressed=true;dragging=false;pressedDocked=docked;pressX=mx;pressY=my;pressOffset=clamp(dockSpring.value);return true;
  }
  return activate(c,s,mx,my,button);
 }
 public static boolean release(class_310 c,class_437 s,double mx,double my,int button){
  if(button!=0||!pressed||owner!=s)return false;
  double dx=mx-pressX;
  boolean moved=dragging||Math.abs(dx)>5;
  pressed=false;dragging=false;
  if(MenuMotion.blocked(c)||Transitions.quitVisual()){cancelDrag();return true;}
  if(moved){
   if(dx< -5){docked=true;ProfileAchievements.award("dock");}else if(dx>5){docked=false;ProfileAchievements.award("undock");}
   expanded=false;SocialPanel.close();
   System.out.println("[PI Discord Island] docked="+docked);
   return true;
  }
  if(Math.abs(my-pressY)>8)return true;
  if(docked||dockSpring.value>.12){docked=false;expanded=false;ProfileAchievements.award("undock");return true;}
  return activate(c,s,mx,my,button);
 }
 private static boolean activate(class_310 c,class_437 s,double mx,double my,int button){
  if(button!=0||owner!=s||!initialized||MenuMotion.blocked(c)||Transitions.startup(c,s)||Transitions.quitVisual())return false;
  boolean inside=mx>=x&&mx<x+w&&my>=y&&my<y+h;
  if(!inside){if(expanded){expanded=false;SocialPanel.close();return true;}return false;}
  if(DiscordProfile.profile()==null){
   if(DiscordProfile.authorizing())DiscordProfile.cancelSignIn();
   else if(!DiscordProfile.busy())c.method_1507(new DiscordConfirmScreen(s,false));
   return true;
  }
  if(buttonEnabled&&mx>=x+6&&mx<x+6+buttonW&&my>=buttonY&&my<buttonY+buttonH){
   c.method_1507(new DiscordConfirmScreen(s,true));return true;
  }
  if(expanded&&SocialPanel.click(c,s,mx,my))return true;expanded=!expanded;if(expanded)ProfileAchievements.opened();else SocialPanel.close();return true;
 }
 public static boolean escape(class_310 c){if(c.field_1755==owner&&expanded){expanded=false;SocialPanel.close();return true;}return false;}
}