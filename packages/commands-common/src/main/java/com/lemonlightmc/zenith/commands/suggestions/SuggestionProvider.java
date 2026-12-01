package com.lemonlightmc.zenith.commands.suggestions;

import java.util.List;

import com.lemonlightmc.zenith.commands.executors.CommandContext;

@FunctionalInterface
public interface SuggestionProvider<S, CTX extends CommandContext<S, CTX>> {

  public List<String> getSuggestions(SuggestionInfo<S, CTX> info);
}
