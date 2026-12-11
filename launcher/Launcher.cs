using System;
using System.IO;
using System.Net;
using System.Collections.Generic;
using System.Linq;
using System.Threading;
using System.Threading.Tasks;
using System.Diagnostics;
using System.Drawing;
using System.Windows.Forms;
using System.Web.Script.Serialization;
using System.Security.Cryptography;

[assembly: System.Reflection.AssemblyTitle("PL Client Launcher")]
[assembly: System.Reflection.AssemblyProduct("PL Client")]
[assembly: System.Reflection.AssemblyCompany("Frankly Frank")]
[assembly: System.Reflection.AssemblyVersion("0.83.1.0")]
[assembly: System.Reflection.AssemblyFileVersion("0.83.1.0")]
[assembly: System.Reflection.AssemblyInformationalVersion("0.83.1")]

namespace PLClient {
 static class Program {
  [STAThread] static void Main(string[] args) {
   ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;
   Application.EnableVisualStyles();Application.SetCompatibleTextRenderingDefault(false);
   bool first;using(var gate=new Mutex(true,"Local\\PLClientLauncher",out first)){
    if(!first)return;
    try{Application.Run(new Launcher(AppDomain.CurrentDomain.BaseDirectory));}
    catch(Exception e){MessageBox.Show("PL launcher could not start: "+e.Message,"PL client");}
   }
  }
 }
 sealed class Launcher:Form {
  readonly string root,game,settings;readonly JavaScriptSerializer json=new JavaScriptSerializer(){MaxJsonLength=8000000};
  Dictionary<string,object> manifest;string clientId="";int ram=4096;Session account;CancellationTokenSource cancel;Process running;
  readonly Color bg=Color.FromArgb(16,23,30),panel=Color.FromArgb(30,42,52),muted=Color.FromArgb(160,176,187),mint=Color.FromArgb(128,216,188),white=Color.FromArgb(240,245,245);
  Panel body;Label status,accountLabel;Button play,sign;string page="Home";bool busy,launching;string validation="";
  public Launcher(string path){
   root=Path.GetFullPath(path);game=Path.Combine(root,"game");settings=Path.Combine(root,"launcher-settings.json");
   Text="PL client - By Frankly Frank";ClientSize=new Size(880,550);MinimumSize=new Size(790,500);StartPosition=FormStartPosition.CenterScreen;
   BackColor=bg;ForeColor=white;Font=new Font("Segoe UI",10);AutoScaleMode=AutoScaleMode.Dpi;
   try{Icon=new Icon(Path.Combine(root,"branding","pl-client.ico"));}catch{}
   manifest=json.Deserialize<Dictionary<string,object>>(File.ReadAllText(Path.Combine(root,"installation.json")));
   try{var cfg=json.Deserialize<Dictionary<string,object>>(File.ReadAllText(settings));clientId=Convert.ToString(cfg["clientId"]);ram=Math.Max(2048,Math.Min(12288,Convert.ToInt32(cfg["ram"])));}catch{}
   var side=new Panel{Dock=DockStyle.Left,Width=174,BackColor=Color.FromArgb(21,31,40),Padding=new Padding(14)};Controls.Add(side);
   side.Controls.Add(Label("PL CLIENT",16,22,148,39,19,mint,true));side.Controls.Add(Label("BY FRANKLY FRANK",18,65,148,20,8,muted,true));
   int top=113;foreach(string n in new[]{"Home","Mods","Settings","Diagnostics"}){string nav=n;side.Controls.Add(Button(n,16,top,142,36,()=>ShowPage(nav)));top+=45;}
   body=new Panel{Dock=DockStyle.Fill,Padding=new Padding(25),BackColor=bg,AutoScroll=true};Controls.Add(body);body.BringToFront();
   FormClosing+=(s,e)=>{if(cancel!=null)cancel.Cancel();account=null;};
   ShowPage("Home");
  }
  Button Button(string text,int x,int y,int w,int h,Action action){
   var b=new Button{Text=text,Location=new Point(x,y),Size=new Size(w,h),FlatStyle=FlatStyle.Flat,BackColor=panel,ForeColor=white,Cursor=Cursors.Hand};b.FlatAppearance.BorderSize=0;b.Click+=(s,e)=>action();return b;
  }
  Label Label(string t,int x,int y,int w,int h,int font,Color c,bool bold=false){return new Label{Text=t,Location=new Point(x,y),Size=new Size(w,h),ForeColor=c,Font=new Font("Segoe UI",font,bold?FontStyle.Bold:FontStyle.Regular)};}
  void Add(Control c){body.Controls.Add(c);}
  void ShowPage(string next){
   page=next;while(body.Controls.Count>0)body.Controls[0].Dispose();status=null;accountLabel=null;play=null;sign=null;
   Add(Label(next=="Home"?"Welcome to PL client":next,27,24,620,48,23,white,true));
   if(next=="Home"){
    var hero=new Panel{Location=new Point(28,85),Size=new Size(590,130),BackColor=panel,Anchor=AnchorStyles.Top|AnchorStyles.Left|AnchorStyles.Right};Add(hero);
    var pic=new PictureBox{Location=new Point(14,14),Size=new Size(100,100),SizeMode=PictureBoxSizeMode.Zoom};using(var im=Image.FromFile(Path.Combine(root,"branding","pl-client.png")))pic.Image=new Bitmap(im);hero.Controls.Add(pic);
    hero.Controls.Add(Label("PL CLIENT",132,15,420,38,21,mint,true));hero.Controls.Add(Label("Minecraft 1.21.1  /  Fabric 0.20.1  /  V83.1",134,60,430,23,10,muted));
    hero.Controls.Add(Label("Independent Windows installation",134,87,430,23,10,white));
    accountLabel=Label("",30,239,600,26,12,white,true);Add(accountLabel);
    sign=Button("Microsoft sign-in",30,280,245,43,()=>BeginSignIn());Add(sign);
    play=Button("PLAY",288,280,200,43,()=>Launch());play.BackColor=Color.FromArgb(48,118,97);play.Font=new Font("Segoe UI",14,FontStyle.Bold);Add(play);
    status=Label("",30,339,590,82,10,muted);status.Anchor=AnchorStyles.Top|AnchorStyles.Left|AnchorStyles.Right;Add(status);
    Add(Button("Open game folder",30,430,200,36,()=>OpenFolder(game)));RefreshHome();
   }else if(next=="Mods"){
    var list=new ListBox{Location=new Point(28,85),Size=new Size(590,340),Anchor=AnchorStyles.Top|AnchorStyles.Bottom|AnchorStyles.Left|AnchorStyles.Right,BackColor=panel,ForeColor=white,BorderStyle=BorderStyle.None};
    foreach(var f in Directory.GetFiles(Path.Combine(game,"mods"),"*.jar").OrderBy(x=>x))list.Items.Add(Path.GetFileName(f));Add(list);Add(Button("Open mods folder",28,435,205,36,()=>OpenFolder(Path.Combine(game,"mods"))));
   }else if(next=="Settings"){
    Add(Label("Microsoft application (client) ID",29,89,590,25,11,white,true));
    var input=new TextBox{Text=clientId,Location=new Point(30,119),Size=new Size(550,28),BackColor=panel,ForeColor=white,BorderStyle=BorderStyle.FixedSingle};Add(input);
    Add(Label("Use PL's own approved public-client registration. No client secret or copied launcher credentials.",30,155,580,55,10,muted));
    Add(Label("Maximum memory (MB)",30,221,450,25,11,white,true));var mem=new NumericUpDown{Location=new Point(30,252),Width=145,Minimum=2048,Maximum=12288,Increment=512,Value=ram,BackColor=panel,ForeColor=white};Add(mem);
    Add(Button("Save settings",30,307,180,40,()=>{Guid id;if(!String.IsNullOrWhiteSpace(input.Text)&&!Guid.TryParse(input.Text.Trim(),out id)){MessageBox.Show("Enter a valid Microsoft application ID.");return;}if(clientId!=input.Text.Trim()){if(cancel!=null)cancel.Cancel();account=null;}clientId=input.Text.Trim();ram=(int)mem.Value;File.WriteAllText(settings,json.Serialize(new {clientId=clientId,ram=ram}));ShowPage("Home");}));
    Add(Label("Microsoft and Discord sign-ins are independent. This launcher does not save access or refresh tokens.",30,370,585,65,10,muted));
   }else{
    var outp=new TextBox{Multiline=true,ReadOnly=true,ScrollBars=ScrollBars.Vertical,Location=new Point(28,85),Size=new Size(590,310),Anchor=AnchorStyles.Top|AnchorStyles.Left|AnchorStyles.Right|AnchorStyles.Bottom,BackColor=panel,ForeColor=white,BorderStyle=BorderStyle.None,Text="Independent installation: "+root+"\r\nMinecraft 1.21.1 / Fabric 0.20.1 / V83.1\r\n"+validation};Add(outp);
    Add(Button("Verify installation",28,414,205,37,async ()=>{outp.Text="Verifying library checksums...";try{validation=await Task.Run(()=>Verify());if(!outp.IsDisposed)outp.Text=validation;}catch(Exception e){if(!outp.IsDisposed)outp.Text="Verification failed: "+e.Message;}}));
    Add(Button("Open logs",245,414,160,37,()=>OpenFolder(Path.Combine(game,"logs"))));
   }
  }
  void OpenFolder(string p){Directory.CreateDirectory(p);Process.Start(new ProcessStartInfo(p){UseShellExecute=true});}
  void RefreshHome(){
   if(page!="Home"||status==null)return;bool valid=account!=null&&account.Expires>DateTime.UtcNow;
   accountLabel.Text=valid?"Signed in as "+account.Name:"Microsoft account required";
   sign.Text=busy?"Cancel sign-in":valid?"Switch account":"Microsoft sign-in";sign.Enabled=!launching;
   play.Enabled=valid&&!busy&&!launching&&(running==null||running.HasExited);
   status.Text=busy?"Waiting for Microsoft authorization...":valid?"Ready to launch directly using the independent Java runtime.":String.IsNullOrWhiteSpace(clientId)?"Add PL's approved Microsoft application ID in Settings to unlock genuine Minecraft sign-in.":"Sign in to verify your Minecraft Java account.";
  }
  void Progress(string t){if(status!=null)status.Text=t;}
  async void BeginSignIn(){
   if(busy){if(cancel!=null)cancel.Cancel();return;}
   Guid id;if(!Guid.TryParse(clientId,out id)){ShowPage("Settings");return;}
   account=null;busy=true;cancel=new CancellationTokenSource();RefreshHome();
   try{
    account=await Authentication.SignIn(clientId,code=>{
     Progress("Microsoft code: "+code+"  -  https://microsoft.com/devicelogin");
     try{Clipboard.SetText(code);Process.Start(new ProcessStartInfo("https://microsoft.com/devicelogin"){UseShellExecute=true});}catch{}
     MessageBox.Show(this,"Enter this code on Microsoft's sign-in page:\r\n\r\n"+code+"\r\n\r\nOnly enter it at Microsoft's official site.","Microsoft sign-in",MessageBoxButtons.OK,MessageBoxIcon.Information);
    },Progress,cancel.Token);
   }catch(OperationCanceledException){Progress("Sign-in cancelled.");}
   catch(ApiFailure e){MessageBox.Show(this,"Microsoft/Xbox authorization failed (HTTP "+e.Status+"). Check the approved application registration and account settings.","Sign-in failed");}
   catch(Exception e){MessageBox.Show(this,e.Message,"Sign-in failed");}
   finally{busy=false;cancel.Dispose();cancel=null;RefreshHome();}
  }
  string SafePath(string rel){string p=Path.GetFullPath(Path.Combine(root,rel.Replace('/',Path.DirectorySeparatorChar)));if(!p.StartsWith(root,StringComparison.OrdinalIgnoreCase))throw new Exception("Unsafe installation path");return p;}
  string Verify(){
   int n=0;foreach(object obj in (System.Collections.IList)manifest["files"]){var f=(Dictionary<string,object>)obj;var p=SafePath(Convert.ToString(f["path"]));if(!File.Exists(p)||new FileInfo(p).Length!=Convert.ToInt64(f["size"]))throw new Exception("Missing or damaged library: "+Path.GetFileName(p));using(var sha=SHA256.Create())using(var stream=File.OpenRead(p)){string h=BitConverter.ToString(sha.ComputeHash(stream)).Replace("-","").ToLowerInvariant();if(h!=Convert.ToString(f["sha256"]))throw new Exception("Checksum failed: "+Path.GetFileName(p));}n++;}
   if(!File.Exists(SafePath("runtime/bin/javaw.exe"))||!File.Exists(SafePath("assets/indexes/17.json")))throw new Exception("Runtime or asset index missing");
   int mods=Directory.GetFiles(Path.Combine(game,"mods"),"*.jar").Length;
   return "Verified "+n+" game libraries against SHA-256.\r\n"+mods+" installed mods.\r\nJava runtime and asset index present.\r\nNo Prism Launcher process is required.";
  }
  static string Quote(string s){
   if(s.IndexOf('"')>=0||s.EndsWith("\\"))throw new Exception("Unsupported launch argument");
   return "\""+s+"\"";
  }
  async void Launch(){
   if(account==null||account.Expires<=DateTime.UtcNow){account=null;RefreshHome();return;}
   if(launching||(running!=null&&!running.HasExited))return;
   launching=true;RefreshHome();
   try{
    Progress("Checking installation...");validation=await Task.Run(()=>Verify());
    if(account==null||account.Expires<=DateTime.UtcNow)throw new Exception("Sign-in expired. Sign in again.");
    string cp=String.Join(";",((System.Collections.IList)manifest["classpath"]).Cast<object>().Select(v=>SafePath(Convert.ToString(v))));
    var args=new List<string>{"-Xms1024M","-Xmx"+ram+"M","-XX:+UseShenandoahGC","-Dfabric.development=false","-Dminecraft.launcher.brand=PLClient","-Dminecraft.launcher.version="+Application.ProductVersion,"-cp",cp,Convert.ToString(manifest["mainClass"]),"--username",account.Name,"--version","1.21.1","--gameDir",game,"--assetsDir",SafePath("assets"),"--assetIndex","17","--uuid",account.Id,"--accessToken",account.Token,"--userType","msa","--versionType","release","--width","854","--height","480"};
    var psi=new ProcessStartInfo(SafePath("runtime/bin/javaw.exe"),String.Join(" ",args.Select(Quote))){WorkingDirectory=game,UseShellExecute=false};
    if(psi.Arguments.Length>30000)throw new Exception("Launch command too long.");
    running=Process.Start(psi);running.EnableRaisingEvents=true;running.Exited+=(s,e)=>{try{BeginInvoke((Action)(()=>{RefreshHome();Progress("Minecraft exited. See Diagnostics for game logs.");}));}catch{}};
    Progress("Minecraft running from PL client. No Prism launcher involved.");
   }catch(Exception e){MessageBox.Show(this,e.Message,"Launch failed");}
   finally{launching=false;RefreshHome();if(running!=null&&!running.HasExited)Progress("Minecraft is running from PL client.");}
  }
 }
}
