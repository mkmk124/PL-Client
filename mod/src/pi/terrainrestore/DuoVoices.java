package pi.terrainrestore;

import java.io.IOException;
import java.util.UUID;
import net.minecraft.*;

/** One spatial voice for the pair; both jaws sample the amplitude of the same playing clip. */
public final class DuoVoices {
    private static final String DIR="pi_terrainrestore:textures/entity/groundskeepers/";
    public static final class_2960 BIRD=class_2960.method_60654(DIR+"mordecai.png"), FOX=class_2960.method_60654(DIR+"rigby.png");
    private static final class_3414 CHANT=class_3414.method_47908(class_2960.method_60654("pi_terrainrestore:groundskeeper_chant"));
    private static final byte[] LEVELS=load();
    private static byte[] load(){
        try(var in=DuoVoices.class.getResourceAsStream("/assets/pi_terrainrestore/textures/entity/groundskeepers/chant-envelope.bin")){
            if(in==null)throw new IOException("Missing chant envelope");
            return in.readAllBytes();
        }catch(IOException e){throw new ExceptionInInitializerError(e);}
    }
    private static Voice voice;
    private static class_638 world;
    private static long began;
    private static class_1297 first,second;
    private static final class Voice extends class_1101 {
        Voice(){super(CHANT,class_3419.field_15254,class_1113.method_43221());field_5442=.64f;}
        @Override public void method_16896(){
            class_1297 a=first!=null?first:second,b=second!=null?second:first;
            if(a==null){method_24876();return;}
            field_5439=(a.method_23317()+b.method_23317())*.5;
            field_5450=(a.method_23318()+b.method_23318())*.5+.52;
            field_5449=(a.method_23321()+b.method_23321())*.5;
        }
    }
    private static class_1297 find(class_638 w,int id,UUID uuid){
        if(id<0||uuid==null)return null;var e=w.method_8469(id);
        return e!=null&&uuid.equals(e.method_5667())&&e.method_5805()?e:null;
    }
    private static void stop(class_310 c){
        if(voice!=null)c.method_1483().method_4870(voice);
        voice=null;began=0;first=second=null;
    }
    static void tick(class_310 c,boolean playing,DuoEncounter.View state){
        if(world!=c.field_1687){stop(c);world=c.field_1687;}
        if(!playing||world==null||state==null||state.server()!=c.method_1576()||!state.player().equals(c.field_1724.method_5667())){stop(c);return;}
        if(state.defeated()==3){stop(c);if(DiscordProfile.profile()!=null&&!ProfileAchievements.has("groundskeepers"))ProfileAchievements.award("groundskeepers");return;}
        first=find(world,state.birdId(),state.bird());second=find(world,state.foxId(),state.fox());
        if(first==null&&second==null){stop(c);return;}
        long now=System.nanoTime();
        if(voice==null||(now-began>=LEVELS.length*20_000_000L&&!c.method_1483().method_4877(voice))){
            voice=new Voice();voice.method_16896();c.method_1483().method_4873(voice);began=now;
        }
    }
    public static boolean marked(class_1297 e,int k){
        var c=class_310.method_1551();var state=DuoEncounter.view;
        return state!=null&&e.method_37908()==c.field_1687&&state.server()==c.method_1576()&&e.method_5667().equals(k==0?state.bird():state.fox());
    }
    public static float mouth(class_1297 e){
        if(voice==null||(e!=first&&e!=second))return 0;
        double index=(System.nanoTime()-began)/20_000_000.0;int i=(int)index;
        if(i<0||i>=LEVELS.length-1)return 0;
        float a=Byte.toUnsignedInt(LEVELS[i]),b=Byte.toUnsignedInt(LEVELS[i+1]);
        return (a+(b-a)*(float)(index-i))/255f;
    }
}
