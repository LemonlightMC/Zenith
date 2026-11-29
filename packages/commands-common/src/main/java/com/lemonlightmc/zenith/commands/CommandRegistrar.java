package com.lemonlightmc.zenith.commands;

import java.util.Collection;

import com.lemonlightmc.zenith.commands.executors.RootCommand;

public sealed interface CommandRegistrar<S> permits CommandAPI {

    void registerSimpleCommand(RootCommand<?, S> command);

    @SuppressWarnings("all")
    default void registerCommands(RootCommand<?, S>... commands) {
        for (final var command : commands) {
            this.registerSimpleCommand(command);
        }
    }

    void registerCommand(Class<?> command);

    default void registerCommands(Class<?>... commands) {
        for (final Class<?> command : commands) {
            this.registerCommand(command);
        }
    }

    void registerCommand(Object commandInstance);

    default void registerCommands(Object... commandInstances) {
        for (Object obj : commandInstances) {
            registerCommand(obj);
        }
    }

    void unregisterCommand(String name);

    void unregisterAllCommands();

    RootCommand<?, S> getCommand(final String name);

    RootCommand<?, S> getSubCommand(final String owningCommand, final String name);

    Collection<? extends RootCommand<?, S>> getRegisteredCommands();

    boolean isRegistered(final String name);

    boolean isRegistered(final String owningCommand, final String name);

    boolean isRegistered(final RootCommand<?, S> command);
}