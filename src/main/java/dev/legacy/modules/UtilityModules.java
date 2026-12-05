package dev.legacy.modules;
import dev.legacy.core.*;
public final class UtilityModules {
    private UtilityModules(){}
    public static class Coordinates extends LegacyModule {
        public Coordinates(){super("Coordinates","Coordinate HUD toggle.",Category.UTILITY);}
    }
    public static class AntiAFK extends LegacyModule {
        public AntiAFK(){super("AntiAFK","Anti-AFK helper toggle.",Category.UTILITY);}
    }
    public static class ChatTimestamps extends LegacyModule {
        public ChatTimestamps(){super("ChatTimestamps","Chat timestamp display toggle.",Category.UTILITY);}
    }
    public static class PanicGuard extends LegacyModule {
        public PanicGuard(){super("PanicGuard","Panic key disables every module.",Category.UTILITY);}
    }
    public static class ProjectileWarning extends LegacyModule {
        public ProjectileWarning(){super("ProjectileWarning","Projectile awareness toggle.",Category.UTILITY);}
    }
    public static class ReachDisplay extends LegacyModule {
        public ReachDisplay(){super("ReachDisplay","Shows no altered server reach; vanilla reach remains authoritative.",Category.COMBAT);}
    }
    public static class VelocityDisplay extends LegacyModule {
        public VelocityDisplay(){super("VelocityDisplay","Velocity information toggle.",Category.UTILITY);}
    }
    public static class FriendProtect extends LegacyModule {
        private static final java.util.Set<java.util.UUID> FRIENDS=new java.util.HashSet<>();
        public FriendProtect(){super("FriendProtect","Excludes locally marked friends from automated targeting.",Category.UTILITY);}
        public static boolean isFriend(net.minecraft.world.entity.player.Player p){return FRIENDS.contains(p.getUUID());}
        public static void add(net.minecraft.world.entity.player.Player p){FRIENDS.add(p.getUUID());}
        public static void remove(net.minecraft.world.entity.player.Player p){FRIENDS.remove(p.getUUID());}
    }
}
