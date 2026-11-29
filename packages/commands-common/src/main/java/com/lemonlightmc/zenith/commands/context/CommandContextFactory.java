package com.lemonlightmc.zenith.commands.context;

import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.RootCommand;

public interface CommandContextFactory<S> {

    public CommandContext<S> create(final RootCommand<?, S> cmd, String label, final S sender);
}