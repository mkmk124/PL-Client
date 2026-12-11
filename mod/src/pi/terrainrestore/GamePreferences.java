package pi.terrainrestore;

import com.google.gson.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.*;

/** Per-Windows-user settings. No game data, account store, or credential directory is enumerated. */
public final class GamePreferences {
    private static final String CONFIGS = """
        appleskin.json5 badoptimizations.txt c2me.toml creativecore-client.json creativecore.json
        DistantHorizons.toml dynamic_fps.json entityculling.json fastquit.toml ferritecore.mixin.properties
        immediatelyfast.json iris-excluded.json iris.properties kirrisui.properties lithium.properties
        modernfix-mixins.properties modmenu.json moreculling.toml pi-liquidglass.properties
        scalablelux.properties seamlesschunks.properties sodium-extra-options.json sodium-extra.properties
        sodium-mixins.properties sodium-options.json structure_layout_optimizer.jsonc transition.json
        trender.json yacl.json5 dungeonconfig/dungeonconfig.json5 fabric/indigo-renderer.properties
        almanac/almanac.json5 almanac/colors.json5 letmedespawn/colors.json5 letmedespawn/letmedespawn.json5
        sound_physics_remastered/occlusion.properties sound_physics_remastered/reflectivity.properties
        sound_physics_remastered/soundphysics.properties sound_physics_remastered/sound_rates.properties
        """;
    private static final Set<String> LOCAL_OPTIONS = Set.of("lastServer","joinedFirstServer","tutorialStep",
            "onboardAccessibility","hideBundleTutorial","telemetryOptInExtra","skipMultiplayerWarning");
    private record Stamp(long time,long bytes) {}
    private final Path game, root, shared, checkpoint;
    private final Set<String> files = new LinkedHashSet<>();
    private final Map<String,Stamp> seen = new HashMap<>(), pending = new HashMap<>();
    private final Set<String> warned = new HashSet<>();
    private ScheduledExecutorService worker;

