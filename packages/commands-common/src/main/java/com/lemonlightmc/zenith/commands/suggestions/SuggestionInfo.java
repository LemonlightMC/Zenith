package com.lemonlightmc.zenith.commands.suggestions;

import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.executors.CommandContext;

public record SuggestionInfo<S, CTX extends CommandContext<S, CTX>>(
                CTX context,
                CommandArguments args,
                String currentInput) {
}
