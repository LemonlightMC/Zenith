package com.lemonlightmc.zenith.commands.context;

import java.util.List;

import com.lemonlightmc.zenith.additive.interfaces.Builder;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionProvider;

public class CommandAPIConfig<S> {

    private final Class<S> sourceClass;
    @SuppressWarnings({ "rawtypes" })
    private CommandSourceMapper sourceMapper = CommandSourceMapper.identity();
    private CommandContextFactory<S> contextFactory;
    private SuggestionProvider<S> defaultSuggestionProvider = (info) -> List.of();

    private String commandPrefix;
    private String unhandledExceptionMessage = "An internal error occurred while executing this command.";
    private boolean optionalParameterSuggestionOverlap;

    CommandAPIConfig(final Class<S> sourceClass, final CommandContextFactory<S> contextFactory) {
        this.sourceClass = sourceClass;
        this.contextFactory = contextFactory;
    }

    public static <S> CommandAPIConfigBuilder<S> builder(final Class<S> sourceClass,
            final CommandContextFactory<S> contextFactory) {
        return new CommandAPIConfigBuilder<>(sourceClass, contextFactory);
    }

    public Class<S> sourceClass() {
        return sourceClass;
    }

    @SuppressWarnings("rawtypes")

    public CommandSourceMapper sourceMapper() {
        return sourceMapper;
    }

    @SuppressWarnings("rawtypes")

    public void sourceMapper(final CommandSourceMapper mapper) {
        this.sourceMapper = mapper;
    }

    public String commandPrefix() {
        return commandPrefix;
    }

    public void commandPrefix(final String cmdPrefix) {
        if (cmdPrefix == null || cmdPrefix.isEmpty()) {
            throw new IllegalArgumentException("Command prefix cannot be null");
        }
        this.commandPrefix = cmdPrefix;
    }

    public boolean optionalParameterSuggestionOverlappingEnabled() {
        return optionalParameterSuggestionOverlap;
    }

    public void optionalParameterSuggestionOverlap(final boolean enabled) {
        this.optionalParameterSuggestionOverlap = enabled;
    }

    public CommandContextFactory<S> contextFactory() {
        return contextFactory;
    }

    public void contextFactory(final CommandContextFactory<S> contextFactory) {
        if (contextFactory == null) {
            throw new IllegalArgumentException("Context factory cannot be null");
        }
        this.contextFactory = contextFactory;
    }

    public SuggestionProvider<S> defaultSuggestionResolver() {
        return defaultSuggestionProvider;
    }

    public void defaultSuggestionProvider(final SuggestionProvider<S> defaultSuggestionProvider) {
        this.defaultSuggestionProvider = defaultSuggestionProvider;
    }

    public String unhandledExceptionMessage() {
        return unhandledExceptionMessage;
    }

    public void unhandledExceptionMessage(final String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        this.unhandledExceptionMessage = message;
    }

    public static class CommandAPIConfigBuilder<S> implements Builder<CommandAPIConfig<S>> {

        private final Class<S> sourceClass;
        private CommandSourceMapper<S, ?> sourceMapper;
        private CommandContextFactory<S> contextFactory;
        private String commandPrefix;
        private boolean optionalParameterSuggestionOverlap;
        private SuggestionProvider<S> defaultSuggestionProvider;
        private String unhandledExceptionMessage;

        public CommandAPIConfigBuilder(final Class<S> sourceClass, final CommandContextFactory<S> contextFactory) {
            this.sourceClass = sourceClass;
            this.contextFactory = contextFactory;
        }

        public Class<S> sourceClass() {
            return sourceClass;
        }

        public CommandContextFactory<S> contextFactory() {
            return contextFactory;
        }

        public void contextFactory(final CommandContextFactory<S> contextFactory) {
            this.contextFactory = contextFactory;
        }

        public CommandAPIConfigBuilder<S> sourceMapper(final CommandSourceMapper<S, ?> sourceMapper) {
            this.sourceMapper = sourceMapper;
            return this;
        }

        public CommandSourceMapper<S, ?> sourceMapper() {
            return sourceMapper;
        }

        public CommandAPIConfigBuilder<S> commandPrefix(final String commandPrefix) {
            this.commandPrefix = commandPrefix;
            return this;
        }

        public String commandPrefix() {
            return commandPrefix;
        }

        public CommandAPIConfigBuilder<S> optionalParameterSuggestionOverlap(final boolean enabled) {
            this.optionalParameterSuggestionOverlap = enabled;
            return this;
        }

        public boolean optionalParameterSuggestionOverlappingEnabled() {
            return optionalParameterSuggestionOverlap;
        }

        public CommandAPIConfigBuilder<S> unhandledExceptionMessage(final String message) {
            this.unhandledExceptionMessage = message;
            return this;
        }

        public String unhandledExceptionMessage() {
            return unhandledExceptionMessage;
        }

        public CommandAPIConfigBuilder<S> defaultSuggestionProvider(
                final SuggestionProvider<S> defaultSuggestionProvider) {
            this.defaultSuggestionProvider = defaultSuggestionProvider;
            return this;
        }

        public SuggestionProvider<S> defaultSuggestionProvider() {
            return defaultSuggestionProvider;
        }

        @Override
        public CommandAPIConfig<S> build() {
            final CommandAPIConfig<S> config = new CommandAPIConfig<S>(sourceClass, contextFactory);
            config.optionalParameterSuggestionOverlap(optionalParameterSuggestionOverlap);
            if (sourceMapper != null) {
                config.sourceMapper(sourceMapper);
            }
            if (commandPrefix != null) {
                config.commandPrefix(commandPrefix);
            }
            if (unhandledExceptionMessage != null) {
                config.unhandledExceptionMessage(unhandledExceptionMessage);
            }
            if (defaultSuggestionProvider != null) {
                config.defaultSuggestionProvider(defaultSuggestionProvider);
            }
            return config;
        }

    }
}
