package com.lemonlightmc.zenith.commands;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.SimplePluginManager;

import com.lemonlightmc.zenith.commands.context.BukkitCommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.BukkitCommandContext;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.executors.InternalExecutor;
import com.lemonlightmc.zenith.utils.ServerPlatform;

public class BukkitCommandAPI
        extends CommandAPI<BukkitCommandAPIConfig, CommandSender, Command, BukkitCommandContext> {

    private static final Field COMMAND_MAP_FIELD;
    private static final Field KNOWN_COMMANDS_FIELD;

    static {
        try {
            COMMAND_MAP_FIELD = SimplePluginManager.class.getDeclaredField("commandMap");
            COMMAND_MAP_FIELD.setAccessible(true);
        } catch (final NoSuchFieldException | InaccessibleObjectException e) {
            throw new RuntimeException(e);
        }

        Field knownCommands = null;
        try {
            knownCommands = SimpleCommandMap.class.getDeclaredField("knownCommands");
            knownCommands.setAccessible(true);
        } catch (final NoSuchFieldException | InaccessibleObjectException ignored) {
            // Fallback: resolve lazily from the concrete command map instance.
        }
        KNOWN_COMMANDS_FIELD = knownCommands;
    }

    private final Plugin plugin;

    BukkitCommandAPI(
            final Plugin plugin,
            final BukkitCommandAPIConfig config,
            final boolean rewriteUnknownCommandMessage) {
        super(config);
        this.plugin = plugin;
    }

    public static BukkitCommandAPIBuilder builder(final Plugin plugin) {
        return new BukkitCommandAPIBuilder(plugin, null, null);
    }

    public static BukkitCommandAPIBuilder builder(final Plugin plugin, final Class<CommandSender> sourceClass,
            final CommandContextFactory<CommandSender, BukkitCommandContext> contextFactory) {
        return new BukkitCommandAPIBuilder(plugin, sourceClass, contextFactory);
    }

    public Plugin plugin() {
        return plugin;
    }

    @Override
    public ServerPlatform platform() {
        return ServerPlatform.BUKKIT;
    }

    public static class BukkitCommandAPIBuilder
            extends
            CommandAPIBuilder<BukkitCommandAPI, BukkitCommandAPIConfig, BukkitCommandContext, BukkitCommandAPIBuilder, CommandSender> {

        private final Plugin plugin;

        BukkitCommandAPIBuilder(final Plugin plugin, final Class<CommandSender> sourceClass,
                final CommandContextFactory<CommandSender, BukkitCommandContext> contextFactory) {
            super(new BukkitCommandAPIConfig(sourceClass, contextFactory));
            this.plugin = plugin;
        }

        @Override
        public BukkitCommandAPIBuilder self() {
            return this;
        }

        @Override
        public BukkitCommandAPI build() {
            return new BukkitCommandAPI(plugin, config, true);
        }

    }

    private CommandMap getBukkitCommandMap() {
        try {
            final Object obj = COMMAND_MAP_FIELD.get(Bukkit.getServer().getPluginManager());
            if (!(obj instanceof final CommandMap map)) {
                throw new IllegalStateException("CommandMap is not available");
            }
            return map;
        } catch (final Exception e) {
            throw new IllegalStateException("Failed to retrieve CommandMap", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, org.bukkit.command.Command> getKnownCommandMap() {
        final CommandMap map = getBukkitCommandMap();
        try {
            Field field = KNOWN_COMMANDS_FIELD;
            if (field == null) {
                field = map.getClass().getDeclaredField("knownCommands");
                field.setAccessible(true);
            }
            final Object obj = field.get(map);
            if (!(obj instanceof final Map<?, ?> raw)) {
                throw new IllegalStateException("knownCommands is not available");
            }
            return (Map<String, org.bukkit.command.Command>) raw;
        } catch (final Exception e) {
            throw new IllegalStateException("Failed to retrieve knownCommands map", e);
        }
    }

    @Override
    public void registerCommand(final Command command) {
        final List<String> keys = preregisterCommand(command);
        if (keys == null) {
            return;
        }
        final InternalExecutor executor = new InternalExecutor(command, this, false);
        if (!getBukkitCommandMap().register(executor.getLabel(), command.namespace(), executor)) {
            logger.warn("Command '" + command.name() + "' could not be registered with Bukkit command map.");
        }
    }

    @Override
    public void unregisterCommand(final Command command) {
        final List<String> keys = preregisterCommand(command);
        if (keys == null) {
            return;
        }
        final CommandMap commandMap = getBukkitCommandMap();
        final Map<String, org.bukkit.command.Command> known = getKnownCommandMap();

        org.bukkit.command.Command bukkitCommand = known.get(command.key().toString());
        if (bukkitCommand == null) {
            bukkitCommand = commandMap.getCommand(command.key().toString());
        }
        if (bukkitCommand instanceof final InternalExecutor executor && executor.getCommand() == command) {
            bukkitCommand.unregister(commandMap);
        } else if (bukkitCommand != null) {
            bukkitCommand.unregister(commandMap);
        }
        for (final String key : keys) {
            known.remove(key);
        }
    }
}
