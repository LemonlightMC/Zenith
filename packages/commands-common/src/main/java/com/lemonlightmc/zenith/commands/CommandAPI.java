package com.lemonlightmc.zenith.commands;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import org.bukkit.NamespacedKey;

import com.lemonlightmc.zenith.additive.interfaces.Builder;
import com.lemonlightmc.zenith.additive.logger.GlobalLogger;
import com.lemonlightmc.zenith.additive.logger.LoggerAdapter;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.context.CommandSourceMapper;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.CommandHandler;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionProvider;
import com.lemonlightmc.zenith.utils.ServerPlatform;

public abstract class CommandAPI<CONFIG extends CommandAPIConfig<CONFIG, S, CTX>, S, CMD extends AbstractCommand<CMD, S, CTX>, CTX extends CommandContext<S, CTX>> {

        protected final CONFIG config;
        protected final Map<String, CMD> commands = new ConcurrentHashMap<>();
        protected final CommandHandler<S, CTX> handler;
        protected final LoggerAdapter logger;

        public CommandAPI(final CONFIG config) {
                this.config = config;
                this.handler = new CommandHandler<>(config.contextFactory());
                this.logger = GlobalLogger.getLogger("commandapi");
        }

        public CONFIG config() {
                return config;
        }

        protected Map<String, CMD> commandMap() {
                return commands;
        }

        public CommandHandler<S, CTX> handler() {
                return handler;
        }

        public LoggerAdapter logger() {
                return logger;
        }

        abstract ServerPlatform platform();

        public void shutdownPlatform() {
        }

        public CommandAPI<CONFIG, S, CMD, CTX> configure(final Consumer<CONFIG> configurer) {
                if (configurer != null) {
                        configurer.accept(config());
                }
                return this;
        }

        public CMD getCommand(final String name) {
                return name == null || name.isEmpty() ? null : commands.get(name);
        }

        public CMD getCommand(final NamespacedKey key) {
                return key == null ? null : commands.get(key.toString());
        }

        protected abstract void registerCommand(CMD command);

        protected abstract void unregisterCommand(CMD command);

        protected List<String> preregisterCommand(final CMD command) {
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                command.build();
                final String name = command.name();
                final CMD existing = commands.get(name);
                if (existing == command) {
                        return null;
                }
                if (existing != null) {
                        unregisterCommand(name);
                }
                final List<String> keys = command.resolveAliases(config.commandPrefix());
                for (final String alias : keys) {
                        commands.putIfAbsent(alias, command);
                }
                return keys;
        }

        public void registerCommand(final Class<CMD> commandClass) {
                if (commandClass == null) {
                        throw new IllegalArgumentException("Command class cannot be null");
                }
                registerCommand(instantiateCommand(commandClass));
        }

        protected List<String> preunregisterCommand(final CMD command) {
                if (command == null) {
                        return null;
                }
                if (commands.get(command.name()) != command) {
                        return null;
                }
                final List<String> keys = command.resolveAliases(config.commandPrefix());
                for (final String alias : keys) {
                        commands.remove(alias, command);
                }
                return keys;
        }

        public void unregisterCommand(final String name) {
                final CMD command = getCommand(name);
                if (command == null) {
                        return;
                }
                unregisterCommand(command);
        }

        public void unregisterCommand(final NamespacedKey key) {
                final CMD command = getCommand(key);
                if (command == null) {
                        return;
                }
                unregisterCommand(command);
        }

        public void unregisterAllCommands() {
                for (final CMD command : distinctCommands()) {
                        unregisterCommand(command);
                }
                commands.clear();
        }

        protected void removeFromCommandMap(final CMD command) {
                commands.entrySet().removeIf(entry -> entry.getValue() == command);
        }

        protected Collection<CMD> distinctCommands() {
                return new java.util.LinkedHashSet<>(commands.values());
        }

        public Collection<? extends CMD> registeredCommands() {
                return Collections.unmodifiableCollection(commands.values());
        }

        public boolean isRegistered(final String name) {
                return name == null || name.isEmpty() ? false : commands.containsKey(name);
        }

        public boolean isRegistered(final String owningCommand, final String name) {
                final CMD command = getCommand(owningCommand);
                return command != null && command.isSubcommand(name);
        }

        public boolean isRegistered(final CMD command) {
                return command != null && getCommand(command.name()) == command;
        }

        protected CMD instantiateCommand(final Class<CMD> commandClass) {
                if (!AbstractCommand.class.isAssignableFrom(commandClass)) {
                        throw new IllegalArgumentException(
                                        "Command class must extend AbstractCommand: " + commandClass.getName());
                }
                try {
                        final var constructor = commandClass.getDeclaredConstructor();
                        constructor.setAccessible(true);
                        return (CMD) constructor.newInstance();
                } catch (final NoSuchMethodException ignored) {
                        // Fall through to try CommandAPI-aware constructors.
                } catch (final ReflectiveOperationException e) {
                        throw new IllegalArgumentException(
                                        "Failed to instantiate command class " + commandClass.getName(), e);
                }

                try {
                        final var constructor = commandClass.getDeclaredConstructor(CommandAPI.class);
                        constructor.setAccessible(true);
                        return (CMD) constructor.newInstance(this);
                } catch (final NoSuchMethodException ignored) {
                        // Fall through to final error.
                } catch (final ReflectiveOperationException e) {
                        throw new IllegalArgumentException(
                                        "Failed to instantiate command class " + commandClass.getName(), e);
                }

                throw new IllegalArgumentException(
                                "Failed to instantiate command class " + commandClass.getName()
                                                + ". Ensure it has an accessible no-arg or CommandAPI constructor.");
        }

