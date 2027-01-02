package com.ashfalls;

import com.ashfalls.storm.StormTier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Settings, stored in config/ashfalls.toml. The same small reader and writer is used on every
 * loader, so the file looks identical everywhere and can be copied between instances.
 */
public final class AshConfig {
    private static final Map<String, Entry<?>> ENTRIES = new LinkedHashMap<>();
    private static final Map<String, String> SECTIONS = new LinkedHashMap<>();

    // --- storms -------------------------------------------------------------------------------
    public static final Entry<Boolean> STORMS_ENABLED = bool("storms.enabled", true,
            "Whether ash storms start on their own. Commands still work when this is off.");
    public static final Entry<Double> MIN_DAYS = number("storms.min_days_between", 5, 0.01, 1000,
            "Shortest gap between storms, in in-game days.");
    public static final Entry<Double> MAX_DAYS = number("storms.max_days_between", 10, 0.01, 1000,
            "Longest gap between storms, in in-game days.");
    public static final Entry<Integer> WARNING_SECONDS = integer("storms.warning_seconds", 60, 0, 3600,
            "How long the sky darkens before ash starts to fall.");
    public static final Entry<Double> AFTERMATH_MINUTES = number("storms.aftermath_minutes", 10, 0, 1000,
            "How long the haze and red sun linger afterwards. 10 minutes is half an in-game day.");
    public static final Entry<Integer> LIGHT_WEIGHT = integer("storms.light_ashfall_chance", 60, 0, 100,
            "Relative chance of each tier.");
    public static final Entry<Integer> ASHFALL_WEIGHT = integer("storms.ashfall_chance", 30, 0, 100, null);
    public static final Entry<Integer> ASHSTORM_WEIGHT = integer("storms.ashstorm_chance", 10, 0, 100, null);
    public static final Entry<Double> LIGHT_MINUTES = number("storms.light_ashfall_minutes", 5, 0.1, 1000,
            "How long each tier lasts, in real minutes.");
    public static final Entry<Double> ASHFALL_MINUTES = number("storms.ashfall_minutes", 10, 0.1, 1000, null);
    public static final Entry<Double> ASHSTORM_MINUTES = number("storms.ashstorm_minutes", 15, 0.1, 1000, null);
    public static final Entry<List<String>> DIMENSIONS = list("storms.dimensions", List.of("minecraft:overworld"),
            "Dimensions that can have ash storms.");
    public static final Entry<List<String>> BIOMES = list("storms.biomes", List.of(),
            "Biomes that ash falls in, as ids or #tags. Leave empty to allow every biome.");
    public static final Entry<List<String>> EXCLUDED_BIOMES = list("storms.excluded_biomes", List.of(),
            "Biomes that never get ash, as ids or #tags. This wins over the list above.");

    // --- ash ----------------------------------------------------------------------------------
    public static final Entry<Integer> LIGHT_DEPTH = integer("ash.light_ashfall_max_layers", 2, 0, 8,
            "Deepest ash each tier can leave, in layers. 8 layers form a full Ash Block.");
    public static final Entry<Integer> ASHFALL_DEPTH = integer("ash.ashfall_max_layers", 4, 0, 8, null);
    public static final Entry<Integer> ASHSTORM_DEPTH = integer("ash.ashstorm_max_layers", 8, 0, 8, null);
    public static final Entry<Double> BUILD_UP_SPEED = number("ash.build_up_speed", 1, 0, 100,
            "How fast ash piles up. 2 is twice as fast, 0 stops ash from settling.");
    public static final Entry<Boolean> RAIN_CLEARS = bool("ash.rain_clears_ash", true,
            "Whether rain and snow wash ash away, one layer at a time.");
    public static final Entry<Double> FOLIAGE_RECOVERY_DAYS = number("ash.foliage_recovery_days", 2, 0, 1000,
            "In-game days until grass and leaves have their colour back after a storm. 0 keeps them from turning grey.");

