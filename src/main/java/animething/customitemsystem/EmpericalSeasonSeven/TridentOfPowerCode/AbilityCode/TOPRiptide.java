package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

import java.util.Random;

public class TOPRiptide extends Ability {

    private final Main _main;

    public TOPRiptide(Main _main) {
        super(
                "TOPRiptide",
                AbilityType.BowShot,
                false,
                false,
                "",
                false
        );

        this._main = _main;
    }

    @Override
    public boolean BowShootAbility(EntityShootBowEvent event) {

        Player player = (Player) event.getEntity();

        event.setCancelled(true);

        if (!TOPToggleMode.mode.containsKey(player.getUniqueId()) || TOPToggleMode.mode.get(player.getUniqueId()))
            return true;

        if (!(player instanceof CraftPlayer))
            return true;

        if (!(player.getWorld().getBlockAt(player.getLocation()).getType() == Material.WATER) && !player.getWorld().hasStorm())
            return true;

        PlayTridentSound(player, 15);

        double speed = 5;
        Vector direction = player.getLocation().getDirection().multiply(speed);
        player.setVelocity(direction);

        ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();

        nmsPlayer.getEntityData().set(EntityDataSerializers.BYTE.createAccessor(8), (byte) 4);

        new BukkitRunnable() {
            @Override
            public void run() {
                nmsPlayer.getEntityData().set(EntityDataSerializers.BYTE.createAccessor(8), (byte) 0);
            }
        }.runTaskLater(_main, 30L);

        return true;
    }

    public void PlayTridentSound(Player player, int range) {
        Location location = player.getLocation();
        Random random = new Random();

        Bukkit.getOnlinePlayers().forEach(onlinePlayer -> {
            if (player.getWorld().equals(onlinePlayer.getWorld())) {
                if (player.getLocation().distance(onlinePlayer.getLocation()) <= range) {
                    int randomInt = random.nextInt(3);
                    if (randomInt == 0)
                        onlinePlayer.playSound(location, Sound.ITEM_TRIDENT_RIPTIDE_1, 1f, 1f);
                    else if (randomInt == 1)
                        onlinePlayer.playSound(location, Sound.ITEM_TRIDENT_RIPTIDE_2, 1f, 1f);
                    else
                        onlinePlayer.playSound(location, Sound.ITEM_TRIDENT_RIPTIDE_3, 1f, 1f);
                }
            }
        });
    }
}
