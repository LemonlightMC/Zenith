package com.lemonlightmc.zenith.commands;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.additive.logger.GlobalLogger;
import com.lemonlightmc.zenith.additive.logger.LoggerAdapter;
import com.lemonlightmc.zenith.additive.version.Version;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig.CommandAPIConfigBuilder;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.context.CommandSourceMapper;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.RootCommand;

public class BukkitCommandAPI extends CommandAPI<CommandSender> {

    private final Plugin plugin;
    private final LoggerAdapter logger;
    private final Map<String, org.bukkit.command.Command> bukkitCommands = new HashMap<>();

    BukkitCommandAPI(
            final Plugin plugin,
            final CommandAPIConfig<CommandSender> config,
            final boolean rewriteUnknownCommandMessage) {
        super(config);
        this.plugin = plugin;
        this.logger = GlobalLogger.getLogger("commandapi");
    }

    public static BukkitCommandAPIBuilder builder(final Plugin plugin) {
        return new BukkitCommandAPIBuilder(plugin, null, null);
    }

    public static BukkitCommandAPIBuilder builder(final Plugin plugin, final Class<CommandSender> sourceClass,
            final CommandContextFactory<CommandSender> contextFactory) {
        return new BukkitCommandAPIBuilder(plugin, sourceClass, contextFactory);
    }

    public Plugin plugin() {
        return plugin;
    }

    public static class BukkitCommandAPIBuilder
            extends CommandAPIBuilder<BukkitCommandAPI, BukkitCommandAPIBuilder, CommandSender> {

        private final Plugin plugin;

        BukkitCommandAPIBuilder(final Plugin plugin, final Class<CommandSender> sourceClass,
                final CommandContextFactory<CommandSender> contextFactory) {
            super(
                    sourceClass != null ? sourceClass : CommandSender.class,
                    contextFactory != null ? contextFactory
                            : (cmd, label, sender) -> new BukkitCommandContext<>(cmd, label, sender));
            this.plugin = plugin;
        }

        @Override
        public BukkitCommandAPIBuilder self() {
            return this;
        }

        @Override
        public BukkitCommandAPI build() {
            return new BukkitCommandAPI(plugin, config.build(), true);
        }

    }
}
