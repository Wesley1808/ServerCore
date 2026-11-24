package me.wesley1808.servercore.common.services;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import me.wesley1808.servercore.common.ServerCore;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class ScPerms {
    public static final Map<Permission, PermissionNode> REGISTERED = new Reference2ReferenceOpenHashMap<>();
    public static final PermissionNode COMMAND_ROOT = register("command.root", PermissionLevel.ALL);
    public static final PermissionNode COMMAND_STATUS = register("command.status", PermissionLevel.ALL);
    public static final PermissionNode COMMAND_MOBCAPS = register("command.mobcaps", PermissionLevel.ALL);
    public static final PermissionNode COMMAND_MOBCAPS_GLOBAL = register("command.mobcaps.global", PermissionLevel.ALL);
    public static final PermissionNode COMMAND_CONFIG = register("command.config", PermissionLevel.GAMEMASTERS);
    public static final PermissionNode COMMAND_SETTINGS = register("command.settings", PermissionLevel.GAMEMASTERS);
    public static final PermissionNode COMMAND_STATISTICS = register("command.statistics", PermissionLevel.GAMEMASTERS);

    @Nullable
    public static PermissionNode getPermissionNode(Permission permission) {
        return REGISTERED.get(permission);
    }

    private static PermissionNode register(String name, PermissionLevel fallback) {
        Permission permission = Permission.Atom.create(Identifier.fromNamespaceAndPath(ServerCore.MODID, name));
        PermissionNode node = new PermissionNode(permission, fallback);

        REGISTERED.put(permission, node);
        return node;
    }
}
