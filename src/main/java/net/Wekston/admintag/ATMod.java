package net.Wekston.admintag;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Mod(ATMod.MODID)
public class ATMod {
    public static final String MODID = "admintag";
    public ATMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ATConfig.COMMON_SPEC);
    }

    public static ZoneId ZONED() {
        if (!ATConfig.COMMON_SPEC.isLoaded()) {
            return ZoneId.of("Europe/Paris");
        }
        try {
            return ZoneId.of(ATConfig.COMMON.zoned.get());
        } catch (Exception e) {
            return ZoneId.of("Europe/Paris");
        }
    }

    public static ItemStack adminTag$setLore(String name, ItemStack stack) {
        ZonedDateTime date = ZonedDateTime.now(ZONED());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String dateString = date.format(formatter);
        for (String toolip : ATConfig.COMMON.listToolip.get()) {
            toolip = toolip.replace('&', '§').replace("{date}", dateString).replace("{name}", name);
            ItemLore lore = stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
            stack.set(DataComponents.LORE, lore.withLineAdded(Component.literal(toolip)));
        }
        return stack;
    }
}
