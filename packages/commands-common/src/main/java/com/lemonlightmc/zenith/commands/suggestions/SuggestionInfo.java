package com.lemonlightmc.zenith.commands.suggestions;

import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.executors.CommandContext;

/**
 * Context information used when generating command suggestions.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 * @param context the active command context
 * @param args the parsed command arguments
 * @param currentInput the current input token being completed
 */
public record SuggestionInfo<S, CTX extends CommandContext<S, CTX>>(
                CTX context,
                CommandArguments args,
                String currentInput) {
}
