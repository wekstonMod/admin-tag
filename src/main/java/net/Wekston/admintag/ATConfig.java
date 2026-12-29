package net.Wekston.admintag;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;


public class ATConfig
{
    public static final Common COMMON;
    public static final ModConfigSpec COMMON_SPEC;

    static {
        final Pair<Common, ModConfigSpec> commonSpecPair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = commonSpecPair.getRight();
        COMMON = commonSpecPair.getLeft();
    }

    public static class Common {
        public final ModConfigSpec.ConfigValue<List<? extends String>> listToolip;
        public final ModConfigSpec.ConfigValue<String> zoned;
        public final ModConfigSpec.ConfigValue<String> Console_name;
        public final ModConfigSpec.ConfigValue<String> date;

        public Common(ModConfigSpec.Builder builder) {
            listToolip = builder.comment("List tooltip\n{date} - date format, modify [date]\n{name} - player name, if issuing via a command block or console, change [console_name] to the appropriate name").defineListAllowEmpty("listToolip", () -> List.of("&aGived via Creative", "", "&aDate: &f{date}", "&aGived: &f{name}"), () -> "", obj -> obj instanceof String);
            zoned = builder.comment("""
                    Zoned; etc:
                    Australia/Darwin
                    Australia/Sydney
                    America/Argentina/Buenos_Aires
                    America/Anchorage
                    America/Sao_Paulo
                    Asia/Dhaka
                    Africa/Harare
                    America/St_Johns
                    America/Chicago
                    Asia/Shanghai
                    Africa/Addis_Ababa
                    Europe/Paris
                    Europe/Moscow
                    America/Indiana/Indianapolis
                    Asia/Kolkata
                    Asia/Tokyo
                    Pacific/Apia
                    Asia/Yerevan
                    Pacific/Auckland
                    Asia/Karachi
                    America/Phoenix
                    America/Puerto_Rico
                    America/Los_Angeles
                    Pacific/Guadalcanal
                    Asia/Ho_Chi_Minh""").define("Zoned", "Europe/Paris");
            Console_name = builder.comment("Console name").define("consoleName", "Console");
            date = builder.comment("Date:\ndd - day\nMM - month\nyyyy - year\n\nHH - hour\nmm - minute\nss - second").define("date", "dd.MM.yyyy HH:mm");
        }
    }
}