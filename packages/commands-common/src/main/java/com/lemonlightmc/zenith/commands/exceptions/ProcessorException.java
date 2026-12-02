package com.lemonlightmc.zenith.commands.exceptions;

import java.util.Objects;

import com.lemonlightmc.zenith.commands.executors.AbstractCommand;

/**
 * Exception thrown when a pre- or post-command processor fails.
 */
public class ProcessorException extends CommandException {

    private final AbstractCommand<?, ?, ?> owningCommand;

    public ProcessorException(
            final String type,
            final AbstractCommand<?, ?, ?> owningCommand,
            final Throwable cause) {
        super((owningCommand == null ? "A Global " + type + "processor"
                : type + "processor of command '" + owningCommand.name() + "'"),
                cause);
        this.owningCommand = owningCommand;
    }

    public static ProcessorException preProcessor(final AbstractCommand<?, ?, ?> owningCommand, final Throwable cause) {
        return new ProcessorException("Pre", owningCommand, cause);
    }

    public static ProcessorException postProcessor(final AbstractCommand<?, ?, ?> owningCommand,
            final Throwable cause) {
        return new ProcessorException("Post", owningCommand, cause);
    }

    public boolean isGlobal() {
        return owningCommand == null;
    }

    public AbstractCommand<?, ?, ?> owningCommand() {
        return owningCommand;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMessage(), owningCommand);
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final ProcessorException other = (ProcessorException) obj;
        return Objects.equals(getMessage(), other.getMessage()) && Objects.equals(owningCommand, other.owningCommand);
    }

    @Override
    public String toString() {
        return "ProcessorException [message=" + getMessage() + ", owningCommand="
                + (owningCommand == null ? "null" : owningCommand.name()) + "]";
    }
}