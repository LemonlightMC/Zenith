package com.lemonlightmc.zenith.commands.context;

import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;

public interface CommandContextFactory<S, CTX extends CommandContext<S, CTX>> {

    public CTX create(final AbstractCommand<?, S, CTX> cmd, String label, final S sender);
}