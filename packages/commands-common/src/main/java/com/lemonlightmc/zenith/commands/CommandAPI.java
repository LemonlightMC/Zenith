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
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.context.CommandSourceMapper;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.CommandHandler;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionProvider;
import com.lemonlightmc.zenith.utils.ServerPlatform;

public abstract class CommandAPI<CONFIG extends CommandAPIConfig<CONFIG, S, CTX>, S, CMD extends AbstractCommand<CMD, S>, CTX extends CommandContext<S>> {

        protected final CONFIG config;
        protected final Map<String, CMD> commands = new ConcurrentHashMap<>();
        protected final CommandHandler<S, CTX> handler;

        public CommandAPI(final CONFIG config) {
                this.config = config;
                this.handler = new CommandHandler<>(config.contextFactory());
        }

        protected Map<String, CMD> commandMap() {
                return commands;
        }

        abstract ServerPlatform platform();

        public void shutdownPlatform() {
        }

        public CONFIG config() {
                return config;
        }

        public CommandAPI<CONFIG, S, CMD, CTX> configure(final Consumer<CONFIG> configurer) {
                if (configurer != null) {
                        configurer.accept(config());
                }
                return this;
        }

        abstract CTX execute(CTX context) throws Throwable;

        abstract CTX execute(
                        S source, CMD command,
                        String commandName, String... rawInput);

        abstract CTX execute(S sender, String commandName, String[] rawInput);

        abstract CTX execute(S sender, String commandName, String rawArgsOneLine);

        abstract CTX execute(S sender, String commandLine);

        abstract CompletableFuture<List<String>> tabComplete(S sender, String fullCommandLine);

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

        public static abstract class CommandAPIBuilder<API extends CommandAPI<CONFIG, S, ?, CTX>, CONFIG extends CommandAPIConfig<CONFIG, S, CTX>, CTX extends CommandContext<S>, B extends CommandAPIBuilder<API, CONFIG, CTX, B, S>, S>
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
                                final SuggestionProvider<S> defaultSuggestionProvider) {
                        config.defaultSuggestionProvider(defaultSuggestionProvider);
                        return self();
                }

                public SuggestionProvider<S> defaultSuggestionProvider() {
                        return config.defaultSuggestionProvider();
                }

                public CONFIG configBuilder() {
                        return config;
                }

                public abstract B self();

                public abstract API build();

        }
}
