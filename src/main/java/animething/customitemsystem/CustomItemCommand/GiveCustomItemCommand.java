package animething.customitemsystem.CustomItemCommand;

import animething.customitemsystem.BaseCustomItemCode.CreateItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.Objects;

public class GiveCustomItemCommand implements CommandExecutor {
    private final Main main;
    private final CustomItemRegistry customItemRegistry;
    private final CreateItem createItem;

    public GiveCustomItemCommand(Main main, CustomItemRegistry customItemRegistry) {
        this.main = main;
        this.customItemRegistry = customItemRegistry;
        this.createItem = new CreateItem(main);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {

        if (!(commandSender instanceof Player player)) return true;

        if (!player.isOp()) {
            player.sendMessage(Component.text("You do not have permission to use this command!").color(TextColor.color(136, 62, 62)));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Component.text("Please enter a weapon name").color(TextColor.color(136, 62, 62)));
            return true;
        }

        if (args.length > 1) {
            player.sendMessage(Component.text("Invalid item name").color(TextColor.color(136, 62, 62)));
            return true;
        }

        String itemName = args[0].replace("_", " ").toLowerCase();

        for (CustomItem customItem : customItemRegistry.getCustomItems()) {
            if (!customItem.getItemName().toLowerCase().equals(itemName)) continue;

            ItemStack item = createItem.CreateCustomItem(customItem);
            player.getInventory().addItem(item);

            //TODO: Simplify
            if (!Objects.equals(customItem.getSecondLoreColor(), "")) {
                Component name = CreateGradient(customItem.getItemName(), customItem.getFirstLoreColor(), customItem.getSecondLoreColor());

                player.sendMessage(Component.text("Gave the player one ").color(TextColor.color(32, 136, 74))
                        .append(name.decorate(TextDecoration.BOLD)));
            } else {
                player.sendMessage(Component.text("Gave the player one ").color(TextColor.color(32, 136, 74))
                        .append(Component.text(itemName).color(TextColor.fromHexString(customItem.getFirstLoreColor())).decorate(TextDecoration.BOLD)));
            }

            return true;
        }

        player.sendMessage(Component.text("Invalid item name").color(TextColor.color(136, 62, 62)));

        return true;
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
}
