package com.lemonlightmc.zenith.commands.context;

import java.time.Duration;
import java.util.List;

import com.lemonlightmc.zenith.additive.time.PolyTimeUnit;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionProvider;

public abstract class CommandAPIConfig<C extends CommandAPIConfig<C, S, CTX>, S, CTX extends CommandContext<S, CTX>> {

    private final Class<S> sourceClass;
    private CommandSourceMapper<S, ?> sourceMapper = CommandSourceMapper.identity();
    private CommandContextFactory<S, CTX> contextFactory;
    private SuggestionProvider<S, CTX> defaultSuggestionProvider = (info) -> List.of();

    private String commandPrefix;
    private String unhandledExceptionMessage = "An internal error occurred while executing this command.";
    private boolean optionalParameterSuggestionOverlap;
    private Duration defaultCooldown = Duration.ofSeconds(1);
    private Duration defaultDelay = null;

    protected CommandAPIConfig(final Class<S> sourceClass, final CommandContextFactory<S, CTX> contextFactory) {
        this.sourceClass = sourceClass;
        this.contextFactory = contextFactory;
    }

    public abstract C self();

    public Class<S> sourceClass() {
        return sourceClass;
    }

    @SuppressWarnings("unchecked")
    public <T extends S> CommandSourceMapper<S, T> sourceMapper() {
        return (CommandSourceMapper<S, T>) sourceMapper;
    }

    public <T extends S> C sourceMapper(final CommandSourceMapper<S, T> mapper) {
        this.sourceMapper = mapper;
        return self();
    }

    public String commandPrefix() {
        return commandPrefix;
    }

    public C commandPrefix(final String cmdPrefix) {
        if (cmdPrefix == null || cmdPrefix.isEmpty()) {
            throw new IllegalArgumentException("Command prefix cannot be null");
        }
        this.commandPrefix = cmdPrefix;
        return self();
    }

    public boolean optionalParameterSuggestionOverlappingEnabled() {
        return optionalParameterSuggestionOverlap;
    }

    public C optionalParameterSuggestionOverlap(final boolean enabled) {
        this.optionalParameterSuggestionOverlap = enabled;
        return self();
    }

    public CommandContextFactory<S, CTX> contextFactory() {
        return contextFactory;
    }

    public C contextFactory(final CommandContextFactory<S, CTX> contextFactory) {
        if (contextFactory == null) {
            throw new IllegalArgumentException("Context factory cannot be null");
        }
        this.contextFactory = contextFactory;
        return self();
    }

    public SuggestionProvider<S, CTX> defaultSuggestionProvider() {
        return defaultSuggestionProvider;
    }

    public C defaultSuggestionProvider(final SuggestionProvider<S, CTX> defaultSuggestionProvider) {
        this.defaultSuggestionProvider = defaultSuggestionProvider;
        return self();
    }

    public String unhandledExceptionMessage() {
        return unhandledExceptionMessage;
    }

    public C unhandledExceptionMessage(final String message) {
        if (message == null || message.isEmpty()) {
            return self();
        }
        this.unhandledExceptionMessage = message;
        return self();
    }

    public Duration defaultCooldown() {
        return defaultCooldown;
    }

    public C defaultCooldown(final long cooldown) {
        this.defaultCooldown = Duration.ofMillis(Math.max(cooldown, 0));
        return self();
    }

    public C defaultCooldown(final long cooldown, final PolyTimeUnit unit) {
        this.defaultCooldown = Duration.ofMillis(unit.toMillis(Math.max(cooldown, 0)));
        return self();
    }

    public Duration defaultDelay() {
        return defaultDelay;
    }

    public C defaultDelay(final long delay) {
        this.defaultDelay = Duration.ofMillis(Math.max(delay, -1));
        return self();
    }

    public C defaultDelay(final long delay, final PolyTimeUnit unit) {
        this.defaultDelay = Duration.ofMillis(unit.toMillis(Math.max(delay, -1)));
        return self();
    }
}
