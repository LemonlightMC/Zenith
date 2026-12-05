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

/**
 * Central command registration and execution API for a platform.
 *
 * <p>This class manages command registration, lookup, execution, and tab
 * completion while delegating platform-specific behavior to subclasses.
 *
 * @param <CONFIG> the configuration type used by this command API
 * @param <S> the platform sender/source type
 * @param <CMD> the command implementation type
 * @param <CTX> the command context type
 */
public abstract class CommandAPI<CONFIG extends CommandAPIConfig<CONFIG, S, CTX>, S, CMD extends AbstractCommand<CMD, S, CTX>, CTX extends CommandContext<S, CTX>> {

        protected final CONFIG config;
        protected final Map<String, CMD> commands = new ConcurrentHashMap<>();
        protected final CommandHandler<S, CTX> handler;
        protected final LoggerAdapter logger;

        /**
         * Creates a new command API with the given configuration.
         *
         * @param config the command API configuration
         */
        public CommandAPI(final CONFIG config) {
                this.config = config;
                this.handler = new CommandHandler<>(config.contextFactory(), config);
                this.logger = GlobalLogger.getLogger("commandapi");
        }

        /**
         * Returns the configuration backing this command API.
         *
         * @return the command API configuration
         */
        public CONFIG config() {
                return config;
        }

        /**
         * Returns the mutable command map keyed by name and alias.
         *
         * @return the command map
         */
        protected Map<String, CMD> commandMap() {
                return commands;
        }

        /**
         * Returns the command handler used for parsing and dispatch.
         *
         * @return the command handler
         */
        public CommandHandler<S, CTX> handler() {
                return handler;
        }

        /**
         * Returns the logger used by this command API.
         *
         * @return the logger adapter
         */
        public LoggerAdapter logger() {
                return logger;
        }

        /**
         * Returns the server platform this command API runs on.
         *
         * @return the server platform
         */
        abstract ServerPlatform platform();

        /**
         * Shuts down platform-specific command resources.
         */
        public void shutdownPlatform() {
        }

        /**
         * Applies configuration changes to this command API.
         *
         * @param configurer the configuration consumer
         * @return this command API
         */
        public CommandAPI<CONFIG, S, CMD, CTX> configure(final Consumer<CONFIG> configurer) {
                if (configurer != null) {
                        configurer.accept(config());
                }
                return this;
        }

        /**
         * Returns a registered command by name or alias.
         *
         * @param name the command name or alias
         * @return the registered command, or {@code null} if none is found
         */
        public CMD getCommand(final String name) {
                return name == null || name.isEmpty() ? null : commands.get(name);
        }

        /**
         * Returns a registered command by its namespaced key.
         *
         * @param key the command key
         * @return the registered command, or {@code null} if none is found
         */
        public CMD getCommand(final NamespacedKey key) {
                return key == null ? null : commands.get(key.toString());
        }

        /**
         * Registers a command with the underlying platform.
         *
         * @param command the command to register
         */
        protected abstract void registerCommand(CMD command);

        /**
         * Unregisters a command from the underlying platform.
         *
         * @param command the command to unregister
         */
        protected abstract void unregisterCommand(CMD command);

        /**
         * Prepares a command for registration and updates the command map.
         *
         * @param command the command to prepare
         * @return the resolved command keys, or {@code null} if already registered
         */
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

        /**
         * Instantiates and registers a command from its class.
         *
         * @param commandClass the command class to instantiate and register
         */
        public void registerCommand(final Class<CMD> commandClass) {
                if (commandClass == null) {
                        throw new IllegalArgumentException("Command class cannot be null");
                }
                registerCommand(instantiateCommand(commandClass));
        }

        /**
         * Prepares a command for unregistration and removes it from the command map.
         *
         * @param command the command to prepare
         * @return the resolved command keys, or {@code null} if not registered
         */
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

        /**
         * Unregisters a command by name or alias.
         *
         * @param name the command name or alias
         */
        public void unregisterCommand(final String name) {
                final CMD command = getCommand(name);
                if (command == null) {
                        return;
                }
                unregisterCommand(command);
        }

        /**
         * Unregisters a command by its namespaced key.
         *
         * @param key the command key
         */
        public void unregisterCommand(final NamespacedKey key) {
                final CMD command = getCommand(key);
                if (command == null) {
                        return;
                }
                unregisterCommand(command);
        }

        /**
         * Unregisters all registered commands.
         */
        public void unregisterAllCommands() {
                for (final CMD command : distinctCommands()) {
                        unregisterCommand(command);
                }
                commands.clear();
        }

        /**
         * Removes all map entries associated with the given command instance.
         *
         * @param command the command to remove
         */
        protected void removeFromCommandMap(final CMD command) {
                commands.entrySet().removeIf(entry -> entry.getValue() == command);
        }

