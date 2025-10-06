package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Random;
import java.util.UUID;

public class TOPToggleMode extends Ability {

    public final static HashMap<UUID, Boolean> mode = new HashMap<>(); //false = travel, true = combat

    private final Main _main;

    public TOPToggleMode(Main _main) {
        super(
                "Toggle",
                AbilityType.ShiftLeftClick,
                false,
                false,
                "Toggles between TRAVEL and COMBAT mode",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean ShiftClickAbility(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        UUID uuid = player.getUniqueId();

        if (mode.containsKey(uuid)) {
            mode.put(uuid, !mode.get(uuid));
        } else {
            mode.put(uuid, false);
        }

        player.sendMessage(
                Component.text("Mode : ")
                        .color(TextColor.fromHexString("#FFC6FF"))
                .append(Component.text(mode.get(uuid) ? "COMBAT" : "TRAVEL")
                        .color(TextColor.fromHexString("#FFC6FF"))
        ));

        PlayEnchantmentTableSound(player, 5);

        CreateAmbientAroundPlayer(player, Color.fromRGB(155, 246, 255), 15);
        CreateAmbientAroundPlayer(player, Color.fromRGB(255, 198, 255), 15);

        return true;
    }

    public void CreateAmbientAroundPlayer(Player player, Color colorHex, int particleCount){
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

    public void PlayEnchantmentTableSound(Player player, int range) {
        Location location = player.getLocation();

        Bukkit.getOnlinePlayers().forEach(onlinePlayer -> {
            if (player.getWorld().equals(onlinePlayer.getWorld())) {
                if (player.getLocation().distance(onlinePlayer.getLocation()) <= range) {
                    onlinePlayer.playSound(location, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 1f);
                }
            }
        });
    }
}
