package pi.terrainrestore;
import com.google.gson.*;
import com.sun.net.httpserver.*;
import java.awt.Desktop;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;

public final class DiscordProfile {
 public static final String REDIRECT="http://127.0.0.1:48765/callback";
 private static final String API="https://discord.com/api/v10";
 private static final SecureRandom RANDOM=new SecureRandom();
 private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NEVER).build();
 private static final ScheduledExecutorService WORK=Executors.newScheduledThreadPool(2,r->{Thread t=new Thread(r,"PI Discord");t.setDaemon(true);return t;});
 public static final String APP_ID="1580389590508896269";
 private static volatile String status="Not connected";
 private static volatile Profile profile;
 private static volatile int generation;
 private static volatile HttpServer listener;
 private static volatile String authorizationUrl="";
 public static boolean canCopyAuthorization(){return authorizing&&!authorizationUrl.isBlank();}
 public static void copyAuthorization(class_310 c){
  String url=authorizationUrl;if(!authorizing||url.isBlank())return;
  c.field_1774.method_1455(url);status="Link copied - paste into your browser";
 }
 private static boolean openBrowser(String url){
  // Pass the URL as data, never as a shell command. Do not log the PKCE link.
  try{
   if(Desktop.isDesktopSupported()&&Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)){Desktop.getDesktop().browse(URI.create(url));return true;}
  }catch(Exception e){System.out.println("[PI Discord OAuth] Desktop browser launch failed: "+e.getClass().getSimpleName());}
  try{
   if(com.sun.jna.Platform.isWindows()&&com.sun.jna.platform.win32.Shell32.INSTANCE.ShellExecute(null,"open",url,null,null,1).longValue()>32)return true;
  }catch(Throwable e){System.out.println("[PI Discord OAuth] Windows browser handler unavailable: "+e.getClass().getSimpleName());}
  for(String env:new String[]{"ProgramFiles","ProgramFiles(x86)","LOCALAPPDATA"}){
   String root=System.getenv(env);if(root==null)continue;
   for(String path:new String[]{"Google/Chrome/Application/chrome.exe","Microsoft/Edge/Application/msedge.exe","BraveSoftware/Brave-Browser/Application/brave.exe","Mozilla Firefox/firefox.exe"}){
    try{Path exe=Path.of(root,path);if(Files.isRegularFile(exe)){new ProcessBuilder(exe.toString(),url).start();return true;}}catch(Exception ignored){}
   }
  }
  return false;
 }
 private static volatile boolean busy,authorizing,communicationGranted;public static boolean communicationGranted(){return communicationGranted;}
 private static boolean restoreChecked;
 private static long retryAt, refreshAt;
 private static final Object SESSION_LOCK=new Object();
 public static boolean hasSavedSession(){return DiscordVault.exists();}
 public static void tick(class_310 c){
  DiscordPresence.tick();
  if(refreshAt>0&&System.currentTimeMillis()>=refreshAt&&!busy){refreshAt=0;restoreChecked=false;}
  if(restoreChecked||busy||System.currentTimeMillis()<retryAt)return;
  restoreChecked=true;
  if(!DiscordVault.exists())return;
  busy=true;status="Restoring linked account...";
  int gen=generation;
  WORK.execute(()->restore(c,gen));
 }
 private static void restore(class_310 c,int gen){
  try{
   DiscordVault.Session saved;
   synchronized(SESSION_LOCK){if(gen!=generation)return;saved=DiscordVault.load();}
   String body="grant_type=refresh_token&client_id="+saved.clientId()+"&refresh_token="+enc(saved.refresh());
   JsonObject tokens=json(HttpRequest.newBuilder(URI.create(API+"/oauth2/token")).timeout(Duration.ofSeconds(15)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build());
   complete(c,gen,saved.clientId(),tokens,saved.refresh(),saved.presence(),saved.communication(),false);
  }catch(ApiError e){
   if(gen!=generation)return;
   if(e.code==400&&"invalid_grant".equals(e.error)){synchronized(SESSION_LOCK){if(gen!=generation)return;try{DiscordVault.clear();}catch(Exception ignored){}}fail(gen,"Authorization expired - sign in again");}
   else retry(gen);
  }catch(Exception e){retry(gen);}
 }
 private static void retry(int gen){if(gen==generation){busy=false;retryAt=System.currentTimeMillis()+60_000;restoreChecked=false;status="Could not restore yet - retrying";}}
 private static class_2960 texture;
 private static int avatarW,avatarH;
 public record Profile(String id,String name,String username){}
 public static Profile profile(){return profile;}
 public static String status(){return status;}
 public static boolean busy(){return busy;}
 public static String appId(){return APP_ID;} public static boolean authorizing(){return authorizing;}
 private static String enc(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8);}
 private static String random(){byte[] b=new byte[32];RANDOM.nextBytes(b);return Base64.getUrlEncoder().withoutPadding().encodeToString(b);}
 private static String get(JsonObject o,String key){JsonElement e=o.get(key);return e==null||e.isJsonNull()?"":e.getAsString();}
 public static void portal(){WORK.execute(()->{try{Desktop.getDesktop().browse(URI.create("https://discord.com/developers/applications"));}catch(Exception e){status="Could not open browser";}});}
 public static void disconnect(class_310 c){
  synchronized(SESSION_LOCK){
   generation++;restoreChecked=true;refreshAt=0;busy=false;authorizing=false;stop();DiscordPresence.stop();communicationGranted=false;profile=null;DirectMessages.clear();status="Not connected";clearTexture(c);
   try{DiscordVault.clear();}catch(Exception e){status="Could not remove saved connection";}
  }
 }
 private static void clearTexture(class_310 c){if(texture!=null){c.method_1531().method_4615(texture);texture=null;}}
 private static synchronized void stop(){authorizationUrl="";HttpServer s=listener;listener=null;if(s!=null)s.stop(0);}
 public static void cancelSignIn(){synchronized(SESSION_LOCK){if(!authorizing)return;generation++;stop();busy=false;authorizing=false;status="Sign-in cancelled";}}
 public static void connect(class_310 c){connect(c,false);}
 public static void connect(class_310 c,boolean communications){
  final String id=APP_ID;
  if(busy)return;

  synchronized(SESSION_LOCK){generation++;restoreChecked=true;stop();busy=true;authorizing=true;status="Opening Discord authorization...";}
  int gen=generation;
  WORK.execute(()->{
   try{

    String state=random(),verifier=random();
    String challenge=Base64.getUrlEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
    HttpServer server=HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),48765),0);
    if(gen!=generation){server.stop(0);return;}
    listener=server;
    server.setExecutor(WORK);
    server.createContext("/callback",exchange->{
     if(!exchange.getRequestMethod().equals("GET")||!exchange.getRequestURI().getPath().equals("/callback")){respond(exchange,404,"Not found");return;}
     Map<String,String> q=new HashMap<>();
     try{String raw=exchange.getRequestURI().getRawQuery();if(raw!=null)for(String part:raw.split("&")){String[] a=part.split("=",2);if(a.length==2)q.put(URLDecoder.decode(a[0],StandardCharsets.UTF_8),URLDecoder.decode(a[1],StandardCharsets.UTF_8));}}catch(Exception ignored){}
     if(gen!=generation||!MessageDigest.isEqual(state.getBytes(StandardCharsets.UTF_8),q.getOrDefault("state","").getBytes(StandardCharsets.UTF_8))){respond(exchange,400,"Invalid authorization state. Return to Minecraft.");return;}
     String code=q.get("code");
     respond(exchange,200,"Discord authorization received. You can close this tab and return to Minecraft.");
     stop();
     if(code==null||code.isBlank()){String err=q.getOrDefault("error","");fail(gen,err.equals("access_denied")?"Discord authorization declined":err.equals("invalid_scope")?"Discord communications scope unavailable":"Authorization cancelled or unavailable");return;}
     WORK.execute(()->finish(c,gen,id,code,verifier,communications));
    });
    server.start();
    WORK.schedule(()->{if(gen==generation&&busy){generation++;stop();busy=false;authorizing=false;status="Sign-in timed out. Try again.";}},180,TimeUnit.SECONDS);
    String url="https://discord.com/oauth2/authorize?client_id="+id+"&response_type=code&scope="+enc(communications?"identify openid sdk.social_layer":"identify openid sdk.social_layer_presence")+"&redirect_uri="+enc(REDIRECT)+"&state="+enc(state)+"&code_challenge="+enc(challenge)+"&code_challenge_method=S256";
    if(gen!=generation)return;
    authorizationUrl=url;
    boolean opened=openBrowser(url);
    if(gen==generation&&authorizing&&!authorizationUrl.isBlank())status=opened?"Authorize in your browser":"Browser unavailable - use Copy link";
    System.out.println("[PI Discord OAuth] authorization listener ready; browser launch="+opened+"; communication upgrade="+communications);
   }catch(Exception e){if(gen==generation){stop();String reason=e instanceof java.net.BindException?"Local authorization port 48765 is busy":"Authorization setup failed ("+e.getClass().getSimpleName()+")";System.out.println("[PI Discord OAuth] setup failed: "+e.getClass().getSimpleName());fail(gen,reason);}}
  });
 }
 private static void respond(HttpExchange e,int code,String message)throws IOException{
  byte[] bytes=message.getBytes(StandardCharsets.UTF_8);
  e.getResponseHeaders().set("Content-Type","text/plain; charset=utf-8");e.getResponseHeaders().set("Cache-Control","no-store");e.getResponseHeaders().set("Referrer-Policy","no-referrer");
  e.sendResponseHeaders(code,bytes.length);try(OutputStream out=e.getResponseBody()){out.write(bytes);}finally{e.close();}
 }
 private static void fail(int gen,String message){if(gen==generation){busy=false;authorizing=false;status=message;}}
 private static final class ApiError extends IOException {
  final int code;final String error;
  ApiError(int code,String error){super("Discord API error "+code);this.code=code;this.error=error;}
 }
 private static JsonObject json(HttpRequest r)throws Exception{
  var res=HTTP.send(r,HttpResponse.BodyHandlers.ofInputStream());
  try(var in=res.body()){byte[] b=in.readNBytes(65537);if(b.length>65536)throw new IOException("Response too large");JsonObject obj=JsonParser.parseString(new String(b,StandardCharsets.UTF_8)).getAsJsonObject();if(res.statusCode()!=200)throw new ApiError(res.statusCode(),get(obj,"error"));return obj;}
 }
 private static void finish(class_310 c,int gen,String id,String code,String verifier,boolean communications){
  try{
   if(gen!=generation)return;
   String body="grant_type=authorization_code&client_id="+id+"&code="+enc(code)+"&redirect_uri="+enc(REDIRECT)+"&code_verifier="+enc(verifier);
   JsonObject tokens=json(HttpRequest.newBuilder(URI.create(API+"/oauth2/token")).timeout(Duration.ofSeconds(15)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build());
   complete(c,gen,id,tokens,"",true,false,communications);
  }catch(ApiError e){System.out.println("[PI Discord OAuth] token exchange HTTP "+e.code);fail(gen,e.error.equals("invalid_scope")?"Discord communications scope unavailable":"Discord authorization failed (HTTP "+e.code+")");}
  catch(Exception e){System.out.println("[PI Discord OAuth] exchange failed: "+e.getClass().getSimpleName());fail(gen,"Discord sign-in failed ("+e.getClass().getSimpleName()+")");}
 }
 private static void complete(class_310 c,int gen,String id,JsonObject tokens,String previousRefresh,boolean presenceRequested,boolean previousCommunication,boolean communicationRequested)throws Exception{
   String access=get(tokens,"access_token");if(access.isBlank())throw new IOException("No token");
   String refresh=get(tokens,"refresh_token");if(refresh.isBlank())refresh=previousRefresh;
   String scope=get(tokens,"scope");
   var scopes=new java.util.HashSet<>(java.util.Arrays.asList(scope.strip().split("\\s+")));
   boolean communication=scopes.contains("sdk.social_layer")||(scope.isBlank()&&previousCommunication&&!communicationRequested);
   // Do not replace the existing refresh credential if the new permission was denied.
   if(communicationRequested&&!communication){fail(gen,"Discord did not grant communication access");return;}
   boolean presence=presenceRequested&&(scope.isBlank()||scopes.contains("sdk.social_layer_presence")||communication||scopes.contains("relationships.read"));
   final long renewIn=tokens.has("expires_in")?Math.max(60,tokens.get("expires_in").getAsLong()-180):3600;
   JsonObject user=json(HttpRequest.newBuilder(URI.create(API+"/users/@me")).timeout(Duration.ofSeconds(15)).header("Authorization","Bearer "+access).GET().build());
   String uid=get(user,"id"),name=get(user,"global_name"),username=get(user,"username"),avatar=get(user,"avatar");
   if(!uid.matches("[0-9]{17,20}")||username.isBlank())throw new IOException("Invalid profile");
   if(name.isBlank())name=username;
   if(communicationRequested&&profile!=null&&!uid.equals(profile.id())){fail(gen,"Authorize the currently linked Discord account");return;}
   boolean stored=false;
   synchronized(SESSION_LOCK){if(gen!=generation)return;if(!refresh.isBlank())try{DiscordVault.save(id,refresh,presence,communication);stored=true;}catch(Exception ignored){}}
   final boolean remembered=stored;
   Profile result=new Profile(uid,name,username);
   byte[] image=null;
   try{
    String url=avatar.matches("(a_)?[a-fA-F0-9]{32}")?"https://cdn.discordapp.com/avatars/"+uid+"/"+avatar+".png?size=64":"https://cdn.discordapp.com/embed/avatars/"+((Long.parseUnsignedLong(uid)>>>22)%6)+".png";
    var res=HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET().build(),HttpResponse.BodyHandlers.ofInputStream());
    try(var in=res.body()){if(res.statusCode()==200){byte[] b=in.readNBytes(262145);if(b.length<=262144)image=b;}}
   }catch(Exception ignored){}
   byte[] pixels=image;
   c.execute(()->{if(gen!=generation)return;clearTexture(c);if(pixels!=null)try{
    var im=class_1011.method_4309(new ByteArrayInputStream(pixels));avatarW=im.method_4307();avatarH=im.method_4323();
    if(avatarW>128||avatarH>128){im.close();}else{
     for(int y=0;y<avatarH;y++)for(int x=0;x<avatarW;x++){double dx=(x+.5)/avatarW-.5,dy=(y+.5)/avatarH-.5;if(dx*dx+dy*dy>.25)im.method_4305(x,y,0);}
     texture=c.method_1531().method_4617("pi_discord_avatar",new class_1043(im));
    }
   }catch(Exception ignored){}
    boolean celebrate=authorizing;profile=result;busy=false;authorizing=false;restoreChecked=true;if(celebrate)ProfileIsland.signedIn();refreshAt=remembered&&presence?System.currentTimeMillis()+renewIn*1000:0;communicationGranted=communication;if(presence)DiscordPresence.start(id,uid,access,communication);else DiscordPresence.stop();status=remembered?"Account linked - saved securely":"Connected for this session only";System.out.println("[PI Discord] profile loaded; persistent connection="+remembered);});
 }
 public static String fit(class_327 font,String s,int w){while(!s.isEmpty()&&font.method_1727(s)>w){int n=s.offsetByCodePoints(s.length(),-1);s=s.substring(0,n);}return s;}
 public static void rounded(class_332 ctx,int x,int y,int w,int h,int radius,int color){
  if(w<=0||h<=0)return;radius=Math.max(0,Math.min(radius,Math.min(w,h)/2));
  int run=0,previous=-1;
  for(int j=0;j<=h;j++){
   int in=-1;
   if(j<h){int d=Math.min(j,h-1-j);in=0;if(d<radius){double yy=radius-d-.5;in=(int)Math.ceil(radius-Math.sqrt(Math.max(0,radius*radius-yy*yy)));}}
   if(in!=previous){if(previous>=0&&w>2*previous)ctx.method_25294(x+previous,y+run,x+w-previous,y+j,color);run=j;previous=in;}
  }
 }
 public static int alpha(int color,float opacity){return (color&0xFFFFFF)|((int)Math.round(((color>>>24)&255)*Math.max(0,Math.min(1,opacity)))<<24);}
 public static void draw(class_332 ctx,class_310 c,class_327 font,int x,int y,int width){
  Profile p=profile;if(p==null||width<104)return;
  int w=Math.min(168,width),h=46;
  if(!LiquidGlass.draw(ctx,x,y,w,h,10,-10000,-10000,0))DiscordGlass.draw(ctx,x,y,w,h,10,0);
  drawContents(ctx,font,x,y,w,1);
 }
 public static void dockAvatar(class_332 ctx,class_327 font,int x,int y,int size){dockAvatar(ctx,font,x,y,size,1);}
 public static void dockAvatar(class_332 ctx,class_327 font,int x,int y,int size,float opacity){
  if(opacity<=.02f)return;
  if(texture!=null){
   ctx.method_51452();ctx.method_51422(1,1,1,opacity);
   try{ctx.method_25293(texture,x,y,size,size,0f,0f,avatarW,avatarH,avatarW,avatarH);ctx.method_51452();}
   finally{ctx.method_51422(1,1,1,1);}
  }else{rounded(ctx,x,y,size,size,size/2,alpha(0xFF5865F2,opacity));ctx.method_25300(font,"D",x+size/2,y+size/2-4,alpha(0xFFFFFFFF,opacity));}
  int d=Math.max(7,size*2/5);
  DiscordPresence.drawSized(ctx,x+size-d+1,y+size-d+1,d,opacity);
 }
 public static void drawContents(class_332 ctx,class_327 font,int x,int y,int w,float opacity){
  Profile p=profile;if(p==null||opacity<=.02f)return;
  rounded(ctx,x+5,y+7,32,32,16,alpha(0xFF5865F2,opacity));
  if(texture!=null){
   ctx.method_51452();ctx.method_51422(1,1,1,opacity);
   try{ctx.method_25293(texture,x+5,y+7,32,32,0f,0f,avatarW,avatarH,avatarW,avatarH);ctx.method_51452();}
   finally{ctx.method_51422(1,1,1,1);}
  }
  else ctx.method_25300(font,"D",x+21,y+18,alpha(0xFFFFFFFF,opacity));
  ctx.method_51433(font,fit(font,p.name(),w-49),x+42,y+7,alpha(0xFFFFFFFF,opacity),false);
  ctx.method_51433(font,fit(font,"@"+p.username(),w-49),x+42,y+19,alpha(0xFFB5BAC1,opacity),false);
  DiscordPresence.draw(ctx,x+27,y+30,opacity);ctx.method_51433(font,fit(font,DiscordPresence.label(),w-49),x+42,y+31,alpha(0xFFB5BAC1,opacity),false);
 }
}
