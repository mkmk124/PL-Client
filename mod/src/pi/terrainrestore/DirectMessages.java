package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
import java.nio.file.*;
/** Receive-only direct-message notifications. Message text is never persisted or logged. */
public final class DirectMessages {
 public record Contact(long user,long channel,String name){}
 private static final LinkedHashMap<Long,Contact> recent=new LinkedHashMap<>(16,.75f,true);
 public static Contact contact(DiscordPresence.Friend f){sync();return recent.getOrDefault(f.id(),new Contact(f.id(),0,f.name()));}
 public static java.util.List<Contact> contacts(){sync();var list=new ArrayList<>(recent.values());Collections.reverse(list);for(var f:DiscordPresence.friends())if(!recent.containsKey(f.id()))list.add(new Contact(f.id(),0,f.name()));return list;}
 public static void openDiscord(Contact contact){
  // Open the known conversation; never initiate or pretend to answer a call.
  String url=contact.channel()!=0?"https://discord.com/channels/@me/"+Long.toUnsignedString(contact.channel()):"https://discord.com/channels/@me";
  try{java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));}catch(Exception ignored){}
 }


 private static final LinkedHashSet<Long> seen=new LinkedHashSet<>();
 private static String account="";
 private static boolean enabled=true,preview=false;


 private static int received;
 private static Path file(){return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("pi-dm-notifications.properties");}
 private static void sync(){
  var p=DiscordProfile.profile();String id=p==null?"":p.id();
  if(id.equals(account))return;account=id;NotificationStack.clearDm();seen.clear();recent.clear();received=0;enabled=true;preview=false;
  if(id.isEmpty())return;
  try{Properties props=new Properties();if(Files.isRegularFile(file()))try(var in=Files.newInputStream(file())){props.load(in);}
   enabled=Boolean.parseBoolean(props.getProperty(id+".enabled","true"));preview=Boolean.parseBoolean(props.getProperty(id+".preview","false"));
  }catch(Exception ignored){}
 }
 private static void save(){
  if(account.isEmpty())return;
  try{Properties props=new Properties();if(Files.isRegularFile(file()))try(var in=Files.newInputStream(file())){props.load(in);}
   props.setProperty(account+".enabled",Boolean.toString(enabled));props.setProperty(account+".preview",Boolean.toString(preview));
   try(var out=Files.newOutputStream(file())){props.store(out,"PI DM notification preferences only");}
  }catch(Exception ignored){}
 }
 public static boolean enabled(){sync();return enabled;}
 public static boolean preview(){sync();return preview;}
 public static int received(){sync();return received;}
 public static void toggle(){sync();enabled=!enabled;clear();save();}
 public static void togglePreview(){sync();preview=!preview;clear();save();ProfileAchievements.award(preview?"dm_preview":"dm_private");}
 public static void clear(){NotificationStack.clearDm();}
 public static void remove(long id){NotificationStack.removeDm(id);}
 private static String clean(String s,int max){
  if(s==null)return "";StringBuilder out=new StringBuilder();s.codePoints().filter(cp->!Character.isISOControl(cp)&&Character.getType(cp)!=Character.FORMAT&&cp!=0xA7).limit(max).forEach(out::appendCodePoint);return out.toString().strip();
 }
 public static void receive(long id,long author,long channel,String name,String text){
  sync();if(account.isEmpty()||!enabled||!seen.add(id))return;
  while(seen.size()>512){var i=seen.iterator();i.next();i.remove();}
  recent.put(author,new Contact(author,channel,clean(name,48).isBlank()?"Discord user":clean(name,48)));while(recent.size()>32){var it=recent.keySet().iterator();it.next();it.remove();}
  received=Math.min(Integer.MAX_VALUE-1,received+1);
  ProfileAchievements.receivedDm(SocialExtras.favorite(author));
  if(!SocialExtras.notifications()||DiscordPresence.statusCode()==4)return;
  String sender=clean(name,48);if(sender.isBlank())sender="Discord user";
  String body=preview?clean(text,160):"New direct message";
  if(body.isBlank())body="New direct message";
  NotificationStack.dm(id,sender,body);
 }
}
