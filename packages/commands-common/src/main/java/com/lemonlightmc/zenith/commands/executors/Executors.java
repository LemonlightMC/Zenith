package com.lemonlightmc.zenith.commands.executors;

import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;

public class Executors {

  public interface NormalExecutor<S, CTX extends CommandContext<S, CTX>> {
    void run(CTX source, CommandArguments args) throws CommandException;

    @SuppressWarnings("unchecked")
    default int executeWith(final CommandContext<?, ?> source, final CommandArguments args)
        throws CommandException {
      this.run((CTX) source, args);
      return 1;
    }
  }

  @FunctionalInterface
  public interface CommandExecutor<S, CTX extends CommandContext<S, CTX>> extends NormalExecutor<S, CTX> {

    @Override
    void run(CTX source, CommandArguments args) throws CommandException;
  }
}
