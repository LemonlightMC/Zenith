package com.lemonlightmc.zenith.commands.context;

import java.util.Objects;

import org.bukkit.command.CommandSender;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.Setting;

/**
 * Bukkit-specific command API configuration.
 *
 * @param <S> the Bukkit command sender type
 */
@ConfigSerializable
public class BukkitCommandAPIConfig<S extends CommandSender>
        extends CommandAPIConfig<BukkitCommandAPIConfig<S>, S, BukkitCommandContext<S>> {

    @Setting("default-cost")
    @Comment("Default Vault money cost for commands. 0 disables cost. Players are only charged on successful execution.")
    private double defaultCost = 0.0D;

    @Setting("insufficient-funds-message")
    @Comment("Message sent when a player cannot afford a command. Leave empty to disable. Placeholders: {cost}, {balance}, {command}")
    private String insufficientFundsMessage = "&cYou need {cost} to use /{command}. Your balance: {balance}.";

    public BukkitCommandAPIConfig() {
        super();
    }

    @SuppressWarnings("unchecked")
    public BukkitCommandAPIConfig(final Class<S> sourceClass,
            final CommandContextFactory<S, BukkitCommandContext<S>> contextFactory) {
        super(sourceClass != null ? sourceClass
                : (Class<S>) CommandSender.class,
                contextFactory != null ? contextFactory : BukkitCommandContext::create);
    }

    @Override
    public BukkitCommandAPIConfig<S> self() {
        return this;
    }

    public double defaultCost() {
        return defaultCost;
    }

    public BukkitCommandAPIConfig<S> defaultCost(final double defaultCost) {
        this.defaultCost = Math.max(0.0D, defaultCost);
        return self();
    }


    public String insufficientFundsMessage() {
        return insufficientFundsMessage;
    }

    public BukkitCommandAPIConfig<S> insufficientFundsMessage(final String insufficientFundsMessage) {
        this.insufficientFundsMessage = insufficientFundsMessage;
        return self();
    }

    public void copyFrom(final BukkitCommandAPIConfig<?> other) {
        if (other == null) {
            return;
        }
        super.copyFrom(other);
        this.defaultCost = other.defaultCost;
        this.insufficientFundsMessage = other.insufficientFundsMessage;
    }

    @Override
    public void copyFrom(final com.lemonlightmc.zenith.ZenithConfig.Commands other) {
        if (other == null) {
            return;
        }
        super.copyFrom(other);
        this.defaultCost = Math.max(0.0D, other.defaultCost);
        this.insufficientFundsMessage = other.insufficientFundsMessage;
    }

    @Override
    public int hashCode() {
        return Objects.hash(commandPrefix(), unhandledExceptionMessage(), optionalParameterSuggestionOverlappingEnabled(),
                defaultCooldown(), defaultDelay(), maxTabCompletions(), requirementFailedMessage(), cooldownMessage(),
                delayMessage(), defaultCost, insufficientFundsMessage);
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final BukkitCommandAPIConfig<?> other = (BukkitCommandAPIConfig<?>) obj;
        return Double.compare(defaultCost, other.defaultCost) == 0
                && Objects.equals(insufficientFundsMessage, other.insufficientFundsMessage)
                && Objects.equals(commandPrefix(), other.commandPrefix())
                && Objects.equals(unhandledExceptionMessage(), other.unhandledExceptionMessage())
                && optionalParameterSuggestionOverlappingEnabled() == other.optionalParameterSuggestionOverlappingEnabled()
                && Objects.equals(defaultCooldown(), other.defaultCooldown())
                && Objects.equals(defaultDelay(), other.defaultDelay())
                && maxTabCompletions() == other.maxTabCompletions()
                && Objects.equals(requirementFailedMessage(), other.requirementFailedMessage())
                && Objects.equals(cooldownMessage(), other.cooldownMessage())
                && Objects.equals(delayMessage(), other.delayMessage());
    }

    @Override
    public String toString() {
        return "BukkitCommandAPIConfig [commandPrefix=" + commandPrefix() + ", unhandledExceptionMessage="
                + unhandledExceptionMessage() + ", optionalParameterSuggestionOverlap="
                + optionalParameterSuggestionOverlappingEnabled() + ", defaultCooldown=" + defaultCooldown()
                + ", defaultDelay=" + defaultDelay() + ", maxTabCompletions=" + maxTabCompletions()
                + ", requirementFailedMessage=" + requirementFailedMessage() + ", cooldownMessage=" + cooldownMessage()
                + ", delayMessage=" + delayMessage() + ", defaultCost=" + defaultCost + ", insufficientFundsMessage="
                + insufficientFundsMessage + "]";
    }
}
