package pi.terrainrestore;

import net.minecraft.*;
import org.joml.Matrix4f;

/** Rounded GUI geometry in logical coordinates, feathered over one framebuffer pixel. */
public final class GuideOutline {
    public record Box(float x,float y,float w,float h,float rx,float ry) {
        public Box {
            w=Math.max(.01f,w); h=Math.max(.01f,h);
            rx=Math.max(0,Math.min(w/2,rx)); ry=Math.max(0,Math.min(h/2,ry));
        }
        public Box scale(float sx,float sy){return new Box(x*sx,y*sy,w*sx,h*sy,rx*sx,ry*sy);}
        Box grow(float amount){return new Box(x-amount,y-amount,w+2*amount,h+2*amount,rx+amount,ry+amount);}
        float centerX(){return x+w/2;}
    }
    public interface Target { Box pl$guideFace(); }

    public static Box rendered(class_332 ctx,float x,float y,float w,float h,float radius){
        Matrix4f m=ctx.method_51448().method_23760().method_23761();
        return new Box(m.m00()*x+m.m30(),m.m11()*y+m.m31(),m.m00()*w,m.m11()*h,m.m00()*radius,m.m11()*radius);
    }
    private static final int SEGMENTS=16, PER_CORNER=SEGMENTS+1, POINTS=4*PER_CORNER;
    private static final float[] COS=new float[POINTS], SIN=new float[POINTS];
    static {
        for(int i=0;i<POINTS;i++){
            double angle=Math.PI+(i/PER_CORNER+(i%PER_CORNER)/(double)SEGMENTS)*Math.PI/2;
            COS[i]=(float)Math.cos(angle); SIN[i]=(float)Math.sin(angle);
        }
    }
    private final class_4588 vertices;
    private final Matrix4f matrix;
    private final float pixel;

    public GuideOutline(class_332 ctx){
        matrix=ctx.method_51448().method_23760().method_23761();
        vertices=ctx.method_51450().getBuffer(class_1921.method_51784());
        pixel=(float)(1/class_310.method_1551().method_22683().method_4495());
    }
    private void vertex(Box box,int i,int color){
        int corner=i/PER_CORNER;
        float cx=(corner==1||corner==2)?box.x+box.w-box.rx:box.x+box.rx;
        float cy=corner>=2?box.y+box.h-box.ry:box.y+box.ry;
        vertices.method_22918(matrix,cx+box.rx*COS[i],cy+box.ry*SIN[i],0).method_39415(color);
    }
    private void band(Box outer,int outerColor,Box inner,int innerColor){
        for(int i=0;i<POINTS;i++){
            int next=(i+1)%POINTS;
            vertex(outer,i,outerColor);vertex(inner,i,innerColor);
            vertex(inner,next,innerColor);vertex(outer,next,outerColor);
        }
    }
    private void fill(Box box,int color){
        Box middle=new Box(box.centerX(),box.y+box.h/2,.01f,.01f,0,0);
        band(box,color,middle,color);
    }
    static int opacity(int color,float coverage){
        return (color&0xffffff)|(Math.round((color>>>24)*Math.clamp(coverage,0f,1f))<<24);
    }
    public void spotlight(int w,int h,Box target,float progress){
        int shade=opacity(0x9d080e17,progress);
        // The large outer bounds also cover a partially docked profile island.
        Box outer=new Box(-w,-h,3f*w,3f*h,0,0);
        if(target==null){fill(outer,shade);return;}
        int ink=opacity(0xffa4e7d4,progress);
        float half=.65f,aa=Math.min(pixel*.52f,half*.92f);
        Box outerAA=target.grow(half+aa),outerInk=target.grow(half-aa);
        Box innerInk=target.grow(-half+aa),innerAA=target.grow(-half-aa);
        band(outer,shade,outerAA,shade);
        band(outerAA,shade,outerInk,ink);
        band(outerInk,ink,innerInk,ink);
        band(innerInk,ink,innerAA,ink&0xffffff);
    }
    public void panel(Box card,float progress){
        float aa=pixel*.57f,stroke=1f;
        int border=opacity(0xff70958f,progress),body=opacity(0xff192731,progress);
        Box edge=card.grow(-aa),inside=card.grow(-stroke-aa);
        band(card.grow(4),0x00081016,card.grow(aa),opacity(0x48081016,progress));
        band(card.grow(aa),border&0xffffff,edge,border);
        band(edge,border,inside,body);
        fill(inside,body);
    }
    public void speechTail(float x,float y,float a){
        int border=opacity(0xff70958f,a),body=opacity(0xff192731,a);
        triangle(x-5,y-2,x+3,y+5,x+2,y-2,border);
        triangle(x-4,y-2,x+2,y+3,x+1,y-2,body);
    }
    private void triangle(float ax,float ay,float bx,float by,float cx,float cy,int color){
        vertices.method_22918(matrix,ax,ay,0).method_39415(color);
        vertices.method_22918(matrix,bx,by,0).method_39415(color);
        vertices.method_22918(matrix,cx,cy,0).method_39415(color);
        vertices.method_22918(matrix,cx,cy,0).method_39415(color);
    }
    public void leader(Box target,Box card,float progress){
        if(target==null)return;
        float x=Math.clamp(target.centerX(),card.x+12,card.x+card.w-12);
        x=Math.clamp(x,target.x+target.rx,target.x+target.w-target.rx);
        float start,end;
        if(card.y>=target.y+target.h){start=target.y+target.h;end=card.y;}
        else if(target.y>=card.y+card.h){start=card.y+card.h;end=target.y;}
        else return;
        float half=.5f,aa=pixel*.5f;
        int c=opacity(0xd299ddc9,progress),clear=c&0xffffff;
        strip(x-half-aa,x,start,end,clear,c);
        strip(x,x+half+aa,start,end,c,clear);
    }
    private void strip(float left,float right,float top,float bottom,int a,int b){
        vertices.method_22918(matrix,left,top,0).method_39415(a);
        vertices.method_22918(matrix,left,bottom,0).method_39415(a);
        vertices.method_22918(matrix,right,bottom,0).method_39415(b);
        vertices.method_22918(matrix,right,top,0).method_39415(b);
    }
}
