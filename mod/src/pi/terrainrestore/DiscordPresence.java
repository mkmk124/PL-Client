package pi.terrainrestore;
import com.sun.jna.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;
/** Windows x64 bridge to Discord's bundled C ABI. All SDK calls run on the client thread. */
public final class DiscordPresence {
 private static NativeLibrary lib;
 private static Memory client;
 private static int status=7;
 private static String detail="Live status not enabled";
 private static long expectedId,lastPoll;
 private static TokenCallback tokenCallback;
 private static long serial;
 private static boolean granted, tokenAccepted;
 private static long attemptAt;
 private static int retries;
 private static void connect(long now){
  attemptAt=now;call("Client_Connect",client);
  detail=retries==0?"Connecting to Discord...":"Reconnecting to Discord...";
 }
 private static void updateConnection(int state,long now){
  if(!tokenAccepted)return;
  long elapsed=now-attemptAt;
  long delay=Math.min(60,5L<<Math.min(4,retries))*1_000_000_000L;
  if(state==0&&elapsed>=delay){retries=Math.min(5,retries+1);connect(now);return;}
  detail=switch(state){
   case 0 -> "Discord disconnected - retrying";
   case 4 -> "Reconnecting to Discord...";
   case 5 -> "Disconnecting from Discord...";
   default -> elapsed>20_000_000_000L?"Waiting for Discord service":"Connecting to Discord...";
  };
 }
 public interface TokenCallback extends Callback{void invoke(Pointer result,Pointer userData);}
 @Structure.FieldOrder({"ptr","size"})
 public static class SdkString extends Structure implements Structure.ByValue{
  public Pointer ptr; public long size;
 }
 private static Function f(String name){return lib.getFunction("Discord_"+name);}
 private static void call(String name,Object...args){f(name).invokeVoid(args);}
 private static int integer(String name,Object...args){return f(name).invokeInt(args);}
 private static boolean bool(String name,Object...args){return ((Byte)f(name).invoke(Byte.class,args))!=0;}
 
