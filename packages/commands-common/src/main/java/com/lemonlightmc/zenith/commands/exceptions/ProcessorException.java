package com.lemonlightmc.zenith.commands.exceptions;

import com.lemonlightmc.zenith.commands.executors.AbstractCommand;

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
}