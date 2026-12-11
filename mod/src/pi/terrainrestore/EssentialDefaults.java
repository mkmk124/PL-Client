package pi.terrainrestore;

import java.io.IOException;
import java.nio.file.*;
import java.util.regex.*;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Essential can draw its controls through Minecraft's themed button sprites. */
public final class EssentialDefaults implements PreLaunchEntrypoint {
    @Override public void onPreLaunch() {
        var loader=FabricLoader.getInstance();
        if(loader.getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT || !(loader.isModLoaded("essential-container") || loader.isModLoaded("essential"))) return;
        Path config=loader.getGameDir().resolve("essential/config.toml");
        Path tmp=null;
        try {
            Files.createDirectories(config.getParent());
            String old=Files.exists(config)?Files.readString(config):"";
            String nl=old.contains("\r\n")?"\r\n":"\n";
            Matcher section=Pattern.compile("(?m)^[ \\t]*\\[general\\.experience\\][ \\t]*\\r?$").matcher(old);
            String next;
            if(section.find()){
                int pos=section.end();
                if(pos>0 && old.charAt(pos-1)=='\r')pos--;
                Matcher following=Pattern.compile("(?m)^[ \\t]*\\[").matcher(old);
                int end=following.find(pos)?following.start():old.length();
                if(Pattern.compile("(?m)^[ \\t]*use_vanilla_button_texture[ \\t]*=").matcher(old.substring(pos,end)).find())return;
                next=old.substring(0,pos)+nl+"use_vanilla_button_texture = true"+old.substring(pos);
            }else next=old+nl+"[general.experience]"+nl+"use_vanilla_button_texture = true"+nl+"darken_re-textured_menu_buttons = false"+nl;
            tmp=Files.createTempFile(config.getParent(),"pl-style-",".tmp");
            Files.writeString(tmp,next);
            try{Files.move(tmp,config,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,config,StandardCopyOption.REPLACE_EXISTING);}
        }catch(IOException e){System.err.println("[PL Menu] Essential style default unavailable: "+e.getClass().getSimpleName());}
        finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
    }
}