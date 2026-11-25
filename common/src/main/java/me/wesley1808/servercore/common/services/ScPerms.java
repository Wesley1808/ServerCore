package me.wesley1808.servercore.common.services;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import me.wesley1808.servercore.common.ServerCore;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.*;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class ScPerms {
    private static final Map<Permission, PermissionLevel> PERMISSION_FALLBACK = new Reference2ReferenceOpenHashMap<>();
    public static final Permission COMMAND_ROOT = register("command.root", PermissionLevel.ALL);
    public static final Permission COMMAND_STATUS = register("command.status", PermissionLevel.ALL);
    public static final Permission COMMAND_MOBCAPS = register("command.mobcaps", PermissionLevel.ALL);
    public static final Permission COMMAND_MOBCAPS_GLOBAL = register("command.mobcaps.global", PermissionLevel.ALL);
    public static final Permission COMMAND_CONFIG = register("command.config", PermissionLevel.GAMEMASTERS);
    public static final Permission COMMAND_SETTINGS = register("command.settings", PermissionLevel.GAMEMASTERS);
    public static final Permission COMMAND_STATISTICS = register("command.statistics", PermissionLevel.GAMEMASTERS);

    @Nullable
    public static PermissionLevel getFallbackPermission(Permission permission) {
        return PERMISSION_FALLBACK.get(permission);
    }

    public static <S extends PermissionSetSupplier> PermissionProviderCheck<S> require(Permission permission) {
        return new PermissionProviderCheck<>(new PermissionCheck.Require(permission));
    }

    private static Permission register(String name, PermissionLevel fallback) {
        Permission permission = Permission.Atom.create(Identifier.fromNamespaceAndPath(ServerCore.MODID, name));
        PERMISSION_FALLBACK.put(permission, fallback);
        return permission;
    }
}
