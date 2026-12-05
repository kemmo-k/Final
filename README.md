# Legacy Client — Fabric 1.21.11

Legacy is a client-side Fabric mod targeting Minecraft 1.21.11 and Java 21. The repository is configured for GitHub Actions builds; push the project to GitHub and open **Actions → Build Legacy** to obtain the remapped JAR artifact.

## PvPBot

Toggle the PvPBot with **R**. Press **P** for the panic action (disable all modules). Open the ClickGUI with **Right Shift**. In the Combat category, the right-hand settings column exposes the PvPBot's individual boolean options.

Implemented behaviour:

- Selects valid nearby player targets while excluding the local player, dead players, spectators and protected friends.
- Supports nearest, low-health and low-armour target scoring, target retention, and optional crosshair/manual-target priority.
- Tracks line of sight, smoothly rotates toward visible targets, approaches at sprint, and stops advancing at attack distance.
- Uses the vanilla attack-strength cooldown before attacking and supports configurable line-of-sight requirements.
- Selects a sword for normal combat and an axe when the target is actively blocking (when axe shield-break selection is enabled).
- Alternates lateral movement while engaging, with optional periodic jump-key pulses and sprint-reset behaviour.
- Uses a golden apple from the hotbar at low health when enabled, and can throw a hotbar ender pearl to disengage at critical health.
- Retreats at critical health and can retreat when substantially outnumbered at low health.
- Predicts near-term projectile paths and briefly prioritises evasive movement when a hostile projectile is on course to pass close by.
- Can swap a carried totem into the offhand through the normal inventory-click protocol when health is low.
- Restores movement/use key states and the prior selected hotbar slot when the module is disabled or when its temporary action ends.

### PvPBot options

`autoAim`, `autoAttack`, `autoWeapon`, `autoHeal`, `retreatAtLowHealth`, `retreatOnMultiple`, `sprintReset`, `autoSprint`, `keepTarget`, `requireLineOfSight`, `useGoldenApple`, `autoPearl`, `autoTotem`, `projectileAwareness`, `priorityLowHealth`, `priorityLowArmour`, `manualTargetPriority`, `adaptiveStrafe`, `jumpReset`, and `axeShieldBreak`.

## Important multiplayer limitations

The server remains authoritative. Client-side code cannot guarantee that a server accepts a hit, item use, reach distance, inventory change or other action. Pearl and golden-apple use require the relevant item to be in the hotbar and available under server rules. The bot is a basic deterministic controller, not a human player or an anti-cheat bypass; server rules may prohibit automated play.

## Build

GitHub Actions uses Java 21 and Gradle 9.2.0, runs `gradle --no-daemon build`, and uploads `build/libs/*.jar` as the `legacy-fabric-1.21.11` artifact. A successful workflow run is the authoritative build verification; this local editing environment does not have Gradle installed or network access to download it.