        /**
         * Returns the distinct registered command instances.
         *
         * @return the distinct commands
         */
        protected Collection<CMD> distinctCommands() {
                return new java.util.LinkedHashSet<>(commands.values());
        }

        /**
         * Returns an unmodifiable view of registered commands.
         *
         * @return the registered commands
         */
        public Collection<? extends CMD> registeredCommands() {
                return Collections.unmodifiableCollection(commands.values());
        }

        /**
         * Checks whether a command name or alias is registered.
         *
         * @param name the command name or alias
         * @return {@code true} if registered; {@code false} otherwise
         */
        public boolean isRegistered(final String name) {
                return name == null || name.isEmpty() ? false : commands.containsKey(name);
        }

        /**
         * Checks whether a subcommand is registered under an owning command.
         *
         * @param owningCommand the owning command name
         * @param name the subcommand name
         * @return {@code true} if the subcommand is registered; {@code false} otherwise
         */
        public boolean isRegistered(final String owningCommand, final String name) {
                final CMD command = getCommand(owningCommand);
                return command != null && command.isSubcommand(name);
        }

        /**
         * Checks whether the given command instance is registered.
         *
         * @param command the command instance
         * @return {@code true} if registered; {@code false} otherwise
         */
        public boolean isRegistered(final CMD command) {
                return command != null && getCommand(command.name()) == command;
        }

        /**
         * Instantiates a command class using a no-arg or CommandAPI constructor.
         *
         * @param commandClass the command class to instantiate
         * @return the instantiated command
         */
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

