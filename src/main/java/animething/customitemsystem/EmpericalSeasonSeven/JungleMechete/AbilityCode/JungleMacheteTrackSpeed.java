package animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JungleMacheteTrackSpeed extends Ability {
    private static final Map<UUID, Location> lastLocations = new HashMap<>();
    public static final Map<UUID, Double> speed = new HashMap<>();

    public JungleMacheteTrackSpeed() {
        super(
                "Track Speed",
                AbilityType.PassiveInInventory,
                false,
                false,
                "Gives the user a large amount of velocity in the direction they are looking",
                false
        );
    }

    @Override
    public boolean PassiveInInventory(Player player) {
        UUID uuid = player.getUniqueId();
        Location currentLocation = player.getLocation();
        Location lastLocation = lastLocations.getOrDefault(uuid, currentLocation);

        if (lastLocation.getWorld().equals(currentLocation.getWorld())) {
            double distance = currentLocation.distance(lastLocation);
            speed.put(uuid, distance * 20);
        }

        lastLocations.put(uuid, currentLocation);

        return true;
    }
}
