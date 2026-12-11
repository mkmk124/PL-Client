package pi.terrainrestore;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.client.networking.v1.*;
import java.util.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
/** Optional multiplayer discovery, routed only through a compatible host.
 * No raw Discord IDs, friends lists, usernames, avatars or tokens sent over the game connection.
 * A session-scoped fingerprint is a friend matching hint, NOT proof of Discord account ownership. */
public final class WorldPeers {
 private static final int CAP=64;
 private static final SecureRandom RANDOM=new SecureRandom();
 private static final Map<MinecraftServer,Host> hosts=new WeakHashMap<>();
 private record Peer(UUID player,String fingerprint){}
 private record Hello(boolean share,String fingerprint) implements class_8710{
  static final class_8710.class_9154<Hello> ID=new class_8710.class_9154<>(class_2960.method_60654("pi_terrainrestore:peer_hello_v1"));
  static final class_9139<class_9129,Hello> CODEC=new class_9139<>(){
   public Hello decode(class_9129 b){return new Hello(b.readBoolean(),b.method_10800(64));}
   public void encode(class_9129 b,Hello v){b.writeBoolean(v.share);b.method_10788(v.fingerprint,64);}
  };
  public class_8710.class_9154<Hello> method_56479(){return ID;}
 }
 private record Snapshot(String salt,List<Peer> peers) implements class_8710{
  static final class_8710.class_9154<Snapshot> ID=new class_8710.class_9154<>(class_2960.method_60654("pi_terrainrestore:peer_snapshot_v1"));
  static final class_9139<class_9129,Snapshot> CODEC=new class_9139<>(){
   public Snapshot decode(class_9129 b){String salt=b.method_10800(64);int n=b.method_10816();if(n<0||n>CAP)throw new IllegalArgumentException("Invalid peer count");var list=new ArrayList<Peer>(n);for(int i=0;i<n;i++)list.add(new Peer(b.method_10790(),b.method_10800(64)));return new Snapshot(salt,List.copyOf(list));}
   public void encode(class_9129 b,Snapshot s){b.method_10788(s.salt,64);b.method_10804(s.peers.size());for(var p:s.peers){b.method_10797(p.player);b.method_10788(p.fingerprint,64);}}
  };
  public class_8710.class_9154<Snapshot> method_56479(){return ID;}
 }
 private record Entry(boolean share,String fingerprint,long time){}
 private static final class Host{
  final String salt;
  final Map<UUID,Entry> players=new LinkedHashMap<>();
  Host(){byte[] b=new byte[32];RANDOM.nextBytes(b);salt=HexFormat.of().formatHex(b);}
 }
 private static Host host(MinecraftServer server){synchronized(hosts){return hosts.computeIfAbsent(server,s->new Host());}}
 private static boolean hex(String s){return s!=null&&s.length()==64&&s.matches("[0-9a-f]{64}");}
 private static void relay(MinecraftServer server,Host h){
  long now=System.nanoTime();
  h.players.entrySet().removeIf(e->now-e.getValue().time>20_000_000_000L||server.method_3760().method_14602(e.getKey())==null);
  for(var p:server.method_3760().method_14571()){
   Entry viewer=h.players.get(p.method_5667());
   if(viewer==null||!ServerPlayNetworking.canSend(p,Snapshot.ID))continue;
   var peers=new ArrayList<Peer>();
   for(var e:h.players.entrySet())peers.add(new Peer(e.getKey(),viewer.share&&e.getValue().share?e.getValue().fingerprint:""));
   ServerPlayNetworking.send(p,new Snapshot(h.salt,List.copyOf(peers)));
  }
 }
 public static void init(){
  PayloadTypeRegistry.playC2S().register(Hello.ID,Hello.CODEC);
  PayloadTypeRegistry.playS2C().register(Snapshot.ID,Snapshot.CODEC);
  ServerPlayNetworking.registerGlobalReceiver(Hello.ID,(packet,ctx)->{
   var server=ctx.server();var player=ctx.player();
   // This build hosts through the integrated server, including LAN / Essential.
   if(!(server instanceof class_1132)||!ServerPlayNetworking.canSend(player,Snapshot.ID))return;
   var h=host(server);UUID id=player.method_5667();long now=System.nanoTime();
   Entry old=h.players.get(id);
   if(old!=null&&now-old.time<750_000_000L)return;
   if(old==null&&h.players.size()>=CAP)return;
   if(!packet.fingerprint.isEmpty()&&!hex(packet.fingerprint))return;
   h.players.put(id,new Entry(packet.share,packet.share?packet.fingerprint:"",now));
   relay(server,h);
  });
  ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{
   Host h;synchronized(hosts){h=hosts.get(server);}
   if(h!=null){h.players.remove(handler.field_14140.method_5667());relay(server,h);}
  });
  ClientPlayConnectionEvents.JOIN.register((handler,sender,c)->reset());
  ClientPlayConnectionEvents.DISCONNECT.register((handler,c)->reset());
  ClientPlayNetworking.registerGlobalReceiver(Snapshot.ID,(packet,ctx)->{
   if(!hex(packet.salt))return;
   if(!salt.equals(packet.salt)){salt=packet.salt;matches.clear();lastSend=0;lastToken="";}
   var map=new LinkedHashMap<UUID,Peer>();
   for(var peer:packet.peers)if(peer.fingerprint.isEmpty()||hex(peer.fingerprint))map.put(peer.player,peer);
   if(lastSnapshot==0)System.out.println("[PL World Peers] compatible host handshake received");if(!map.equals(peers)){peers=Map.copyOf(map);dirty=true;}lastSnapshot=System.nanoTime();
  });
  System.out.println("[PL World Peers] optional session discovery registered");
 }
 private static String salt="",lastToken="",shareAccount="";
 private static long lastSend,lastSnapshot,lastMatch;
 private static boolean sharing,dirty,lastSharing;
 private static Map<UUID,Peer> peers=Map.of();
 private static final Map<UUID,DiscordPresence.Friend> matches=new HashMap<>();
 private static List<DiscordPresence.Friend> lastFriends=List.of();
 private static void reset(){salt=lastToken="";lastSend=lastSnapshot=lastMatch=0;sharing=lastSharing=false;shareAccount="";peers=Map.of();matches.clear();lastFriends=List.of();dirty=true;}
 public static boolean supported(){return lastSnapshot!=0&&System.nanoTime()-lastSnapshot<20_000_000_000L;}
 public static boolean sharing(){return sharing;}
 public static void toggle(){var p=DiscordProfile.profile();if(!supported()||p==null)return;sharing=!sharing;shareAccount=sharing?p.id():"";matches.clear();dirty=true;lastSend=0;}
 private static String fingerprint(String salt,UUID player,long id){return Restore.hash("pl-peer-v1:"+salt+":"+player+":"+Long.toUnsignedString(id));}
 public static void tick(class_310 c){
  if(c.method_1562()==null||c.field_1724==null)return;
  if(!ClientPlayNetworking.canSend(Hello.ID))return;
  long now=System.nanoTime();
  if(lastSnapshot!=0&&!supported()){peers=Map.of();matches.clear();dirty=true;}
  var profile=DiscordProfile.profile();
  if(sharing&&(profile==null||!profile.id().equals(shareAccount))){sharing=false;shareAccount="";matches.clear();dirty=true;lastSend=0;}
  if(sharing)DiscordPresence.requestFriends();
  String token=sharing&&profile!=null&&!salt.isEmpty()?fingerprint(salt,c.field_1724.method_5667(),Long.parseUnsignedLong(profile.id())):"";
  if(lastSend==0||now-lastSend>=5_000_000_000L||((sharing!=lastSharing||!token.equals(lastToken))&&now-lastSend>=1_000_000_000L)){
   ClientPlayNetworking.send(new Hello(sharing,token));lastSend=now;lastSharing=sharing;lastToken=token;
  }
  var list=DiscordPresence.friends();
  if(!sharing||!DiscordPresence.ready()||!DiscordPresence.friendsLoaded()){matches.clear();dirty=true;return;}
  if(dirty||list!=lastFriends||now-lastMatch>5_000_000_000L){
   dirty=false;lastFriends=list;lastMatch=now;matches.clear();
   for(Peer peer:peers.values()){
    if(peer.fingerprint.isEmpty()||peer.player.equals(c.field_1724.method_5667()))continue;
    for(var f:list){if(!f.gameOnly()&&peer.fingerprint.equals(fingerprint(salt,peer.player,f.id()))){matches.put(peer.player,f);break;}}
   }
  }
 }
 public static boolean installed(UUID id){return supported()&&peers.containsKey(id);}
 public static DiscordPresence.Friend match(UUID id){return sharing&&supported()&&DiscordPresence.ready()&&DiscordPresence.friendsLoaded()?matches.get(id):null;}
 public static String label(UUID id){
  if(!installed(id))return "No PL discovery";
  if(match(id)!=null)return "Discord friend match";
  var p=peers.get(id);
  if(sharing&&p!=null&&!p.fingerprint.isEmpty())return DiscordPresence.friendsLoaded()?"Linked - no friend match":"Checking Discord friends";
  return "PL client - identity private";
 }
 public static String safeName(String name){StringBuilder b=new StringBuilder();name.codePoints().filter(cp->!Character.isISOControl(cp)&&Character.getType(cp)!=Character.FORMAT&&cp!=0xA7).limit(40).forEach(b::appendCodePoint);return b.toString();}
 public static class_2561 headLine(UUID id){
  if(!installed(id))return null;
  var c=class_310.method_1551();
  var f=match(id);
  if(f!=null)return profileLine(f.name(),f.status(),"PL match");
  if(sharing&&c.field_1724!=null&&id.equals(c.field_1724.method_5667())&&DiscordProfile.profile()!=null)
   return profileLine(DiscordProfile.profile().name(),DiscordPresence.statusCode(),"PL");
  var p=peers.get(id);
  boolean linked=sharing&&p!=null&&!p.fingerprint.isEmpty();
  String label=linked?(DiscordPresence.ready()&&DiscordPresence.friendsLoaded()?"PL | No friend match":"PL | Checking friends"):"PL client";
  return class_2561.method_43470(label).method_10862(class_2583.field_24360.method_36139(linked?0xEAB76A:0x80D8BC));
 }
 private static class_2561 profileLine(String name,int status,String tag){
  String statusIcon=switch(status){case 3->"\u263D";case 4->"\u2212";case 1,5,7->"\u25CB";default->"\u25CF";};
  return class_2561.method_43470(statusIcon+" ").method_10862(class_2583.field_24360.method_36139(DiscordPresence.colorFor(status)&0xFFFFFF))
    .method_10852(class_2561.method_43470(safeName(name)).method_10862(class_2583.field_24360.method_36139(0xFFFFFF)))
    .method_10852(class_2561.method_43470(" ["+tag+"]").method_10862(class_2583.field_24360.method_36139(0x80D8BC)));
 }

 public static class_2561 decorate(class_640 entry,class_2561 original){
  UUID id=entry.method_2966().getId();if(!installed(id))return original;
  var f=match(id);
  if(f!=null)return class_2561.method_43470(safeName(f.name())+" ").method_10852(class_2561.method_43470("["+entry.method_2966().getName()+"]")).method_10852(class_2561.method_43470(" [PL match]"));
  var c=class_310.method_1551();
  if(sharing&&c.field_1724!=null&&id.equals(c.field_1724.method_5667())&&DiscordProfile.profile()!=null)
   return class_2561.method_43470(safeName(DiscordProfile.profile().name())+" ["+entry.method_2966().getName()+"] [PL]");
  return class_2561.method_43473().method_10852(original).method_10852(class_2561.method_43470(sharing&&!peers.get(id).fingerprint.isEmpty()?" [PL linked]":" [PL]"));
 }
}
