package dev.legacy.modules;
import dev.legacy.core.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.ClickType;

public final class CombatModules {
    private CombatModules(){}
    public static class AimAssist extends LegacyModule {
        public AimAssist(){super("AimAssist","Smooth visible-target tracking.",Category.COMBAT);}
        public void tick(){Player t=Targeting.nearest(4.2);if(t!=null&&Targeting.visible(t))Targeting.face(t,.12f);}
    }
    public static class AutoClicker extends LegacyModule {
        int delay=0;public AutoClicker(){super("AutoClicker","Timed attacks on a visible nearby target.",Category.COMBAT);boolOption("requireVisible",true);}
        public void tick(){if(++delay<3)return;delay=0;Player t=Targeting.nearest(3.0);
            if(t!=null&&(!option("requireVisible")||Targeting.visible(t))&&mc.gameMode!=null){mc.gameMode.attack(mc.player,t);mc.player.swing(InteractionHand.MAIN_HAND);}}
    }
    public static class TriggerBot extends LegacyModule {
        public TriggerBot(){super("TriggerBot","Attacks a living entity under the crosshair.",Category.COMBAT);}
        public void tick(){if(mc.hitResult instanceof EntityHitResult hit&&hit.getEntity() instanceof LivingEntity e&&e!=mc.player&&e.isAlive()&&mc.gameMode!=null){mc.gameMode.attack(mc.player,e);mc.player.swing(InteractionHand.MAIN_HAND);}}
    }
    public static class WTap extends LegacyModule {
        int phase;public WTap(){super("WTap","Sprint reset timing near a target.",Category.COMBAT);}
        public void tick(){if(Targeting.nearest(3.0)!=null){phase=(phase+1)%8;if(phase==0)mc.player.setSprinting(false);if(phase==2)mc.player.setSprinting(true);}}
    }
    public static class PvPBot extends LegacyModule {
        public enum State { SEARCH, APPROACH, ENGAGE, HEAL, RETREAT, ESCAPE }
        private State state = State.SEARCH;
        private Player target;
        private int attackTicks, lostSightTicks, healTicks, strafeTicks, jumpResetTicks, totemCooldown;
        private int previousSlot = -1, pearlCooldown, pearlRestoreTicks, pearlSlot = -1;
        private boolean useKeyWasDown, forwardWasDown, driveInputActive, strafeInputActive;
        private boolean leftWasDown, rightWasDown, jumpWasDown, strafeLeft;
        private String status = "OFF";

        public PvPBot() {
            super("PvPBot", "Automated combat controller with target selection, spacing, healing and escape behaviour.", Category.COMBAT);
            boolOption("autoAim", true); boolOption("autoAttack", true);
            boolOption("autoWeapon", true); boolOption("autoHeal", true);
            boolOption("retreatAtLowHealth", true); boolOption("retreatOnMultiple", true);
            boolOption("sprintReset", true); boolOption("autoSprint", true);
            boolOption("keepTarget", true); boolOption("requireLineOfSight", true);
            boolOption("useGoldenApple", true); boolOption("autoPearl", true); boolOption("autoTotem", true); boolOption("projectileAwareness", true);
            boolOption("priorityLowHealth", false); boolOption("priorityLowArmour", false);
            boolOption("manualTargetPriority", true); boolOption("adaptiveStrafe", true);
            boolOption("jumpReset", false); boolOption("axeShieldBreak", true);
        }

        public State state() { return state; }
        public Player target() { return target; }
        public String status() { return status; }

        @Override public void onEnable() {
            state = State.SEARCH; target = null; attackTicks = lostSightTicks = healTicks = 0;
            previousSlot = -1; pearlCooldown = pearlRestoreTicks = 0; pearlSlot = -1; totemCooldown = 0;
            useKeyWasDown = mc.options != null && mc.options.keyUse.isDown();
            forwardWasDown = mc.options != null && mc.options.keyUp.isDown();
            leftWasDown = mc.options != null && mc.options.keyLeft.isDown();
            rightWasDown = mc.options != null && mc.options.keyRight.isDown();
            jumpWasDown = mc.options != null && mc.options.keyJump.isDown();
            driveInputActive = strafeInputActive = false;
            strafeTicks = jumpResetTicks = 0; strafeLeft = false;
            status = "SEARCHING";
        }

