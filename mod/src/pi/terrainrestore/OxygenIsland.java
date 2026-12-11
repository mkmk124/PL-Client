package pi.terrainrestore;
import net.minecraft.*;
/** Persistent, render-only air meter. Uses the entity's real synced air value. */
public final class OxygenIsland {
 private static final HoverSpring reveal=new HoverSpring();
 private static class_638 world;
 private static class_746 player;
 private static long last;
 private static double shownAir=1;
 private static int percent=100;
 private static boolean submerged;
 private static double clamp(double a,double lo,double hi){return Math.max(lo,Math.min(hi,a));}
 private static int blend(int a,int b,double t){
  t=clamp(t,0,1);int result=0xFF000000;
  for(int s=0;s<24;s+=8)result|=((int)Math.round((a>>>s&255)*(1-t)+(b>>>s&255)*t))<<s;
  return result;
 }
 public static void reset(){world=null;player=null;last=0;reveal.reset();shownAir=1;percent=100;submerged=false;}
 public static boolean draw(class_310 c,class_332 ctx,float anchorX,float anchorY,int cardW,int cardH,boolean docked,boolean centered){
  var p=c.field_1724;
  if(p==null||c.field_1687==null||p.method_6032()<=0||!SocialExtras.notifications()){reset();return false;}
  long now=System.nanoTime();int max=Math.max(1,p.method_5748()),air=Math.max(0,Math.min(max,p.method_5669()));
  double fraction=air/(double)max;
  submerged=p.method_5869();
  boolean wanted=submerged||air<max;if(submerged)ProfileAchievements.award("dive");
  if(world!=c.field_1687||player!=p){reset();world=c.field_1687;player=p;shownAir=fraction;submerged=p.method_5869();}
  double dt=last==0?1.0/60:clamp((now-last)/1e9,.001,.1);last=now;
  reveal.step(wanted?1:0,dt);
  // The number is never interpolated; the bar eases between actual tick values.
  percent=(int)Math.round(fraction*100);
  shownAir+=(fraction-shownAir)*(1-Math.exp(-22*dt));
  if(Math.abs(shownAir-fraction)<.001)shownAir=fraction;
  if(!wanted&&reveal.value<.015){reveal.reset();return false;}
  double q=clamp(reveal.value,0,1.08);if(q<.015)return wanted;
  int sw=ctx.method_51421(),sh=ctx.method_51443();
  int w=Math.min(Math.max(114,cardW),sw-16),h=29;
  if(w<70||sh<80)return wanted;
  int x=(int)Math.round(centered?anchorX+(cardW-w)/2.0:docked?8:anchorX);
  x=Math.max(8,Math.min(sw-w-8,x));
  int y=Math.round(anchorY+cardH+3);
  if(y+h>sh-6)return wanted;
  int color=fraction>.35?blend(0xFFF0C36D,0xFF78D7F1,(fraction-.35)/.65):blend(0xFFF27579,0xFFF0C36D,fraction/.35);
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  try{
   m.method_46416(x+w/2f,y,0);m.method_22905((float)Math.min(1,q+.1),(float)q,1);m.method_46416(-w/2f,0,0);
   if(!LiquidGlass.draw(ctx,0,0,w,h,8,-10000,-10000,0))DiscordGlass.draw(ctx,0,0,w,h,8,0);
   String label=submerged?(air==0?"No oxygen":"Oxygen"):"Recovering air";
   ctx.method_51433(c.field_1772,label,8,6,0xFFE9F3F7,false);
   String number=percent+"%";
   ctx.method_51433(c.field_1772,number,w-8-c.field_1772.method_1727(number),6,color,false);
   DiscordProfile.rounded(ctx,8,19,w-16,4,2,0x704D626B);
   int fill=(int)Math.round((w-16)*clamp(shownAir,0,1));
   if(fill>0)DiscordProfile.rounded(ctx,8,19,fill,4,Math.min(2,fill/2),color);
   ctx.method_51452();
  }finally{m.method_22909();}
  return true;
 }
}
