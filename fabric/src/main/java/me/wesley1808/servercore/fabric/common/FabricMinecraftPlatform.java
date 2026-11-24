package me.wesley1808.servercore.fabric.common;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.parsers.NodeParser;
import me.wesley1808.servercore.common.services.platform.MinecraftPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class FabricMinecraftPlatform implements MinecraftPlatform {
    private final NodeParser parser = NodeParser.builder()
            .simplifiedTextFormat()
            .quickText()
            .build();

    @Override
    public Component parseText(MinecraftServer server, String input) {
        return this.parser.parseComponent(input, ParserContext.of());
    }
}