 public record Friend(long id,String name,String username,int status,boolean gameOnly,String avatar,String activity){}
 public record Request(long id,String name,String username){}
 private static List<Request> requests=List.of();
 private static boolean requestPending;
 private static String requestDetail="Send a request by username";
 private static TokenCallback requestCallback;
 public static List<Request> requests(){return requests;}
 public static boolean requestPending(){return requestPending;}
 public static String requestDetail(){return requestDetail;}
 private static void requestAction(String function,String username,long id){
  if(!ready||client==null||requestPending)return;
  if(username!=null&&(username.isBlank()||username.length()>64))return;
  requestPending=true;requestDetail="Waiting for Discord...";
  long gen=serial;
  requestCallback=(result,data)->{
   if(gen!=serial)return;
   try{boolean ok=bool("ClientResult_Successful",result);requestDetail=ok?"Request updated":"Discord declined request";if(ok&&function.equals("Client_SendDiscordFriendRequest"))ProfileAchievements.award("request");if(ok&&function.equals("Client_AcceptDiscordFriendRequest"))ProfileAchievements.award("accept");}
   catch(Throwable e){requestDetail="Request failed";}
   finally{requestPending=false;lastFriends=0;wantFriends=System.nanoTime();}
  };
  try{
   if(username!=null){
    byte[] bytes=username.getBytes(StandardCharsets.UTF_8);
    try(Memory mem=new Memory(bytes.length)){mem.write(0,bytes,0,bytes.length);SdkString str=new SdkString();str.ptr=mem;str.size=bytes.length;str.write();call(function,client,str,requestCallback,null,null);}
   }else call(function,client,id,requestCallback,null,null);
  }catch(Throwable e){requestPending=false;requestDetail="Request unavailable";}
 }
 public static void sendRequest(String username){requestAction("Client_SendDiscordFriendRequest",username,0);}
 public static void replyRequest(long id,boolean accept){
  if(requests.stream().noneMatch(r->r.id()==id))return;
  requestAction(accept?"Client_AcceptDiscordFriendRequest":"Client_RejectDiscordFriendRequest",null,id);
 }
 private static String friendActivity(Pointer user){
  try(Memory activity=new Memory(Native.POINTER_SIZE)){
   activity.clear();if(!bool("UserHandle_GameActivity",user,activity))return "";
   try{return sdkText("Activity_Details",activity);}finally{call("Activity_Drop",activity);}
  }catch(Throwable e){return "";}
 }
 private static List<Friend> friends=List.of();
 private static long wantFriends,lastFriends;
 private static boolean friendsLoaded,ready,statusPending;
 private static String friendsDetail="Connecting to Discord...",statusDetail="";
 private static TokenCallback statusCallback;
 public static List<Friend> friends(){return friends;}
 public static boolean friendsLoaded(){return friendsLoaded;}
 public static String friendsDetail(){return ready?friendsDetail:detail;}
 public static boolean ready(){return ready;}
 public static int statusCode(){return status;}
 public static String statusDetail(){return statusDetail;}
 public static boolean statusPending(){return statusPending;}
 public static void requestFriends(){wantFriends=System.nanoTime();}
 public static String labelFor(int n){return switch(n){case 0->"Online";case 3->"Idle";case 4->"Do Not Disturb";case 5,1->"Offline";case 6->"Streaming";default->"Unavailable";};}
 public static int colorFor(int n){return switch(n){case 0->0xFF23A559;case 3->0xFFF0B232;case 4->0xFFF23F43;case 6->0xFF9146FF;default->0xFF80848E;};}
 private static int rank(int s){return switch(s){case 0,6->0;case 3->1;case 4->2;case 1,5->4;default->5;};}
 private static String sdkText(String function,Pointer user){
  try(Memory out=new Memory(16)){
   out.clear();call(function,user,out);
   Pointer p=out.getPointer(0);long size=out.getLong(8);
   try{return p!=null&&size>0&&size<=4096?new String(p.getByteArray(0,(int)size),StandardCharsets.UTF_8):"";}
   finally{if(p!=null)call("Free",p);}
  }
 }
 private static void pollFriends(long now){
  if(wantFriends==0||now-wantFriends>2_000_000_000L||now-lastFriends<2_000_000_000L)return;
  lastFriends=now;
  try(Memory span=new Memory(16)){
   span.clear();call("Client_GetRelationships",client,span);
   Pointer base=span.getPointer(0);long count=span.getLong(8);
   var list=new java.util.ArrayList<Friend>();var incoming=new java.util.ArrayList<Request>();
   try{
    if(count<0||count>100000||(count>0&&base==null))throw new IllegalStateException("Invalid relationship span");
    for(long i=0;i<count;i++){
     Pointer rel=base.share(i*Native.POINTER_SIZE);
     try{
      int discord=integer("RelationshipHandle_DiscordRelationshipType",rel),game=integer("RelationshipHandle_GameRelationshipType",rel);
      if(discord==2||game==2||(discord!=1&&game!=1&&discord!=3))continue;
      try(Memory user=new Memory(Native.POINTER_SIZE)){
       user.clear();if(!bool("RelationshipHandle_User",rel,user))continue;
       try{
        String name=sdkText("UserHandle_DisplayName",user),username=sdkText("UserHandle_Username",user);
        if(name.isBlank())name=username;if(name.isBlank())continue;
        long id=f("UserHandle_Id").invokeLong(new Object[]{user});
        if(discord==3){incoming.add(new Request(id,name,username));if(game!=1)continue;}
        int n=integer("UserHandle_Status",user);
        if(n==5)n=1;
        list.add(new Friend(id,name,username,n,discord!=1,sdkText("UserHandle_Avatar",user),friendActivity(user)));
       }finally{call("UserHandle_Drop",user);}
      }
     }finally{call("RelationshipHandle_Drop",rel);}
    }
   }finally{if(base!=null)call("Free",base);}
   list.sort(java.util.Comparator.comparingInt((Friend f)->rank(f.status())).thenComparing(Friend::name,String.CASE_INSENSITIVE_ORDER));
   boolean first=!friendsLoaded;friends=List.copyOf(list);requests=List.copyOf(incoming);SocialExtras.friends(friends);friendsLoaded=true;friendsDetail="Live Discord friends";
   if(first)System.out.println("[PI Discord Social] relationship list loaded successfully; count="+friends.size());
  }catch(Throwable e){friends=List.of();friendsLoaded=false;friendsDetail="Friends list unavailable";System.out.println("[PI Discord Social] relationship query failed: "+e.getClass().getSimpleName());}
 }
 public static void setStatus(int next){
  if(next!=0&&next!=3&&next!=4&&next!=5)return;
  if(!ready||client==null){statusDetail="Discord is not connected";return;}
  if(statusPending)return;
  statusPending=true;statusDetail="Updating status...";
  long gen=serial;
  statusCallback=(result,data)->{
   if(gen!=serial)return;
   statusPending=false;
   try{boolean ok=bool("ClientResult_Successful",result);statusDetail=ok?"Status updated":"Discord declined status change";if(ok)ProfileAchievements.mood(next);lastPoll=0;System.out.println("[PI Discord Social] status change accepted="+ok);}
   catch(Throwable e){statusDetail="Status change failed";}
  };
  try{call("Client_SetOnlineStatus",client,next,statusCallback,null,null);}
  catch(Throwable e){statusPending=false;statusDetail="Status change unavailable";}
 }


