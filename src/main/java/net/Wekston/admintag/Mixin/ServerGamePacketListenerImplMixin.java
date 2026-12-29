package net.Wekston.admintag.Mixin;

import net.Wekston.admintag.ATConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static net.Wekston.admintag.ATMod.ZONED;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"))
    public void onHandleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        if (!this.player.gameMode.isCreative()) {
            return;
        }

        ItemStack incomingStack = packet.itemStack();
        if (incomingStack.isEmpty()) {
            return;
        }

        int slotNum = packet.slotNum();
        if (slotNum >= 1 && slotNum <= 45) {
            ItemStack currentInSlot = this.player.inventoryMenu.getSlot(slotNum).getItem();
            if (ItemStack.isSameItemSameComponents(currentInSlot, incomingStack)) {
                return;
            }
        }

        if (adminTag$isAlreadyInInventory(incomingStack)) {
            return;
        }

        ItemLore lores = incomingStack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        if (lores.lines().isEmpty() || !adminTag$hasAdminLore(lores)) {

            adminTag$setLore(player.getDisplayName().getString(), incomingStack);
        }
    }

    @Unique
    private boolean adminTag$isAlreadyInInventory(ItemStack target) {
        if (ItemStack.isSameItemSameComponents(this.player.inventoryMenu.getCarried(), target)) {
            return true;
        }
        for (int i = 0; i < this.player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = this.player.getInventory().getItem(i);
            if (!invStack.isEmpty() && ItemStack.isSameItemSameComponents(invStack, target)) {
                return true;
            }
        }
        return false;
    }
    @Unique
    private static void adminTag$setLore(String name, ItemStack stack) {
        List<? extends String> configList = ATConfig.COMMON.listToolip.get();
        if (configList.isEmpty()) {
            return;
        }

        ZonedDateTime date = ZonedDateTime.now(ZONED());
        String dateString = date.format(DateTimeFormatter.ofPattern(ATConfig.COMMON.date.get()));
        ItemLore lore = stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);

        for (String tooltip : configList) {
            String formatted = tooltip
                    .replace('&', '§')
                    .replace("{date}", dateString)
                    .replace("{name}", name);
            lore = lore.withLineAdded(Component.literal(formatted));
        }

        stack.set(DataComponents.LORE, lore);
    }

    @Unique
    private static boolean adminTag$hasAdminLore(ItemLore lore) {
        List<? extends String> configList = ATConfig.COMMON.listToolip.get();
        if (configList.isEmpty()) {
            return false;
        }

        String rawTemplate = configList.getFirst().replace('&', '§');
        String checkPrefix = rawTemplate.split("\\{")[0];

        if (checkPrefix.isEmpty()) {
            int closeBrace = rawTemplate.indexOf('}');
            if (closeBrace != -1 && closeBrace + 1 < rawTemplate.length()) {
                checkPrefix = rawTemplate.substring(closeBrace + 1);
            } else {
                return false;
            }
        }

        for (Component line : lore.lines()) {
            if (line.getString().contains(checkPrefix)) {
                return true;
            }
        }
        return false;
    }

}
