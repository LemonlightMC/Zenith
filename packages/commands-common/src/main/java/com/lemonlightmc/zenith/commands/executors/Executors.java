package com.lemonlightmc.zenith.commands.executors;

import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;

/**
 * Executor interfaces used by the command system.
 */
public class Executors {

  /**
   * Executor that receives a command context and parsed arguments.
   *
   * @param <S> the platform sender/source type
   * @param <CTX> the command context type
   */
  public interface NormalExecutor<S, CTX extends CommandContext<S, CTX>> {
    /**
     * Executes command logic.
     *
     * @param context the command context
     * @param args the parsed command arguments
     * @throws CommandException if command execution fails
     */
    void run(CTX context, CommandArguments args) throws CommandException;

    @SuppressWarnings("unchecked")
    default int executeWith(final CommandContext<?, ?> context, final CommandArguments args)
        throws CommandException {
      this.run((CTX) context, args);
      return 1;
    }
  }

  @FunctionalInterface
  public interface CommandExecutor<S, CTX extends CommandContext<S, CTX>> extends NormalExecutor<S, CTX> {

    @Override
    void run(CTX context, CommandArguments args) throws CommandException;
  }
}
