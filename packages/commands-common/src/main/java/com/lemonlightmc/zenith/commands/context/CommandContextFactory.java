package com.lemonlightmc.zenith.commands.context;

import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;

/**
 * Factory for creating command contexts for a platform sender.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
public interface CommandContextFactory<S, CTX extends CommandContext<S, CTX>> {

    /**
     * Creates a command context.
     *
     * @param cmd the command being executed
     * @param label the label used to invoke the command
     * @param sender the command sender
     * @return the created command context
     */
    CTX create(final AbstractCommand<?, S, CTX> cmd, String label, final S sender);
}