package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
import java.nio.file.*;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.io.*;
import java.util.concurrent.*;
/** Client-local favourites, bounded avatar cache and event feed. */
public final class SocialExtras {
 public record Event(String title,String detail,int color,long time,ProfileAchievements.Award award){public Event(String title,String detail,int color,long time){this(title,detail,color,time,null);}}
 private record Avatar(class_2960 texture,int width,int height,String hash){}
 private static final LinkedHashMap<Long,Avatar> avatars=new LinkedHashMap<>(32,.75f,true);
 private static final Set<Long> fetching=new HashSet<>();
 private static final Map<Long,Long> retry=new HashMap<>();
 private static final ExecutorService worker=Executors.newFixedThreadPool(2,r->{Thread t=new Thread(r,"PI Friend Avatars");t.setDaemon(true);return t;});
 private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NEVER).build();
 private static final Set<Long> fav=new HashSet<>();
 private static final Map<Long,Boolean> online=new HashMap<>();
 private static final ArrayDeque<Event> history=new ArrayDeque<>();
 private static String account="";
 private static int generation;
 private static boolean notifications=true,baseline;

 private static long lastHealth,lastGear,lastTick;
 private static Object world;
 private static float health;
 private static boolean wet,sleep,lowHealth,lowAir,lowGear;
 private static String dimension="";
 private static Set<java.util.UUID> players=new HashSet<>();
 private static Path file(){return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("pi-social-preferences.properties");}
 private static void sync(){
  var p=DiscordProfile.profile();String id=p==null?"":p.id();
  if(id.equals(account))return;
  account=id;generation++;clearTextures();fav.clear();online.clear();baseline=false;notifications=true;history.clear();
  if(id.isEmpty())return;
  try{Properties prop=new Properties();if(Files.isRegularFile(file()))try(var in=Files.newInputStream(file())){prop.load(in);}
   notifications=Boolean.parseBoolean(prop.getProperty(id+".notifications","true"));
   for(String s:prop.getProperty(id+".favorites","").split(","))if(s.matches("[0-9]{17,20}"))fav.add(Long.parseUnsignedLong(s));
  }catch(Exception ignored){}
 }
 private static void save(){
  if(account.isEmpty())return;
  try{Properties prop=new Properties();if(Files.isRegularFile(file()))try(var in=Files.newInputStream(file())){prop.load(in);}
   prop.setProperty(account+".favorites",String.join(",",fav.stream().map(Long::toUnsignedString).toList()));
   prop.setProperty(account+".notifications",Boolean.toString(notifications));
   try(var out=Files.newOutputStream(file())){prop.store(out,"PI local social settings");}
  }catch(Exception ignored){}
 }
 public static boolean favorite(long id){sync();return fav.contains(id);}
 public static void toggleFavorite(long id){sync();if(!fav.remove(id)){fav.add(id);ProfileAchievements.award("favorite");ProfileAchievements.favorites(fav.size());}save();}
 public static boolean notifications(){sync();return notifications;}
 public static void toggleNotifications(){sync();notifications=!notifications;if(!notifications){NotificationStack.clear();ProfileAchievements.award("quiet");}else ProfileAchievements.award("alerts_back");save();}
 public static List<Event> events(){return List.copyOf(history);}
 private static boolean isOnline(int s){return s==0||s==3||s==4||s==6;}
 public static void friends(List<DiscordPresence.Friend> list){
  sync();Set<Long> present=new HashSet<>();ProfileAchievements.favorites(fav.size());
  for(var f:list){present.add(f.id());boolean on=isOnline(f.status());Boolean prev=online.put(f.id(),on);
   if(baseline&&fav.contains(f.id())&&Boolean.FALSE.equals(prev)&&on){post(f.name()+" is online","Favourite friend",0xFF53D998);ProfileAchievements.award("friend_online");}
  }
  online.keySet().retainAll(present);baseline=true;
 }
 public static void disconnected(){baseline=false;online.clear();}
 public static void post(String title,String detail,int color){post(title,detail,color,null);}
 public static void post(String title,String detail,int color,ProfileAchievements.Award award){
  sync();if(account.isEmpty())return;
  Event e=new Event(title,detail,color,System.nanoTime(),award);history.addFirst(e);while(history.size()>32)history.removeLast();
  NotificationStack.event(title,detail,color,award);
 }
 public static void tick(class_310 c){
  sync();if(account.isEmpty())return;
  long now=System.nanoTime();
  if(!fav.isEmpty()&&notifications)DiscordPresence.requestFriends();
  if(now-lastTick<100_000_000L)return;lastTick=now;
  var p=c.field_1724;var w=c.field_1687;
  if(w==null||p==null){world=null;players.clear();return;}
  if(world!=w){boolean changed=world!=null;world=w;health=p.method_6032();wet=p.method_5799();sleep=p.method_6113();lowHealth=false;lowAir=false;lowGear=false;players.clear();if(c.method_1562()!=null)players.addAll(c.method_1562().method_31363());
   String next=w.method_27983().method_29177().method_12832();if(changed&&!next.equals(dimension))post(next.equals("the_nether")?"Entered the Nether":next.equals("the_end")?"Entered the End":"Entered a new dimension","Minecraft",0xFFF2A66C);dimension=next;return;}
  if(WorldHome.retained(c))return;
  float hp=p.method_6032();
  if(hp<health-.1f&&now-lastHealth>2_000_000_000L){lastHealth=now;post("Damage taken",String.format(Locale.ROOT,"%.1f hearts remaining",hp/2),0xFFF17E83);}
  health=hp;
  boolean low=hp>0&&hp<=Math.min(6,p.method_6063()*.3f)&&!p.method_7337();
  if(low&&!lowHealth)post("Low health","Find a safe place",0xFFF17E83);lowHealth=low;
  // Oxygen is now a live HUD state, not a queued snapshot notification.
  boolean bed=p.method_6113();if(bed&&!sleep)post("Sleeping","Sweet dreams",0xFFB4B8F4);sleep=bed;
  var item=p.method_6047();boolean gear=item.method_7936()>0&&(item.method_7936()-item.method_7919())<=Math.max(3,item.method_7936()/10);
  if(gear&&!lowGear&&now-lastGear>20_000_000_000L){lastGear=now;post("Equipment wearing out","Repair or replace your held item",0xFFF4C26C);}lowGear=gear;
  if(c.method_1562()!=null){var current=new HashSet<>(c.method_1562().method_31363());if(!players.isEmpty())for(var id:current)if(!players.contains(id)&&!id.equals(p.method_5667())){var info=c.method_1562().method_2871(id);if(info!=null)post(info.method_2966().getName()+" joined","Minecraft session",0xFF53D998);}players=current;}
 }
 public static void avatar(class_332 ctx,DiscordPresence.Friend f,int x,int y,int size){
  sync();Avatar a=avatars.get(f.id());
  if(a!=null&&a.hash.equals(f.avatar())){ctx.method_25293(a.texture,x,y,size,size,0f,0f,a.width,a.height,a.width,a.height);return;}
  ProfileIsland.defaultAvatar(ctx,x,y,size);
  if(a!=null){class_310.method_1551().method_1531().method_4615(a.texture);avatars.remove(f.id());}
  long now=System.nanoTime();if(fetching.size()>=8||fetching.contains(f.id())||now<retry.getOrDefault(f.id(),0L))return;
  String hash=f.avatar();if(!hash.matches("(a_)?[a-fA-F0-9]{32}"))return;
  fetching.add(f.id());int gen=generation;long id=f.id();
  worker.execute(()->{
   byte[] png=null;
   try{var response=HTTP.send(HttpRequest.newBuilder(URI.create("https://cdn.discordapp.com/avatars/"+Long.toUnsignedString(id)+"/"+hash+".png?size=64")).timeout(Duration.ofSeconds(8)).GET().build(),HttpResponse.BodyHandlers.ofInputStream());
    try(var in=response.body()){if(response.statusCode()==200){byte[] b=in.readNBytes(131073);if(b.length<=131072)png=b;}}
   }catch(Exception ignored){}
   byte[] bytes=png;var c=class_310.method_1551();c.execute(()->{
    if(gen!=generation)return;fetching.remove(id);retry.put(id,System.nanoTime()+60_000_000_000L);
    if(bytes==null||bytes.length<24)return;
    try{var header=java.nio.ByteBuffer.wrap(bytes);if(header.getLong()!=0x89504E470D0A1A0AL)return;int aw=header.getInt(16),ah=header.getInt(20);if(aw<1||ah<1||aw>128||ah>128)return;
     var im=class_1011.method_4309(new ByteArrayInputStream(bytes));
     for(int yy=0;yy<ah;yy++)for(int xx=0;xx<aw;xx++){double dx=(xx+.5)/aw-.5,dy=(yy+.5)/ah-.5;if(dx*dx+dy*dy>.25)im.method_4305(xx,yy,0);}
     var tex=c.method_1531().method_4617("pi_friend_avatar",new class_1043(im));
     avatars.put(id,new Avatar(tex,aw,ah,hash));while(avatars.size()>32){var it=avatars.entrySet().iterator();c.method_1531().method_4615(it.next().getValue().texture);it.remove();}
    }catch(Exception|OutOfMemoryError ignored){}
   });
  });
 }
 private static void clearTextures(){var c=class_310.method_1551();for(var a:avatars.values())c.method_1531().method_4615(a.texture);avatars.clear();fetching.clear();retry.clear();}
 public static void close(){generation++;clearTextures();worker.shutdownNow();}
}
