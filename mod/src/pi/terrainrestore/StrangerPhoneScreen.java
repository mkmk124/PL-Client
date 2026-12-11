package pi.terrainrestore;

import net.minecraft.*;
import pi.terrainrestore.mixin.PhoneToastSlots;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;

public final class StrangerPhoneScreen extends class_437 {
    private static final class_2960 FRAME=StrangerPhone.id("textures/gui/phone/handset.png");
    private static final class_2960 BANNER=StrangerPhone.id("textures/gui/phone/banner.png");
    private static final class_2960 FONT=StrangerPhone.id("stranger_phone");
    private record Artwork(int density, class_2960 texture) {
        Artwork(int density) {
            this(density, StrangerPhone.id("textures/gui/phone/messages_" + density + "x.png"));
        }
        void draw(class_332 g, int x, int y, int w, int h, int u, int v, int sw, int sh) {
            g.method_25293(texture, x, y, w, h, (float)u * density, (float)v * density,
                sw * density, sh * density, 144 * density, 106 * density);
        }
    }
    private static final Artwork[] DENSITIES = {
        new Artwork(1), new Artwork(2), new Artwork(3), new Artwork(4), new Artwork(6), new Artwork(8)
    };
    private Artwork artwork = DENSITIES[0];

    private static class_5250 label(String s){return class_2561.method_43470(s).method_27694(style->style.method_27704(FONT));}
    private static boolean blend(){
        boolean was=GL11.glIsEnabled(GL11.GL_BLEND);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();return was;
    }
    private static void restore(boolean was){if(!was)RenderSystem.disableBlend();}
    private static final int INK=0xfff6f5f8,MUTED=0xffa19fa7;
    private static final int BANNER_INK=0xff232530,BANNER_MUTED=0xff646772;
    private static final int W=160,H=322;
    private final long opened=System.nanoTime();
    private final long[] entered=new long[StrangerPhone.COUNT];
    private boolean enteringHistory=true;
    private boolean thread=true;
    private float left,top,scale=1;
    public StrangerPhoneScreen(){super(class_2561.method_43470("Phone messages"));}
    @Override public boolean method_25421(){return false;}
    @Override public void method_25420(class_332 ctx,int mx,int my,float delta){}
    @Override public void method_25419(){field_22787.method_1507(null);}
    private static void image(class_332 g,class_2960 id,int x,int y,int w,int h,int texW,int texH){
        g.method_25293(id,x,y,w,h,0f,0f,texW,texH,texW,texH);
    }
    private static void text(class_332 g,class_327 font,String s,float x,float y,float scale,int color){
        var m=g.method_51448();m.method_22903();m.method_46416(x,y,0);m.method_22905(scale,scale,1);
        g.method_51439(font,label(s),0,0,color,false);m.method_22909();
    }
    private static void centered(class_332 g,class_327 font,String s,int x,int y,float scale,int color){
        text(g,font,s,x-font.method_27525(label(s))*scale*.5f,y,scale,color);
    }
    private static double ease(double x){x=Math.max(0,Math.min(1,x));return 1-Math.pow(1-x,3);}
    // The entire lower-left corner and tail occupy one slice. The middle strips
    // stretch across the interior while the circular end caps keep their proportions.
    private static final int[] SLICE_X = {0, 15, 28, 40};
    private static final int[] SLICE_Y = {0, 10, 12, 22};
    private void bubble(class_332 g, int width, int height) {
        int outerW = width + 5, outerH = height + 3;
        for (int col = 0; col < 3; col++) {
            int u = SLICE_X[col], sw = SLICE_X[col + 1] - u;
            int x = col == 2 ? outerW - sw : u;
            int w = col == 1 ? outerW - 27 : sw;
            for (int row = 0; row < 3; row++) {
                int v = SLICE_Y[row], sh = SLICE_Y[row + 1] - v;
                int y = row == 2 ? outerH - sh : v;
                int h = row == 1 ? outerH - 20 : sh;
                artwork.draw(g, x - 4, y - height - 1, w, h, u, v + 82, sw, sh);
            }
        }
    }
    @Override public void method_25394(class_332 g,int mx,int my,float delta){
        boolean was=blend();try{drawHandset(g);}finally{restore(was);}
        drawBanner(g);
    }
    private static String clock(long ticks){
        int minutes=(int)(Math.floorMod(ticks+6000L,24000L)*1440/24000);
        return (minutes/60)+":"+(minutes%60<10?"0":"")+(minutes%60);
    }
    private static void boldCentered(class_332 g,class_327 font,String s,int x,int y,float scale){
        var styled=label(s).method_27692(class_124.field_1067);
        var m=g.method_51448();m.method_22903();m.method_46416(x-font.method_27525(styled)*scale*.5f,y,0);
        m.method_22905(scale,scale,1);g.method_51439(font,styled,0,0,INK,false);m.method_22909();
    }
    private void avatar(class_332 g,int x,int y,int size){
        artwork.draw(g,x,y,size,size,58,4,28,28);

    }
    private void drawHandset(class_332 g){
        int sw=g.method_51421(),sh=g.method_51443();
        scale=Math.min(1.48f,Math.min((sh-14f)/H,(sw*.42f)/W));
        double physicalScale = scale * field_22787.method_22683().method_4495();
        artwork = DENSITIES[0];
        for (Artwork level : DENSITIES) {
            if (Math.abs(level.density - physicalScale) < Math.abs(artwork.density - physicalScale)) artwork = level;
        }
        long now=System.nanoTime();double reveal=ease((now-opened)/320_000_000.0);
        left=sw-W*scale-6+(float)((1-reveal)*W*scale);
        top=sh-H*scale-4+(float)((1-reveal)*12);
        var m=g.method_51448();m.method_22903();m.method_46416(left,top,0);m.method_22905(scale,scale,1);
        image(g,FRAME,0,0,W,H,480,966);
        long day=field_22787.field_1687==null?0:field_22787.field_1687.method_8532();
        boldCentered(g,field_22793,clock(day),31,14,.90f);
        int count=StrangerPhone.count(field_22787);
        if(thread)drawThread(g,count,now,day);else drawList(g,count);
        m.method_22909();
    }
    private void drawList(class_332 g,int count){
        text(g,field_22793,"Messages",15,39,1.65f,INK);
        g.method_25294(14,65,147,66,0xff2b2b30);
        if(count==0){centered(g,field_22793,"No messages yet",80,96,.86f,MUTED);return;}
        avatar(g,15,76,23);
        text(g,field_22793,StrangerPhone.CONTACT,44,74,1.05f,INK);
        var preview=field_22793.method_1728(label(StrangerPhone.TEXTS[count-1]),96);
        if(!preview.isEmpty())g.method_51430(field_22793,preview.get(0),44,87,MUTED,false);
        g.method_25294(43,105,147,106,0xff2b2b30);
    }
    private void drawThread(class_332 g,int count,long now,long day){
        artwork.draw(g,8,24,144,49,0,0,144,49);
        artwork.draw(g,9,285,142,21,0,53,142,21);
        long first=StrangerPhone.firstTime(field_22787);
        if(first>=0){
            String date=first/24000==day/24000?"Today":"Day "+(first/24000+1);
            centered(g,field_22793,date+" at "+clock(first),80,84,.81f,MUTED);
        }
        if(count==0){centered(g,field_22793,"No messages yet",80,126,.83f,MUTED);return;}
        for(int i=0;i<count;i++)if(entered[i]==0)
            entered[i]=now+(enteringHistory?65_000_000L*i:0);
        enteringHistory=false;
        int y=101;
        for(int i=0;i<count;i++){
            var lines=field_22793.method_1728(label(StrangerPhone.TEXTS[i]),105);
            int width=20;for(var line:lines)width=Math.max(width,field_22793.method_30880(line)+15);
            int h=lines.size()*11+8;
            double t=bubbleProgress(i,now);
            if(t>0){
                var m=g.method_51448();m.method_22903();
                m.method_46416(17+(float)((t-1)*11),y+h+(float)((1-t)*7),0);
                float zoom=.83f+.17f*(float)t;m.method_22905(zoom,zoom,1);
                bubble(g,width,h);
                int row=-h+4;for(var line:lines){g.method_51430(field_22793,line,8,row,INK,false);row+=11;}
                m.method_22909();
            }
            y+=h+5;
        }
    }
    void received(int message,long time){
        if(thread&&entered[message]==0)entered[message]=time;
    }
    // Analytic damped spring, sampled by the render clock independently for each text.
    double bubbleProgress(int message,long now){
        double t=(now-entered[message])*1e-9;
        if(t<=0)return 0;if(t>=1.05)return 1;
        return 1-Math.exp(-7.8*t)*(Math.cos(16*t)+(7.8/16)*Math.sin(16*t));
    }
    @Override public boolean method_25402(double mx,double my,int button){
        if(button!=0)return false;double x=(mx-left)/scale,y=(my-top)/scale;
        if(x>=49&&x<=111&&y>=306&&y<=319){method_25419();return true;}
        if(thread&&x>=10&&x<=34&&y>=27&&y<=53){thread=false;return true;}
        if(!thread&&x>=10&&x<=149&&y>=66&&y<=108&&StrangerPhone.count(field_22787)>0){thread=true;return true;}
        return false;
    }
    public static void drawBanner(class_332 g){
        var c=class_310.method_1551();int i=StrangerPhone.bannerMessage;
        if(i<0||i>=StrangerPhone.COUNT||c.field_1690.field_1842)return;
        double seconds=(System.nanoTime()-StrangerPhone.bannerStart)*1e-9;
        if(seconds>=4.5)return;
        double show=ease(seconds/.24)*ease((4.5-seconds)/.25);
        int sw=g.method_51421();float s=Math.min(1f,(sw-12f)/202);
        float x=sw-202*s-5+(float)((1-show)*(202*s+7));
        int occupied=((PhoneToastSlots)c.method_1566()).pl$occupiedToastSlots().length();
        float y=Math.min(4+32*occupied,Math.max(4,g.method_51443()-54*s));
        boolean was=blend();
        var m=g.method_51448();m.method_22903();m.method_46416(x,y,0);m.method_22905(s,s,1);
        try{
        image(g,BANNER,0,0,202,52,606,156);
        var f=c.field_1772;text(g,f,"MESSAGES",24,8,.70f,BANNER_MUTED);
        text(g,f,"now",178,8,.70f,BANNER_MUTED);
        g.method_51439(f,label(StrangerPhone.CONTACT).method_27692(class_124.field_1067),10,20,BANNER_INK,false);
        text(g,f,StrangerPhone.TEXTS[i],10,32,.95f,BANNER_INK);
        }finally{m.method_22909();restore(was);}
    }
}