    public GamePreferences(Path gameDir, Path storage) throws IOException {
        game=gameDir.toRealPath(); root=storage.toAbsolutePath().normalize();
        shared=root.resolve("settings");
        try {
            String id=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(game.toString().getBytes(StandardCharsets.UTF_8)));
            checkpoint=root.resolve("profiles").resolve(id);
        } catch(NoSuchAlgorithmException e){ throw new AssertionError(e); }
        files.add("options.txt"); files.add("essential/config.toml"); files.add("pi-smartcache/settings.properties");
        for(String relative:CONFIGS.trim().split("\\s+")) files.add("config/"+relative);
        discoverShaderOptions();
    }
    private void discoverShaderOptions() throws IOException {
        for(Path parent:List.of(game,shared)){
            Path folder=parent.resolve("shaderpacks");
            if(!Files.isDirectory(folder))continue;
            try(var matches=Files.newDirectoryStream(folder,"*.txt")){
                for(Path p:matches)if(Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))
                    files.add("shaderpacks/"+p.getFileName());
            }
        }
    }
    private static String read(Path file) throws IOException {
        if(!Files.exists(file,LinkOption.NOFOLLOW_LINKS))return null;
        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.size(file)>4_194_304)
            throw new IOException("Unexpected preference file");
        return Files.readString(file);
    }
    private static void write(Path file,String text) throws IOException {
        if(Objects.equals(read(file),text))return;
        Files.createDirectories(file.getParent());
        Path tmp=Files.createTempFile(file.getParent(),".pl-prefs-",".tmp");
        try{
            Files.writeString(tmp,text);
            try{Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
    private static Stamp stamp(Path p) throws IOException {
        if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))return null;
        var a=Files.readAttributes(p,java.nio.file.attribute.BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
        return new Stamp(a.lastModifiedTime().to(TimeUnit.NANOSECONDS),a.size());
    }
    private static boolean structured(String n){
        return n.equals("options.txt")||n.equals("config/DistantHorizons.toml")||n.equals("essential/config.toml")
                ||n.endsWith(".properties")||n.startsWith("shaderpacks/");
    }
    private static boolean isLocal(String n,String key) {
        return n.equals("options.txt") && (key.startsWith("key_") || LOCAL_OPTIONS.contains(key))
                || n.equals("config/DistantHorizons.toml") && Set.of("serverKey","serverId","levelKeyPrefix").contains(key)
                || n.equals("essential/config.toml") && (key.startsWith("acknowledged_")
                    || key.equals("coinspurchasecreatorcode") || key.equals("previously_launched_with_container"));
    }
    // Use full TOML section names so similarly named options in different sections coexist.
    private static class Document {
        final LinkedHashMap<String,String> values=new LinkedHashMap<>();
        final List<String> lines=new ArrayList<>(), keys=new ArrayList<>(), sections=new ArrayList<>();
        final String newline;
        Document(String n,String text) {
            newline=text.contains("\r\n")?"\r\n":"\n";
            String section="";
            for(String line:text.lines().toList()){
                String t=line.strip(),k=null;
                if(n.endsWith(".toml") && t.startsWith("[") && t.endsWith("]")) section=t;
                else if(!t.isEmpty()&&!t.startsWith("#")&&!t.startsWith("!")){
                    int at=t.indexOf(n.equals("options.txt")?':':'=');
                    if(at>0){k=section+"\0"+t.substring(0,at).strip(); values.put(k,line);}
                }
                lines.add(line);keys.add(k);sections.add(section);
            }
        }
        String apply(Map<String,String> changes) {
            if(changes.isEmpty())return String.join(newline,lines)+newline;
            
            Map<String,List<String>> additions=new LinkedHashMap<>();
            for(var e:changes.entrySet())if(e.getValue()!=null&&!values.containsKey(e.getKey())){
                String section=e.getKey().substring(0,e.getKey().indexOf('\0'));
                additions.computeIfAbsent(section,k->new ArrayList<>()).add(e.getValue());
            }
            List<String> out=new ArrayList<>();String section="";
            for(int i=0;i<lines.size();i++){
                if(!section.equals(sections.get(i))){
                    append(out,additions.remove(section));section=sections.get(i);
                }
                String key=keys.get(i);
                if(key!=null&&changes.containsKey(key)){
                    String value=changes.get(key);if(value!=null)out.add(value);
                }else out.add(lines.get(i));
            }
            append(out,additions.remove(section));
            for(var e:additions.entrySet()){if(!e.getKey().isEmpty())out.add(e.getKey());append(out,e.getValue());}
            return String.join(newline,out)+newline;
        }
        private void append(List<String> dst,List<String> items){if(items!=null)dst.addAll(items);}
    }
    private static boolean filtered(String n){
        return n.equals("options.txt")||n.equals("config/DistantHorizons.toml")||n.equals("essential/config.toml");
    }
    private static Map<String,String> localKeys(String n,Document d){
        Map<String,String> out=new LinkedHashMap<>();
        d.values.forEach((k,v)->{if(isLocal(n,k.substring(k.indexOf('\0')+1)))out.put(k,v);});
        return out;
    }
    private static String clean(String n,String raw){
        if(raw==null||!filtered(n))return raw;
        var d=new Document(n,raw);var keys=localKeys(n,d);
        if(keys.isEmpty())return raw;
        keys.replaceAll((k,v)->null);return d.apply(keys);
    }
    private static String restoreLocal(String n,String sharedText,String raw){
        if(raw==null||!filtered(n))return sharedText;
        var keys=localKeys(n,new Document(n,raw));
        return keys.isEmpty()?sharedText:new Document(n,sharedText).apply(keys);
    }
    private static JsonElement mergeJson(JsonElement base,JsonElement local,JsonElement remote){
        if(Objects.equals(base,local))return remote;
        if(base==null||local==null||remote==null||!base.isJsonObject()||!local.isJsonObject()||!remote.isJsonObject())return local;
        JsonObject out=remote.getAsJsonObject().deepCopy(),a=base.getAsJsonObject(),b=local.getAsJsonObject();
        Set<String> keys=new LinkedHashSet<>(a.keySet());keys.addAll(b.keySet());
        for(String k:keys){
            JsonElement value=mergeJson(a.get(k),b.get(k),out.get(k));
            if(value==null)out.remove(k);else out.add(k,value);
        }
        return out;
    }
    private static String merge(String n,String base,String local,String remote){
        if(remote==null || Objects.equals(base,remote) || Objects.equals(local,remote))return local;
        if(base==null || Objects.equals(base,local))return remote;
        if(n.endsWith(".json")){
            try{
                var result=mergeJson(JsonParser.parseString(base),JsonParser.parseString(local),JsonParser.parseString(remote));
                return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(result)+"\n";
            }catch(JsonParseException e){return local;}
        }
        if(!structured(n))return local;
        var before=new Document(n,base);var after=new Document(n,local);var latest=new Document(n,remote);
        var all=new LinkedHashSet<>(before.values.keySet());all.addAll(after.values.keySet());
        Map<String,String> changes=new LinkedHashMap<>();
        for(String key:all)if(!Objects.equals(before.values.get(key),after.values.get(key)))
            changes.put(key,after.values.get(key));
        return changes.isEmpty()?remote:latest.apply(changes);
    }
    private static String clientDefaults(String name,String text){
        if(!name.equals("config/DistantHorizons.toml")||text==null)return text;
        var document=new Document(name,text);
        String key="[client.advanced.graphics.quality]\0lodChunkRenderDistanceRadius";
        String current=document.values.get(key);
        String number=Integer.toString(ClientRenderDefaults.LOD_CHUNK_RADIUS);
        if(current!=null){
            int eq=current.indexOf('='),comment=current.indexOf('#',eq+1);
            String value=current.substring(eq+1,comment<0?current.length():comment).strip();
            if(value.equals(number))return text;
            String line=current.substring(0,eq+1)+" "+number+(comment<0?"":" "+current.substring(comment));
            return document.apply(Map.of(key,line));
        }
        return document.apply(Map.of(key,"lodChunkRenderDistanceRadius = "+number));
    }
    private static String packagedDefaults(String name) throws IOException {
        try (var preset = GamePreferences.class.getResourceAsStream("/pl-client-defaults/" + name)) {
            return preset == null ? null : new String(preset.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void reconcile(String n,boolean opening) throws IOException {
        Path actual=game.resolve(n),central=shared.resolve(n),last=checkpoint.resolve(n);
        String raw=read(actual),local=clean(n,raw),remote=clean(n,read(central)),base=clean(n,read(last));
        // Older shared files included key mappings. Filter both sides of the three-way merge.
        // On first use, packaged preferences take the place of a previously saved shared copy.
        if(opening && remote==null && base==null)remote=packagedDefaults(n);
        if(!opening && (local==null||Objects.equals(local,base)&&Objects.equals(local,clientDefaults(n,local))))return;
        if(local==null && remote==null)return;
        String next=clientDefaults(n,local==null?remote:merge(n,base,local,remote));
        write(central,next);
        String disk=opening?next:clientDefaults(n,local);
        if(!Objects.equals(local,disk))write(actual,restoreLocal(n,disk,raw));
        write(last,disk);
    }
    private void warn(String n,Exception e){
        if(warned.add(n))System.err.println("[PL Preferences] "+n+": "+e.getClass().getSimpleName());
    }
    private synchronized void sync(boolean opening,boolean force) throws IOException {
        Files.createDirectories(root);
        discoverShaderOptions();
        Map<String,Stamp> changed=new LinkedHashMap<>();
        for(String n:files){
            try{
                Stamp now=stamp(game.resolve(n));
                if(opening||force||!Objects.equals(seen.get(n),now)){
                    if(opening||force||Objects.equals(pending.get(n),now))changed.put(n,now);
                    else pending.put(n,now);
                }
            }catch(IOException e){warn(n,e);}
        }
        if(changed.isEmpty())return;
        try(var channel=FileChannel.open(root.resolve("preferences.lock"),CREATE,WRITE);
            FileLock ignored=channel.lock()){
            for(var entry:changed.entrySet()){
                String n=entry.getKey();
                try{
                    reconcile(n,opening);
                    seen.put(n,opening?stamp(game.resolve(n)):entry.getValue());pending.remove(n);
                }catch(IOException e){warn(n,e);}
            }
        }
    }
    public void open() throws IOException {sync(true,false);}
    public void flush() throws IOException {sync(false,true);}
    public void start(){
        worker=Executors.newSingleThreadScheduledExecutor(r->{var t=new Thread(r,"PL preferences");t.setDaemon(true);return t;});
        worker.scheduleWithFixedDelay(()->{try{sync(false,false);}catch(Exception e){warn("sync",e);}},1,1,TimeUnit.SECONDS);
        Runtime.getRuntime().addShutdownHook(new Thread(()->{
            worker.shutdown();try{flush();}catch(Exception e){warn("shutdown",e);}
        },"PL preference save"));
    }
}
