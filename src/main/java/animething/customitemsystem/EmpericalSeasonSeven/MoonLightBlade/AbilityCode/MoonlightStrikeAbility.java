package animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.function.BiConsumer;

public class MoonlightStrikeAbility extends Ability {
    private static final int[] COLOR_CENTER = hexToRgb("f9ff8a"); // #f9ff8a
    private static final int[] COLOR_OUTSIDE = hexToRgb("b78aff"); // #b78aff

    private final Main main;

    public MoonlightStrikeAbility(Main main) {
        super(
                "Lunar Slash",
                AbilityType.RightClick,
                true,
                true,
                "Slashes the users opponents with heavy attacks that damages their armor hard",
                true
        );

        this.main = main;
    }

    @Override
    public boolean ClickAbility(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        double forwardDist = 2.0;
        double sideOffset = 1.0;
        double heightOffset = 1.0;
        double heightGap = 1.0; // difference between slashes (1 block higher)

        // --- Helper function for single slash ---
        BiConsumer<Location, Vector> spawnHorizontalSlash = (base, dir) -> {
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            Location start = base.clone().add(dir.clone().multiply(forwardDist))
                    .subtract(right.clone().multiply(sideOffset));
            Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
            Location end = base.clone().add(dir.clone().multiply(forwardDist))
                    .add(right.clone().multiply(sideOffset));

            spawnFakeSlash(player, start, mid, end);
        };

        // 1️⃣ Horizontal (left → right) — two levels
        Runnable horizontalDoubleSlash = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector up = new Vector(0, 1, 0);

            // Lower slash
            spawnHorizontalSlash.accept(base, dir);

            // Higher slash (1 block up)
            Location upperBase = base.clone().add(up.clone().multiply(heightGap));
            spawnHorizontalSlash.accept(upperBase, dir);
        };

        // 2️⃣ Diagonal TL → BR (two levels)
        Runnable diagTLBRDoubleSlash = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            // lower slash
            Location start = base.clone().add(dir.clone().multiply(forwardDist))
                    .subtract(right.clone().multiply(sideOffset))
                    .add(up.clone().multiply(heightOffset));
            Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
            Location end = base.clone().add(dir.clone().multiply(forwardDist))
                    .add(right.clone().multiply(sideOffset))
                    .subtract(up.clone().multiply(heightOffset));
            spawnFakeSlash(player, start, mid, end);

            // upper slash (same direction, 1 block higher)
            Location start2 = start.clone().add(up.clone().multiply(heightGap));
            Location mid2 = mid.clone().add(up.clone().multiply(heightGap));
            Location end2 = end.clone().add(up.clone().multiply(heightGap));
            spawnFakeSlash(player, start2, mid2, end2);
        };

        // 3️⃣ Diagonal TR → BL (two levels)
        Runnable diagTRBLDoubleSlash = () -> {
            Location base = player.getEyeLocation().clone();
            Vector dir = base.getDirection().normalize();
            Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
            Vector up = new Vector(0, 1, 0);

            // lower slash
            Location start = base.clone().add(dir.clone().multiply(forwardDist))
                    .add(right.clone().multiply(sideOffset))
                    .add(up.clone().multiply(heightOffset));
            Location mid = base.clone().add(dir.clone().multiply(forwardDist + 0.5));
            Location end = base.clone().add(dir.clone().multiply(forwardDist))
                    .subtract(right.clone().multiply(sideOffset))
                    .subtract(up.clone().multiply(heightOffset));
            spawnFakeSlash(player, start, mid, end);

            // upper slash (1 block higher)
            Location start2 = start.clone().add(up.clone().multiply(heightGap));
            Location mid2 = mid.clone().add(up.clone().multiply(heightGap));
            Location end2 = end.clone().add(up.clone().multiply(heightGap));
            spawnFakeSlash(player, start2, mid2, end2);
        };

        // --- Schedule the groups ---
        long delay = 0L;
        long step = 8L;

        Bukkit.getScheduler().runTaskLater(main, horizontalDoubleSlash, delay); delay += step;
        Bukkit.getScheduler().runTaskLater(main, diagTLBRDoubleSlash, delay); delay += step;
        Bukkit.getScheduler().runTaskLater(main, diagTRBLDoubleSlash, delay);

        return true;
    }


    private void spawnFakeSlash(Player player, Location start, Location middle, Location end) {
        final int segments = 30;
        final int ticksDuration = 10; // lasts ~0.5 seconds
        final long period = 1L;

        player.getWorld().playSound(player.getLocation(), "entity.player.attack.sweep", 1f, 1f);

        final int[] COLOR_OUTSIDE = {0xB7, 0x8A, 0xFF};  // #b78aff
        final int[] COLOR_CENTER = {0x7A, 0x5C, 0xB3};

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
                            target.setHealth(Math.max(0.0, target.getHealth() - 1.0));

                            if (target instanceof Player player) {
                                ItemStack[] armor = player.getInventory().getArmorContents();
                                Random random = new Random();

                                for (int j = 0; j < armor.length; j++) {
                                    ItemStack item = armor[j];
                                    if (item != null && item.getType().getMaxDurability() > 0) {
                                        // Random durability loss between 3 and 6
                                        int damage = 3 + random.nextInt(4);

                                        ItemMeta meta = item.getItemMeta();
                                        if (meta instanceof Damageable damageable) {
                                            int newDamage = damageable.getDamage() + damage;
                                            if (newDamage >= item.getType().getMaxDurability()) {
                                                // Break the item
                                                armor[j] = null;
                                            } else {
                                                damageable.setDamage(newDamage);
                                                item.setItemMeta((ItemMeta) damageable);
                                                armor[j] = item;
                                            }
                                        }
                                    }
                                }

                                player.getInventory().setArmorContents(armor);
                            }

                            // Small knockback
                            Vector knock = target.getLocation().toVector()
                                    .subtract(player.getLocation().toVector())
                                    .normalize()
                                    .multiply(0.25);
                            knock.setY(0.15);
                            target.setVelocity(target.getVelocity().add(knock));

                            world.playSound(player.getLocation(), "block.anvil.hit", 0.7f, 0.8f);
                            world.playSound(player.getLocation(), "item.shield.block", 1f, 1.1f);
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
