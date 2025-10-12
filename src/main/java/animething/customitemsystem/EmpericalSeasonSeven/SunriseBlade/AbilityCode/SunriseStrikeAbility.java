package animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SunriseStrikeAbility extends Ability {
    private static final int[] COLOR_CENTER = hexToRgb("f9ff8a"); // #f9ff8a
    private static final int[] COLOR_OUTSIDE = hexToRgb("b78aff"); // #b78aff

    private final Main main;

    public SunriseStrikeAbility(Main main) {
        super(
                "Crimson Slash",
                AbilityType.RightClick,
                true,
                true,
                "Slashes the users opponent with quick slashes that does heavy damage",
                true
        );

        this.main = main;
    }

    @Override
    public boolean ClickAbility(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // Slash shape configuration
        double forwardDist = 2.0;
        double sideOffset = 1.0;
        double heightOffset = 1.0;

        // --- Helper function: spawns a single slash group dynamically ---
        Runnable horizontalSlash = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            Location start = base.clone().add(dir.clone().multiply(forwardDist))
                    .subtract(right.clone().multiply(sideOffset));
            Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
            Location end = base.clone().add(dir.clone().multiply(forwardDist))
                    .add(right.clone().multiply(sideOffset));

            spawnFakeSlash(player, start, mid, end);
        };

        Runnable diagTLBR = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            Location start = base.clone().add(dir.clone().multiply(forwardDist))
                    .subtract(right.clone().multiply(sideOffset))
                    .add(up.clone().multiply(heightOffset));
            Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
            Location end = base.clone().add(dir.clone().multiply(forwardDist))
                    .add(right.clone().multiply(sideOffset))
                    .subtract(up.clone().multiply(heightOffset));

            spawnFakeSlash(player, start, mid, end);
        };

        Runnable diagTRBL = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            Location start = base.clone().add(dir.clone().multiply(forwardDist))
                    .add(right.clone().multiply(sideOffset))
                    .add(up.clone().multiply(heightOffset));
            Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
            Location end = base.clone().add(dir.clone().multiply(forwardDist))
                    .subtract(right.clone().multiply(sideOffset))
                    .subtract(up.clone().multiply(heightOffset));

            spawnFakeSlash(player, start, mid, end);
        };

        Runnable xSlash = () -> {
            diagTLBR.run();
            Bukkit.getScheduler().runTaskLater(main, diagTRBL, 2L); // short delay between the two
        };

        Runnable crossSlash = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            // Horizontal slash
            horizontalSlash.run();

            // Then vertical slash after slight delay
            Bukkit.getScheduler().runTaskLater(main, () -> {
                Location start = base.clone().add(dir.clone().multiply(forwardDist))
                        .add(up.clone().multiply(heightOffset));
                Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
                Location end = base.clone().add(dir.clone().multiply(forwardDist))
                        .subtract(up.clone().multiply(heightOffset));
                spawnFakeSlash(player, start, mid, end);
            }, 2L);
        };

        // --- Schedule the slashes dynamically ---
        long delay = 0L;
        long step = 6L; // ticks between groups (~0.3s)

        Bukkit.getScheduler().runTaskLater(main, horizontalSlash, delay); delay += step;
        Bukkit.getScheduler().runTaskLater(main, diagTLBR, delay); delay += step;
        Bukkit.getScheduler().runTaskLater(main, diagTRBL, delay); delay += step;
        Bukkit.getScheduler().runTaskLater(main, xSlash, delay); delay += step;
        Bukkit.getScheduler().runTaskLater(main, crossSlash, delay);

        return true;
    }

    private void spawnFakeSlash(Player player, Location start, Location middle, Location end) {
        final int segments = 30;
        final int ticksDuration = 10; // lasts ~0.5 seconds
        final long period = 1L;

        player.getWorld().playSound(player.getLocation(), "entity.player.attack.sweep", 1f, 1f);

        final int[] COLOR_OUTSIDE = {0xF9, 0xFF, 0x8A}; // #f9ff8a
        final int[] COLOR_CENTER = {255, 221, 110}; // #ffdd6e

        World world = player.getWorld();

        // Track which entities were hit during this slash
        Set<UUID> hitEntities = new HashSet<>();

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (tick > ticksDuration) {
                    this.cancel();
                    return;
                }

                for (int i = 0; i <= segments; i++) {
                    double t = i / (double) segments;

                    // Quadratic Bezier curve interpolation
                    Location point = bezierPoint(start, middle, end, t);

                    // Compute color (middle = COLOR_CENTER, edges = COLOR_OUTSIDE)
                    double tSeg = 1.0 - Math.abs(t - 0.5) * 2.0;
                    tSeg = Math.max(0.0, Math.min(1.0, tSeg));

                    int r = (int) lerp(COLOR_OUTSIDE[0], COLOR_CENTER[0], tSeg);
                    int g = (int) lerp(COLOR_OUTSIDE[1], COLOR_CENTER[1], tSeg);
                    int b = (int) lerp(COLOR_OUTSIDE[2], COLOR_CENTER[2], tSeg);

                    Particle.DustOptions dust = new Particle.DustOptions(Color.fromRGB(r, g, b), 1.0f);
                    world.spawnParticle(Particle.DUST, point, 1, 0, 0, 0, 0, dust);

                    // --- Hit detection ---
                    double hitRadius = 0.6; // a bit tighter hitbox
                    Collection<Entity> nearby = world.getNearbyEntities(point, hitRadius, hitRadius, hitRadius);
                    for (Entity e : nearby) {
                        if (!(e instanceof LivingEntity)) continue;
                        if (e.equals(player)) continue;

                        LivingEntity target = (LivingEntity) e;
                        if (hitEntities.contains(target.getUniqueId())) continue; // already hit this slash
                        if (target.isDead()) continue; // skip if already dead

                        hitEntities.add(target.getUniqueId());

                        target.damage(0.01, player);

                        if (!target.isDead()) { // make sure they didn't die from the ping
                            target.setHealth(Math.max(0.0, target.getHealth() - 2.0));

                            // Small knockback
                            Vector knock = target.getLocation().toVector()
                                    .subtract(player.getLocation().toVector())
                                    .normalize()
                                    .multiply(0.25);
                            knock.setY(0.15);
                            target.setVelocity(target.getVelocity().add(knock));
                        }
                    }
                }

                tick++;
            }
        }.runTaskTimer(main, 0L, period);
    }

    // Helper for Bezier curve interpolation
    private Location bezierPoint(Location start, Location middle, Location end, double t) {
        double x = (1 - t) * (1 - t) * start.getX() + 2 * (1 - t) * t * middle.getX() + t * t * end.getX();
        double y = (1 - t) * (1 - t) * start.getY() + 2 * (1 - t) * t * middle.getY() + t * t * end.getY();
        double z = (1 - t) * (1 - t) * start.getZ() + 2 * (1 - t) * t * middle.getZ() + t * t * end.getZ();
        return new Location(start.getWorld(), x, y, z);
    }

    // Helper for linear interpolation
    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    // parse hex string like "f9ff8a" or "#f9ff8a"
    private static int[] hexToRgb(String hex) {
        hex = hex.replace("#", "");
        if (hex.length() != 6) throw new IllegalArgumentException("Hex color must be 6 characters");
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        return new int[]{r, g, b};
    }
}
