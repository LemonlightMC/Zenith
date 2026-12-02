package com.lemonlightmc.zenith.commands.context;

import java.time.Duration;
import java.util.List;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import com.lemonlightmc.zenith.additive.time.PolyTimeUnit;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.CommandProcessor;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionProvider;

/**
 * Base configuration for a command API implementation.
 *
 * @param <C> the concrete configuration type
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
@ConfigSerializable
public abstract class CommandAPIConfig<C extends CommandAPIConfig<C, S, CTX>, S, CTX extends CommandContext<S, CTX>> {

    private Class<S> sourceClass;
    private CommandSourceMapper<S, ?> sourceMapper = CommandSourceMapper.identity();
    private CommandContextFactory<S, CTX> contextFactory;
    private SuggestionProvider<S, CTX> defaultSuggestionProvider = (info) -> List.of();

    @Setting("command-prefix")
    @Comment("Default command prefix/namespace for commands")
    private String commandPrefix;

    @Setting("unhandled-exception-message")
    @Comment("Message sent when a command throws an unhandled exception")
    private String unhandledExceptionMessage = "An internal error occurred while executing this command.";

    @Setting("optional-parameter-suggestion-overlap")
    @Comment("Whether optional parameter suggestions may overlap")
    private boolean optionalParameterSuggestionOverlap;

    @Setting("default-cooldown")
    @Comment("Default cooldown for commands. 0 disables cooldown.")
    private Duration defaultCooldown = Duration.ofSeconds(1);

    @Setting("default-delay")
    @Comment("Default execution delay for commands. 0 disables delay.")
    private Duration defaultDelay = Duration.ZERO;

    @Setting("max-tab-completions")
    @Comment("Maximum number of tab completions returned for a command.")
    private int maxTabCompletions = 128;

    @Setting("requirement-failed-message")
    @Comment("Message sent when a sender fails command requirements. Leave empty to disable.")
    private String requirementFailedMessage = "";

    @Setting("cooldown-message")
    @Comment("Message sent when a sender is on command cooldown. Leave empty to disable. Placeholders: {remaining}, {command}")
    private String cooldownMessage = "&cYou must wait {remaining} before using /{command} again.";

    @Setting("delay-message")
    @Comment("Message sent when a command execution is delayed. Leave empty to disable. Placeholders: {delay}, {command}")
    private String delayMessage = "&7Executing /{command} in {delay}...";

    private final List<CommandProcessor<S, CTX>> preProcessors = new java.util.ArrayList<>();
    private final List<CommandProcessor<S, CTX>> postProcessors = new java.util.ArrayList<>();

    protected CommandAPIConfig() {
    }

    protected CommandAPIConfig(final Class<S> sourceClass, final CommandContextFactory<S, CTX> contextFactory) {
        this.sourceClass = sourceClass;
        this.contextFactory = contextFactory;
    }

    public abstract C self();

    public Class<S> sourceClass() {
        return sourceClass;
    }

    public C sourceClass(final Class<S> sourceClass) {
        this.sourceClass = sourceClass;
        return self();
    }

    @SuppressWarnings("unchecked")
    public <T extends S> CommandSourceMapper<S, T> sourceMapper() {
        return (CommandSourceMapper<S, T>) sourceMapper;
    }

    public <T extends S> C sourceMapper(final CommandSourceMapper<S, T> mapper) {
        this.sourceMapper = mapper == null ? CommandSourceMapper.identity() : mapper;
        return self();
    }

    public String commandPrefix() {
        return commandPrefix;
    }

    public C commandPrefix(final String cmdPrefix) {
        if (cmdPrefix == null || cmdPrefix.isEmpty()) {
            return self();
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
            return self();
        }
        this.contextFactory = contextFactory;
        return self();
    }

    public SuggestionProvider<S, CTX> defaultSuggestionProvider() {
        return defaultSuggestionProvider;
    }

    public C defaultSuggestionProvider(final SuggestionProvider<S, CTX> defaultSuggestionProvider) {
        this.defaultSuggestionProvider = defaultSuggestionProvider == null ? (info) -> List.of()
                : defaultSuggestionProvider;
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

    public C defaultCooldown(final Duration cooldown) {
        if (cooldown == null || cooldown.isNegative() || cooldown.isZero()) {
            this.defaultCooldown = Duration.ZERO;
        } else {
            this.defaultCooldown = cooldown;
        }
        return self();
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

    public C defaultDelay(final Duration delay) {
        if (delay == null || delay.isNegative() || delay.isZero()) {
            this.defaultDelay = Duration.ZERO;
        } else {
            this.defaultDelay = delay;
        }
        return self();
    }

    public C defaultDelay(final long delay) {
        this.defaultDelay = Duration.ofMillis(Math.max(delay, 0));
        return self();
    }

    public C defaultDelay(final long delay, final PolyTimeUnit unit) {
        this.defaultDelay = Duration.ofMillis(unit.toMillis(Math.max(delay, 0)));
        return self();
    }

    public int maxTabCompletions() {
        return maxTabCompletions;
    }

    public C maxTabCompletions(final int maxTabCompletions) {
        this.maxTabCompletions = maxTabCompletions;
        return self();
    }

    public String requirementFailedMessage() {
        return requirementFailedMessage;
    }

    public C requirementFailedMessage(final String requirementFailedMessage) {
        this.requirementFailedMessage = requirementFailedMessage;
        return self();
    }

    public String cooldownMessage() {
        return cooldownMessage;
    }

    public C cooldownMessage(final String cooldownMessage) {
        this.cooldownMessage = cooldownMessage;
        return self();
    }

    public String delayMessage() {
        return delayMessage;
    }

    public C delayMessage(final String delayMessage) {
        this.delayMessage = delayMessage;
        return self();
    }

    public List<CommandProcessor<S, CTX>> preProcessors() {
        return preProcessors;
    }

    public C preProcessor(final CommandProcessor<S, CTX> processor) {
        if (processor != null) {
            this.preProcessors.add(processor);
        }
        return self();
    }

    public C clearPreProcessors() {
        this.preProcessors.clear();
        return self();
    }

    public List<CommandProcessor<S, CTX>> postProcessors() {
        return postProcessors;
    }

    public C postProcessor(final CommandProcessor<S, CTX> processor) {
        if (processor != null) {
            this.postProcessors.add(processor);
        }
        return self();
    }

    public C clearPostProcessors() {
        this.postProcessors.clear();
        return self();
    }

    public void copyFrom(final CommandAPIConfig<?, ?, ?> other) {
        if (other == null) {
            return;
        }
        this.commandPrefix = other.commandPrefix;
        this.unhandledExceptionMessage = other.unhandledExceptionMessage;
        this.optionalParameterSuggestionOverlap = other.optionalParameterSuggestionOverlap;
        this.defaultCooldown = other.defaultCooldown;
        this.defaultDelay = other.defaultDelay;
        this.maxTabCompletions = other.maxTabCompletions;
        this.requirementFailedMessage = other.requirementFailedMessage;
        this.cooldownMessage = other.cooldownMessage;
        this.delayMessage = other.delayMessage;
    }

    public void copyFrom(final com.lemonlightmc.zenith.ZenithConfig.Commands other) {
        if (other == null) {
            return;
        }
        if (other.commandPrefix != null && !other.commandPrefix.isBlank()) {
            this.commandPrefix = other.commandPrefix;
        }
        this.defaultCooldown = other.defaultCooldown == null ? Duration.ZERO : other.defaultCooldown;
        this.defaultDelay = other.defaultDelay == null ? Duration.ZERO : other.defaultDelay;
        this.maxTabCompletions = other.maxTabCompletions;
        this.requirementFailedMessage = other.requirementFailedMessage;
        this.cooldownMessage = other.cooldownMessage;
        this.delayMessage = other.delayMessage;
    }
}
