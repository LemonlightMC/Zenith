package com.lemonlightmc.zenith.commands.argumentsbase;

import com.lemonlightmc.zenith.commands.exceptions.CommandSyntaxException;
import com.lemonlightmc.zenith.commands.executors.CommandContext;

/**
 * Validates a parsed argument value.
 *
 * @param <Type> the parsed argument type
 * @param <S>    the command source type
 * @param <CTX>  the command context type
 */
@FunctionalInterface
public interface ArgumentValidator<Type, S, CTX extends CommandContext<S, CTX>> {

  /**
   * Validates the parsed argument value.
   *
   * @param context the command context
   * @param reader  the string reader at the current parse position
   * @param value   the parsed value
   * @throws CommandSyntaxException if the value is invalid
   */
  void validate(CTX context, StringReader reader, Type value) throws CommandSyntaxException;
}
