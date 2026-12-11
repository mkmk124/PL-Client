using System;
using System.Net;
using System.Net.Http;
using System.Collections.Generic;
using System.Threading;
using System.Threading.Tasks;
using System.Web.Script.Serialization;

namespace PLClient {
 sealed class Session {
  public string Name,Id,Token; public DateTime Expires;
 }
 sealed class ApiFailure:Exception {
  public readonly int Status;public readonly string Code;
  public ApiFailure(int status,string code):base("HTTP "+status){Status=status;Code=code;}
 }
 static class Authentication {
  static readonly HttpClient Http=new HttpClient(){Timeout=TimeSpan.FromSeconds(25)};
  static readonly JavaScriptSerializer Json=new JavaScriptSerializer();
  const string Base="https://login.microsoftonline.com/consumers/oauth2/v2.0/";
  static string S(Dictionary<string,object> d,string key){object v;return d.TryGetValue(key,out v)&&v!=null?Convert.ToString(v):"";}
  static int N(Dictionary<string,object> d,string key,int fallback){int n;return int.TryParse(S(d,key),out n)?n:fallback;}
  static async Task<Dictionary<string,object>> Read(HttpResponseMessage r){
   using(r){string content=await r.Content.ReadAsStringAsync();Dictionary<string,object> d;
    try{d=Json.Deserialize<Dictionary<string,object>>(content);}catch{d=new Dictionary<string,object>();}
    if(!r.IsSuccessStatusCode)throw new ApiFailure((int)r.StatusCode,S(d,"error"));return d;
   }
  }
  static async Task<Dictionary<string,object>> Form(string url,Dictionary<string,string> data,CancellationToken cancel){
   using(var body=new FormUrlEncodedContent(data)){return await Read(await Http.PostAsync(url,body,cancel));}
  }
  static async Task<Dictionary<string,object>> Post(string url,object payload,CancellationToken cancel){
   using(var request=new HttpRequestMessage(HttpMethod.Post,url)){
    request.Content=new StringContent(Json.Serialize(payload),System.Text.Encoding.UTF8,"application/json");
    request.Headers.TryAddWithoutValidation("x-xbl-contract-version","1");
    return await Read(await Http.SendAsync(request,cancel));
   }
  }
  static async Task<Dictionary<string,object>> Get(string url,string token,CancellationToken cancel){
   using(var request=new HttpRequestMessage(HttpMethod.Get,url)){
    request.Headers.Authorization=new System.Net.Http.Headers.AuthenticationHeaderValue("Bearer",token);
    return await Read(await Http.SendAsync(request,cancel));
   }
  }
  public static async Task<Session> SignIn(string app,Action<string> code,Action<string> progress,CancellationToken cancel){
   var d=await Form(Base+"devicecode",new Dictionary<string,string>{{"client_id",app},{"scope","XboxLive.signin offline_access"}},cancel);
   string device=S(d,"device_code"),user=S(d,"user_code");
   if(String.IsNullOrEmpty(device)||String.IsNullOrEmpty(user))throw new Exception("Microsoft did not return a sign-in code.");
   code(user);int interval=Math.Max(5,N(d,"interval",5));
   DateTime end=DateTime.UtcNow.AddSeconds(Math.Min(1200,N(d,"expires_in",900)));
   Dictionary<string,object> oauth=null;
   while(DateTime.UtcNow<end){
    await Task.Delay(interval*1000,cancel);
    try{oauth=await Form(Base+"token",new Dictionary<string,string>{{"grant_type","urn:ietf:params:oauth:grant-type:device_code"},{"client_id",app},{"device_code",device}},cancel);break;}
    catch(ApiFailure e){if(e.Code=="authorization_pending")continue;if(e.Code=="slow_down"){interval+=5;continue;}throw;}
   }
   if(oauth==null)throw new Exception("Microsoft sign-in expired.");
   string msa=S(oauth,"access_token");if(msa.Length==0)throw new Exception("No Microsoft access token returned.");
   progress("Signing in to Xbox Live...");
   var xbl=await Post("https://user.auth.xboxlive.com/user/authenticate",new {Properties=new {AuthMethod="RPS",SiteName="user.auth.xboxlive.com",RpsTicket="d="+msa},RelyingParty="http://auth.xboxlive.com",TokenType="JWT"},cancel);
   var xsts=await Post("https://xsts.auth.xboxlive.com/xsts/authorize",new {Properties=new {SandboxId="RETAIL",UserTokens=new[]{S(xbl,"Token")}},RelyingParty="rp://api.minecraftservices.com/",TokenType="JWT"},cancel);
   var claims=(Dictionary<string,object>)xsts["DisplayClaims"];
   var identities=(System.Collections.IList)claims["xui"];
   string uhs=S((Dictionary<string,object>)identities[0],"uhs");
   progress("Checking Minecraft access...");
   Dictionary<string,object> mc;
   try{mc=await Post("https://api.minecraftservices.com/authentication/login_with_xbox",new {identityToken="XBL3.0 x="+uhs+";"+S(xsts,"Token")},cancel);}
   catch(ApiFailure e){if(e.Status==403)throw new Exception("Minecraft rejected this application ID (403). PL needs its own approved Minecraft API registration.");throw;}
   string token=S(mc,"access_token");if(token.Length==0)throw new Exception("No Minecraft access token returned.");
   var ent=await Get("https://api.minecraftservices.com/entitlements/mcstore",token,cancel);
   object items; if(!ent.TryGetValue("items",out items)||!(items is System.Collections.IList)||((System.Collections.IList)items).Count==0)throw new Exception("No Minecraft entitlement found on this account.");
   var profile=await Get("https://api.minecraftservices.com/minecraft/profile",token,cancel);
   string id=S(profile,"id"),name=S(profile,"name");Guid uid;
   if(!Guid.TryParse(id,out uid)||String.IsNullOrWhiteSpace(name))throw new Exception("No valid Minecraft Java profile found.");
   return new Session{Name=name,Id=uid.ToString("N"),Token=token,Expires=DateTime.UtcNow.AddSeconds(Math.Max(60,N(mc,"expires_in",3600)-60))};
  }
 }
}
