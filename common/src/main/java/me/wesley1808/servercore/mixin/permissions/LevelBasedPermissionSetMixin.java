package me.wesley1808.servercore.mixin.permissions;

import me.wesley1808.servercore.common.services.PermissionNode;
import me.wesley1808.servercore.common.services.ScPerms;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelBasedPermissionSet.class)
public interface LevelBasedPermissionSetMixin {
    @Shadow
    PermissionLevel level();

    @Inject(method = "hasPermission", at = @At("TAIL"), cancellable = true)
    private void servercore$addPermissionFallback(Permission permission, CallbackInfoReturnable<Boolean> cir) {
        PermissionNode node = ScPerms.getPermissionNode(permission);
        if (node != null) {
            cir.setReturnValue(this.level().isEqualOrHigherThan(node.fallback()));
        }
    }
}
