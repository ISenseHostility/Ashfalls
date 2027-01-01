package com.ashfalls.command;

import com.ashfalls.AshConfig;
import com.ashfalls.Ashfalls;
import com.ashfalls.platform.Mc;
import com.ashfalls.storm.AshPlaces;
import com.ashfalls.storm.Storm;
import com.ashfalls.storm.StormLevel;
import com.ashfalls.storm.StormPhase;
import com.ashfalls.storm.StormTicker;
import com.ashfalls.storm.StormTier;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/** /ashfall start, warn, stop, status and reload. */
public final class AshfallCommand {
    /** The server console on Forge 1.21.1 does not know mod translations and would only show their keys. */
    private static final Map<String, String> ENGLISH = readEnglish();

    private AshfallCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> start = Commands.literal("start");
        LiteralArgumentBuilder<CommandSourceStack> warn = Commands.literal("warn");
        for (StormTier tier : StormTier.ALL) {
            start.then(Commands.literal(tier.id).executes(context -> start(context.getSource(), tier, false)));
            warn.then(Commands.literal(tier.id).executes(context -> start(context.getSource(), tier, true)));
        }
        dispatcher.register(Commands.literal("ashfall")
                .requires(Mc.gameMasters())
                .then(start)
                .then(warn)
                .then(Commands.literal("stop").executes(context -> stop(context.getSource())))
                .then(Commands.literal("status").executes(context -> status(context.getSource())))
                .then(Commands.literal("reload").executes(context -> reload(context.getSource()))));
    }

    /** @param warning whether the storm announces itself first, as one that starts on its own does */
    private static int start(CommandSourceStack source, StormTier tier, boolean warning) {
        if (!AshPlaces.allows(source.getLevel())) {
            source.sendFailure(message("dimension", Mc.dimensionId(source.getLevel())));
            return 0;
        }
        Storm storm = StormLevel.get(source.getLevel());
        if (warning) {
            storm.warn(tier, source.getLevel().getRandom());
        } else {
            storm.start(tier, source.getLevel().getRandom());
        }
        source.sendSuccess(() -> message(warning ? "warn" : "start", tierName(tier)), true);
        return 1;
    }

    private static int stop(CommandSourceStack source) {
        Storm storm = StormLevel.get(source.getLevel());
        if (storm.phase() == StormPhase.CALM) {
            source.sendFailure(message("none"));
            return 0;
        }
        storm.clear(source.getLevel().getRandom());
        source.sendSuccess(() -> message("stop"), true);
        return 1;
    }

    private static int status(CommandSourceStack source) {
        Storm storm = StormLevel.get(source.getLevel());
        if (!AshPlaces.allows(source.getLevel())) {
            source.sendSuccess(() -> message("dimension", Mc.dimensionId(source.getLevel())), false);
        } else if (storm.phase() == StormPhase.CALM && !StormTicker.mayStart(source.getLevel())) {
            source.sendSuccess(() -> message("status.off"), false);
        } else if (storm.phase() == StormPhase.CALM) {
            String days = String.format(java.util.Locale.ROOT, "%.1f", Math.max(0, storm.ticksLeft()) / 24000.0);
            source.sendSuccess(() -> message("status.calm", days), false);
        } else {
            String time = String.format(java.util.Locale.ROOT, "%d:%02d", storm.ticksLeft() / 1200, storm.ticksLeft() / 20 % 60);
            String key = "status." + storm.phase().name().toLowerCase(java.util.Locale.ROOT);
            source.sendSuccess(() -> message(key, tierName(storm.tier()), time), false);
        }
        return storm.phase().ordinal();
    }

    private static int reload(CommandSourceStack source) {
        AshConfig.load();
        source.sendSuccess(() -> message("reload"), true);
        return 1;
    }

    private static Component message(String key, Object... args) {
        return text("commands.ashfalls." + key, args);
    }

    private static Component tierName(StormTier tier) {
        return text("ashfalls.tier." + tier.id);
    }

    private static Component text(String key, Object... args) {
        return Component.translatableWithFallback(key, ENGLISH.get(key), args);
    }

    private static Map<String, String> readEnglish() {
        Map<String, String> english = new HashMap<>();
        try (InputStream file = AshfallCommand.class.getResourceAsStream("/assets/ashfalls/lang/en_us.json")) {
            Language.loadFromJson(file, english::put);
        } catch (IOException | RuntimeException e) {
            Ashfalls.LOG.warn("Could not read the English command messages", e);
        }
        return english;
    }
}
