package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import org.bukkit.Material;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class TOPCheckForArrow extends Ability {

    private final Main _main;

    //https://bukkit.org/threads/bow-without-arrows.167944/ check this link for fake arrow implementation
    public TOPCheckForArrow(Main _main) {
        super(
                "ARROW CHECK",
                AbilityType.Passive,
                false,
                false,
                "Checking for arrow",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean Passive(Player player) {

        ItemStack[] items = player.getInventory().getContents();

        boolean hasArrow = false;        
        for (ItemStack item : items) {
            if (item == null) continue;
            if (item.getType() == Material.ARROW) {
                hasArrow = true;
                break;
            }
        }

        if (!hasArrow) {
            int slot = 9;

            net.minecraft.world.item.ItemStack fakeArrow = new net.minecraft.world.item.ItemStack(Items.ARROW);

            ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
            int stateId = nmsPlayer.containerMenu.incrementStateId();

            ClientboundContainerSetSlotPacket packet =
                    new ClientboundContainerSetSlotPacket(
                            nmsPlayer.containerMenu.containerId,
                            stateId,
                            slot,
                            fakeArrow
                    );

            nmsPlayer.connection.send(packet);
        }

        return true;
    }
}