        @Override public void onDisable() {
            stopUse(); releaseDriveInput(); releaseStrafeInput(); releaseJumpInput();
            if (mc.player != null) {
                if (pearlSlot >= 0) mc.player.getInventory().setSelectedSlot(pearlSlot);
                else if (previousSlot >= 0) mc.player.getInventory().setSelectedSlot(previousSlot);
            }
            previousSlot = pearlSlot = -1; target = null; state = State.SEARCH; status = "OFF";
        }

        @Override public void tick() {
            if (mc.player == null || mc.level == null || mc.gameMode == null || mc.options == null) return;
            if (pearlCooldown > 0) pearlCooldown--;
            if (totemCooldown > 0) totemCooldown--;
            if (option("autoTotem") && mc.player.getHealth() <= 10.0f && totemCooldown == 0) {
                equipOffhandTotem(); totemCooldown = 20;
            }
            if (option("projectileAwareness") && incomingProjectileThreat()) {
                state = State.ESCAPE; status = "EVADING PROJECTILE";
                if (option("autoSprint")) mc.player.setSprinting(true);
                driveForward(false); applyAdaptiveStrafe();
                if (option("jumpReset")) applyJumpReset();
                return;
            }
            if (pearlRestoreTicks > 0 && --pearlRestoreTicks == 0 && pearlSlot >= 0) {
                mc.player.getInventory().setSelectedSlot(pearlSlot); pearlSlot = -1;
            }

            int threats = Targeting.countCombatTargets(8.0);
            boolean critical = mc.player.getHealth() <= 6.0f;
            if (option("autoPearl") && critical && threats > 0 && pearlCooldown == 0 && tryPearlEscape()) return;

            if (option("autoHeal") && option("useGoldenApple") && mc.player.getHealth() <= 8.0f
                    && selectHotbarItem(Items.GOLDEN_APPLE)) {
                if (healTicks == 0) useKeyWasDown = mc.options.keyUse.isDown();
                state = State.HEAL; status = "HEALING"; releaseDriveInput(); releaseStrafeInput(); releaseJumpInput();
                mc.options.keyUse.setDown(true); healTicks++;
                if (healTicks >= 32 || mc.player.getHealth() >= mc.player.getMaxHealth() - 1.0f) {
                    stopUse(); healTicks = 0; restoreCombatWeapon(); state = State.SEARCH;
                }
                return;
            }
            if (healTicks > 0) { stopUse(); healTicks = 0; restoreCombatWeapon(); }

            if (option("retreatAtLowHealth") && mc.player.getHealth() <= 5.0f
                    || option("retreatOnMultiple") && threats >= 3 && mc.player.getHealth() <= 10.0f) {
                state = State.RETREAT; status = critical ? "RETREATING - LOW HEALTH" : "RETREATING - OUTNUMBERED";
                stopUse(); releaseStrafeInput(); releaseJumpInput();
                Player danger = Targeting.bestCombatTarget(8.0, "NEAREST", target);
                if (danger != null) { faceAwayFrom(danger, .28f); driveForward(true); }
                else driveForward(false);
                if (option("autoSprint")) mc.player.setSprinting(true);
                return;
            }

            Player candidate = option("manualTargetPriority") ? Targeting.crosshairTarget(8.0) : null;
            if (candidate == null) candidate = Targeting.bestCombatTarget(8.0, priority(), target);
            if (candidate == null) {
                target = null; state = State.SEARCH; status = "SEARCHING";
                stopUse(); driveForward(false); releaseStrafeInput(); releaseJumpInput();
                restoreCombatWeapon(); attackTicks = 0; return;
            }
            if (!option("keepTarget") || target == null || !target.isAlive()
                    || mc.player.distanceTo(target) > 8.0f) target = candidate;
            else if (candidate != target && (option("manualTargetPriority") && candidate == Targeting.crosshairTarget(8.0)
                    || mc.player.distanceTo(candidate) + 2.0f < mc.player.distanceTo(target))) target = candidate;

            double distance = mc.player.distanceTo(target);
            boolean visible = Targeting.visible(target);
            if (visible) lostSightTicks = 0; else lostSightTicks++;
            if (option("requireLineOfSight") && lostSightTicks > 35) {
                target = null; state = State.SEARCH; status = "SEARCHING - TARGET OBSCURED";
                driveForward(false); releaseStrafeInput(); releaseJumpInput(); restoreCombatWeapon(); return;
            }

            if (option("autoWeapon")) selectBestWeapon(target);
            if (option("autoAim") && visible) Targeting.face(target, distance > 4.0 ? .16f : .25f);

            if (distance > 3.05) {
                state = State.APPROACH; status = "APPROACHING " + target.getName().getString();
                if (option("autoSprint")) mc.player.setSprinting(true);
                if (visible) driveForward(true); else driveForward(false);
                releaseStrafeInput(); releaseJumpInput(); attackTicks = 0; return;
            }

            driveForward(false);
            if (option("adaptiveStrafe")) applyAdaptiveStrafe(); else releaseStrafeInput();
            if (option("jumpReset")) applyJumpReset(); else releaseJumpInput();
            state = State.ENGAGE; status = "ENGAGING " + target.getName().getString();
            if (option("autoAttack") && (!option("requireLineOfSight") || visible)
                    && distance <= 3.05 && mc.player.getAttackStrengthScale(0.5f) >= .92f) {
                mc.gameMode.attack(mc.player, target); mc.player.swing(InteractionHand.MAIN_HAND);
                attackTicks++;
                if (option("sprintReset")) {
                    if (attackTicks % 2 == 0) mc.player.setSprinting(false);
                    else if (option("autoSprint")) mc.player.setSprinting(true);
                }
            }
        }

