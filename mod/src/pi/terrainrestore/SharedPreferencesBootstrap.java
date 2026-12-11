package pi.terrainrestore;

import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class SharedPreferencesBootstrap implements PreLaunchEntrypoint {
    @Override public void onPreLaunch(){
        var loader=FabricLoader.getInstance();
        if(loader.getEnvironmentType()!=EnvType.CLIENT)return;
        try{
            String override=System.getProperty("plclient.preferencesDir");
            String local=System.getenv("LOCALAPPDATA");
            Path storage=override!=null ? Path.of(override)
                    : (local==null ? Path.of(System.getProperty("user.home"),".config") : Path.of(local))
                            .resolve("PL Client/shared-preferences/minecraft-1.21.1");
            var prefs=new GamePreferences(loader.getGameDir(),storage);
            prefs.open();
            prefs.start();
            System.out.println("[PL Preferences] Shared settings ready");
        }catch(Exception e){System.err.println("[PL Preferences] Startup: "+e.getClass().getSimpleName());}
    }
}