 private static long lastActivityAttempt;
 private static boolean activityPending,activityPublished;
 private static RichActivity.Snapshot sentActivity;
 private static TokenCallback activityCallback;
 private static String activityDetail="Waiting for Discord";
 public static String activityDetail(){return activityDetail;}
 private static void activityText(Pointer activity,String method,String text){
  byte[] bytes=text.getBytes(StandardCharsets.UTF_8);
  try(Memory mem=new Memory(Math.max(1,bytes.length));Memory str=new Memory(16)){
   if(bytes.length>0)mem.write(0,bytes,0,bytes.length);
   str.setPointer(0,mem);str.setLong(8,bytes.length);
   call(method,activity,str);
  }
 }
 private static void pollActivity(long now){
  if(!RichActivity.enabled()){
   if(activityPublished||activityPending){try{call("Client_ClearRichPresence",client);}catch(Throwable ignored){}activityPublished=false;sentActivity=null;}
   activityDetail="Rich Presence off";return;
  }
  if(activityPending||now-lastActivityAttempt<15_000_000_000L)return;
  try{
   var snapshot=RichActivity.sample(class_310.method_1551());
   if(snapshot.equals(sentActivity))return;
   lastActivityAttempt=now;activityPending=true;activityDetail="Publishing activity...";
   long gen=serial;
   activityCallback=(result,data)->{
    if(gen!=serial)return;
    activityPending=false;
    try{
     boolean ok=bool("ClientResult_Successful",result);
     if(ok&&RichActivity.enabled()){sentActivity=snapshot;activityPublished=true;activityDetail="Rich Presence active";ProfileAchievements.award("presence");System.out.println("[PI Rich Presence] accepted: "+snapshot.details()+" / "+snapshot.state());}
     else if(ok){call("Client_ClearRichPresence",client);activityPublished=false;sentActivity=null;activityDetail="Rich Presence off";}
     else{activityDetail="Discord declined activity";System.out.println("[PI Rich Presence] declined; error="+integer("ClientResult_ErrorCode",result));}
    }catch(Throwable e){activityDetail="Activity update failed";}
    finally{try{call("ClientResult_Drop",result);}catch(Throwable ignored){}}
   };
   try(Memory activity=new Memory(Native.POINTER_SIZE);Memory timestamps=new Memory(Native.POINTER_SIZE)){
    activity.clear();timestamps.clear();
    call("Activity_Init",activity);
    try{
     call("Activity_SetType",activity,0);
     activityText(activity,"Activity_SetDetails",snapshot.details());activityText(activity,"Activity_SetState",snapshot.state());
     call("ActivityTimestamps_Init",timestamps);
     try{call("ActivityTimestamps_SetStart",timestamps,RichActivity.started());call("Activity_SetTimestamps",activity,timestamps);}
     finally{call("ActivityTimestamps_Drop",timestamps);}
     call("Client_UpdateRichPresence",client,activity,activityCallback,null,null);
    }finally{call("Activity_Drop",activity);}
   }
  }catch(Throwable e){activityPending=false;activityDetail="Rich Presence unavailable";lastActivityAttempt=now;System.out.println("[PI Rich Presence] update failed: "+e.getClass().getSimpleName());}
 }

