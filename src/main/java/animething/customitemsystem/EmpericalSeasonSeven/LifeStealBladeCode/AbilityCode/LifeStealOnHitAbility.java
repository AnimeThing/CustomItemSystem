package animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.Random;

public class LifeStealOnHitAbility extends Ability {

    private final Main main;
    private final Random random = new Random();

    public LifeStealOnHitAbility(Main _main) {
        super(
                "<Hit Ability>",
                AbilityType.OnHit,
                false,
                false,
                "On every full swing of this weapon, the user has a 1 in 30 chance to steal a heart",
                true
        );

        this.main = _main;
    }

    @Override
    public boolean OnHitAbility(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player && event.getDamager() instanceof Player)) return false;

        Player damager = (Player) event.getDamager();

        float attackCooldown = damager.getAttackCooldown();
        if (attackCooldown < 1.0f) return false;

        if (random.nextInt(30) == 0) {
            LivingEntity target = (LivingEntity) event.getEntity();

            double targetNewHealth = Math.max(0, target.getHealth() - 2);
            target.setHealth(targetNewHealth);

            double damagerNewHealth = Math.min(damager.getMaxHealth(), damager.getHealth() + 2);
            damager.setHealth(damagerNewHealth);
        }

        return true;
    }
}