    // --- difficulty ---------------------------------------------------------------------------
    public static final Entry<Boolean> CROPS_STOP = bool("difficulty.storms_stop_crop_growth", true,
            "Crops under open sky stop growing while ash falls.");
    public static final Entry<Boolean> CROP_DAMAGE = bool("difficulty.ashstorms_damage_crops", true,
            "Ashstorms can set crops under open sky back a growth stage and wither them.");
    public static final Entry<Double> CROP_DAMAGE_CHANCE = number("difficulty.crop_damage_chance", 0.35, 0, 1,
            "Chance that ash landing on a crop during an Ashstorm damages it.");
    public static final Entry<Double> ASHEN_FARMLAND_BONUS = number("difficulty.ashen_farmland_growth_bonus", 0.25, 0, 1,
            "Extra growth on Ashen Farmland. 0.25 means crops grow 25% faster.");
    public static final Entry<Boolean> FARMERS_CLEAR = bool("difficulty.farmers_clear_withered_crops", true,
            "Farmer villagers clear withered wheat, carrots, potatoes and beetroots once the ash stops, and plant again.");
    public static final Entry<Boolean> ASH_LUNG = bool("difficulty.ash_lung", true,
            "Breathing ash without a Cloth Mask causes Ash Lung in an Ashfall or Ashstorm.");
    public static final Entry<Integer> ASH_LUNG_SECONDS = integer("difficulty.ash_lung_seconds", 60, 1, 3600,
            "Seconds in the open before Ash Lung sets in. It clears twice as fast under cover.");
    public static final Entry<Boolean> SLOWDOWN = bool("difficulty.deep_ash_slows_players", true,
            "Walking through 3 or more layers of ash slows players by 15%.");
    public static final Entry<Boolean> UNDEAD = bool("difficulty.ashstorms_shield_undead", true,
            "Undead do not burn in daylight during an Ashstorm.");
    public static final Entry<Boolean> EXTINGUISH = bool("difficulty.ashstorms_put_out_fires", true,
            "Ashstorms put out campfires and candles under open sky.");
    public static final Entry<Double> CLOAK = number("difficulty.ashen_cloak_stealth", 0.3, 0, 1,
            "How much an Ashen Cloak shortens the distance at which mobs notice you during a storm. 0.3 means 30%.");

    // --- client -------------------------------------------------------------------------------
    public static final Entry<Double> PARTICLES = number("client.particle_density", 1, 0, 4,
            "Amount of falling ash. 0 turns the particles off.");
    public static final Entry<Double> FOG = number("client.fog_strength", 1, 0, 1,
            "How much storms reduce your view. 0 turns the fog off.");
    public static final Entry<Double> GLOW = number("client.lantern_glow", 1, 0, 1,
            "Strength of the glow around lanterns and torches in the fog. 0 turns it off.");
    public static final Entry<Boolean> GREY_FOLIAGE = bool("client.grey_foliage", true,
            "Whether grass and leaves look grey after a storm.");
    public static final Entry<Double> VOLUME = number("client.sound_volume", 1, 0, 1,
            "Volume of the wind and the rumble.");

    static {
        SECTIONS.put("storms", "When and where ash storms happen");
        SECTIONS.put("ash", "How ash settles on the ground");
        SECTIONS.put("difficulty", "What storms do to crops, players and mobs");
        SECTIONS.put("client", "Looks and sound. These only affect the player who sets them");
    }

    private AshConfig() {
    }

    public static double minutes(StormTier tier) {
        return switch (tier) {
            case LIGHT -> LIGHT_MINUTES.get();
            case ASHFALL -> ASHFALL_MINUTES.get();
            case ASHSTORM -> ASHSTORM_MINUTES.get();
        };
    }

    public static int maxLayers(StormTier tier) {
        return switch (tier) {
            case LIGHT -> LIGHT_DEPTH.get();
            case ASHFALL -> ASHFALL_DEPTH.get();
            case ASHSTORM -> ASHSTORM_DEPTH.get();
        };
    }

    public static int weight(StormTier tier) {
        return switch (tier) {
            case LIGHT -> LIGHT_WEIGHT.get();
            case ASHFALL -> ASHFALL_WEIGHT.get();
            case ASHSTORM -> ASHSTORM_WEIGHT.get();
        };
    }

    private static Path file() {
        return Ashfalls.platform().configDir().resolve("ashfalls.toml");
    }

