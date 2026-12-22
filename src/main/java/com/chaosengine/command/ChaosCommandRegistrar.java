// ChaosCommandRegistrar.java - registers the /chaos command tree
package com.chaosengine.command;

import com.chaosengine.client.ChaosEngineClient;
import com.chaosengine.ChaosEngine;
import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.Modifier;
import com.chaosengine.core.ModifierManager;
import com.chaosengine.preset.Challenge;
import com.chaosengine.preset.ModifierActivation;
import com.chaosengine.preset.Preset;
import com.chaosengine.preset.PresetRegistry;
import com.chaosengine.preset.ChallengeBuilder;
import com.chaosengine.preset.RandomChallengeGenerator;
import com.chaosengine.core.ConfigurationManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class ChaosCommandRegistrar implements ModInitializer {
    private static ChaosEngineClient clientApi;
    private static final String COLOR_HELP = ChatFormatting.GOLD.toString();
    private static final String COLOR_OK = ChatFormatting.GREEN.toString();
    private static final String COLOR_FAIL = ChatFormatting.RED.toString();

    public static void register(CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher, net.minecraft.commands.CommandBuildContext buildContext, net.minecraft.commands.Commands.CommandSelection selection) {
        dispatcher.register(Commands.literal("chaos")
                .then(Commands.literal("help").executes(ChaosCommandRegistrar::cmdHelp))
                .then(Commands.literal("gui").executes(ChaosCommandRegistrar::cmdGui))
                .then(Commands.literal("list").executes(ChaosCommandRegistrar::cmdList))
                .then(Commands.literal("presets").executes(ChaosCommandRegistrar::cmdPresets))
                .then(Commands.literal("preset").then(Commands.argument("name", StringArgumentType.string()).executes(ChaosCommandRegistrar::cmdPreset)))
                .then(Commands.literal("enable").then(Commands.argument("id", StringArgumentType.string()).executes(ChaosCommandRegistrar::cmdEnable)))
                .then(Commands.literal("disable").then(Commands.argument("id", StringArgumentType.string()).executes(ChaosCommandRegistrar::cmdDisable)))
                .then(Commands.literal("random").then(Commands.argument("count", StringArgumentType.string()).executes(ChaosCommandRegistrar::cmdRandom)))
                .then(Commands.literal("stop").executes(ChaosCommandRegistrar::cmdStop))
                .then(Commands.literal("config").executes(ChaosCommandRegistrar::cmdConfig))
                .then(Commands.literal("save").then(Commands.argument("name", StringArgumentType.string()).executes(ChaosCommandRegistrar::cmdSave)))
                .then(Commands.literal("load").then(Commands.argument("name", StringArgumentType.string()).executes(ChaosCommandRegistrar::cmdLoad)))
                .then(Commands.literal("reset").executes(ChaosCommandRegistrar::cmdReset)));
    }

    private static int cmdHelp(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal(
                COLOR_HELP + "CHAOS ENGINE help:\n" +
                "/chaos help        - this message\n" +
                "/chaos gui         - open the in-game screen\n" +
                "/chaos list        - list active modifiers\n" +
                "/chaos presets     - list available challenge presets\n" +
                "/chaos preset <n>  - show one preset\n" +
                "/chaos enable <id> - enable a modifier\n" +
                "/chaos disable <id> - disable a modifier\n" +
                "/chaos random [n]  - generate a random challenge\n" +
                "/chaos stop        - stop all active modifiers\n" +
                "/chaos config      - open the configuration screen\n" +
                "/chaos save <name> - save current challenge\n" +
                "/chaos load <name> - load a saved challenge\n" +
                "/chaos reset       - deactivate all active modifiers"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdGui(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal(COLOR_OK + "Opening the CHAOS ENGINE screen..."), false);
        if (clientApi != null) {
            clientApi.openMainScreen();
        } else {
            ctx.getSource().sendFailure(Component.literal(COLOR_FAIL + "The CHAOS ENGINE screen is not available in this environment."));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdList(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "The modifier manager is not available.");
        var ids = mgr.activeIds();
        if (ids.isEmpty()) return success(ctx, COLOR_OK + "No active modifiers.");
        StringBuilder sb = new StringBuilder(COLOR_OK + "Active modifiers (" + ids.size() + "):\n");
        for (String id : ids) {
            Modifier mod = ChaosEngine.getModifierRegistry().get(id);
            sb.append("  - ").append(mod == null ? id : mod.displayName()).append('\n');
        }
        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdPresets(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        var registry = ChaosEngine.getPresetRegistry();
        if (registry == null || registry.size() == 0) return fail(ctx, "No challenge presets available.");
        var all = registry.all();
        StringBuilder sb = new StringBuilder(COLOR_HELP + "Challenge presets (" + all.size() + "):\n");
        for (Preset p : all) {
            sb.append("  - ").append(p.displayName).append(" [").append(p.category).append(" / ").append(p.difficulty).append("]\n");
        }
        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdPreset(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        String name = StringArgumentType.getString(ctx, "name");
        var registry = ChaosEngine.getPresetRegistry();
        if (registry == null) return fail(ctx, "Preset registry not available.");
        Preset p = registry.get(name);
        if (p == null) return fail(ctx, "No preset named '" + name + "'.");
        StringBuilder sb = new StringBuilder(COLOR_HELP + "Preset: ").append(p.displayName).append("\n");
        sb.append("  Category: ").append(p.category).append("\n");
        sb.append("  Difficulty: ").append(p.difficulty).append("\n");
        sb.append("  Status: ").append(p.status).append("\n");
        sb.append("  Description: ").append(p.description.isEmpty() ? "(none)" : p.description).append("\n");
        if (!p.tags.isEmpty()) sb.append("  Tags: ").append(String.join(", ", p.tags)).append("\n");
        if (!p.mechanics.isEmpty()) sb.append("  Mechanics:\n");
        for (String m : p.mechanics) sb.append("    - ").append(m).append("\n");
        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdEnable(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        String id = StringArgumentType.getString(ctx, "id");
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "Modifier manager not available.");
        Modifier mod = ChaosEngine.getModifierRegistry().get(id);
        if (mod == null) return fail(ctx, "No modifier named '" + id + "'.");
        if (mgr.isActive(id)) return success(ctx, COLOR_OK + "Modifier '" + mod.displayName() + "' is already active.");
        try {
            ModifierActivation a = new ModifierActivation(id);
            CompatibilityEngine.Report report = mgr.activate(List.of(a), CompatibilityEngine.Mode.SMART);
            if (!report.allowed) {
                String msg = COLOR_FAIL + "Cannot enable '" + mod.displayName() + "':\n";
                for (CompatibilityEngine.Issue i : report.issues) msg += "  " + i + "\n";
                ctx.getSource().sendFailure(Component.literal(msg));
                return Command.SINGLE_SUCCESS;
            }
            return success(ctx, COLOR_OK + "Enabled '" + mod.displayName() + "'. Compatibility: " + report.summary());
        } catch (Exception e) {
            return fail(ctx, "Failed to enable '" + id + "': " + e.getMessage());
        }
    }

    private static int cmdDisable(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        String id = StringArgumentType.getString(ctx, "id");
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "Modifier manager not available.");
        if (!mgr.isActive(id)) return success(ctx, COLOR_OK + "Modifier '" + id + "' is not active.");
        mgr.deactivate(id);
        return success(ctx, COLOR_OK + "Disabled '" + id + "'.");
    }

    private static int cmdRandom(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        String countText = StringArgumentType.getString(ctx, "count");
        int count = 5;
        if (!countText.isEmpty()) {
            try {
                count = Integer.parseInt(countText);
            } catch (NumberFormatException ignored) {
            }
        }
        if (count <= 0) count = 5;
        var gen = ChaosEngine.getRandomGenerator();
        if (gen == null) return fail(ctx, "Random generator not available.");
        RandomChallengeGenerator.Options o = new RandomChallengeGenerator.Options();
        o.count = count;
        o.mode = CompatibilityEngine.Mode.SMART;
        Challenge c = gen.generate(o);
        StringBuilder sb = new StringBuilder(COLOR_HELP + "Generated challenge: ").append(c.name).append("\n");
        sb.append("  Difficulty: ").append(o.difficulty).append("\n");
        sb.append("  Modifiers: ").append(c.steps.size()).append("\n");
        int i = 1;
        for (ModifierActivation a : c.steps) {
            Modifier m = ChaosEngine.getModifierRegistry().get(a.modifierId);
            sb.append("    ").append(i++).append(". ").append(m == null ? a.modifierId : m.displayName()).append(" / ").append(a.condition).append("\n");
        }
        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdStop(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "Modifier manager not available.");
        if (mgr.activeCount() == 0) return success(ctx, COLOR_OK + "No active modifiers to stop.");
        mgr.stop();
        return success(ctx, COLOR_OK + "Stopped all active modifiers.");
    }

    private static int cmdConfig(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal(COLOR_OK + "Opening the configuration screen..."), false);
        if (clientApi != null) {
            clientApi.openConfigurationScreen();
        } else {
            ctx.getSource().sendFailure(Component.literal(COLOR_FAIL + "The configuration screen is not available in this environment."));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int cmdSave(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        String name = StringArgumentType.getString(ctx, "name");
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "Modifier manager not available.");
        if (mgr.activeCount() == 0) return fail(ctx, "No active modifiers to save.");
        Challenge c = new Challenge(name);
        c.description = "Saved from command";
        for (String id : mgr.activeIds()) {
            Modifier m = ChaosEngine.getModifierRegistry().get(id);
            if (m == null) continue;
            ModifierActivation a = new ModifierActivation(id);
            a.parameters.putAll(ChaosEngine.getConfigurationManager() == null ? new java.util.LinkedHashMap<>()
                    : ChaosEngine.getConfigurationManager().config().lastParameters.getOrDefault(id, new java.util.LinkedHashMap<>()));
            c.steps.add(a);
        }
        var cb = ChaosEngine.getChallengeBuilder();
        if (cb == null) return fail(ctx, "Challenge builder not available.");
        try {
            cb.save(c);
            return success(ctx, COLOR_OK + "Saved challenge '" + name + "'.");
        } catch (Exception e) {
            return fail(ctx, "Failed to save challenge: " + e.getMessage());
        }
    }

    private static int cmdLoad(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        String name = StringArgumentType.getString(ctx, "name");
        var cb = ChaosEngine.getChallengeBuilder();
        if (cb == null) return fail(ctx, "Challenge builder not available.");
        Challenge c = cb.load(name);
        if (c == null) return fail(ctx, "No saved challenge named '" + name + "'.");
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "Modifier manager not available.");
        var report = mgr.activate(c.steps, CompatibilityEngine.Mode.SMART);
        if (!report.allowed) {
            String msg = COLOR_FAIL + "Cannot load '" + c.name + "':\n";
            for (CompatibilityEngine.Issue i : report.issues) msg += "  " + i + "\n";
            ctx.getSource().sendFailure(Component.literal(msg));
            return Command.SINGLE_SUCCESS;
        }
        return success(ctx, COLOR_OK + "Loaded challenge '" + c.name + ". " + report.summary() + "'.");
    }

    private static int cmdReset(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) return fail(ctx, "Modifier manager not available.");
        mgr.stop();
        return success(ctx, COLOR_OK + "Deactivated all active modifiers.");
    }

    private static int success(CommandContext<net.minecraft.commands.CommandSourceStack> ctx, String message) {
        ctx.getSource().sendSuccess(() -> Component.literal(message), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int fail(CommandContext<net.minecraft.commands.CommandSourceStack> ctx, String message) {
        ctx.getSource().sendFailure(Component.literal(COLOR_FAIL + message));
        return Command.SINGLE_SUCCESS;
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register(ChaosCommandRegistrar::register);
    }

    public static void wireClientApi(ChaosEngineClient api) {
        clientApi = api;
    }
}
