package dev.legacy.core;

import net.minecraft.client.Minecraft;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class LegacyModule {
    protected final Minecraft mc = Minecraft.getInstance();
    private final String name, description;
    private final Category category;
    private boolean enabled;
    private final Map<String, Boolean> options = new LinkedHashMap<>();
    protected LegacyModule(String name, String description, Category category) {
        this.name=name; this.description=description; this.category=category;
    }
    public String name(){return name;}
    public String description(){return description;}
    public Category category(){return category;}
    public boolean enabled(){return enabled;}
    public void setEnabled(boolean v){ if(enabled==v)return; enabled=v; if(v)onEnable();else onDisable(); }
    public void toggle(){setEnabled(!enabled);}
    protected void onEnable(){}
    protected void onDisable(){}
    public void tick(){}
    protected void boolOption(String n, boolean v){options.put(n,v);}
    public boolean option(String n){return options.getOrDefault(n,false);}
    public Map<String,Boolean> options(){return options;}
}
