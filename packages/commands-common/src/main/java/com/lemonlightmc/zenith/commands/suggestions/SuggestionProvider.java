package com.lemonlightmc.zenith.commands.suggestions;

import java.util.List;

import com.lemonlightmc.zenith.commands.executors.CommandContext;

/**
 * Provides tab-completion suggestions for a command argument.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
@FunctionalInterface
public interface SuggestionProvider<S, CTX extends CommandContext<S, CTX>> {

  /**
   * Returns suggestions for the given suggestion context.
   *
   * @param info the suggestion context
   * @return the suggested values
   */
  List<String> getSuggestions(SuggestionInfo<S, CTX> info);
}
