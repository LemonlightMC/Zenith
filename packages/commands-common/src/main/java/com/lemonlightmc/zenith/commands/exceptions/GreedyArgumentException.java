package com.lemonlightmc.zenith.commands.exceptions;

import java.util.List;

import com.lemonlightmc.zenith.commands.argumentsbase.Argument;
import com.lemonlightmc.zenith.commands.executors.CommandContext;

/**
 * Exception thrown when a greedy argument is placed in an invalid position.
 */
public class GreedyArgumentException extends CommandException {

  public GreedyArgumentException(final String argName, final String str) {
    super("Argument " + argName
        + " does not satisfies GreedyStringArgument requirements! Only one GreedyStringArgument can be declared, at the end of a List"
        + " Found arguments: " + str);
  }

  public static <S, CTX extends CommandContext<S, CTX>> String buildArgsStr(
      final List<Argument<?, ?, S, CTX>> arguments) {
    final StringBuilder builder = new StringBuilder();
    for (final Argument<?, ?, S, CTX> arg : arguments) {
      builder.append(arg.name()).append("<").append(arg.getClass().getSimpleName()).append("> ");
    }
    return builder.toString();
  }
}
