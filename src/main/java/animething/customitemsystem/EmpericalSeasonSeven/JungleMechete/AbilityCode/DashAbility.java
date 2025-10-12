package animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class DashAbility extends Ability {

    public final static Map<UUID, Boolean> hasDashed = new HashMap<>();

    private final Main main;

    public DashAbility(Main main) {
        super(
                "Dash",
                AbilityType.RightClick,
                true,
                true,
                "Gives the user a large amount of velocity in the direction they are looking",
                true
        );

        this.main = main;
    }

    @Override
    public boolean ClickAbility(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        player.setVelocity(player.getEyeLocation().getDirection().multiply(5));

        hasDashed.put(player.getUniqueId(), true);

        new BukkitRunnable() {
            @Override
            public void run() {
                hasDashed.put(player.getUniqueId(), false);
            }
        }.runTaskLater(main, 40L);

        new BukkitRunnable() {
            private int tick = 0;

            @Override
            public void run() {
                CreateAmbientAroundEntity(player, Color.fromRGB(70, 143, 60), 50);
                CreateAmbientAroundEntity(player, Color.fromRGB(141, 235, 148), 50);

                if (JungleMacheteTrackSpeed.speed.getOrDefault(player.getUniqueId(), 0.0) < 25 && tick > 10) { this.cancel(); return; }
                if (tick >= 40) { this.cancel(); return; }

                tick++;
            }
        }.runTaskTimer(main, 0L, 1L);

        return true;
    }

    public void CreateAmbientAroundEntity(Player player, Color colorHex, int particleCount){
        Location location = player.getLocation();
        Random random = new Random();

        Particle.DustOptions dustOptions;

        double minMaxOffsetX = .5;
        double minMaxOffsetY = .5;
        double minMaxOffsetZ = .5;

        for (int i = 0; i < particleCount; i++) {
            dustOptions = new Particle.DustOptions(colorHex, 1.0f);

            double offsetX = random.nextDouble(-minMaxOffsetX, minMaxOffsetX);
            double offsetY = random.nextDouble(-minMaxOffsetY, minMaxOffsetY);
            double offsetZ = random.nextDouble(-minMaxOffsetZ, minMaxOffsetZ);

            Location particleLocation = location.clone().add(offsetX, .9 + offsetY, offsetZ);

            assert location.getWorld() != null;
            player.getLocation().getWorld().spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOptions);
        }
    }
}
