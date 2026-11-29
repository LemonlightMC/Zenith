package com.lemonlightmc.zenith.commands;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import com.lemonlightmc.zenith.additive.interfaces.Builder;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig.CommandAPIConfigBuilder;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.context.CommandSourceMapper;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.RootCommand;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionProvider;

public abstract non-sealed class CommandAPI<S> implements CommandRegistrar<S> {

        private final CommandAPIConfig<S> config;

        public CommandAPI(final CommandAPIConfig<S> config) {
                this.config = config;
        }

        abstract Object getPlatform();

        public void shutdownPlatform() {
        }

        public CommandAPIConfig<S> config() {
                return config;
        }

        public CommandAPI<S> configure(final Consumer<CommandAPIConfig<S>> configurer) {
                if (configurer != null) {
                        configurer.accept(config());
                }
                return this;
        }

        abstract CommandContext<S> execute(CommandContext<S> context) throws Throwable;

        abstract CommandContext<S> execute(
                        S source, RootCommand<?, S> command,
                        String commandName, String... rawInput);

        abstract CommandContext<S> execute(S sender, String commandName, String[] rawInput);

        abstract CommandContext<S> execute(S sender, String commandName, String rawArgsOneLine);

        abstract CommandContext<S> execute(S sender, String commandLine);

        abstract CompletableFuture<List<String>> tabComplete(S sender, String fullCommandLine);

        public static abstract class CommandAPIBuilder<C extends CommandAPI<S>, B extends CommandAPIBuilder<C, B, S>, S>
                        implements Builder<C> {
                protected final CommandAPIConfigBuilder<S> config;

                public CommandAPIBuilder(final Class<S> sourceClass, final CommandContextFactory<S> contextFactory) {
                        this.config = new CommandAPIConfigBuilder<S>(sourceClass, contextFactory);
                }

                public B contextFactory(final CommandContextFactory<S> contextFactory) {
                        config.contextFactory(contextFactory);
                        return self();
                }

                public CommandContextFactory<S> contextFactory() {
                        return config.contextFactory();
                }

                public B sourceMapper(final CommandSourceMapper<S, ?> sourceMapper) {
                        config.sourceMapper(sourceMapper);
                        return self();
                }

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

                public CommandAPIConfigBuilder<S> configBuilder() {
                        return config;
                }

                public abstract B self();

                public abstract C build();

        }
}
