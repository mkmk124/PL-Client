package pi.terrainrestore;

import net.minecraft.*;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.Properties;
import static org.lwjgl.opengl.GL33C.*;

/**
 * PI Liquid Glass, first optical surface backend.
 * Original implementation: GPU-only half-resolution scene capture and
 * rounded-lens SDF compositing. No Apple assets or third-party shader code.
 */
public final class LiquidGlass {
 private static int program,vao,fbo,texture,tw,th,rainTexture;
 private static int uScene,uViewport,uRect,uRadius,uPointer,uHover,uScale,uMaterial,uAccent,uEnvironment,uWaterColor,uTime,uRainTexture,uKirriBase;
 private static boolean failed,reported,skipped,configured,enabled=true;
 private static int divisor=2;
 private static final java.util.Set<String> reportedSurfaces=new java.util.HashSet<>();
 private static final String VERTEX="""
 #version 150
 void main(){
   vec2 p=vec2(float((gl_VertexID << 1) & 2),float(gl_VertexID & 2));
   gl_Position=vec4(p*2.0-1.0,0.0,1.0);
 }
 """;
 private static final String FRAGMENT="""
 #version 150
 uniform sampler2D Scene;
 uniform vec2 Viewport;
 uniform vec4 Rect;
 uniform float Radius;
 uniform vec2 Pointer;
 uniform float Hover;
 uniform float Scale;
 uniform int Material;
 uniform vec3 Accent;
 uniform vec2 Environment;
 uniform vec3 WaterColor;
 uniform float Time;
 uniform sampler2D RainTexture;
 uniform int KirriBase;
 out vec4 FragColor;
 float shape(vec2 p){
   vec2 q=abs(p)-(Rect.zw*0.5-vec2(Radius));
   return length(max(q,0.0))+min(max(q.x,q.y),0.0)-Radius;
 }
 vec3 scene(vec2 p){return texture(Scene,clamp(p/Viewport,vec2(0.001),vec2(0.999))).rgb;}
 vec3 soft(vec2 p,float r){
   vec3 c=scene(p)*0.20;
   c+=(scene(p+vec2(r,0))+scene(p-vec2(r,0))+scene(p+vec2(0,r))+scene(p-vec2(0,r)))*0.12;
   c+=(scene(p+vec2(r,r)*0.707)+scene(p+vec2(-r,r)*0.707)+scene(p+vec2(r,-r)*0.707)+scene(p-vec2(r,r)*0.707))*0.08;
   return c;
 }
 // Sparse transparent water lenses, elongated by gravity.
 // The image texture is confined to the droplets, never applied to the dry glass.
 float hash(float a){return fract(sin(a*127.1+311.7)*43758.5453);}
 float trailPath(float y,float seed){return sin(y*.09+seed*6.28)*.88+sin(y*.19+seed*11.0)*.32;}
 float dropHeight(vec2 p,float spacing,float seed,float speed){
   float lane=floor(p.x/spacing);
   float rnd=hash(lane+seed);
   float cycle=78.0+42.0*hash(lane+seed+8.0);
   float travel=Time*speed*(.65+.70*rnd)+hash(lane+seed+2.0)*cycle;
   float yy=mod(travel,cycle);
   float dy=mod(p.y-yy+cycle*.5,cycle)-cycle*.5;
   float x0=spacing*(.26+.48*rnd);
   float dx=mod(p.x,spacing)-x0-trailPath(yy,rnd);
   float size=1.05+1.30*rnd;
   // Rounded bulging bead with a thinner upper shoulder and tapered wake.
   float width=size*mix(.68,1.08,smoothstep(-1.5,1.2,dy));
   float r=length(vec2(dx/width,dy/(size*1.52)));
   float bead=pow(max(0.0,1.0-r*r),.65);
   float lengthTrail=12.0+10.0*rnd;
   float trailDx=mod(p.x,spacing)-x0-trailPath(yy+dy,rnd);
   float taper=smoothstep(-lengthTrail,-2.0,dy);
   float trail=(1.0-smoothstep(.15,.55+.26*taper,abs(trailDx)))*taper*(1.0-smoothstep(-2.0,.4,dy))*.38;
   return max(bead,trail);
 }
 float waterHeight(vec2 p){
   return max(dropHeight(p,29.0,13.0,12.0),dropHeight(p+vec2(12.0,36.0),49.0,59.0,20.0)*.76);
 }
 void main(){
   vec2 pos=gl_FragCoord.xy;
   vec2 local=pos-(Rect.xy+Rect.zw*0.5);
   // Analytic light field, rendered in physical pixels with two Gaussian falloffs.
   // No low-resolution sprite or hard clipped edge; slow, subtle emissive breathing.
   if(Material==40){
    float r=length(local)/max(1.0,min(Rect.z,Rect.w)*.5);
    float pulse=.88+.12*sin(Time*2.15+Rect.x*.006);
    float halo=(.34*exp(-r*r*5.4)+.48*exp(-r*r*18.0))*(1.0-smoothstep(.73,1.0,r));
    vec3 emission=mix(Accent,vec3(1.0),.16*exp(-r*r*16.0));
    FragColor=vec4(emission,halo*pulse*Hover);return;
   }
   // Status shape and optical halo, anti-aliased at native framebuffer resolution.
   if(Material>=20){
    int status=Material-20;
    float radius=min(Rect.z,Rect.w)*.5;
    float inner=radius*.73;
    float circle=1.0-smoothstep(-.75,.75,length(local)-inner);
    if(status==3)circle*=smoothstep(-.75,.75,length(local-vec2(-inner*.43,inner*.48))-inner*.75);
    if(status==4){vec2 q=abs(local)-vec2(inner*.58,inner*.18);circle*=smoothstep(-.75,.75,max(q.x,q.y));}
    if(status==1||status==5)circle*=smoothstep(-.75,.75, length(local)-inner*.52);
    float distance=length(local);
    float coverage=1.0-smoothstep(-.75,.75,distance-radius);
    bool lit=status==0||status==3||status==4||status==6;
    float pulse=.88+.12*sin(Time*2.15+Rect.x*.006);
    float r=distance/max(radius,1.0);
    float halo=lit?(.27*exp(-max(0.0,r-.66)*max(0.0,r-.66)*2.8)+.20*exp(-max(0.0,r-.66)*max(0.0,r-.66)*12.0))*(1.0-smoothstep(2.0,2.7,r))*pulse:0.0;
    vec3 core=mix(Accent,vec3(1.0),.14*exp(-r*r*3.0)*pulse);
    vec3 badge=mix(vec3(.118,.122,.133),core,circle);
    float a=coverage+halo*(1.0-coverage);
    vec3 result=(badge*coverage+Accent*halo*(1.0-coverage))/max(a,.0001);
    FragColor=vec4(result,a*Hover);return;
   }
   float d=shape(local);
   if(d>0.8)discard;
   float coverage=1.0-smoothstep(-0.75,0.75,d);
   vec2 grad=vec2(shape(local+vec2(0.75,0))-shape(local-vec2(0.75,0)),shape(local+vec2(0,0.75))-shape(local-vec2(0,0.75)));
   vec2 n=grad/max(length(grad),0.0001);
   float bevel=max(3.0,Radius*0.72);
   float edge=1.0-smoothstep(0.0,bevel,max(0.0,-d));
   float rim=1.0-smoothstep(0.0,max(1.2,Scale*0.9),abs(d));
   float lightDir=dot(n,normalize(vec2(-0.48,0.88)));
   float wet=clamp(Environment.x,0.0,1.0),rain=clamp(Environment.y,0.0,1.0);
   // Submerged surfaces diffuse more strongly, using live water colour.
   vec2 refracted=pos-n*edge*edge*(5.2*Scale+Hover*1.6*Scale);
   float bead=0.0;float wetDetail=0.0;vec2 waterNormal=vec2(0.0);
   if(Material==0&&rain>.005){
    vec2 p=vec2(pos.x-Rect.x,Rect.y+Rect.w-pos.y)/max(1.0,Scale);
    bead=waterHeight(p)*rain;
    if(bead>.001){
     float e=.42;
     waterNormal=vec2(waterHeight(p+vec2(e,0))-waterHeight(p-vec2(e,0)),waterHeight(p+vec2(0,e))-waterHeight(p-vec2(0,e)))*rain;
     // Use the photograph only as tiny interior detail of the moving bead.
     wetDetail=(texture(RainTexture,vec2(p.x/48.0,(p.y-Time*12.0)/80.0)).r-.5)*bead;
     refracted+=vec2(waterNormal.x,-waterNormal.y)*3.2*Scale;
    }
   }
   vec3 optical=mix(soft(refracted,mix(3.8,11.0,wet)*Scale),scene(refracted),edge*mix(.64,.16,wet));
   float luminance=dot(optical,vec3(0.2126,0.7152,0.0722));
   optical=mix(optical,vec3(luminance),mix(.64,.12,wet));
   // Smoked neutral charcoal: retain real background contrast under the material.
   vec3 glass=mix(optical,vec3(0.105,0.108,0.116),0.68);
   // Blend the real rendered water backdrop and the biome fog colour.
   vec3 underwater=mix(optical,WaterColor,.24)*.67;
   glass=mix(glass,underwater,wet*.90);
   // Clear water: localized lens distortion, directional shadow and fine highlight.
   // Everywhere outside the beads is exactly the original glass material.
   if(bead>.001){
    vec3 dropScene=scene(refracted);
    glass=mix(glass,mix(glass,dropScene,.38),min(1.0,bead*.82));
    float light=dot(waterNormal,vec2(-.52,-.72));
    glass+=vec3(clamp(light*.115,-.075,.095)+wetDetail*.045);
    glass-=vec3(bead*.018);
   }
   float top=clamp(local.y/max(1.0,Rect.w)+0.5,0.0,1.0);
   float pointerGlow=exp(-length((pos-Pointer)/max(1.0,Rect.w))*3.0)*Hover;
   glass+=vec3(0.022*top+0.028*pointerGlow);
   glass+=vec3(edge*max(0.0,lightDir)*0.065+rim*(0.045+0.085*max(0.0,lightDir)+0.055*pointerGlow));
   glass-=vec3(edge*max(0.0,-lightDir)*0.038);
   if(Material>=10){
    int status=Material-10;
    float cut=1.0;
    if(status==3){float hole=length(local-vec2(-Rect.z*.25,Rect.w*.26))-Rect.w*.37;cut=smoothstep(-.75,.75,hole);}
    if(status==4){vec2 q=abs(local)-vec2(Rect.z*.27,Rect.w*.09);cut=smoothstep(-.75,.75,max(q.x,q.y));}
    if(status==1||status==5){cut=smoothstep(-.75,.75,length(local)-Rect.w*.28);}
    FragColor=vec4(Accent,coverage*cut);return;
   }
   if(Material>0){
    // A thin nested lens over the already composited outer glass, not a second opaque tint.
    vec3 neutral=mix(optical,vec3(luminance),mix(.85,.20,wet));
    float selected=Material==2?1.0:0.0;
    float ghost=Material==4?1.0:0.0;
    vec3 surface=mix(neutral,mix(vec3(.30,.30,.31),WaterColor*.7,wet*.75),.20+.12*selected);
    surface+=vec3(.025+selected*.065+Hover*.055+top*.018);
    surface+=vec3(rim*(.10+.10*max(0.0,lightDir)+.04*Hover)+edge*max(0.0,lightDir)*.045);
    if(Material==3)surface=mix(surface,vec3(.38,.17,.19),.30);
    float opacity=ghost*(Hover*.32)+(1.0-ghost)*(.52+.14*selected+.12*Hover);
    FragColor=vec4(clamp(surface,0.0,1.0),coverage*opacity);return;
   }
   // Kirri owns the normal material. Only water/rain modify its already-rendered glass.
   if(KirriBase==1){
    if(wet<.001&&bead<.001)discard;
    vec3 base=scene(pos);
    vec3 underwaterColor=mix(soft(pos,11.0*Scale),WaterColor,.24);
    vec3 effect=mix(base,underwaterColor,wet*.85);
    if(bead>.001){
     effect=mix(effect,scene(refracted),bead*.45);
     effect+=vec3(clamp(dot(waterNormal,vec2(-.52,-.72))*.115,-.075,.095)+wetDetail*.045-bead*.018);
    }
    FragColor=vec4(mix(base,clamp(effect,0.0,1.0),coverage*max(wet,bead)),1.0);
    return;
   }
   FragColor=vec4(mix(scene(pos),clamp(glass,0.0,1.0),coverage),1.0);
 }
 """;
 private static void settings(){
  if(configured)return;configured=true;
  try{
   var path=net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("pi-liquidglass.properties");
   Properties p=new Properties();
   if(Files.isRegularFile(path)){try(var in=Files.newInputStream(path)){p.load(in);}}
   enabled=Boolean.parseBoolean(p.getProperty("enabled","true"));
   divisor="low".equalsIgnoreCase(p.getProperty("quality","balanced"))?4:2;
   if(!Files.exists(path)){
    p.setProperty("enabled","true");p.setProperty("quality","balanced");
    try(var out=Files.newOutputStream(path)){p.store(out,"PI Liquid Glass: enabled true/false; quality low/balanced; restart to apply");}
   }
  }catch(Exception e){System.out.println("[PI Liquid Glass] config unavailable; using defaults");}
 }
 private static int shader(int type,String source){
  int id=glCreateShader(type);
  try{
   glShaderSource(id,source);glCompileShader(id);
   if(glGetShaderi(id,GL_COMPILE_STATUS)==GL_FALSE)throw new IllegalStateException(glGetShaderInfoLog(id));
   return id;
  }catch(Throwable e){glDeleteShader(id);throw e;}
 }
 private static void init(){
  if(program!=0)return;
  int vs=0,fs=0;
  try{
   vs=shader(GL_VERTEX_SHADER,VERTEX);fs=shader(GL_FRAGMENT_SHADER,FRAGMENT);
   program=glCreateProgram();glAttachShader(program,vs);glAttachShader(program,fs);glLinkProgram(program);
   if(glGetProgrami(program,GL_LINK_STATUS)==GL_FALSE)throw new IllegalStateException(glGetProgramInfoLog(program));
   uScene=glGetUniformLocation(program,"Scene");uViewport=glGetUniformLocation(program,"Viewport");
   uRect=glGetUniformLocation(program,"Rect");uRadius=glGetUniformLocation(program,"Radius");
   uPointer=glGetUniformLocation(program,"Pointer");uHover=glGetUniformLocation(program,"Hover");uScale=glGetUniformLocation(program,"Scale");uMaterial=glGetUniformLocation(program,"Material");uAccent=glGetUniformLocation(program,"Accent");uEnvironment=glGetUniformLocation(program,"Environment");uWaterColor=glGetUniformLocation(program,"WaterColor");uTime=glGetUniformLocation(program,"Time");uRainTexture=glGetUniformLocation(program,"RainTexture");uKirriBase=glGetUniformLocation(program,"KirriBase");
   vao=glGenVertexArrays();fbo=glGenFramebuffers();texture=glGenTextures();loadRainTexture();
   if(vao==0||fbo==0||texture==0)throw new IllegalStateException("GPU resource allocation failed");
  }finally{if(vs!=0)glDeleteShader(vs);if(fs!=0)glDeleteShader(fs);}
 }
 private static void loadRainTexture(){
  try(var stream=LiquidGlass.class.getResourceAsStream("/assets/pi_terrainrestore/textures/gui/rain_relief.zlib")){
   if(stream==null)throw new IllegalStateException("Rain texture missing");
   byte[] packed;
   try(var inflater=new java.util.zip.InflaterInputStream(stream)){packed=inflater.readAllBytes();}
   if(packed.length!=1920)throw new IllegalStateException("Rain texture size: "+packed.length);
   try(MemoryStack stack=MemoryStack.stackPush()){
    ByteBuffer pixels=stack.malloc(48*80);
    for(byte v:packed){pixels.put((byte)(((v>>>4)&15)*17));pixels.put((byte)((v&15)*17));}pixels.flip();
    rainTexture=glGenTextures();
    glActiveTexture(GL_TEXTURE1);glBindTexture(GL_TEXTURE_2D,rainTexture);glBindSampler(1,0);
    glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_MIRRORED_REPEAT);
    glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_MIRRORED_REPEAT);
    glBindBuffer(GL_PIXEL_UNPACK_BUFFER,0);
    int alignment=glGetInteger(GL_UNPACK_ALIGNMENT),rowLength=glGetInteger(GL_UNPACK_ROW_LENGTH),skipRows=glGetInteger(GL_UNPACK_SKIP_ROWS),skipPixels=glGetInteger(GL_UNPACK_SKIP_PIXELS);
    try{
     glPixelStorei(GL_UNPACK_ALIGNMENT,1);glPixelStorei(GL_UNPACK_ROW_LENGTH,0);glPixelStorei(GL_UNPACK_SKIP_ROWS,0);glPixelStorei(GL_UNPACK_SKIP_PIXELS,0);
     glTexImage2D(GL_TEXTURE_2D,0,GL_R8,48,80,0,GL_RED,GL_UNSIGNED_BYTE,pixels);
    }finally{
     glPixelStorei(GL_UNPACK_ALIGNMENT,alignment);glPixelStorei(GL_UNPACK_ROW_LENGTH,rowLength);glPixelStorei(GL_UNPACK_SKIP_ROWS,skipRows);glPixelStorei(GL_UNPACK_SKIP_PIXELS,skipPixels);
     glActiveTexture(GL_TEXTURE0);
    }
   }
   System.out.println("[PI Liquid Glass] image-derived rain relief loaded: 48x80");
  }catch(java.io.IOException e){throw new IllegalStateException("Rain texture unavailable",e);}
 }
 private static void targets(int width,int height){
  int w=Math.max(1,width/divisor),h=Math.max(1,height/divisor);
  if(w==tw&&h==th)return;
  glBindTexture(GL_TEXTURE_2D,texture);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
  glBindBuffer(GL_PIXEL_UNPACK_BUFFER,0);
  glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,w,h,0,GL_RGBA,GL_UNSIGNED_BYTE,0L);
  glBindFramebuffer(GL_DRAW_FRAMEBUFFER,fbo);
  glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,texture,0);
  glDrawBuffer(GL_COLOR_ATTACHMENT0);
  if(glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER)!=GL_FRAMEBUFFER_COMPLETE)throw new IllegalStateException("Glass framebuffer incomplete");
  tw=w;th=h;
 }
 private static void enable(int cap,boolean on){if(on)glEnable(cap);else glDisable(cap);}
 private static final class State implements AutoCloseable {
  final int draw=glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING),read=glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
  final int oldProgram=glGetInteger(GL_CURRENT_PROGRAM),oldVao=glGetInteger(GL_VERTEX_ARRAY_BINDING);
  final int active=glGetInteger(GL_ACTIVE_TEXTURE),unpack=glGetInteger(GL_PIXEL_UNPACK_BUFFER_BINDING);
  final int[] view=new int[4],scissorBox=new int[4];
  final boolean blend=glIsEnabled(GL_BLEND),depth=glIsEnabled(GL_DEPTH_TEST),scissor=glIsEnabled(GL_SCISSOR_TEST),cull=glIsEnabled(GL_CULL_FACE),stencil=glIsEnabled(GL_STENCIL_TEST),srgb=glIsEnabled(GL_FRAMEBUFFER_SRGB);
  final boolean[] mask=new boolean[4];
  final int tex,sampler,tex1,sampler1;
  final int srcRgb=glGetInteger(GL_BLEND_SRC_RGB),dstRgb=glGetInteger(GL_BLEND_DST_RGB),srcAlpha=glGetInteger(GL_BLEND_SRC_ALPHA),dstAlpha=glGetInteger(GL_BLEND_DST_ALPHA);
  final int eqRgb=glGetInteger(GL_BLEND_EQUATION_RGB),eqAlpha=glGetInteger(GL_BLEND_EQUATION_ALPHA);
  State(){
   glGetIntegerv(GL_VIEWPORT,view);glGetIntegerv(GL_SCISSOR_BOX,scissorBox);
   try(MemoryStack stack=MemoryStack.stackPush()){
    ByteBuffer b=stack.malloc(4);glGetBooleanv(GL_COLOR_WRITEMASK,b);
    for(int i=0;i<4;i++)mask[i]=b.get(i)!=0;
   }
   glActiveTexture(GL_TEXTURE1);tex1=glGetInteger(GL_TEXTURE_BINDING_2D);sampler1=glGetInteger(GL_SAMPLER_BINDING);
   glActiveTexture(GL_TEXTURE0);tex=glGetInteger(GL_TEXTURE_BINDING_2D);sampler=glGetInteger(GL_SAMPLER_BINDING);
  }
  public void close(){
   glBindFramebuffer(GL_DRAW_FRAMEBUFFER,draw);glBindFramebuffer(GL_READ_FRAMEBUFFER,read);
   glUseProgram(oldProgram);glBindVertexArray(oldVao);
   glActiveTexture(GL_TEXTURE0);glBindTexture(GL_TEXTURE_2D,tex);glBindSampler(0,sampler);glActiveTexture(GL_TEXTURE1);glBindTexture(GL_TEXTURE_2D,tex1);glBindSampler(1,sampler1);glActiveTexture(active);
   glBindBuffer(GL_PIXEL_UNPACK_BUFFER,unpack);
   glScissor(scissorBox[0],scissorBox[1],scissorBox[2],scissorBox[3]);
   enable(GL_BLEND,blend);enable(GL_DEPTH_TEST,depth);enable(GL_SCISSOR_TEST,scissor);enable(GL_CULL_FACE,cull);enable(GL_STENCIL_TEST,stencil);enable(GL_FRAMEBUFFER_SRGB,srgb);
   glBlendFuncSeparate(srcRgb,dstRgb,srcAlpha,dstAlpha);glBlendEquationSeparate(eqRgb,eqAlpha);glColorMask(mask[0],mask[1],mask[2],mask[3]);
  }
 }
 private static void environment(class_310 c){
  GlassEnvironment.update(c);
  boolean wallpaper=c.field_1755 instanceof DiscordScreen||c.field_1755 instanceof DiscordConfirmScreen;
  glUniform2f(uEnvironment,wallpaper?0:GlassEnvironment.water(),wallpaper?0:GlassEnvironment.rain());
  glUniform3f(uWaterColor,GlassEnvironment.r(),GlassEnvironment.g(),GlassEnvironment.b());
  glUniform1f(uTime,GlassEnvironment.time());glUniform1i(uRainTexture,1);glActiveTexture(GL_TEXTURE1);glBindTexture(GL_TEXTURE_2D,rainTexture);glBindSampler(1,0);glActiveTexture(GL_TEXTURE0);
 }
 public static boolean draw(class_332 ctx,int x,int y,int w,int h,int radius,int mx,int my,float hover){
  settings();
  if(w<5||h<5)return false;
  boolean nativeBase=KirriTheme.surface(ctx,x,y,w,h,radius,hover);
  if(!enabled||failed)return nativeBase;
  var client=class_310.method_1551();
  GlassEnvironment.update(client);
  boolean wallpaper=client.field_1755 instanceof DiscordScreen||client.field_1755 instanceof DiscordConfirmScreen;
  if(nativeBase&&(wallpaper||(GlassEnvironment.water()<.006f&&GlassEnvironment.rain()<.006f)))return true;
  try{
   ctx.method_51452();
   var c=class_310.method_1551();
   var main=c.method_1522();
   // Only the final main GUI framebuffer, not Iris shadow or intermediate passes.
   if(main==null||main.field_1476<=0||glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING)!=main.field_1476){
    if(!skipped){skipped=true;System.out.println("[PI Liquid Glass] non-main render target; using safe glass");}return nativeBase;
   }
   try(State s=new State()){
    int width=s.view[2],height=s.view[3];
    if(s.view[0]!=0||s.view[1]!=0||width<4||height<4||ctx.method_51421()<1||ctx.method_51443()<1)return nativeBase;
    float sx=width/(float)ctx.method_51421(),sy=height/(float)ctx.method_51443();
    var mat=ctx.method_51448().method_23760().method_23761();
    Vector3f a=mat.transformPosition(x,y,0,new Vector3f()),b=mat.transformPosition(x+w,y+h,0,new Vector3f());
    float left=Math.min(a.x,b.x)*sx,right=Math.max(a.x,b.x)*sx;
    float bottom=height-Math.max(a.y,b.y)*sy,top=height-Math.min(a.y,b.y)*sy;
    int l=Math.max(0,(int)Math.floor(left-2)),r=Math.min(width,(int)Math.ceil(right+2));
    int lo=Math.max(0,(int)Math.floor(bottom-2)),hi=Math.min(height,(int)Math.ceil(top+2));
    if(s.scissor){l=Math.max(l,s.scissorBox[0]);r=Math.min(r,s.scissorBox[0]+s.scissorBox[2]);lo=Math.max(lo,s.scissorBox[1]);hi=Math.min(hi,s.scissorBox[1]+s.scissorBox[3]);}
    if(r<=l||hi<=lo)return nativeBase;
    init();targets(width,height);
    glDisable(GL_SCISSOR_TEST);glDisable(GL_FRAMEBUFFER_SRGB);
    glBindFramebuffer(GL_READ_FRAMEBUFFER,s.draw);glBindFramebuffer(GL_DRAW_FRAMEBUFFER,fbo);
    if(glGetInteger(GL_READ_BUFFER)==GL_NONE)throw new IllegalStateException("Main framebuffer has no read color buffer");
    glBlitFramebuffer(0,0,width,height,0,0,tw,th,GL_COLOR_BUFFER_BIT,GL_LINEAR);
    glBindFramebuffer(GL_DRAW_FRAMEBUFFER,s.draw);
    glEnable(GL_SCISSOR_TEST);glScissor(l,lo,r-l,hi-lo);
    glDisable(GL_BLEND);glDisable(GL_DEPTH_TEST);glDisable(GL_CULL_FACE);glDisable(GL_STENCIL_TEST);
    glColorMask(true,true,true,false);
    glUseProgram(program);environment(c);glBindVertexArray(vao);glBindTexture(GL_TEXTURE_2D,texture);glBindSampler(0,0);
    glUniform1i(uScene,0);glUniform2f(uViewport,width,height);glUniform4f(uRect,left,bottom,right-left,top-bottom);
    float scale=Math.min(sx,sy);
    glUniform1f(uRadius,Math.max(1,Math.min(radius*scale,Math.min(right-left,top-bottom)*0.5f)));
    glUniform1i(uKirriBase,nativeBase?1:0);glUniform1i(uMaterial,0);glUniform1f(uScale,scale);glUniform2f(uPointer,mx*sx,height-my*sy);glUniform1f(uHover,Math.max(0,Math.min(1,hover)));
    glDrawArrays(GL_TRIANGLES,0,3);
    if(!reported){reported=true;System.out.println("[PI Liquid Glass] optical compositor active; backdrop="+tw+"x"+th+"; rounded SDF lens, refraction and GPU blur");}
    String surface=c.field_1755==null?"gameplay HUD":c.field_1755 instanceof class_465?"inventory":c.field_1755 instanceof class_442?"home":"other screen";
    if(reportedSurfaces.add(surface))System.out.println("[PI Liquid Glass] optical surface active: "+surface);
    return true;
   }
  }catch(Throwable e){
   failed=true;System.err.println("[PI Liquid Glass] safe fallback for this session: "+e);return nativeBase;
  }
 }

 public record Control(float x,float y,float w,float h,float radius,float hover,int kind,int color){}
 /** One shared backdrop capture for the entire expanded panel, before foreground labels. */
 public static boolean controls(class_332 ctx,java.util.List<Control> items,int mx,int my){
  settings();if(items.isEmpty())return false;
  // Native themed controls, with PI's anti-aliased badges left untouched.
  var remaining=new java.util.ArrayList<Control>();
  boolean nativeDrawn=false;
  for(Control item:items){
   if(item.kind==5&&KirriTheme.surface(ctx,Math.round(item.x),Math.round(item.y),Math.round(item.w),Math.round(item.h),Math.round(item.radius),0))nativeDrawn=true;
   else if(item.kind<10&&item.kind!=4&&item.kind!=5&&KirriTheme.button(ctx,Math.round(item.x),Math.round(item.y),Math.round(item.w),Math.round(item.h),item.kind==2||item.hover>.5f,true))nativeDrawn=true;
   else remaining.add(item);
  }
  if(remaining.isEmpty())return nativeDrawn;
  items=remaining;
  if(!enabled||failed)return false;
  try{
   ctx.method_51452();
   var c=class_310.method_1551();var main=c.method_1522();
   if(main==null||main.field_1476<=0||glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING)!=main.field_1476)return false;
   try(State s=new State()){
    int width=s.view[2],height=s.view[3];
    if(s.view[0]!=0||s.view[1]!=0||width<4||height<4||ctx.method_51421()<1||ctx.method_51443()<1)return false;
    float sx=width/(float)ctx.method_51421(),sy=height/(float)ctx.method_51443(),scale=Math.min(sx,sy);
    var mat=ctx.method_51448().method_23760().method_23761();
    boolean badgesOnly=items.stream().allMatch(item->item.kind>=20);
    init();
    glDisable(GL_SCISSOR_TEST);glDisable(GL_FRAMEBUFFER_SRGB);
    if(!badgesOnly){
     targets(width,height);
     glBindFramebuffer(GL_READ_FRAMEBUFFER,s.draw);glBindFramebuffer(GL_DRAW_FRAMEBUFFER,fbo);
     if(glGetInteger(GL_READ_BUFFER)==GL_NONE)throw new IllegalStateException("Missing control backdrop");
     glBlitFramebuffer(0,0,width,height,0,0,tw,th,GL_COLOR_BUFFER_BIT,GL_LINEAR);
     glBindFramebuffer(GL_DRAW_FRAMEBUFFER,s.draw);
    }
    glEnable(GL_SCISSOR_TEST);glEnable(GL_BLEND);
    glBlendEquationSeparate(GL_FUNC_ADD,GL_FUNC_ADD);
    glBlendFuncSeparate(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA,GL_ONE,GL_ONE_MINUS_SRC_ALPHA);
    glDisable(GL_DEPTH_TEST);glDisable(GL_CULL_FACE);glDisable(GL_STENCIL_TEST);glColorMask(true,true,true,false);
    glUseProgram(program);environment(c);glBindVertexArray(vao);glBindTexture(GL_TEXTURE_2D,texture);glBindSampler(0,0);
    glUniform1i(uKirriBase,0);glUniform1i(uScene,0);glUniform2f(uViewport,width,height);glUniform1f(uScale,scale);glUniform2f(uPointer,mx*sx,height-my*sy);
    for(Control item:items){
     if(item.w<=0||item.h<=0)continue;
     Vector3f a=mat.transformPosition(item.x,item.y,0,new Vector3f()),b=mat.transformPosition(item.x+item.w,item.y+item.h,0,new Vector3f());
     float left=Math.min(a.x,b.x)*sx,right=Math.max(a.x,b.x)*sx,bottom=height-Math.max(a.y,b.y)*sy,top=height-Math.min(a.y,b.y)*sy;
     float pad=item.kind>=20&&item.kind<40?Math.max(2,Math.min(right-left,top-bottom)*.9f):2;
     int l=Math.max(0,(int)Math.floor(left-pad)),r=Math.min(width,(int)Math.ceil(right+pad)),lo=Math.max(0,(int)Math.floor(bottom-pad)),hi=Math.min(height,(int)Math.ceil(top+pad));
     if(s.scissor){l=Math.max(l,s.scissorBox[0]);r=Math.min(r,s.scissorBox[0]+s.scissorBox[2]);lo=Math.max(lo,s.scissorBox[1]);hi=Math.min(hi,s.scissorBox[1]+s.scissorBox[3]);}
     if(r<=l||hi<=lo)continue;
     glScissor(l,lo,r-l,hi-lo);glUniform4f(uRect,left,bottom,right-left,top-bottom);
     glUniform1f(uRadius,item.kind>=20?Math.min(right-left,top-bottom)*.5f:Math.max(1,Math.min(item.radius*scale,Math.min(right-left,top-bottom)*.5f)));
     glUniform1f(uHover,Math.max(0,Math.min(1,item.hover)));glUniform1i(uMaterial,item.kind);
     glUniform3f(uAccent,((item.color>>16)&255)/255f,((item.color>>8)&255)/255f,(item.color&255)/255f);
     glDrawArrays(GL_TRIANGLES,0,3);
    }
    if(badgesOnly){if(reportedSurfaces.add("profile badge"))System.out.println("[PI Liquid Glass] smooth profile status badge active; no backdrop capture");}else if(reportedSurfaces.add("social controls"))System.out.println("[PI Liquid Glass] shared optical social controls active; one backdrop per panel");
    return true;
   }
  }catch(Throwable e){failed=true;System.err.println("[PI Liquid Glass] control fallback: "+e);return false;}
 }

 public static void close(){
  try{if(program!=0)glDeleteProgram(program);if(vao!=0)glDeleteVertexArrays(vao);if(fbo!=0)glDeleteFramebuffers(fbo);if(texture!=0)glDeleteTextures(texture);if(rainTexture!=0)glDeleteTextures(rainTexture);}
  catch(Throwable ignored){}
  program=vao=fbo=texture=tw=th=rainTexture=0;
 }
}
