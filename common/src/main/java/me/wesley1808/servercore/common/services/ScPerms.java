package me.wesley1808.servercore.common.services;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.wesley1808.servercore.common.ServerCore;
import me.wesley1808.servercore.common.services.platform.PlatformHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class ScPerms {
    private static final List<PermNode> REGISTERED = new ObjectArrayList<>();
    public static final PermNode COMMAND_ROOT = register("command.root", PermissionLevel.ALL);
    public static final PermNode COMMAND_STATUS = register("command.status", PermissionLevel.ALL);
    public static final PermNode COMMAND_MOBCAPS = register("command.mobcaps", PermissionLevel.ALL);
    public static final PermNode COMMAND_MOBCAPS_GLOBAL = register("command.mobcaps.global", PermissionLevel.ALL);
    public static final PermNode COMMAND_CONFIG = register("command.config", PermissionLevel.GAMEMASTERS);
    public static final PermNode COMMAND_SETTINGS = register("command.settings", PermissionLevel.GAMEMASTERS);
    public static final PermNode COMMAND_STATISTICS = register("command.statistics", PermissionLevel.GAMEMASTERS);

    public static Predicate<CommandSourceStack> require(PermNode node) {
        return PlatformHelper.require(node);
    }

    public static void visitPermissions(Consumer<PermNode> consumer) {
        REGISTERED.forEach(consumer);
    }

    private static PermNode register(String name, PermissionLevel fallback) {
        PermNode permission = new PermNode(Identifier.fromNamespaceAndPath(ServerCore.MODID, name), fallback);
        REGISTERED.add(permission);
        return permission;
    }
}
