package animething.customitemsystem.CustomItemCommand;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GiveCustomItemTabCompleter implements TabCompleter {
    private final CustomItemRegistry customItemRegistry;

    public GiveCustomItemTabCompleter(CustomItemRegistry customItemRegistry){
        this.customItemRegistry = customItemRegistry;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        List<String> suggestions = new ArrayList<>();

        if (!commandSender.isOp()){
            suggestions.add("Not for you buddy");
            return suggestions;
        }

        // On the first argument, provide a list of weapon names (replace spaces with underscores)
        if (args.length == 1) {
            for (CustomItem item : customItemRegistry.getCustomItems()) {
                String weaponName = item.getItemName().replace(" ", "_");
                if (weaponName.toLowerCase().startsWith(args[0].toLowerCase())) {
                    suggestions.add(weaponName);
                }
            }
        }

        return suggestions;
    }
}
