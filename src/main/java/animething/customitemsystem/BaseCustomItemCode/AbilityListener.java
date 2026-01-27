package animething.customitemsystem.BaseCustomItemCode;

import animething.customitemsystem.Main;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;

public class AbilityListener implements Listener {
    private final CustomItemRegistry _customItemRegistry;
    private final HashMap<UUID, HashMap<String, Long>> cooldowns = new HashMap<>();
    private final Main _main;

    public AbilityListener(CustomItemRegistry _customItemRegistry, Main _main) {
        this._customItemRegistry = _customItemRegistry;
        this._main = _main;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        triggerAbility(event.getPlayer(), event.getItem(), ability -> {
            try {
                switch (ability.getAbilityType()) {
                    case LeftClick -> {
                        return (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) && ability.ClickAbility(event);
                    }
                    case RightClick -> {
                        return (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) && ability.ClickAbility(event);
                    }
                    case ShiftRightClick -> {
                        return event.getPlayer().isSneaking() && (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) && ability.ShiftClickAbility(event);
                    }
                    case ShiftLeftClick -> {
                        return event.getPlayer().isSneaking() && (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) && ability.ShiftClickAbility(event);
                    }
                    default -> {
                        return false;
                    }
                }
            } catch (IOException e) {
                return false;
            }
        });
    }

    @EventHandler
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        ItemStack[] armorItems = event.getPlayer().getInventory().getArmorContents();
        List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
        itemsToCheck.add(event.getPlayer().getInventory().getItemInMainHand());

        for (ItemStack item : itemsToCheck) {
            triggerAbility(event.getPlayer(), item, ability -> ability.ShiftAbility(event));
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        ItemStack[] armorItems = event.getPlayer().getInventory().getArmorContents();
        List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
        itemsToCheck.add(event.getPlayer().getInventory().getItemInMainHand());

        for (ItemStack item : itemsToCheck) {
            triggerAbility(event.getPlayer(), item, ability -> ability.BlockBrokenAbility(event));
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack[] armorItems = event.getPlayer().getInventory().getArmorContents();
        List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
        itemsToCheck.add(event.getPlayer().getInventory().getItemInMainHand());

        for (ItemStack item : itemsToCheck) {
            triggerAbility(event.getPlayer(), item, ability -> ability.BlockPlacedAbility(event));
        }

        if (event.getBlock().getType().toString().contains("HEAD")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity().getShooter() instanceof Player player) {
            ItemStack[] armorItems = player.getInventory().getArmorContents();
            List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
            itemsToCheck.add(player.getInventory().getItemInMainHand());

            for (ItemStack item : itemsToCheck) {
                triggerAbility(player, item, ability -> ability.ProjectileLaunchAbility(event));
            }
        }
    }

    @EventHandler
    public void onEntityShotBow(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player player) {
            ItemStack[] armorItems = player.getInventory().getArmorContents();
            List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
            itemsToCheck.add(player.getInventory().getItemInMainHand());

            for (ItemStack item : itemsToCheck) {
                triggerAbility(player, item, ability -> ability.BowShootAbility(event));
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (event.getEntity().getShooter() instanceof Player player) {
            ItemStack[] armorItems = player.getInventory().getArmorContents();
            List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
            itemsToCheck.add(player.getInventory().getItemInMainHand());

            for (ItemStack item : itemsToCheck) {
                triggerAbility(player, item, ability -> ability.ProjectileLandAbility(event));
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player || event.getEntity() instanceof Player)) return;

        if (event.getDamager() instanceof Player player) {
            ItemStack[] armorItems = player.getInventory().getArmorContents();
            List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
            itemsToCheck.add(player.getInventory().getItemInMainHand());

            for (ItemStack item : itemsToCheck) {
                triggerAbility(player, item, ability -> ability.OnHitAbility(event));
            }
        }
        if (event.getEntity() instanceof Player player) {
            ItemStack[] armorItems = player.getInventory().getArmorContents();
            List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
            itemsToCheck.add(player.getInventory().getItemInMainHand());

            for (ItemStack item : itemsToCheck) {
                triggerAbility(player, item, ability -> ability.OnHitTakenAbility(event));
            }
        }
    }

    @EventHandler
    public void onPlayerJump(PlayerJumpEvent event) {
        if (!event.getPlayer().isSneaking()) return;

        ItemStack[] armorItems = event.getPlayer().getInventory().getArmorContents();
        List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
        itemsToCheck.add(event.getPlayer().getInventory().getItemInMainHand());

        for (ItemStack item : itemsToCheck) {
            triggerAbility(event.getPlayer(), item, ability -> ability.ShiftJumpAbility(event));
        }
    }

    @EventHandler
    public void onItemDropped(PlayerDropItemEvent event) {
        ItemStack[] armorItems = event.getPlayer().getInventory().getArmorContents();
        List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
        itemsToCheck.add(event.getPlayer().getInventory().getItemInMainHand());

        for (ItemStack item : itemsToCheck) {
            triggerAbility(event.getPlayer(), item, ability -> ability.OnDropAbility(event));
        }
    }

    @EventHandler
    public void onPlayerKillPlayer(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        // killer’s items only
        ItemStack[] armorItems = killer.getInventory().getArmorContents();
        List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
        itemsToCheck.add(killer.getInventory().getItemInMainHand());

        for (ItemStack item : itemsToCheck) {
            if (item == null) continue;
            triggerAbility(killer, item, ability -> ability.OnKillAbility(event));
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION ||
                event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            event.setCancelled(true);
        }
    }

    public void handlePassive() {
        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.getOnlinePlayers().forEach(player -> {
                    triggerAbility(player, player.getInventory().getItemInMainHand(), ability -> ability.Passive(player));
                });
            }
        }.runTaskTimer(_main, 0L, 1L);
    }

