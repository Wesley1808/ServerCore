package me.wesley1808.servercore.neoforge.common;

import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import me.wesley1808.servercore.common.services.PermNode;
import me.wesley1808.servercore.common.services.platform.MinecraftPlatform;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

import java.util.function.Predicate;

public class NeoForgeMinecraftPlatform implements MinecraftPlatform {

    @Override
    public Component parseText(MinecraftServer server, String input) {
        String json = GsonComponentSerializer.gson().serialize(MiniMessage.miniMessage().deserialize(input));
        return ComponentSerialization.CODEC
                .decode(server.registryAccess().createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json))
                .result()
                .map(Pair::getFirst)
                .orElse(Component.empty());
    }

    @Override
    public Predicate<CommandSourceStack> require(PermNode node) {
        PermissionNode<Boolean> permission = NeoForgePermissions.getPermissionNode(node.id());
        if (permission != null) {
            return PermissionAPI.requires(permission);
        }
        return Commands.hasPermission(new PermissionCheck.Require(new Permission.HasCommandLevel(node.fallback())));
    }
}