        /**
         * Executes a command using an existing context and full argument input.
         *
         * @param context the command context
         * @param input the raw argument input (without command label)
         * @return the command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final CTX context, final String input) throws CommandException {
                if (context == null) {
                        throw new IllegalArgumentException("Command Context cannot be null");
                }
                handler.run(context, input);
                return context;
        }

        /**
         * Executes a command using an existing context and argument array.
         *
         * @param context the command context
         * @param args the command arguments
         * @return the command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final CTX context, final String[] args) throws CommandException {
                return execute(context, joinArgs(args));
        }

        /**
         * Executes a command resolved from the first argument.
         *
         * @param sender the command sender
         * @param args the raw argument array including the command label
         * @return the created command context
         * @throws CommandException if command execution fails
         */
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
                final String commandName = stripLeadingSlash(args[0]);
                final CMD command = getCommand(commandName);
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);
                execute(context, joinArgs(args, 1));
                return context;
        }

        /**
         * Executes a raw command input from a sender.
         *
         * @param sender the command sender
         * @param rawInput the raw command input (including command label)
         * @return the created command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final S sender, final String rawInput) throws CommandException {
                final String input = rawInput == null ? "" : rawInput.trim();
                if (input.isEmpty()) {
                        throw new IllegalArgumentException("Command cannot be resolved");
                }
                final int space = input.indexOf(' ');
                final String commandName = stripLeadingSlash(space < 0 ? input : input.substring(0, space));
                final String argsInput = space < 0 ? "" : input.substring(space + 1).trim();
                final CMD command = getCommand(commandName);
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);
                execute(context, argsInput);
                return context;
        }

        /**
         * Executes a raw command input for a specific command.
         *
         * @param sender the command sender
         * @param command the command to execute
         * @param input the raw argument input (without command label)
         * @return the created command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final S sender, final CMD command, final String input) throws CommandException {
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, command.name(), sender);
                execute(context, input);
                return context;
        }

        /**
         * Executes a raw command input for a command name.
         *
         * @param sender the command sender
         * @param commandName the command name or alias
         * @param input the raw argument input (without command label)
         * @return the created command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final S sender, final String commandName, final String input) throws CommandException {
                final CMD command = getCommand(commandName);
                if (command == null) {
                        throw new IllegalArgumentException("Command cannot be null");
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);
                execute(context, input);
                return context;
        }

        /**
         * Executes a command for a sender with explicit command, label, and arguments.
         *
         * @param sender the command sender
         * @param command the command to execute, or {@code null} to resolve by name
         * @param commandName the command label, or {@code null} to use the command name
         * @param args the raw argument array (without command label)
         * @return the created command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final S sender, CMD command, String commandName, final String[] args)
                        throws CommandException {
                return execute(sender, command, commandName, joinArgs(args));
        }

        /**
         * Executes a command for a sender with explicit command, label, and arguments.
         *
         * @param sender the command sender
         * @param command the command to execute, or {@code null} to resolve by name
         * @param commandName the command label, or {@code null} to use the command name
         * @param input the raw argument input (without command label)
         * @return the created command context
         * @throws CommandException if command execution fails
         */
        public CTX execute(final S sender, CMD command, String commandName, final String input)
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
                execute(context, input);
                return context;
        }

        /**
         * Returns tab-completion suggestions for a context and raw argument input.
         *
         * @param context the command context
         * @param input the raw argument input (without command label)
         * @return a future containing suggestion strings
         * @throws CommandException if tab completion fails
         */
        public CompletableFuture<List<String>> tabComplete(final CTX context, final String input)
                        throws CommandException {
                return CompletableFuture.completedFuture(handler.tabComplete(context, input));
        }

        /**
         * Returns tab-completion suggestions for a context and argument array.
         *
         * @param context the command context
         * @param args the command arguments
         * @return a future containing suggestion strings
         * @throws CommandException if tab completion fails
         */
        public CompletableFuture<List<String>> tabComplete(final CTX context, final String[] args)
                        throws CommandException {
                return CompletableFuture.completedFuture(handler.tabComplete(context, joinArgs(args)));
        }

        /**
         * Returns tab-completion suggestions for a sender and raw input.
         *
         * @param sender the command sender
         * @param rawInput the raw command input (including command label)
         * @return a future containing suggestion strings
         * @throws CommandException if tab completion fails
         */
        public CompletableFuture<List<String>> tabComplete(final S sender, final String rawInput)
                        throws CommandException {
                final String input = rawInput == null ? "" : rawInput.trim();
                if (input.isEmpty()) {
                        return CompletableFuture.completedFuture(List.of());
                }
                final int space = input.indexOf(' ');
                final String commandName = stripLeadingSlash(space < 0 ? input : input.substring(0, space));
                final String argsInput = space < 0 ? "" : input.substring(space + 1);
                final CMD command = getCommand(commandName);
                if (command == null) {
                        return CompletableFuture.completedFuture(List.of());
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);
                return CompletableFuture.completedFuture(handler.tabComplete(context, argsInput));
        }

        /**
         * Returns tab-completion suggestions for a sender and argument array.
         *
         * @param sender the command sender
         * @param args the command arguments including the command label
         * @return a future containing suggestion strings
         * @throws CommandException if tab completion fails
         */
        public CompletableFuture<List<String>> tabComplete(final S sender, final String[] args)
                        throws CommandException {
                if (args == null || args.length == 0) {
                        return CompletableFuture.completedFuture(List.of());
                }
                if (args.length == 1 && (args[0] == null || args[0].isEmpty())) {
                        return CompletableFuture.completedFuture(List.of());
                }
                final String commandName = stripLeadingSlash(args[0]);
                final CMD command = getCommand(commandName);
                if (command == null) {
                        return CompletableFuture.completedFuture(List.of());
                }
                final CTX context = handler.createCommandSource(command, commandName, sender);
                return CompletableFuture.completedFuture(handler.tabComplete(context, joinArgs(args, 1)));
        }

        private static String joinArgs(final String[] args) {
                return joinArgs(args, 0);
        }

        private static String joinArgs(final String[] args, final int start) {
                if (args == null || start >= args.length) {
                        return "";
                }
                if (start == 0 && args.length == 1) {
                        return args[0] == null ? "" : args[0];
                }
                final StringBuilder sb = new StringBuilder();
                for (int i = start; i < args.length; i++) {
                        if (i > start) {
                                sb.append(' ');
                        }
                        sb.append(args[i] == null ? "" : args[i]);
                }
                return sb.toString();
        }

        private static String stripLeadingSlash(final String value) {
                if (value == null) {
                        return "";
                }
                return value.startsWith("/") ? value.substring(1) : value;
        }

        /**
         * Base builder for creating command API instances.
         *
         * @param <API> the command API type
         * @param <CONFIG> the configuration type
         * @param <CTX> the command context type
         * @param <B> the concrete builder type
         * @param <S> the platform sender/source type
         */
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

                public <T extends S> B sourceMapper(final CommandSourceMapper<S, T> sourceMapper) {
                        config.sourceMapper(sourceMapper);
                        return self();
                }

                public <T extends S> CommandSourceMapper<S, T> sourceMapper() {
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

                public B applyConfig(final com.lemonlightmc.zenith.ZenithConfig.Commands commands) {
                        config.copyFrom(commands);
                        return self();
                }

                public B maxTabCompletions(final int maxTabCompletions) {
                        config.maxTabCompletions(maxTabCompletions);
                        return self();
                }

                public B requirementFailedMessage(final String message) {
                        config.requirementFailedMessage(message);
                        return self();
                }

                public B cooldownMessage(final String message) {
                        config.cooldownMessage(message);
                        return self();
                }

                public B delayMessage(final String message) {
                        config.delayMessage(message);
                        return self();
                }

                public B preProcessor(final com.lemonlightmc.zenith.commands.executors.CommandProcessor<S, CTX> processor) {
                        config.preProcessor(processor);
                        return self();
                }

                public B postProcessor(final com.lemonlightmc.zenith.commands.executors.CommandProcessor<S, CTX> processor) {
                        config.postProcessor(processor);
                        return self();
                }

                public abstract B self();

                public abstract API build();

        }

}
