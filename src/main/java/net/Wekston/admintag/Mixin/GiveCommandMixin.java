package net.Wekston.admintag.Mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

import static net.Wekston.admintag.ATMod.adminTag$setLore;

@Mixin(GiveCommand.class)
public class GiveCommandMixin {
    @Inject(method = "giveItem", at = @At("HEAD"), cancellable = true)
    private static void giveItem(CommandSourceStack source, ItemInput item, Collection<ServerPlayer> targets, int count, CallbackInfoReturnable<Integer> cir) throws CommandSyntaxException {
        cir.cancel();
        ItemStack itemstack = item.createItemStack(1, false);
        String name;
        if (source.isPlayer()) name = source.getDisplayName().getString();
        else name = "Console";
        itemstack = adminTag$setLore(name, itemstack);
        int i = itemstack.getMaxStackSize();
        int j = i * 100;
        if (count > j) {
            source.sendFailure(Component.translatable("commands.give.failed.toomanyitems", new Object[]{j, itemstack.getDisplayName()}));
            cir.setReturnValue(0);
        } else {
            for(ServerPlayer serverplayer : targets) {
                int k = count;

                while(k > 0) {
                    int l = Math.min(i, k);
                    k -= l;
                    ItemStack itemstack1 = item.createItemStack(l, false);
                    itemstack1 = adminTag$setLore(name, itemstack1);
                    boolean flag = serverplayer.getInventory().add(itemstack1);
                    if (flag && itemstack1.isEmpty()) {
                        ItemEntity itementity1 = serverplayer.drop(itemstack, false);
                        if (itementity1 != null) {
                            itementity1.makeFakeItem();
                        }

                        serverplayer.level().playSound((Player)null, serverplayer.getX(), serverplayer.getY(), serverplayer.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, ((serverplayer.getRandom().nextFloat() - serverplayer.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
                        serverplayer.containerMenu.broadcastChanges();
                    } else {
                        ItemEntity itementity = serverplayer.drop(itemstack1, false);
                        if (itementity != null) {
                            itementity.setNoPickUpDelay();
                            itementity.setTarget(serverplayer.getUUID());
                        }
                    }
                }
            }

            if (targets.size() == 1) {
                ItemStack finalItemstack1 = itemstack;
                source.sendSuccess(() -> Component.translatable("commands.give.success.single", new Object[]{count, finalItemstack1.getDisplayName(), ((ServerPlayer)targets.iterator().next()).getDisplayName()}), true);
            } else {
                ItemStack finalItemstack = itemstack;
                source.sendSuccess(() -> Component.translatable("commands.give.success.single", new Object[]{count, finalItemstack.getDisplayName(), targets.size()}), true);
            }
            cir.setReturnValue(targets.size());
        }
    }
}
