package dev.legacy.core;
import dev.legacy.modules.CombatModules.*;
import dev.legacy.modules.MovementModules.*;
import dev.legacy.modules.VisualModules.*;
import dev.legacy.modules.PlayerModules.*;
import dev.legacy.modules.UtilityModules.*;
import dev.legacy.LegacyClient;
import java.util.*;
public final class ModuleManager {
    private final Map<String,LegacyModule> modules=new LinkedHashMap<>();
    public void add(LegacyModule m){modules.put(m.name().toLowerCase(Locale.ROOT),m);}
    public Collection<LegacyModule> all(){return Collections.unmodifiableCollection(modules.values());}
    public LegacyModule get(String n){return modules.get(n.toLowerCase(Locale.ROOT));}
    public void toggle(String n){LegacyModule m=get(n);if(m!=null)m.toggle();}
    public void disableAll(){for(LegacyModule m:modules.values())m.setEnabled(false);LegacyClient.CONFIG.save();}
    public void tick(){if(LegacyClient.MC.player==null||LegacyClient.MC.level==null)return;
        for(LegacyModule m:modules.values())if(m.enabled())try{m.tick();}catch(Throwable t){m.setEnabled(false);System.err.println("[Legacy] "+m.name()+" disabled: "+t.getMessage());}
    }
    public void registerDefaults(){
        add(new AimAssist()); add(new AutoClicker()); add(new TriggerBot()); add(new WTap()); add(new PvPBot());
        add(new AutoSprint()); add(new NoFall()); add(new SafeWalk()); add(new InventoryWalk()); add(new SpeedAssist());
        add(new Fullbright()); add(new PlayerESP()); add(new Tracers()); add(new TargetHUD()); add(new Nametags());
        add(new AutoTotem()); add(new AutoEat()); add(new AutoTool()); add(new InventoryCleaner());
        add(new Coordinates()); add(new AntiAFK()); add(new ChatTimestamps()); add(new PanicGuard());
        add(new ProjectileWarning()); add(new ReachDisplay()); add(new VelocityDisplay()); add(new FriendProtect());
    }
}
