package dev.legacy.core;
import com.google.gson.*;
import dev.legacy.LegacyClient;
import java.nio.file.*;
public final class ConfigManager {
    private final Path file=Path.of("config","legacy","modules.json");
    public void save(){
        JsonObject root=new JsonObject();
        for(LegacyModule m:LegacyClient.MODULES.all()){
            JsonObject item=new JsonObject();item.addProperty("enabled",m.enabled());
            JsonObject opts=new JsonObject();m.options().forEach(opts::addProperty);item.add("options",opts);root.add(m.name(),item);
        }
        try{Files.createDirectories(file.getParent());Files.writeString(file,new GsonBuilder().setPrettyPrinting().create().toJson(root));}
        catch(Exception e){System.err.println("[Legacy] Save failed: "+e);}
    }
    public void load(){
        if(!Files.exists(file))return;
        try{JsonObject root=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for(LegacyModule m:LegacyClient.MODULES.all())if(root.has(m.name())){
                JsonObject o=root.getAsJsonObject(m.name());if(o.has("enabled"))m.setEnabled(o.get("enabled").getAsBoolean());
                if(o.has("options"))for(var e:o.getAsJsonObject("options").entrySet())m.options().put(e.getKey(),e.getValue().getAsBoolean());
            }
        }catch(Exception e){System.err.println("[Legacy] Load failed: "+e);}
    }
}