 public static boolean granted(){return granted;}
 public static String detail(){return detail;}
 public static String label(){return switch(status){case 0->"Online";case 1->"Offline";case 3->"Idle";case 4->"Do Not Disturb";case 5->"Invisible";case 6->"Streaming";default->granted?detail:"Linked";};}
 public interface SendDmCallback extends Callback{void invoke(Pointer result,long messageId,Pointer data);}
 private static SendDmCallback sendDmCallback;
 private static boolean sendingDm;
 public static boolean sendDm(long recipient,String text,java.util.function.Consumer<Boolean> done){
  if(!dmReady()||sendingDm||recipient==0||recipient==expectedId||text==null||text.isBlank()||text.length()>2000)return false;
  final long gen=serial;sendingDm=true;
  sendDmCallback=(result,id,data)->{
   if(gen!=serial)return;
   boolean ok=false;
   try{ok=bool("ClientResult_Successful",result);}catch(Throwable ignored){}
   finally{sendingDm=false;try{call("ClientResult_Drop",result);}catch(Throwable ignored){}}
   done.accept(ok);
  };
  byte[] bytes=text.getBytes(StandardCharsets.UTF_8);
  try(Memory mem=new Memory(bytes.length)){
   mem.write(0,bytes,0,bytes.length);SdkString str=new SdkString();str.ptr=mem;str.size=bytes.length;str.write();
   call("Client_SendUserMessage",client,recipient,str,sendDmCallback,null,null);return true;
  }catch(Throwable ignored){sendingDm=false;return false;}finally{java.util.Arrays.fill(bytes,(byte)0);}
 }

