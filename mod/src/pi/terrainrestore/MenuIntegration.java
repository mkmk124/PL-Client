package pi.terrainrestore;
import net.minecraft.*;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
public final class MenuIntegration implements ModMenuApi {
 @Override public ConfigScreenFactory<?> getModConfigScreenFactory(){return ArchiveScreen::new;}
}