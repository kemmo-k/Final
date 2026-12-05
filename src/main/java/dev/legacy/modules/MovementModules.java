package dev.legacy.modules;
import dev.legacy.core.*;
public final class MovementModules {
    private MovementModules(){}
    public static class AutoSprint extends LegacyModule {
        public AutoSprint(){super("AutoSprint","Maintains sprint while moving forward.",Category.MOVEMENT);}
        public void tick(){if(mc.options.keyUp.isDown())mc.player.setSprinting(true);}
    }
    public static class NoFall extends LegacyModule {
        public NoFall(){super("NoFall","Fall-distance monitor; server-authoritative damage is not bypassed.",Category.MOVEMENT);}
        public void tick(){if(mc.player.fallDistance>3.0f)mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Legacy: fall risk"),true);}
    }
    public static class SafeWalk extends LegacyModule {
        public SafeWalk(){super("SafeWalk","Safe-walk state; edge movement hook reserved.",Category.MOVEMENT);}
    }
    public static class InventoryWalk extends LegacyModule {
        public InventoryWalk(){super("InventoryWalk","Inventory movement state.",Category.MOVEMENT);}
    }
    public static class SpeedAssist extends LegacyModule {
        public SpeedAssist(){super("SpeedAssist","Vanilla sprint and jump movement assistance.",Category.MOVEMENT);}
        public void tick(){if(mc.options.keyUp.isDown()&&mc.player.onGround())mc.player.setSprinting(true);}
    }
}
