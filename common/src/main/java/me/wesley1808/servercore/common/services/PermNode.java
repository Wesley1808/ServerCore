package me.wesley1808.servercore.common.services;

import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

public record PermNode(Identifier id, PermissionLevel fallback) {
}