    /**
     * Reads the file, keeping defaults for anything missing or invalid. The file is then written
     * back complete, unless something in it was invalid, so that a typo can still be corrected.
     */
    public static void load() {
        Path file = file();
        for (Entry<?> entry : ENTRIES.values()) {
            entry.reset();
        }
        try {
            if (Files.exists(file) && !read(Files.readString(file))) {
                return;
            }
            String text = write();
            if (!Files.exists(file) || !Files.readString(file).equals(text)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, text);
            }
        } catch (IOException e) {
            Ashfalls.LOG.error("Could not read or write {}. Using the settings loaded so far.", file, e);
        }
    }

    /** @return whether every line was understood */
    private static boolean read(String text) {
        boolean valid = true;
        String section = "";
        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = withoutComment(lines[i]).strip();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]") && !line.contains("=")) {
                section = line.substring(1, line.length() - 1).strip();
                continue;
            }
            int equals = line.indexOf('=');
            if (equals < 0) {
                Ashfalls.LOG.warn("Ignoring a line in ashfalls.toml that is not a setting: {}", line);
                valid = false;
                continue;
            }
            // A list may go on over the next lines. If its end is missing, only this setting is lost.
            while (line.substring(equals + 1).strip().startsWith("[") && !line.endsWith("]") && i + 1 < lines.length) {
                String more = withoutComment(lines[i + 1]).strip();
                if (more.startsWith("[") || more.contains("=")) {
                    break;
                }
                line += more;
                i++;
            }
            String key = section + "." + line.substring(0, equals).strip();
            Entry<?> entry = ENTRIES.get(key);
            if (entry == null) {
                Ashfalls.LOG.warn("Ignoring unknown setting {} in ashfalls.toml", key);
                valid = false;
            } else if (!entry.parse(line.substring(equals + 1).strip())) {
                Ashfalls.LOG.warn("Setting {} in ashfalls.toml has an invalid value. Using {} instead.", key, entry.get());
                valid = false;
            }
        }
        return valid;
    }

    /** Cuts off a comment, but not the # of a biome tag inside quotes. */
    private static String withoutComment(String line) {
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '#') {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static String write() {
        StringBuilder out = new StringBuilder("# Ashfalls settings. Use /ashfall reload to apply changes without restarting.\n");
        String current = "";
        for (Entry<?> entry : ENTRIES.values()) {
            int dot = entry.key.indexOf('.');
            String section = entry.key.substring(0, dot);
            if (!section.equals(current)) {
                current = section;
                out.append("\n# ").append(SECTIONS.get(section)).append("\n[").append(section).append("]\n");
            }
            if (entry.comment != null) {
                out.append("\n# ").append(entry.comment).append('\n');
                if (entry.range != null) {
                    out.append("# Range: ").append(entry.range).append('\n');
                }
            }
            out.append(entry.key.substring(dot + 1)).append(" = ").append(entry.format()).append('\n');
        }
        return out.toString();
    }

    private static Entry<Boolean> bool(String key, boolean fallback, String comment) {
        return add(new Entry<>(key, fallback, comment, null) {
            @Override
            Boolean read(String text) {
                return switch (text.toLowerCase(Locale.ROOT)) {
                    case "true" -> true;
                    case "false" -> false;
                    default -> null;
                };
            }
        });
    }

    private static Entry<Integer> integer(String key, int fallback, int min, int max, String comment) {
        return add(new Entry<>(key, fallback, comment, min + " to " + max) {
            @Override
            Integer read(String text) {
                int value = Integer.parseInt(text);
                return value < min || value > max ? null : value;
            }
        });
    }

    private static Entry<Double> number(String key, double fallback, double min, double max, String comment) {
        return add(new Entry<>(key, fallback, comment, plain(min) + " to " + plain(max)) {
            @Override
            Double read(String text) {
                double value = Double.parseDouble(text);
                return value >= min && value <= max ? value : null;
            }

            @Override
            String format() {
                return plain(get());
            }
        });
    }

    /** A list of ids and #tags. Those without a namespace are Minecraft's, as in commands. */
    private static Entry<List<String>> list(String key, List<String> fallback, String comment) {
        return add(new Entry<>(key, fallback, comment, null) {
            @Override
            List<String> read(String text) {
                if (!text.startsWith("[") || !text.endsWith("]")) {
                    return null;
                }
                List<String> values = new ArrayList<>();
                for (String part : text.substring(1, text.length() - 1).split(",")) {
                    String value = part.strip().replaceAll("^[\"']|[\"']$", "");
                    if (!value.isEmpty()) {
                        values.add(withNamespace(value));
                    }
                }
                return List.copyOf(values);
            }

            @Override
            String format() {
                StringBuilder out = new StringBuilder("[");
                for (String value : get()) {
                    out.append(out.length() > 1 ? ", " : "").append('"').append(value).append('"');
                }
                return out.append(']').toString();
            }
        });
    }

    private static String withNamespace(String id) {
        if (id.contains(":")) {
            return id;
        }
        return id.startsWith("#") ? "#minecraft:" + id.substring(1) : "minecraft:" + id;
    }

    private static String plain(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }

    private static <T> Entry<T> add(Entry<T> entry) {
        ENTRIES.put(entry.key, entry);
        return entry;
    }

    public abstract static class Entry<T> {
        final String key;
        final String comment;
        final String range;
        private final T fallback;
        private volatile T value;

        Entry(String key, T fallback, String comment, String range) {
            this.key = key;
            this.fallback = fallback;
            this.value = fallback;
            this.comment = comment;
            this.range = range;
        }

        public T get() {
            return value;
        }

        abstract T read(String text);

        String format() {
            return String.valueOf(value);
        }

        void reset() {
            value = fallback;
        }

        boolean parse(String text) {
            T parsed;
            try {
                parsed = read(text);
            } catch (NumberFormatException e) {
                parsed = null;
            }
            if (parsed == null) {
                return false;
            }
            value = parsed;
            return true;
        }
    }
}
