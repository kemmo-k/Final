package dev.legacy.modules;
import dev.legacy.core.*;
public final class VisualModules {
    private VisualModules(){}
    public static class Fullbright extends LegacyModule {
        private double oldGamma;
        public Fullbright(){super("Fullbright","Raises client gamma while enabled.",Category.VISUAL);}
        public void onEnable(){oldGamma=mc.options.gamma().get();}
        public void tick(){mc.options.gamma().set(16.0);}
        public void onDisable(){mc.options.gamma().set(oldGamma);}
    }
    public static class PlayerESP extends LegacyModule {
        public PlayerESP(){super("PlayerESP","Player ESP feature toggle; render overlay integration is pending.",Category.VISUAL);}
    }
    public static class Tracers extends LegacyModule {
        public Tracers(){super("Tracers","Tracer feature toggle; world render integration is pending.",Category.VISUAL);}
    }
    public static class TargetHUD extends LegacyModule {
        public TargetHUD(){super("TargetHUD","Displays current target details in the HUD.",Category.VISUAL);}
    }
    public static class Nametags extends LegacyModule {
        public Nametags(){super("Nametags","Enhanced nametag toggle; render hook pending.",Category.VISUAL);}
    }
}
