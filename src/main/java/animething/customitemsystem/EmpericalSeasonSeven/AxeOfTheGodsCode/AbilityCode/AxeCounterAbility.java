package animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.Random;

public class AxeCounterAbility extends Ability {

    private final Main _main;
    private final Random random = new Random();

    public AxeCounterAbility(Main _main) {
        super(
                "Holy Counter",
                AbilityType.WhenHit,
                false,
                false,
                "When the user is hit while holding this weapon, they have a 1/20 chance to negate the damage and deal a 5th of the damage back",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean OnHitTakenAbility(EntityDamageByEntityEvent event) {
        // Ensure the entity being hit is a player
        if (!(event.getEntity() instanceof Player player)) return false;

        // Ensure the damager is a living entity (mob or player)
        Entity damagerEntity = event.getDamager();
        if (!(damagerEntity instanceof LivingEntity damager)) return false;

        // 1 in 20 chance to trigger counter
        if (random.nextInt(20) == 0) {
            double incomingDamage = event.getDamage();
            double counterDamage = incomingDamage / 5.0;

            // Cancel incoming damage (negate)
            event.setCancelled(true);

            // Apply counterattack
            damager.damage(counterDamage, player);

            // Optional: Add some feedback
            player.getWorld().strikeLightningEffect(damager.getLocation()); // visual flair only, no damage

            return true; // Ability activated
        }

        return false; // No counter this time
    }
}