        public CTX execute(final CTX context, final String[] args) throws CommandException {
                if (context == null) {
                        throw new IllegalArgumentException("Command Context cannot be null");
                }
                handler.run(context, handler.prepareArgsStripped(args));
                return context;

        }

        public CTX execute(final S sender, final String[] args) throws CommandException {
                if (args == null) {
                        throw new IllegalArgumentException("Command cannot be resolved");
                }
                final int len = args.length;
                if (len == 0) {
                        throw new IllegalArgumentException("Command cannot be resolved");
                }
                if (len == 1 && (args[0] == null || args[0].isEmpty())) {
                        throw new IllegalArgumentException("Command cannot be resolved");
                }
                final String commandName = args[0].startsWith("/") ? args[0].substring(1) : args[0];
                final CMD command = getCommand(commandName);
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);

                final String[] newArgs = new String[len - 1];
                System.arraycopy(args, 1, newArgs, 0, len - 1);
                execute(context, newArgs);
                return context;
        }

        public CTX execute(final S sender, final String rawInput) throws CommandException {
                return execute(sender, handler.splitArgs(rawInput));
        }

        public CTX execute(final S sender, final CMD command, final String rawInput) throws CommandException {
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, command.name(), sender);
                execute(context, handler.splitArgs(rawInput));
                return context;
        }

        public CTX execute(final S sender, final String commandName, final String rawInput) throws CommandException {
                final CMD command = getCommand(commandName);
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);
                execute(context, handler.splitArgs(rawInput));
                return context;
        }

        public CTX execute(final S sender, final CMD command, final String commandName, final String rawInput)
                        throws CommandException {
                return execute(sender, command, commandName, handler.splitArgs(rawInput));
        }

        public CTX execute(final S sender, CMD command, String commandName, final String[] rawInput)
                        throws CommandException {
                if (command == null && (commandName == null || commandName.isEmpty())) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                if (command == null) {
                        command = getCommand(commandName);
                        if (command == null) {
                                throw new IllegalArgumentException("Command cannot be null");
                        }
                } else if (commandName == null || commandName.isEmpty()) {
                        commandName = command.name();
                }

                final CTX context = handler.createCommandSource(command, commandName, sender);
                execute(context, rawInput);
                return context;
        }

        public CompletableFuture<List<String>> tabComplete(final CTX context, final String rawInput)
                        throws CommandException {
                final String[] args = handler.prepareArgsStripped(handler.splitArgs(rawInput));
                return CompletableFuture.completedFuture(handler.tabComplete(context, args));
        }

        public CompletableFuture<List<String>> tabComplete(final CTX context, String[] args)
                        throws CommandException {
                args = handler.prepareArgsStripped(args);
                return CompletableFuture.completedFuture(handler.tabComplete(context, args));
        }

        public CompletableFuture<List<String>> tabComplete(final S sender, final String rawInput)
                        throws CommandException {
                return tabComplete(sender, handler.splitArgs(rawInput));
        }

        public CompletableFuture<List<String>> tabComplete(final S sender, String[] args)
                        throws CommandException {
                if (args == null) {
                        return CompletableFuture.completedFuture(List.of());
                }
                if (args.length == 0) {
                        return CompletableFuture.completedFuture(List.of());
                }
                if (args.length == 1 && (args[0] == null || args[0].isEmpty())) {
                        return CompletableFuture.completedFuture(List.of());
                }
                final String commandName = args[0].startsWith("/") ? args[0].substring(1) : args[0];
                final CMD command = getCommand(commandName);
                if (command == null) {
                        return CompletableFuture.completedFuture(List.of());
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);

                final String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return CompletableFuture.completedFuture(handler.tabComplete(context, args));
        }

        public static abstract class CommandAPIBuilder<API extends CommandAPI<CONFIG, S, ?, CTX>, CONFIG extends CommandAPIConfig<CONFIG, S, CTX>, CTX extends CommandContext<S, CTX>, B extends CommandAPIBuilder<API, CONFIG, CTX, B, S>, S>
                        implements Builder<API> {
                protected final CONFIG config;

                public CommandAPIBuilder(final CONFIG config) {
                        this.config = config;
                }

                public B contextFactory(final CommandContextFactory<S, CTX> contextFactory) {
                        config.contextFactory(contextFactory);
                        return self();
                }

                public CommandContextFactory<S, CTX> contextFactory() {
                        return config.contextFactory();
                }

                public B sourceMapper(final CommandSourceMapper<S, ?> sourceMapper) {
                        config.sourceMapper(sourceMapper);
                        return self();
                }

                @SuppressWarnings("unchecked")
                public CommandSourceMapper<S, ?> sourceMapper() {
                        return config.sourceMapper();
                }

                public B commandPrefix(final String commandPrefix) {
                        config.commandPrefix(commandPrefix);
                        return self();
                }

                public String commandPrefix() {
                        return config.commandPrefix();
                }

                public B unhandledExceptionMessage(final String message) {
                        config.unhandledExceptionMessage(message);
                        return self();
                }

                public String unhandledExceptionMessage() {
                        return config.unhandledExceptionMessage();
                }

                public B optionalParameterSuggestionOverlap(final boolean enabled) {
                        config.optionalParameterSuggestionOverlap(enabled);
                        return self();
                }

                public boolean optionalParameterSuggestionOverlappingEnabled() {
                        return config.optionalParameterSuggestionOverlappingEnabled();
                }

                public B defaultSuggestionProvider(
                                final SuggestionProvider<S, CTX> defaultSuggestionProvider) {
                        config.defaultSuggestionProvider(defaultSuggestionProvider);
                        return self();
                }

                public SuggestionProvider<S, CTX> defaultSuggestionProvider() {
                        return config.defaultSuggestionProvider();
                }

                public CONFIG configBuilder() {
                        return config;
                }

                public abstract B self();

                public abstract API build();

        }

}
