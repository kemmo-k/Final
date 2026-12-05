package dev.legacy.modules;

import dev.legacy.LegacyClient;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.EntityHitResult;
import java.util.Comparator;

/** Shared target acquisition and rotation helpers used by combat modules. */
public final class Targeting {
    private Targeting() {}

    public static Player nearest(double range) {
        var p = LegacyClient.MC.player;
        var level = LegacyClient.MC.level;
        if (p == null || level == null) return null;
        return level.players().stream()
            .filter(t -> valid(p, t, range))
            .min(Comparator.comparingDouble(p::distanceTo))
            .orElse(null);
    }

    /** Scores targets using distance, health and armour; lower score wins. */
    public static Player bestCombatTarget(double range, String priority, Player current) {
        var p = LegacyClient.MC.player;
        var level = LegacyClient.MC.level;
        if (p == null || level == null) return null;
        return level.players().stream()
            .filter(t -> valid(p, t, range))
            .min(Comparator.comparingDouble(t -> score(p, t, priority, current)))
            .orElse(null);
    }

    /** Number of valid hostile players in range, excluding friends and spectators. */
    public static int countCombatTargets(double range) {
        var p = LegacyClient.MC.player;
        var level = LegacyClient.MC.level;
        if (p == null || level == null) return 0;
        int count = 0;
        for (Player candidate : level.players()) if (valid(p, candidate, range)) count++;
        return count;
    }

    /** Prefer the player explicitly under the crosshair when they are a valid target. */
    public static Player crosshairTarget(double range) {
        var p = LegacyClient.MC.player;
        if (p == null || !(LegacyClient.MC.hitResult instanceof EntityHitResult hit)) return null;
        if (!(hit.getEntity() instanceof Player candidate) || !valid(p, candidate, range)) return null;
        return candidate;
    }

    private static boolean valid(Player self, Player target, double range) {
        return target != self && target.isAlive() && !target.isSpectator()
            && !FriendProtect.isFriend(target) && self.distanceTo(target) <= range;
    }

    private static double score(Player self, Player target, String priority, Player current) {
        double distance = self.distanceTo(target);
        double health = target.getHealth() + target.getAbsorptionAmount();
        double armour = target.getArmorValue();
        double score = distance * 2.0;
        if ("LOW_HEALTH".equals(priority)) score += health * 1.8 - distance;
        else if ("LOW_ARMOUR".equals(priority)) score += armour * 1.5 - distance;
        else score += health * 0.08 + armour * 0.04;
        if (target == current) score -= 1.25; // reduce needless target switching
        if (!visible(target)) score += 2.0;
        return score;
    }

    public static boolean visible(Entity entity) {
        return LegacyClient.MC.player != null && LegacyClient.MC.player.hasLineOfSight(entity);
    }

    public static void face(Entity entity, float smooth) {
        var p = LegacyClient.MC.player;
        if (p == null) return;
        Vec3 d = entity.getEyePosition().subtract(p.getEyePosition());
        float yaw = (float) (Mth.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) (-Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180.0 / Math.PI);
        p.setYRot(p.getYRot() + Mth.wrapDegrees(yaw - p.getYRot()) * smooth);
        p.setXRot(p.getXRot() + Mth.wrapDegrees(pitch - p.getXRot()) * smooth);
    }
}
