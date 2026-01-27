package animething.customitemsystem.BlackFlash;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.Random;

public class BlackFlashListener implements Listener {

    private final Random random = new Random();

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        Entity victim = e.getEntity();

        // 1 in 100 chance
        boolean doesTripleDamage = random.nextInt(1000) == 0;

        if (doesTripleDamage) {
            // Triple the damage
            e.setDamage(e.getDamage() * 2);

            // Create the Black Flash effect around the damager
            CreateAmbientAroundEntity(damager, Color.fromRGB(10, 10, 10), 50);
            CreateAmbientAroundEntity(damager, Color.fromRGB(255, 0, 0), 20);

            // Optional: small explosion-like pulse for flair
            Location loc = damager.getLocation();
            if (loc.getWorld() != null) {
                loc.getWorld().spawnParticle(Particle.EXPLOSION, loc.add(0, 1, 0), 10, 0.3, 0.3, 0.3, 0.1);
                loc.getWorld().playSound(loc, "entity.blaze.shoot", 1.2f, 0.6f);
            }

            // Optional: send a message to the attacker if it's a player
            if (damager instanceof org.bukkit.entity.Player player) {
                player.sendTitle("§0§lBLACK FLASH!", "§4TRIPLE DAMAGE!", 5, 20, 10);
            }
        }
    }

    public void CreateAmbientAroundEntity(Entity entity, Color colorHex, int particleCount){
        Location location = entity.getLocation();
        Random random = new Random();

        Particle.DustOptions dustOptions;

        double minMaxOffsetX = 1.25;
        double minMaxOffsetY = 1.25;
        double minMaxOffsetZ = 1.25;

        for (int i = 0; i < particleCount; i++) {
            dustOptions = new Particle.DustOptions(colorHex, 1.0f);

            double offsetX = random.nextDouble(-minMaxOffsetX, minMaxOffsetX);
            double offsetY = random.nextDouble(-minMaxOffsetY, minMaxOffsetY);
            double offsetZ = random.nextDouble(-minMaxOffsetZ, minMaxOffsetZ);

            Location particleLocation = location.clone().add(offsetX, .9 + offsetY, offsetZ);

            assert location.getWorld() != null;
            entity.getLocation().getWorld().spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOptions);
        }
    }
}
