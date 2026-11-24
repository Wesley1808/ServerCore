package me.wesley1808.servercore.common.services.platform;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public interface MinecraftPlatform {
    Component parseText(MinecraftServer server, String input);
}
