package com.lemonlightmc.zenith.commands.executors;

import com.lemonlightmc.zenith.commands.exceptions.CommandException;

/**
 * Processes a command context before or after command execution.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
@FunctionalInterface
public interface CommandProcessor<S, CTX extends CommandContext<S, CTX>> {

    /**
     * Processes the given command context.
     *
     * @param context the command context to process
     * @throws CommandException if processing fails
     */
    void process(CTX context) throws CommandException;

}
