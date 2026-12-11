package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
import java.nio.file.*;
/** Local per-account achievements, independent of Discord's official badges. */
public final class ProfileAchievements {
 public record Award(String id,String title,String description,String item){
  public void draw(class_332 ctx,int x,int y){
   var stack=icons.computeIfAbsent(item,key->new class_1799(class_7923.field_41178.method_10223(class_2960.method_60654("minecraft:"+key))));
   int accent=ICON_COLORS[Math.floorMod(id.hashCode(),ICON_COLORS.length)];
   DiscordProfile.rounded(ctx,x-1,y-1,18,18,4,0x99000000|accent);
   DiscordProfile.rounded(ctx,x,y,16,16,3,0xFF202736);
   ctx.method_51427(stack,x,y);
  }
 }
 private static final int[] ICON_COLORS={0x77C7FF,0xBB91FF,0x5DDBB4,0xFFA36C,0xF98FA9,0xEDCB61,0x68D8DC};
 private static final Map<String,class_1799> icons=new HashMap<>();
 public static final List<Award> ALL=List.of(
  new Award("linked","Connected","Link your Discord account","chain"),
  new Award("live","Live Connection","Connect to Discord Social SDK","redstone_torch"),
  new Award("open","Hello, Island","Expand the Discord island","spyglass"),
  new Award("dock","Hide and Seek","Tuck the island away","ender_pearl"),
  new Award("friends","Social Butterfly","Load your friends list","sunflower"),
  new Award("favorite","Close Friends","Favourite a friend","golden_apple"),
  new Award("search","Detective","Search your friends","compass"),
  new Award("filter","Who's Around?","Use the online-only filter","hopper"),
  new Award("status","Mood Setter","Successfully change availability","firework_star"),
  new Award("presence","Now Playing","Publish Rich Presence","jukebox"),
  new Award("request","Making Connections","Successfully send a friend request","paper"),
  new Award("accept","Welcome Aboard","Accept a friend request","emerald"),
  new Award("activity","In the Loop","Open the Activity tab","writable_book"),
  new Award("quiet","Peace and Quiet","Disable island notifications","white_wool"),
  new Award("resume","Back in a Flash","Resume a retained world","recovery_compass"),
  new Award("debug","Under the Hood","Open the debug HUD with the island","comparator"),
  new Award("dive","Deep Dive","See the live oxygen indicator","nautilus_shell"),
  new Award("nether","Into the Nether","Enter the Nether with Discord linked","crying_obsidian"),
  new Award("end","The Other Side","Enter the End with Discord linked","dragon_breath"),
  new Award("sleep","Sweet Dreams","Sleep in a Minecraft world","red_bed"),
  new Award("collector","Collector","Unlock 10 PI achievements","gold_ingot"),
  new Award("undock","Welcome Back","Restore the docked island","ender_eye"),
  new Award("gallery","Trophy Room","Open the profile achievement collection","glow_item_frame"),
  new Award("friends_tab","Friendly Face","Open the Friends tab","poppy"),
  new Award("status_tab","Set the Mood","Open the Status tab","repeater"),
  new Award("account_tab","Identity Check","Open the Account tab","name_tag"),
  new Award("typed_search","Needle in a Haystack","Type a real friend search","ink_sac"),
  new Award("online_filter","Available Now","Enable the online-only friend filter","glow_berries"),
  new Award("browse_friends","Next Page","Browse another page of friends","chiseled_bookshelf"),
  new Award("alerts_back","Stay Tuned","Turn notifications back on","bell"),
  new Award("presence_off","Incognito","Switch Rich Presence off","black_candle"),
  new Award("presence_on","Broadcasting Again","Turn Rich Presence back on","music_disc_cat"),
  new Award("mood_online","Ready to Play","Successfully set Online","lime_dye"),
  new Award("mood_idle","Away for a While","Successfully set Idle","yellow_dye"),
  new Award("mood_dnd","Focus Mode","Successfully set Do Not Disturb","red_dye"),
  new Award("mood_hidden","Out of Sight","Successfully set Invisible","gray_dye"),
  new Award("all_moods","Four Seasons","Successfully use all four statuses","prismarine_crystals"),
  new Award("favorites_three","Inner Circle","Have 3 current favourite friends","golden_carrot"),
  new Award("favorites_five","The Inner Five","Have 5 current favourite friends","gilded_blackstone"),
  new Award("friends_five","Small Circle","Have 5 Discord friends","emerald_block"),
  new Award("friends_ten","Growing Network","Have 10 Discord friends","totem_of_undying"),
  new Award("friend_online","Just in Time","Receive a favourite-friend online event","glowstone_dust"),
  new Award("resume_five","Quick Return","Resume a retained world 5 times","firework_rocket"),
  new Award("resume_twenty","Seamless Regular","Resume a retained world 20 times","elytra"),
  new Award("island_ten","Island Regular","Expand the island 10 times","amethyst_shard"),
  new Award("play_ten","Getting Comfortable","Play 10 minutes with Discord linked","clock"),
  new Award("play_hour","At Home","Play 1 hour with Discord linked","copper_bulb"),
  new Award("days_three","Familiar Face","Play on 3 different local dates","daylight_detector"),
  new Award("collect_25","Dedicated Collector","Unlock 25 other PI achievements","diamond"),
  new Award("collect_40","Master Collector","Unlock 40 other PI achievements","nether_star"),
  new Award("dm_settings","Inbox Settings","Open direct-message settings","lectern"),
  new Award("dm_connected","Inbox Connected","Authorize and connect Discord messaging","lightning_rod"),
  new Award("dm_first","You've Got Mail","Receive your first direct message","feather"),
  new Award("dm_five","Inbox Regular","Receive 5 direct messages with alerts enabled","book"),
  new Award("dm_favorite","A Familiar Name","Receive a direct message from a favourite friend","heart_of_the_sea"),
  new Award("dm_preview","At a Glance","Enable optional message previews","tinted_glass"),
  new Award("dm_private","For Your Eyes Only","Turn message previews off","ender_chest"),
  new Award("dm_sent","Return to Sender","Successfully send a Discord message","spectral_arrow"),
  new Award("koto_peek","Peekaboo","Find Koto_VA hiding in Options","rabbit_foot"),
  new Award("ohsaynt","Mic Check","Start ohsaynt\u2019s scene in Video Settings","goat_horn"),
  new Award("deku_handoff","Your Line, Deku","Stay until Deku takes over from ohsaynt","green_candle"),
  new Award("raise_duo","Give Us a Raise","Play Mordecai and Rigby\u2019s scene in Discord settings","diamond_axe"),
  new Award("office_entry","Night Shift","Enter the office through Music & Sounds","music_disc_13"),
  new Award("office_honk","If You Know, You Know","Find the little joke on the office wall","pufferfish"),
  new Award("office_bonnie","Wrong Door","Stay for Bonnie\u2019s jumpscare","purple_shulker_box"),
  new Award("groundskeepers","Quiet at Last","Defeat both singing groundskeepers in your world","music_disc_chirp")
 );
 private static final Set<String> earned=new HashSet<>();
 private static String account="";
 private static long resumes,opens,playSeconds,lastPlay,lastFlush,dmCount;
 public static void receivedDm(boolean favorite){sync();if(account.isEmpty())return;dmCount++;save();award("dm_first");if(dmCount>=5)award("dm_five");if(favorite)award("dm_favorite");}
 private static int moods;
 private static final Set<String> dates=new HashSet<>();
 private static long number(Properties p,String key){try{return Math.max(0,Long.parseLong(p.getProperty(key,"0")));}catch(Exception e){return 0;}}
 public static void flush(){sync();if(!account.isEmpty())save();}
 public static void opened(){sync();if(account.isEmpty())return;opens++;save();award("open");if(opens>=10)award("island_ten");}
 public static void resumed(){sync();if(account.isEmpty())return;resumes++;save();award("resume");if(resumes>=5)award("resume_five");if(resumes>=20)award("resume_twenty");}
 public static void mood(int n){
  sync();if(account.isEmpty())return;
  String id=switch(n){case 0->"mood_online";case 3->"mood_idle";case 4->"mood_dnd";case 5->"mood_hidden";default->"";};
  if(id.isEmpty())return;award("status");moods|=1<<n;save();award(id);if((moods&57)==57)award("all_moods");
 }
 public static void favorites(int n){if(n>=3)award("favorites_three");if(n>=5)award("favorites_five");}
 private static void collections(){
  if(earned.size()>=10)award("collector");
  if(earned.stream().filter(s->!s.equals("collect_25")).count()>=25)award("collect_25");
  if(earned.stream().filter(s->!s.equals("collect_40")).count()>=40)award("collect_40");
 }
 private static Path file(){return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("pi-profile-achievements.properties");}
 private static void sync(){
  var p=DiscordProfile.profile();String id=p==null?"":p.id();
  if(id.equals(account))return;if(!account.isEmpty())save();account=id;earned.clear();resumes=opens=playSeconds=lastPlay=lastFlush=dmCount=0;moods=0;dates.clear();if(id.isEmpty())return;
  try{Properties props=new Properties();if(Files.isRegularFile(file()))try(var in=Files.newInputStream(file())){props.load(in);}
      earned.addAll(Arrays.asList(props.getProperty(id,"").split(",")));earned.remove("");
   dmCount=number(props,id+".dmCount");resumes=number(props,id+".resumes");opens=number(props,id+".opens");playSeconds=number(props,id+".playSeconds");moods=(int)number(props,id+".moods");
   for(String date:props.getProperty(id+".dates","").split(","))if(date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))dates.add(date);
   if(earned.remove("gold"))save();
  }catch(Exception ignored){}
 }
 private static void save(){
  try{Properties props=new Properties();if(Files.isRegularFile(file()))try(var in=Files.newInputStream(file())){props.load(in);}
   props.setProperty(account,String.join(",",earned));props.setProperty(account+".dmCount",Long.toString(dmCount));props.setProperty(account+".resumes",Long.toString(resumes));props.setProperty(account+".opens",Long.toString(opens));props.setProperty(account+".playSeconds",Long.toString(playSeconds));props.setProperty(account+".moods",Integer.toString(moods));props.setProperty(account+".dates",String.join(",",dates));Path tmp=Files.createTempFile(file().getParent(),"pi-achievements-",".tmp");
   try{try(var out=Files.newOutputStream(tmp)){props.store(out,"PI profile achievements (local only)");}
    try{Files.move(tmp,file(),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file(),StandardCopyOption.REPLACE_EXISTING);}
   }finally{Files.deleteIfExists(tmp);}
  }catch(Exception ignored){}
 }
 public static void award(String id){
  sync();if(account.isEmpty()||earned.contains(id))return;
  for(var a:ALL)if(a.id.equals(id)){earned.add(id);save();SocialExtras.post("Achievement unlocked",a.title,0xFFFFCF65,a);collections();return;}
 }
 public static boolean has(String id){sync();return earned.contains(id);}
 public static int count(){sync();return (int)ALL.stream().filter(a->earned.contains(a.id)).count();}
 public static void tick(class_310 c){
  if(DiscordProfile.profile()==null){sync();return;}
  award("linked");if(DiscordPresence.ready())award("live");if(DiscordPresence.friendsLoaded()){
   award("friends");long n=DiscordPresence.friends().stream().filter(f->!f.gameOnly()).count();if(n>=5)award("friends_five");if(n>=10)award("friends_ten");
  }
  collections();
  long now=System.nanoTime();
  boolean playing=c.field_1724!=null&&c.field_1687!=null&&c.field_1755==null&&!WorldHome.retained(c)&&c.field_1724.method_6032()>0;
  if(!playing)lastPlay=0;
  else{
   if(lastPlay==0)lastPlay=now;
   else if(now-lastPlay>=1_000_000_000L){long seconds=Math.min(2,(now-lastPlay)/1_000_000_000L);playSeconds+=seconds;lastPlay+=seconds*1_000_000_000L;if(now-lastPlay>2_000_000_000L)lastPlay=now;
    if(dates.size()<3650&&dates.add(java.time.LocalDate.now().toString()))save();
    if(playSeconds>=600)award("play_ten");if(playSeconds>=3600)award("play_hour");if(dates.size()>=3)award("days_three");
    if(now-lastFlush>=60_000_000_000L){lastFlush=now;save();}
   }
  }
  if(c.field_1724!=null&&c.field_1687!=null&&!WorldHome.retained(c)){
   if(c.field_1724.method_6113())award("sleep");
   String dim=c.field_1687.method_27983().method_29177().method_12832();
   if(dim.equals("the_nether"))award("nether");if(dim.equals("the_end"))award("end");
  }
 }
}
