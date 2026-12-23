package me.wesley1808.servercore.common.services.platform;

import me.wesley1808.servercore.common.services.PermNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.function.Predicate;

public interface MinecraftPlatform {
    Component parseText(MinecraftServer server, String input);

    Predicate<CommandSourceStack> require(PermNode node);
}
