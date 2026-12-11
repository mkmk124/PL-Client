package pi.terrainrestore;

import net.minecraft.*;
import com.mojang.blaze3d.systems.RenderSystem;

public final class DiscordWallpaper {
    private static final class_2960 MARK=class_2960.method_60654("pi_terrainrestore:textures/gui/discord_drift.png");
    private static final long EPOCH=System.nanoTime();
    private static double wrap(double v) {return v-Math.floor(v);}

    public static void draw(class_332 ctx) {
        int w=ctx.method_51421(), h=ctx.method_51443();
        int count=Math.max(26,Math.min(54,(int)((long)w*h/6000)));
        double time=(System.nanoTime()-EPOCH)*1e-9;
        var matrices=ctx.method_51448();
        MenuMotion.fixedBegin(ctx);
        try {
            int middle=h*45/100;
            ctx.method_25296(0,0,w,middle,0xff25223e,0xff403958);
            ctx.method_25296(0,middle,w,h,0xff403958,0xff1e1d32);
            ctx.method_51452();
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            for(int i=0;i<count;i++) {
                int band=i%3, size=17+band*10+i*7%16, height=Math.round(size*390f/512);
                double seedX=wrap(.107+i*.61803398875),seedY=wrap(.31+i*.41421356237);
                double speed=3+band*2.7+(i%5)*.48;
                boolean across=i%4==0;
                double x=across?wrap(seedX+time*speed/(w+size+20))*(w+size+20)-size-10:
                        seedX*(w+size)-size*.5+7*Math.sin(time*.15+i);
                double y=across?seedY*(h+height)-height*.5+6*Math.sin(time*.13+i):
                        wrap(seedY-time*speed/(h+height+20))*(h+height+20)-height-10;
                matrices.method_22903();
                try {
                    matrices.method_22904(x,y,0);
                    ctx.method_51422(.83f,.83f,1,.065f+band*.025f);
                    ctx.method_25293(MARK,0,0,size,height,0,0,512,390,512,390);
                } finally {matrices.method_22909();}
            }
            ctx.method_51452();
        } finally {ctx.method_51422(1,1,1,1);MenuMotion.fixedEnd(ctx);}
    }
}