 private interface MessageCallback extends Callback{void invoke(long messageId,Pointer data);}
 private interface DeletedCallback extends Callback{void invoke(long messageId,long channelId,Pointer data);}
 private static MessageCallback dmCallback,dmUpdated;
 private static DeletedCallback dmDeleted;
 private static boolean communication,dmRegistered;
 public static boolean dmReady(){return communication&&dmRegistered&&ready;}
 private static void registerDm(){
  if(!communication||dmRegistered||client==null)return;
  final long gen=serial;
  dmCallback=(id,data)->{
   if(gen!=serial||client==null||!dmReady()||!DirectMessages.enabled())return;
   // Ignore historical replay, own messages, lobbies, group DMs and SDK disclosures.
   long created=(id>>>22)+1420070400000L;
   long age=System.currentTimeMillis()-created;if(age>120_000L||age< -60_000L)return;
   try(Memory message=new Memory(Native.POINTER_SIZE);Memory channel=new Memory(Native.POINTER_SIZE);Memory author=new Memory(Native.POINTER_SIZE);Memory disclosure=new Memory(4)){
    message.clear();channel.clear();author.clear();disclosure.clear();
    if(!bool("Client_GetMessageHandle",client,id,message))return;
    try{
     if(bool("MessageHandle_DisclosureType",message,disclosure))return;
     long uid=f("MessageHandle_AuthorId").invokeLong(new Object[]{message});if(uid==0||uid==expectedId)return;
     if(!bool("MessageHandle_Channel",message,channel))return;
     try{if(integer("ChannelHandle_Type",channel)!=1)return;}finally{call("ChannelHandle_Drop",channel);}
     String name="Discord user";
     if(bool("MessageHandle_Author",message,author)){
      try{name=sdkText("UserHandle_DisplayName",author);if(name.isBlank())name=sdkText("UserHandle_Username",author);}
      finally{call("UserHandle_Drop",author);}
     }
     String body=DirectMessages.preview()&&SocialExtras.notifications()&&status!=4?sdkText("MessageHandle_Content",message):"";
     DirectMessages.receive(id,uid,f("MessageHandle_ChannelId").invokeLong(new Object[]{message}),name,body);
    }finally{call("MessageHandle_Drop",message);}
   }catch(Throwable ignored){/* Never log DM content or identifiers. */}
  };
  dmUpdated=(id,data)->{if(gen==serial)DirectMessages.remove(id);};
  dmDeleted=(id,channel,data)->{if(gen==serial)DirectMessages.remove(id);};
  try{
   call("Client_SetMessageCreatedCallback",client,dmCallback,null,null);
   call("Client_SetMessageUpdatedCallback",client,dmUpdated,null,null);
   call("Client_SetMessageDeletedCallback",client,dmDeleted,null,null);
   dmRegistered=true;ProfileAchievements.award("dm_connected");System.out.println("[PI Discord DM] live callback registered");
  }catch(Throwable ignored){dmRegistered=false;System.out.println("[PI Discord DM] callback unavailable");}
 }

