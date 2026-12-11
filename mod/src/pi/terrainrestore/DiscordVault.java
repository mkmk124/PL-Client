package pi.terrainrestore;
import com.sun.jna.platform.win32.Crypt32Util;
import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import net.fabricmc.loader.api.FabricLoader;
/** Stores only scoped OAuth refresh credentials, protected for the current Windows user. */
final class DiscordVault {
 private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("pi-discord-session.dpapi");
 record Session(String clientId,String refresh,boolean presence,boolean communication){}
 static boolean exists(){return Files.isRegularFile(FILE,LinkOption.NOFOLLOW_LINKS);}
 static void save(String clientId,String refresh,boolean presence,boolean communication)throws Exception{
  JsonObject o=new JsonObject();o.addProperty("clientId",clientId);o.addProperty("refresh",refresh);o.addProperty("presence",presence);o.addProperty("communication",communication);
  byte[] plain=o.toString().getBytes(StandardCharsets.UTF_8),cipher;
  try{cipher=Crypt32Util.cryptProtectData(plain);}finally{Arrays.fill(plain,(byte)0);}
  Files.createDirectories(FILE.getParent());
  Path tmp=Files.createTempFile(FILE.getParent(),"pi-discord-",".tmp");
  try{Files.write(tmp,cipher);try{Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);Arrays.fill(cipher,(byte)0);}
 }
 static Session load()throws Exception{
  if(!exists()||Files.size(FILE)>65536)throw new java.io.IOException("No valid saved session");
  byte[] plain=Crypt32Util.cryptUnprotectData(Files.readAllBytes(FILE));
  try{JsonObject o=JsonParser.parseString(new String(plain,StandardCharsets.UTF_8)).getAsJsonObject();String id=o.get("clientId").getAsString(),token=o.get("refresh").getAsString();if(!id.matches("[0-9]{17,20}")||token.isBlank())throw new java.io.IOException("Invalid saved session");return new Session(id,token,o.has("presence")&&o.get("presence").getAsBoolean(),o.has("communication")&&o.get("communication").getAsBoolean());}finally{Arrays.fill(plain,(byte)0);}
 }
 static void clear()throws Exception{Files.deleteIfExists(FILE);}
}
