package com.lemonlightmc.zenith.commands;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.NamespacedKey;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.SimplePluginManager;

import com.lemonlightmc.zenith.additive.logger.GlobalLogger;
import com.lemonlightmc.zenith.commands.context.BukkitCommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.BukkitCommandContext;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.executors.InternalExecutor;
import com.lemonlightmc.zenith.messages.MessageFormatter;
import com.lemonlightmc.zenith.scheduler.GlobalScheduler;
import com.lemonlightmc.zenith.utils.ServerPlatform;

/**
 * Bukkit-specific command API implementation for registering and executing commands.
 */
public class BukkitCommandAPI
        extends
        CommandAPI<BukkitCommandAPIConfig<CommandSender>, CommandSender, Command<CommandSender>, BukkitCommandContext<CommandSender>> {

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
            final BukkitCommandAPIConfig<CommandSender> config,
            final boolean rewriteUnknownCommandMessage) {
        super(config);
        this.plugin = plugin;
    }

    public static BukkitCommandAPIBuilder builder(final Plugin plugin) {
        return new BukkitCommandAPIBuilder(plugin, null, null);
    }

    public static BukkitCommandAPIBuilder builder(final Plugin plugin, final Class<CommandSender> sourceClass,
            final CommandContextFactory<CommandSender, BukkitCommandContext<CommandSender>> contextFactory) {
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
            CommandAPIBuilder<BukkitCommandAPI, BukkitCommandAPIConfig<CommandSender>, BukkitCommandContext<CommandSender>, BukkitCommandAPIBuilder, CommandSender> {

        private final Plugin plugin;

        BukkitCommandAPIBuilder(final Plugin plugin, final Class<CommandSender> sourceClass,
                final CommandContextFactory<CommandSender, BukkitCommandContext<CommandSender>> contextFactory) {
            super(new BukkitCommandAPIConfig<CommandSender>(sourceClass, contextFactory));
            this.plugin = plugin;
        }

        @Override
        public BukkitCommandAPIBuilder self() {
            return this;
        }

        public BukkitCommandAPIBuilder defaultCost(final double defaultCost) {
            config.defaultCost(defaultCost);
            return self();
        }

        public BukkitCommandAPIBuilder insufficientFundsMessage(final String message) {
            config.insufficientFundsMessage(message);
            return self();
        }

        @Override
        public BukkitCommandAPI build() {
            return new BukkitCommandAPI(plugin, config, true);
        }

    }

    public static CommandMap getBukkitCommandMap() {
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
    public static Map<String, org.bukkit.command.Command> getBukkitKnownCommandMap() {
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
    public void registerCommand(final Command<CommandSender> command) {
        final List<String> keys = preregisterCommand(command);
        if (keys == null) {
            return;
        }
        final InternalExecutor<CommandSender> executor = new InternalExecutor<CommandSender>(command, this, false);
        if (!getBukkitCommandMap().register(executor.getLabel(), command.namespace(), executor)) {
            logger.warn("Command '" + command.name() + "' could not be registered with Bukkit command map.");
        }
    }

    @Override
    public void unregisterCommand(final Command<CommandSender> command) {
        final List<String> keys = preunregisterCommand(command);
        if (keys == null) {
            return;
        }
        final CommandMap commandMap = getBukkitCommandMap();
        final Map<String, org.bukkit.command.Command> known = getBukkitKnownCommandMap();

        org.bukkit.command.Command bukkitCommand = known.get(command.key().toString());
        if (bukkitCommand == null) {
            bukkitCommand = commandMap.getCommand(command.key().toString());
        }
        if (bukkitCommand != null) {
            bukkitCommand.unregister(commandMap);
        }
        for (final String key : keys) {
            known.remove(key);
        }
    }

    public void unregisterAllCommands(final String namespace) {
        if (namespace == null || namespace.isBlank()) {
            unregisterAllCommands();
            return;
        }
        final String prefix = namespace.toLowerCase(java.util.Locale.ROOT) + ":";
        for (final Command<CommandSender> command : distinctCommands()) {
            final String cmdNamespace = command.namespace();
            if (cmdNamespace != null && cmdNamespace.equalsIgnoreCase(namespace)) {
                unregisterCommand(command);
            }
        }
        final Map<String, org.bukkit.command.Command> known = getBukkitKnownCommandMap();
        known.entrySet().removeIf(entry -> entry.getKey() != null
                && entry.getKey().toLowerCase(java.util.Locale.ROOT).startsWith(prefix));
    }

    public void unregisterAll(final String namespace) {
        unregisterAllCommands(namespace);
    }

    public org.bukkit.command.Command getBukkitCommand(final String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return getBukkitCommandMap().getCommand(key);
    }

    public org.bukkit.command.Command getBukkitCommand(final NamespacedKey key) {
        return key == null ? null : getBukkitCommand(key.toString());
    }

    public boolean registerCommand(final org.bukkit.command.Command command) {
        return registerBukkitCommand(command);
    }

    public boolean registerCommand(final org.bukkit.command.Command command, final String namespace) {
        return registerBukkitCommand(command, namespace);
    }

    public boolean registerBukkitCommand(final org.bukkit.command.Command command) {
        return registerBukkitCommand(command, config().commandPrefix());
    }

    public boolean registerBukkitCommand(final org.bukkit.command.Command command, String namespace) {
        try {
            if (command == null) {
                throw new IllegalArgumentException("Command cannot be null");
            }
            if (command.getLabel() == null || command.getLabel().isBlank()) {
                throw new IllegalArgumentException("Command label cannot be null or empty");
            }
            namespace = namespace == null || namespace.isBlank() ? config().commandPrefix() : namespace;
            if (namespace == null || namespace.isBlank()) {
                namespace = plugin.getName().toLowerCase(java.util.Locale.ROOT);
            }
            return getBukkitCommandMap().register(command.getLabel(), namespace, command);
        } catch (final Exception e) {
            logger.warn("Failed to register Bukkit command: " + (command == null ? "null" : command.getName()));
            e.printStackTrace();
            return false;
        }
    }

    public boolean unregisterBukkitCommand(final org.bukkit.command.Command command) {
        return unregisterBukkitCommand(command, config().commandPrefix());
    }

    public boolean unregisterBukkitCommand(final org.bukkit.command.Command command, String namespace) {
        if (command == null) {
            return true;
        }
        try {
            namespace = namespace == null || namespace.isBlank() ? config().commandPrefix() : namespace;
            final CommandMap commandMap = getBukkitCommandMap();
            final Map<String, org.bukkit.command.Command> known = getBukkitKnownCommandMap();
            final boolean result = command.unregister(commandMap);
            known.remove(command.getLabel());
            known.remove(command.getName());
            if (namespace != null && !namespace.isBlank()) {
                known.remove(namespace.toLowerCase(java.util.Locale.ROOT) + ":" + command.getLabel());
                known.remove(namespace.toLowerCase(java.util.Locale.ROOT) + ":" + command.getName());
            }
            for (final String alias : command.getAliases()) {
                known.remove(alias);
                if (namespace != null && !namespace.isBlank()) {
                    known.remove(namespace.toLowerCase(java.util.Locale.ROOT) + ":" + alias);
                }
            }
            return result;
        } catch (final Exception e) {
            logger.warn("Failed to unregister Bukkit command: " + command.getName());
            e.printStackTrace();
            return false;
        }
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final BukkitCommandContext<CommandSender> context, final String[] args) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(context, args));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final CommandSender sender, final String[] args) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(sender, args));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final CommandSender sender, final String rawInput) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(sender, rawInput));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final CommandSender sender, final Command<CommandSender> command, final String rawInput) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(sender, command, rawInput));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final CommandSender sender, final String commandName, final String rawInput) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(sender, commandName, rawInput));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final CommandSender sender, final Command<CommandSender> command, final String commandName,
            final String rawInput) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(sender, command, commandName, rawInput));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    public CompletableFuture<BukkitCommandContext<CommandSender>> executeAsync(
            final CommandSender sender, final Command<CommandSender> command, final String commandName,
            final String[] rawInput) {
        final CompletableFuture<BukkitCommandContext<CommandSender>> future = new CompletableFuture<>();
        GlobalScheduler.runAsync(() -> {
            try {
                future.complete(execute(sender, command, commandName, rawInput));
            } catch (final Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }

    /**
     * Dispatches a command by label using Bukkit's command execution flow.
     *
     * @param sender the command sender, or {@code null} to use the console sender
     * @param label  the command label to execute
     * @param args   the full argument array, including the label at index {@code 0}
     * @return {@code true} if the command executed successfully; {@code false} if
     *         no command was found
     * @throws CommandException if command execution fails
     */
    public boolean dispatchBukkit(final CommandSender sender, final String label, final String[] args) {
        final org.bukkit.command.Command target = getBukkitCommand(label);
        if (target == null) {
            return false;
        }

        try {
            return target.execute(sender == null ? Bukkit.getConsoleSender() : sender, label,
                    Arrays.copyOfRange(args, 1, args.length));
        } catch (final CommandException ex) {
            throw ex;
        } catch (final Throwable ex) {
            throw new CommandException("Unhandled exception executing '" + label + "' in " + target, ex);
        }
    }

    public boolean dispatchBukkit(final String command, final String[] args) {
        return dispatchBukkit(Bukkit.getConsoleSender(), command, args);
    }

    public boolean dispatchBukkit(final CommandSender sender, final String commandLine) {
        final String[] args = commandLine.split(" ");
        if (args.length == 0) {
            return false;
        }
        return dispatchBukkit(sender, args[0], args);
    }

    public boolean dispatchBukkit(final String commandLine) {
        return dispatchBukkit(Bukkit.getConsoleSender(), commandLine);
    }

    public void dispatchBukkitAsync(final CommandSender sender, final String label, final String[] args) {
        GlobalScheduler.runAsync(() -> {
            dispatchBukkit(sender, label, args);
        });
    }

    public void dispatchBukkitAsync(final String label, final String[] args) {
        GlobalScheduler.runAsync(() -> {
            dispatchBukkit(Bukkit.getConsoleSender(), label, args);
        });
    }

    public void dispatchBukkitAsync(final CommandSender sender, final String commandLine) {
        GlobalScheduler.runAsync(() -> {
            dispatchBukkit(sender, commandLine);
        });
    }

    public void dispatchBukkitAsync(final String commandLine) {
        GlobalScheduler.runAsync(() -> {
            dispatchBukkit(Bukkit.getConsoleSender(), commandLine);
        });
    }

    public static void broadcastCommandMessage(final CommandSender source, final String message,
            final boolean sendToSource) {
        final String colored = MessageFormatter.format("&7&o[" + source.getName() + ": " + message + "&7&o]");

        if (source instanceof final BlockCommandSender blockSender) {
            if (Boolean.FALSE
                    .equals(blockSender.getBlock().getWorld().getGameRuleValue(GameRule.COMMAND_BLOCK_OUTPUT))) {
                GlobalLogger.info(colored);
                return;
            }
        } else if (source instanceof final CommandMinecart cartSender) {
            if (Boolean.FALSE.equals(cartSender.getWorld().getGameRuleValue(GameRule.COMMAND_BLOCK_OUTPUT))) {
                GlobalLogger.info(colored);
                return;
            }
        }

        if (sendToSource && !(source instanceof ConsoleCommandSender)) {
            source.sendMessage(colored);
        }
        for (final Permissible user : Bukkit.getPluginManager().getPermissionSubscriptions("bukkit.broadcast.admin")) {
            if (user instanceof final CommandSender target && user.hasPermission("bukkit.broadcast.admin")) {
                if (target != source || target instanceof ConsoleCommandSender) {
                    target.sendMessage(colored);
                }
            }
        }
    }
}