        private boolean tryPearlEscape() {
            int slot = findHotbarItem(Items.ENDER_PEARL);
            if (slot < 0) return false;
            pearlSlot = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(slot);
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            mc.player.swing(InteractionHand.MAIN_HAND);
            pearlRestoreTicks = 2; pearlCooldown = 100;
            state = State.ESCAPE; status = "PEARL ESCAPE";
            releaseDriveInput(); releaseStrafeInput(); releaseJumpInput();
            return true;
        }

        /** Swap a carried totem into the offhand using the normal inventory click protocol. */
        private void equipOffhandTotem() {
            if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
            var inv = mc.player.getInventory();
            for (int i = 0; i < 36; i++) {
                if (!inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) continue;
                int menuSlot = i < 9 ? 36 + i : i;
                mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,
                        menuSlot, 40, ClickType.SWAP, mc.player);
                return;
            }
        }

        /** Predicts whether a nearby non-owned projectile will pass close to the player soon. */
        private boolean incomingProjectileThreat() {
            Vec3 playerPos = mc.player.position();
            for (Projectile projectile : mc.level.getEntitiesOfClass(Projectile.class,
                    mc.player.getBoundingBox().inflate(10.0), p -> p.isAlive() && p.getOwner() != mc.player)) {
                Vec3 velocity = projectile.getDeltaMovement();
                double speedSq = velocity.lengthSqr();
                if (speedSq < 0.0004) continue;
                Vec3 toPlayer = playerPos.subtract(projectile.position());
                double time = toPlayer.dot(velocity) / speedSq;
                if (time <= 0.0 || time > 1.0) continue;
                Vec3 closest = projectile.position().add(velocity.scale(time));
                if (closest.distanceTo(playerPos) < 1.35) return true;
            }
            return false;
        }

