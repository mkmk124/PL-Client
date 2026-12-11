package pi.terrainrestore;
import net.minecraft.*;
import java.util.Locale;
import java.util.Properties;
import java.nio.file.*;
/** Composes activity from live client state, without sending coordinates or server identity. */
public final class RichActivity {
 public record Snapshot(String details,String state){}
 private static boolean loaded,enabled=true;
 private static final long started=System.currentTimeMillis()/1000;
 private static Snapshot preview=new Snapshot("Main menu","Minecraft Java 1.21.1");
 public static long started(){return started;}
 private static Path file(){return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("pi-rich-presence.properties");}
 public static boolean enabled(){
  if(!loaded){loaded=true;try{Properties p=new Properties();if(Files.exists(file()))try(var in=Files.newInputStream(file())){p.load(in);}enabled=Boolean.parseBoolean(p.getProperty("enabled","true"));}catch(Exception ignored){}}
  return enabled;
 }
 public static void toggle(){
  enabled=!enabled();
  try{Properties p=new Properties();p.setProperty("enabled",Boolean.toString(enabled));try(var out=Files.newOutputStream(file())){p.store(out,"PI Client rich presence - biome, weather and activity");}}catch(Exception e){System.out.println("[PI Rich Presence] setting could not be saved");}
 }
 public static Snapshot preview(){return preview;}
 private static String title(String s){
  StringBuilder b=new StringBuilder();for(String part:s.replace('/','_').replace('-','_').split("_")){
   if(part.isEmpty())continue;if(b.length()>0)b.append(' ');b.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
  }return b.toString();
 }
 public static String limit(String s){
  // Discord text field budget, preserve complete Unicode code points.
  StringBuilder b=new StringBuilder();int bytes=0;
  for(int i=0;i<s.length();){int cp=s.codePointAt(i);String part=new String(Character.toChars(cp));int n=part.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;if(bytes+n>128)break;b.append(part);bytes+=n;i+=Character.charCount(cp);}
  return b.toString();
 }
 public static Snapshot sample(class_310 c){
  if(c==null)return preview;
  if(c.field_1687==null||c.field_1724==null||c.field_1761==null)return preview=new Snapshot("Main menu","Minecraft Java 1.21.1");
  var world=c.field_1687;var player=c.field_1724;var screen=c.field_1755;
  if(WorldHome.retained(c))return preview=new Snapshot("Main menu - world ready","Singleplayer | Ready to resume");
  var pos=player.method_24515();
  var holder=world.method_23753(pos);
  String biome=holder.method_40230().map(k->title(k.method_29177().method_12832())).orElse("Unknown biome");
  String dim=world.method_27983().method_29177().method_12832();
  boolean overworld=dim.equals("overworld");
  String dimension=dim.equals("the_nether")?"Nether":dim.equals("the_end")?"The End":title(dim);
  String mode=title(c.field_1761.method_2920().method_8381());
  String action=screen instanceof class_481?"Browsing creative inventory":screen instanceof class_490?"Managing inventory":screen instanceof class_465?"Using a container":screen instanceof class_433?"Paused":screen!=null?"In a menu":player.method_5799()?"In water":"Exploring";
  String weather="";
  if(overworld){
   boolean wet=world.method_8430(1)>.2f;
   var precipitation=holder.comp_349().method_48162(pos);
   if(!wet)weather="Clear weather";
   else if(precipitation==class_1959.class_1963.field_9383)weather="Snowing";
   else if(precipitation==class_1959.class_1963.field_9382)weather=world.method_8478(1)>.5f?"Thunderstorm":"Raining";
   else weather="Dry biome";
   long tod=Math.floorMod(world.method_8532(),24000L);
   weather+=" | "+(tod<1000?"Dawn":tod<12000?"Day":tod<14000?"Dusk":tod<23000?"Night":"Dawn");
  }
  String kind=c.method_1496()?"Singleplayer":"Multiplayer";
  String details=action+" - "+biome;
  String state=mode+" | "+kind+" | "+dimension+(weather.isEmpty()?"":" | "+weather);
  return preview=new Snapshot(limit(details),limit(state));
 }
}
