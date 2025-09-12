package animething.customitemsystem.BaseCustomItemCode;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

import java.io.IOException;

public abstract class Ability implements Cloneable {
    private final String _abilityName;
    private final AbilityType _abilityType;
    private final boolean _needCooldown;
    private final boolean _triggersCooldown;
    private final String _abilityDescription;
    private final boolean _showDescription;

    public Ability(String _abilityName, AbilityType _abilityType, boolean _needCooldown, boolean _triggersCooldown, String _abilityDescription, boolean _showDescription) {
        this._abilityName = _abilityName;
        this._abilityType = _abilityType;
        this._needCooldown = _needCooldown;
        this._triggersCooldown = _triggersCooldown;
        this._abilityDescription = _abilityDescription;
        this._showDescription = _showDescription;

        if (AbilityRegistry.GetAbilities().stream().noneMatch(a -> a.getAbilityName().equalsIgnoreCase(_abilityName)))
            AbilityRegistry.AddAbility(this);
    }

    //getters
    public String getAbilityName() { return _abilityName; }

    public AbilityType getAbilityType () {
        return _abilityType;
    }

    public String getAbilityDescription() {
        return _abilityDescription;
    }

    public boolean EventAbility() {
        return true;
    }

    public boolean abilityNeedsCooldown() {
        return _needCooldown;
    }

    public boolean abilityTriggersCooldown() {
        return _triggersCooldown;
    }

    public boolean shouldShowDescription() {
        return _showDescription;
    }

    public boolean Passive(Player player) { return false; }
    public boolean PassiveInInventory(Player player) { return false; }
    public boolean ClickAbility(PlayerInteractEvent event) { return false; }
    public boolean ShiftClickAbility(PlayerInteractEvent event) throws IOException { return false; }
    public boolean ShiftAbility(PlayerToggleSneakEvent event) { return false; }
    public boolean ProjectileLandAbility(ProjectileHitEvent event) { return false; }
    public boolean BowShootAbility(EntityShootBowEvent event) { return false; }
    public boolean ProjectileLaunchAbility(ProjectileLaunchEvent event) { return false; }
    public boolean BlockBrokenAbility(BlockBreakEvent event) { return false; }
    public boolean BlockPlacedAbility(BlockPlaceEvent event) { return false;}
    public boolean OnHitAbility(EntityDamageByEntityEvent event) { return false; }
    public boolean OnKillAbility(PlayerDeathEvent event) { return false; }
    public boolean OnHitTakenAbility(EntityDamageByEntityEvent event) { return false; }
    public boolean ShiftJumpAbility(PlayerJumpEvent event) { return false; }
    public boolean OnDropAbility(PlayerDropItemEvent event) { return false; }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}