        private String priority() {
            if (option("priorityLowHealth")) return "LOW_HEALTH";
            if (option("priorityLowArmour")) return "LOW_ARMOUR";
            return "NEAREST";
        }

        private void selectBestWeapon(Player enemy) {
            var inv = mc.player.getInventory(); int best = inv.getSelectedSlot();
            boolean shield = option("axeShieldBreak") && enemy.isBlocking();
            for (int i = 0; i < 9; i++) {
                ItemStack stack = inv.getItem(i); if (stack.isEmpty()) continue;
                if (shield && stack.getItem() instanceof AxeItem) { best = i; break; }
                if (!shield && stack.getItem() instanceof SwordItem) { best = i; break; }
                if (!shield && best == inv.getSelectedSlot() && stack.getItem() instanceof AxeItem) best = i;
            }
            if (best != inv.getSelectedSlot()) { if (previousSlot < 0) previousSlot = inv.getSelectedSlot(); inv.setSelectedSlot(best); }
        }

        private int findHotbarItem(net.minecraft.world.item.Item item) {
            for (int i = 0; i < 9; i++) if (mc.player.getInventory().getItem(i).is(item)) return i;
            return -1;
        }
        private boolean selectHotbarItem(net.minecraft.world.item.Item item) {
            int slot = findHotbarItem(item); if (slot < 0) return false;
            if (previousSlot < 0) previousSlot = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(slot); return true;
        }
        private void stopUse() { if (mc.options != null) mc.options.keyUse.setDown(useKeyWasDown); }
        private void driveForward(boolean active) {
            if (active && !driveInputActive) forwardWasDown = mc.options.keyUp.isDown();
            mc.options.keyUp.setDown(active || (driveInputActive && forwardWasDown));
            if (!active) mc.options.keyUp.setDown(forwardWasDown);
            driveInputActive = active;
        }
        private void releaseDriveInput() {
            if (mc.options != null && driveInputActive) mc.options.keyUp.setDown(forwardWasDown);
            driveInputActive = false;
        }
        private void applyAdaptiveStrafe() {
            if (!strafeInputActive) { leftWasDown = mc.options.keyLeft.isDown(); rightWasDown = mc.options.keyRight.isDown(); strafeInputActive = true; }
            if (++strafeTicks >= 9) { strafeTicks = 0; strafeLeft = !strafeLeft; }
            mc.options.keyLeft.setDown(strafeLeft || leftWasDown);
            mc.options.keyRight.setDown(!strafeLeft || rightWasDown);
        }
        private void releaseStrafeInput() {
            if (mc.options != null && strafeInputActive) { mc.options.keyLeft.setDown(leftWasDown); mc.options.keyRight.setDown(rightWasDown); }
            strafeInputActive = false;
        }
        private void applyJumpReset() {
            if (!jumpWasDown) jumpWasDown = mc.options.keyJump.isDown();
            if (++jumpResetTicks >= 12) { jumpResetTicks = 0; mc.options.keyJump.setDown(true); }
            else if (jumpResetTicks == 2) mc.options.keyJump.setDown(jumpWasDown);
        }
        private void releaseJumpInput() { if (mc.options != null) mc.options.keyJump.setDown(jumpWasDown); jumpResetTicks = 0; }
        private void restoreCombatWeapon() {
            if (mc.player != null && previousSlot >= 0 && pearlSlot < 0) { mc.player.getInventory().setSelectedSlot(previousSlot); previousSlot = -1; }
        }
        private void faceAwayFrom(Player enemy, float smooth) {
            var p = mc.player; double dx = p.getX() - enemy.getX(), dz = p.getZ() - enemy.getZ();
            float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
            p.setYRot(p.getYRot() + net.minecraft.util.Mth.wrapDegrees(yaw - p.getYRot()) * smooth);
        }
    }
}
