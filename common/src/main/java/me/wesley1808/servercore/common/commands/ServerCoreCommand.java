package me.wesley1808.servercore.common.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.wesley1808.servercore.common.config.Config;
import me.wesley1808.servercore.common.config.data.CommandConfig;
import me.wesley1808.servercore.common.dynamic.DynamicManager;
import me.wesley1808.servercore.common.dynamic.DynamicSetting;
import me.wesley1808.servercore.common.services.Formatter;
import me.wesley1808.servercore.common.services.ScPerms;
import me.wesley1808.servercore.common.services.platform.PlatformHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ServerCoreCommand {
    private static final String VALUE = "value";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var node = Commands.literal("servercore")
                .requires(ScPerms.require(ScPerms.COMMAND_ROOT))
                .executes(ctx -> showVersion(ctx.getSource()));

        node.then(reloadConfig());
        node.then(settings());

        if (Config.get().commands().statusCommandEnabled()) {
            node.then(Commands.literal("status")
                    .requires(ScPerms.require(ScPerms.COMMAND_STATUS))
                    .executes(ctx -> showStatus(ctx.getSource()))
            );
        }

        var commandNode = dispatcher.register(node);
        dispatcher.register(Commands.literal("sc")
                .requires(ScPerms.require(ScPerms.COMMAND_ROOT))
                .executes(ctx -> showVersion(ctx.getSource()))
                .redirect(commandNode)
        );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> reloadConfig() {
        return Commands.literal("reload")
                .requires(ScPerms.require(ScPerms.COMMAND_CONFIG))
                .executes(ctx -> reload(ctx.getSource()));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> settings() {
        var settings = Commands.literal("settings").requires(ScPerms.require(ScPerms.COMMAND_SETTINGS));
        for (DynamicSetting setting : DynamicSetting.values()) {
            settings.then(Commands.literal(setting.name().toLowerCase())
                    .then(Commands.argument(VALUE, IntegerArgument.integer(setting.getLowerBound(), setting.getUpperBound()))
                            .executes(ctx -> modifyDynamic(ctx.getSource(), IntegerArgument.getInteger(ctx, VALUE), setting))
                    )
            );
        }

        return settings;
    }

    private static int modifyDynamic(CommandSourceStack source, int value, DynamicSetting setting) {
        DynamicManager manager = DynamicManager.getInstance(source.getServer());
        setting.set(value, manager);

        source.sendSuccess(() -> Formatter.parse("<c:#secondary>%s <c:#primary>has been set to <c:#secondary>%s".formatted(
                setting.getFormattedName(), setting.getFormattedValue()
        ), source.getServer()), false);

        return Command.SINGLE_SUCCESS;
    }

    private static int reload(CommandSourceStack source) {
        boolean success = Config.reload();
        if (success) {
            source.sendSuccess(() -> Component.literal("Config reloaded!").withStyle(ChatFormatting.GREEN), false);
        } else {
            source.sendFailure(Component.literal("Failed to reload config! Check the logs for more info.").withStyle(ChatFormatting.RED));
        }

        return Command.SINGLE_SUCCESS;
    }

    private static int showVersion(CommandSourceStack source) {
        source.sendSuccess(
                () -> Formatter.parse("<dark_gray>[<c:#tertiary>ServerCore</c>]</dark_gray> <c:#primary>Running version <c:#secondary>%s".formatted(PlatformHelper.getVersion()), source.getServer()),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int showStatus(CommandSourceStack source) {
        CommandConfig config = Config.get().commands();
        source.sendSuccess(() -> {
            MutableComponent component = Component.empty();
            Component title = Component.literal("ServerCore").withColor(config.tertiaryColor());
            if (source.isPlayer()) {
                Formatter.addLines(component, 14, config.primaryColor(), title);
            } else {
                component.append(title);
            }

            component.append(Formatter.parse("\n<dark_gray>» <c:#primary>Version: <c:#secondary>%s".formatted(
                    PlatformHelper.getVersion()
            ), source.getServer()));

            for (DynamicSetting setting : DynamicSetting.values()) {
                component.append(Formatter.parse("\n<dark_gray>» <c:#primary>%s: <c:#secondary>%s".formatted(
                        setting.getFormattedName(), setting.getFormattedValue()
                ), source.getServer()));
            }
            return component;
        }, false);
        return Command.SINGLE_SUCCESS;
    }
}