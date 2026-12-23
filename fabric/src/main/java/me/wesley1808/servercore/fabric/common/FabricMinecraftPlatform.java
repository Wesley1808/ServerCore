package me.wesley1808.servercore.fabric.common;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.parsers.NodeParser;
import me.wesley1808.servercore.common.services.PermNode;
import me.wesley1808.servercore.common.services.platform.MinecraftPlatform;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.function.Predicate;

public class FabricMinecraftPlatform implements MinecraftPlatform {
    private final NodeParser parser = NodeParser.builder()
            .simplifiedTextFormat()
            .quickText()
            .build();

    @Override
    public Component parseText(MinecraftServer server, String input) {
        return this.parser.parseComponent(input, ParserContext.of());
    }

    @Override
    public Predicate<CommandSourceStack> require(PermNode node) {
        return PermissionPredicates.require(node.id(), node.fallback());
    }
}
