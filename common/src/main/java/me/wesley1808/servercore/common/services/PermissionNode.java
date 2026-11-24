package me.wesley1808.servercore.common.services;

import net.minecraft.server.permissions.*;

public record PermissionNode(Permission permission, PermissionLevel fallback) {

    public <S extends PermissionSetSupplier> PermissionProviderCheck<S> permissionCheck() {
        return new PermissionProviderCheck<>(new PermissionCheck.Require(this.permission));
    }
}