package animething.customitemsystem.CombatLogSystem;

import animething.customitemsystem.Main;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class CombatLogManager implements Listener {
    private final Map<UUID, Integer> combatLogTime = new HashMap<>();
    private final Map<UUID, BossBar> combatLogBossBar = new HashMap<>();

    private final Main main;

    private final int combatTime;

    public CombatLogManager(Main main) {
        this.main = main;
        this.combatTime = 30;
    }

    @EventHandler
    public void OnHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager && event.getEntity() instanceof Player victim)) return;

        if (damager.isOp() || victim.isOp()) return;

        TagPlayer(damager);
        TagPlayer(victim);
    }

    public void TagPlayer(Player player) {
        combatLogTime.put(player.getUniqueId(), combatTime);

        combatLogBossBar.computeIfAbsent(player.getUniqueId(), p -> {
            BossBar bar = Bukkit.createBossBar("In Combat", BarColor.RED, BarStyle.SOLID);
            bar.addPlayer(player);
            bar.setVisible(true);
            return bar;
        });

        StartUpdater();
    }

    private void StartUpdater() {
        Bukkit.getScheduler().runTaskTimer(main, () -> {
            Iterator<Map.Entry<UUID, Integer>> it = combatLogTime.entrySet().iterator();

            while (it.hasNext()) {
                Map.Entry<UUID, Integer> entry = it.next();
                UUID uuid = entry.getKey();
                int timeLeft = entry.getValue();

                Player player = Bukkit.getPlayer(uuid);

                if (player == null || !player.isOnline()) {
                    RemoveBar(uuid);
                    it.remove();
                    continue;
                }

                BossBar bar = combatLogBossBar.get(uuid);

                timeLeft--;
                if (timeLeft <= 0) {
                    RemoveBar(uuid);
                    it.remove();
                    continue;
                }

                combatLogTime.put(uuid, timeLeft);

                double progress = timeLeft / (double) combatTime;
                bar.setProgress(Math.max(0.0, Math.min(1, progress)));
            }
        }, 0, 20);
    }

    private void RemoveBar(UUID uuid) {
        BossBar bar = combatLogBossBar.get(uuid);
        if (bar != null) {
            bar.removeAll();
        }
    }
}
