package pi.terrainrestore;
import net.minecraft.*;
/** Low-cost tinted glass finish, drawn behind crisp profile content. */
public final class DiscordGlass {
 private static int clamp(int a,int lo,int hi){return Math.max(lo,Math.min(hi,a));}
 private static int inset(int j,int h,int radius){
  int d=Math.min(j,h-1-j);
  if(d>=radius)return 0;
  double yy=radius-d-.5;
  return (int)Math.ceil(radius-Math.sqrt(Math.max(0,radius*radius-yy*yy)));
 }
 public static void draw(class_332 ctx,int x,int y,int w,int h,int radius,float hover){
  if(w<3||h<3)return;
  radius=clamp(radius,1,Math.min(w,h)/2);
  hover=Math.max(0,Math.min(1,hover));
  DiscordProfile.rounded(ctx,x-2,y+2,w+4,h+3,radius+2,0x18000000);
  DiscordProfile.rounded(ctx,x-1,y+1,w+2,h+2,radius+1,0x23000000);
  // One translucent body, not an opaque panel. Shades remain neutral charcoal.
  DiscordProfile.rounded(ctx,x,y,w,h,radius,0xD91E1F22);
  // Soft top-to-bottom reflected light; broad, subtle rather than a bright white gloss.
  int bands=Math.min(9,Math.max(1,h/3));
  for(int i=0;i<bands;i++){
   int top=i*h/bands,bottom=(i+1)*h/bands;
   if(bottom<=top)continue;
   int edge=Math.max(inset(top,h,radius),inset(bottom-1,h,radius))+1;
   int a=(int)Math.round(10*(1-i/(double)bands)*(1+.45*hover));
   if(w>2*edge&&a>0)ctx.method_25294(x+edge,y+top,x+w-edge,y+bottom,a<<24|0xFFFFFF);
  }
  // Specular rim: a brighter top edge and quiet side/bottom reflections.
  int last=-1,run=1,lastColor=0;
  for(int j=1;j<h-1;j++){
   int in=inset(j,h,radius);
   int a=j<radius?22:j>=h-radius?12:10;
   int color=(clamp(a+(int)(hover*12),0,100)<<24)|0xD6D6D8;
   if(in!=last||color!=lastColor){
    if(last>=0){ctx.method_25294(x+last,y+run,x+last+1,y+j,lastColor);ctx.method_25294(x+w-last-1,y+run,x+w-last,y+j,lastColor);}
    last=in;run=j;lastColor=color;
   }
  }
  if(last>=0){ctx.method_25294(x+last,y+run,x+last+1,y+h-1,lastColor);ctx.method_25294(x+w-last-1,y+run,x+w-last,y+h-1,lastColor);}
  int it=inset(0,h,radius),ib=inset(h-1,h,radius);
  if(w>2*it)ctx.method_25294(x+it,y,x+w-it,y+1,(clamp(32+(int)(hover*12),0,100)<<24)|0xE2E2E4);
  if(w>2*ib)ctx.method_25294(x+ib,y+h-1,x+w-ib,y+h,0x16D6D6D8);
 }
}
