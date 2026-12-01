package com.lemonlightmc.zenith.commands.executors;

import com.lemonlightmc.zenith.commands.exceptions.CommandException;

@FunctionalInterface
public interface CommandProcessor<S, CTX extends CommandContext<S, CTX>> {

    public void process(CTX context) throws CommandException;

}
