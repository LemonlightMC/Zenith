package com.lemonlightmc.zenith.commands.context;

import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;

public interface CommandContextFactory<S, CTX extends CommandContext<S>> {

    public CTX create(final AbstractCommand<?, S> cmd, String label, final S sender);
}