 public static void start(String app,String uid,String access,boolean communications){
  stop();communication=communications;granted=true;detail="Authorizing live status...";
  try{
   if(Native.POINTER_SIZE!=8||!Platform.isWindows())throw new IllegalStateException();
   if(lib==null){
    Path sdk=DiscordRuntime.prepare();
    NativeLibrary.addSearchPath("discord_krisp",sdk.getParent().toString());
    lib=NativeLibrary.getInstance(sdk.toString());
   }
   client=new Memory(Native.POINTER_SIZE);client.clear();
   call("Client_Init",client);
   call("Client_SetApplicationId",client,Long.parseUnsignedLong(app));
   expectedId=Long.parseUnsignedLong(uid);
   final long current=serial;
   tokenCallback=(result,data)->{
    if(current!=serial||client==null)return;
    try{if(bool("ClientResult_Successful",result)){tokenAccepted=true;connect(System.nanoTime());}
     else{detail="Relink Discord for live status";status=7;System.out.println("[PI Discord Presence] SDK authorization rejected");}}
    catch(Throwable t){tokenAccepted=false;status=7;detail="Discord connection failed";}
    finally{try{call("ClientResult_Drop",result);}catch(Throwable ignored){}}
   };
   byte[] bytes=access.getBytes(StandardCharsets.UTF_8);
   try(Memory mem=new Memory(bytes.length)){
    mem.write(0,bytes,0,bytes.length);SdkString str=new SdkString();str.ptr=mem;str.size=bytes.length;str.write();
    try{call("Client_UpdateToken",client,1,str,tokenCallback,null,null);}
    finally{mem.clear();java.util.Arrays.fill(bytes,(byte)0);}
   }
   System.out.println("[PI Discord Presence] SDK connection requested");
  }catch(Throwable e){stop();granted=true;detail="Live status SDK unavailable";System.out.println("[PI Discord Presence] native initialization failed: "+e.getClass().getSimpleName());}
 }
 public static void tick(){
  if(client==null)return;
  try{
   call("RunCallbacks");
   long now=System.nanoTime();if(now-lastPoll<1_000_000_000L)return;lastPoll=now;
   int state=integer("Client_GetStatus",client);
   if(state!=3){if(ready){attemptAt=now;retries=0;}updateConnection(state,now);status=7;ready=false;friends=List.of();friendsLoaded=false;friendsDetail="Connecting to Discord...";requests=List.of();SocialExtras.disconnected();return;}
   int next=7;
   try(Memory user=new Memory(Native.POINTER_SIZE)){
    user.clear();
    if(bool("Client_GetCurrentUserV2",client,user)){
     try{long uid=f("UserHandle_Id").invokeLong(new Object[]{user});
      if(uid==expectedId)next=integer("UserHandle_Status",user);
     }finally{call("UserHandle_Drop",user);}
    }
   }
   if(next!=status)System.out.println("[PI Discord Presence] status="+next);
   retries=0;status=next;ready=next!=7;detail=next==7?"Live status not available yet":"Live status connected";if(ready){registerDm();pollFriends(now);pollActivity(now);}
  }catch(Throwable e){stop();granted=true;detail="Live status unavailable";System.out.println("[PI Discord Presence] native polling stopped");}
 }
 public static void stop(){
  serial++;tokenAccepted=false;attemptAt=0;retries=0;communication=false;dmRegistered=false;DirectMessages.clear();status=7;granted=false;ready=false;friends=List.of();friendsLoaded=false;friendsDetail="Connecting to Discord...";wantFriends=lastFriends=0;statusPending=false;statusDetail="";detail="Live status not enabled";
  if(client!=null){try{call("Client_ClearRichPresence",client);}catch(Throwable ignored){}try{call("Client_Disconnect",client);}catch(Throwable ignored){}try{call("Client_Drop",client);}catch(Throwable ignored){}client.close();client=null;}
  dmCallback=dmUpdated=null;dmDeleted=null;sendingDm=false;sendDmCallback=null;requests=List.of();requestPending=false;requestCallback=null;SocialExtras.disconnected();tokenCallback=null;statusCallback=null;activityCallback=null;activityPending=false;activityPublished=false;sentActivity=null;lastActivityAttempt=0;activityDetail="Waiting for Discord";lastPoll=0;
 }
 public static void draw(class_332 ctx,int x,int y){draw(ctx,x,y,1);}
 public static void draw(class_332 ctx,int x,int y,float opacity){drawSized(ctx,x,y,14,opacity);}
 public static void drawSized(class_332 ctx,int x,int y,int size,float opacity){
  int color=switch(status){case 0->0xFF23A559;case 1,5->0xFF80848E;case 3->0xFFF0B232;case 4->0xFFF23F43;case 6->0xFF593695;default->0;};
  if(color==0||opacity<=.02f)return;
  if(LiquidGlass.controls(ctx,java.util.List.of(new LiquidGlass.Control(x,y,size,size,size*.5f,opacity,20+status,color)),-10000,-10000))return;
  SoftGlow.status(ctx,x,y,size,status,opacity);
  int bg=DiscordProfile.alpha(0xFF1E1F22,opacity);color=DiscordProfile.alpha(color,opacity);
  int inset=Math.max(1,size/7),inner=size-inset*2;
  DiscordProfile.rounded(ctx,x,y,size,size,size/2,bg);
  DiscordProfile.rounded(ctx,x+inset,y+inset,inner,inner,inner/2,color);
  if(status==3)DiscordProfile.rounded(ctx,x+inset/2,y+inset/2,Math.max(3,size*4/7),Math.max(3,size*4/7),size*2/7,bg);
  if(status==4)DiscordProfile.rounded(ctx,x+size*2/7,y+size*3/7,Math.max(2,size*3/7),Math.max(1,size/7),1,bg);
  if(status==1||status==5)DiscordProfile.rounded(ctx,x+size*5/14,y+size*5/14,Math.max(2,size*2/7),Math.max(2,size*2/7),size/7,bg);
 }
}
