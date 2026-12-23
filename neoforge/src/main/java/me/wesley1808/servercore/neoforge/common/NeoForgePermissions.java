
package me.wesley1808.servercore.neoforge.common;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import me.wesley1808.servercore.common.services.ScPerms;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

import java.util.Map;

public class NeoForgePermissions {
    private static final Map<Identifier, PermissionNode<Boolean>> PERMISSIONS = NeoForgePermissions.build();

    public static PermissionNode<Boolean> getPermissionNode(Identifier node) {
        return PERMISSIONS.get(node);
    }

    public static void addNodes(PermissionGatherEvent.Nodes event) {
        for (PermissionNode<Boolean> node : PERMISSIONS.values()) {
            event.addNodes(node);
        }
    }

    private static Map<Identifier, PermissionNode<Boolean>> build() {
        Map<Identifier, PermissionNode<Boolean>> permissions = new Object2ObjectOpenHashMap<>();
        ScPerms.visitPermissions(node -> {
            Permission fallback = new Permission.HasCommandLevel(node.fallback());
            permissions.put(node.id(), new PermissionNode<>(node.id(), PermissionTypes.BOOLEAN, (supplier, uuid, context) -> {
                return supplier != null && supplier.permissions().hasPermission(fallback);
            }));
        });
        return permissions;
    }
}