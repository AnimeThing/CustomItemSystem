package animething.customitemsystem.EmpericalItemCode.TridentOfPower.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.util.Random;

public class ToggleTridentMode extends Ability {

    private final Main main;

    public ToggleTridentMode(Main main) {
        super(
                "Toggle",
                AbilityType.ShiftLeftClick,
                false,
                false,
                "Toggles between TRAVEL and COMBAT mode",
                true
        );

        this.main = main;
    }

    private void CreateAmbientAroundPlayer(Player player, Color color, int particleCount) {
        Location location = player.getLocation();
        Random random = new Random();

        Particle.DustOptions dustOptions;

        double minOffset = 0.5f;

        dustOptions = new Particle.DustOptions(color, 1.0f);

        for (int i = 0; i <= particleCount; i++) {
            double offsetX = random.nextDouble(-minOffset, minOffset);
            double offsetY = random.nextDouble(-minOffset, minOffset);
            double offsetZ = random.nextDouble(-minOffset, minOffset);

            Location particleLocation = location.clone().add(offsetX, offsetY, offsetZ);

            assert location.getWorld() != null;
            player.getLocation().getWorld().spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOptions);
        }
    }
}