    public void handlePassiveInInventory() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Ability ability : AbilityRegistry.GetAbilities()) {
                    if (!(ability.getAbilityType() == AbilityType.PassiveInInventory)) continue;

                    Bukkit.getOnlinePlayers().forEach(ability::PassiveInInventory);
                }
            }
        }.runTaskTimer(_main, 0L, 1L);
    }

    public void DisplayCooldown() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    // Collect all items to check: armor + main hand
                    ItemStack[] armorItems = player.getInventory().getArmorContents();
                    List<ItemStack> itemsToCheck = new ArrayList<>(Arrays.asList(armorItems));
                    itemsToCheck.add(player.getInventory().getItemInMainHand());

                    Component message = Component.text("");

                    for (ItemStack item : itemsToCheck) {
                        if (item == null || item.getType() == Material.AIR) continue;

                        CustomItem customItem = getCustomItem(item);
                        if (customItem == null) continue;

                        for (Ability ability : GetAbilityList(item)) {
                            if (ability.abilityNeedsCooldown()) {
                                float remainingTime = getRemainingCooldown(player.getUniqueId(), ability.getAbilityDescription());
                                double timeToDisplay = Math.floor(remainingTime * 10) / 10;

                                Component abilityName;
                                if (!customItem.getSecondLoreColor().isEmpty()) {
                                    abilityName = CreateGradient(
                                            ability.getAbilityName(),
                                            customItem.getFirstLoreColor(),
                                            customItem.getSecondLoreColor()
                                    ).decorate(TextDecoration.BOLD);
                                } else {
                                    abilityName = Component.text(ability.getAbilityName())
                                            .color(TextColor.fromHexString(customItem.getFirstLoreColor()))
                                            .decorate(TextDecoration.BOLD);
                                }

                                message = message
                                        .append(Component.text("| ").color(TextColor.fromHexString("#2bbcff")))
                                        .append(Component.text("[").color(TextColor.color(255, 255, 255)).decorate(TextDecoration.BOLD))
                                        .append(abilityName)
                                        .append(Component.text(timeToDisplay > 0.1 ? " " + timeToDisplay : " Ready")
                                                .color(TextColor.fromHexString(timeToDisplay > 0.1 ? "#ad271d" : "#41ff2b"))
                                                .decorate(TextDecoration.BOLD))
                                        .append(Component.text("] ").color(TextColor.color(255, 255, 255)).decorate(TextDecoration.BOLD))
                                        .append(Component.text("|").color(TextColor.fromHexString("#2bbcff")));
                            }
                        }
                    }

                    // If message is empty, clear the action bar
                    if (message.equals(Component.text(""))) {
                        player.sendActionBar(Component.text(""));
                    } else {
                        player.sendActionBar(message);
                    }
                }
            }
        }.runTaskTimer(_main, 0L, 1L);
    }


    private void triggerAbility(Player player, ItemStack item, AbilityTrigger trigger) {
        if (item == null || item.getType() == Material.AIR) return;

        CustomItem customItem = getCustomItem(item);
        if (customItem == null) return;

        List<Ability> abilities = GetAbilityList(item);
        if (abilities.isEmpty()) return;

        for (Ability ability : abilities) {
            if (ability.abilityNeedsCooldown() && isOnCooldown(player.getUniqueId(), ability.getAbilityDescription())) {
                continue;
            }

            Ability newAbility = null;

            try {
                Object newAbilityObject = ability.clone();
                newAbility = (Ability) newAbilityObject;
            } catch (CloneNotSupportedException e) {
                e.printStackTrace();
            }

            if (trigger.execute(newAbility)) {

                assert newAbility != null;
                if (newAbility.abilityTriggersCooldown()) {
                    startCooldown(player.getUniqueId(), ability.getAbilityDescription(), customItem.getCooldownDuration());
                }
            }
        }
    }

    private Component CreateGradient(String text, String startHex, String endHex) {
        Color startColor;
        Color endColor;

        try {
            startColor = Color.decode(startHex);
            endColor = Color.decode(endHex);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid color hex code.");
        }

        int length = text.length();
        Component result = Component.empty();

        for (int i = 0; i < length; i++) {
            float ratio = length > 1 ? (float) i / (length - 1) : 0f;

            int red = (int) (startColor.getRed() * (1 - ratio) + endColor.getRed() * ratio);
            int green = (int) (startColor.getGreen() * (1 - ratio) + endColor.getGreen() * ratio);
            int blue = (int) (startColor.getBlue() * (1 - ratio) + endColor.getBlue() * ratio);

            TextColor color = TextColor.color(red, green, blue);
            result = result.append(Component.text(text.charAt(i)).color(color));
        }

        return result;
    }

    private List<Ability> GetAbilityList(ItemStack item) {
        List<Ability> itemAbilityList = new ArrayList<>();

        for (Ability ability : AbilityRegistry.GetAbilities()) {
            String sanitizedKey = ability.getAbilityName().replaceAll("[^a-zA-Z0-9/_\\.-]", "_").toLowerCase();
            NamespacedKey abilityKey = new NamespacedKey(_main, sanitizedKey);

            if (item.getPersistentDataContainer().has(abilityKey, PersistentDataType.STRING)) {
                itemAbilityList.add(ability);
            }
        }

        return itemAbilityList;
    }

    private boolean isOnCooldown(UUID playerUUID, String abilityName) {
        return cooldowns.getOrDefault(playerUUID, new HashMap<>()).getOrDefault(abilityName, 0L) > System.currentTimeMillis();
    }

    private void startCooldown(UUID playerUUID, String abilityName, int cooldownDuration) {
        cooldowns.computeIfAbsent(playerUUID, k -> new HashMap<>()).put(abilityName, System.currentTimeMillis() + cooldownDuration * 1000L);
    }

    private float getRemainingCooldown(UUID playerUUID, String abilityName) {
        long cooldownEnd = cooldowns.getOrDefault(playerUUID, new HashMap<>()).getOrDefault(abilityName, 0L);
        return (cooldownEnd > System.currentTimeMillis()) ? (float) (cooldownEnd - System.currentTimeMillis()) / 1000 : 0;
    }

    private CustomItem getCustomItem(ItemStack item) {
        return _customItemRegistry.getCustomItems().stream()
                .filter(customItem -> {
                    NamespacedKey key = new NamespacedKey(_main, customItem.getItemName().replace(" ", "_"));
                    return item.getItemMeta().getPersistentDataContainer().has(key);
                })
                .findFirst()
                .orElse(null);
    }

    @FunctionalInterface
    private interface AbilityTrigger {
        boolean execute(Ability ability);
    }
}