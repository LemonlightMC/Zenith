package com.lemonlightmc.zenith.commands.executors;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.lemonlightmc.zenith.ZenithProvider;
import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.additive.logger.GlobalLogger;
import com.lemonlightmc.zenith.commands.argumentsbase.Argument;
import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.argumentsbase.ParsedArgument;
import com.lemonlightmc.zenith.commands.argumentsbase.StringReader;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.exceptions.CommandSyntaxException;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionInfo;
import com.lemonlightmc.zenith.commands.suggestions.Suggestions;

/**
 * Handles command parsing, execution dispatch, and tab completion.
 *
 * @param <S>   the platform sender/source type
 * @param <CTX> the command context type
 */
public class CommandHandler<S, CTX extends CommandContext<S, CTX>> {
    public static final int DEFAULT_MAX_TABCOMPLETIONS = 128;

    private final CommandContextFactory<S, CTX> sourceFactory;
    private final CommandAPIConfig<?, S, CTX> config;

    public CommandHandler(final CommandContextFactory<S, CTX> sourceFactory,
            final CommandAPIConfig<?, S, CTX> config) {
        this.sourceFactory = sourceFactory;
        this.config = config;
    }

    public CTX createCommandSource(final AbstractCommand<?, S, CTX> cmd, final String label, S sender) {
        if (sender == null) {
            throw new IllegalArgumentException("Command Sender cannot be null");
        }
        try {
            if (config.sourceMapper() != null) {
                sender = config.sourceMapper().wrap(sender);
            }
            return sourceFactory.create(cmd, label, sender);
        } catch (final Exception e) {
            throw new CommandException("Failed to create CommandContext for Sender " + sender, e);
        }
    }

    public void run(final CTX context, final String fullInput) {
        try {
            final String input = fullInput == null ? "" : fullInput;
            final StringReader reader = new StringReader(input);
            final AbstractCommand<?, S, CTX> cmd = resolveSubCommand(context, reader, true, false);
            if (cmd == null) {
                return;
            }
            final CommandArguments cmdArgs = parse(context, reader, cmd, true);
            if (cmdArgs == null) {
                return;
            }
            cmd.run(context, cmdArgs);
        } catch (final CommandException ex) {
            throw ex;
        } catch (final Throwable ex) {
            throw new CommandException(
                    "Exception while executing command '" +
                            (context.command() == null ? "null" : context.command().name()) +
                            "' in plugin " +
                            ZenithProvider.instance().getFullName(),
                    ex);
        }
    }

    public List<String> tabComplete(final CTX context, final String fullInput) {
        try {
            final String input = fullInput == null ? "" : fullInput;
            final StringReader reader = new StringReader(input);
            final AbstractCommand<?, S, CTX> cmd = resolveSubCommand(context, reader, false, true);
            if (cmd == null) {
                return List.of();
            }
            final CommandArguments cmdArgs = parse(context, reader, cmd, false);
            if (cmdArgs == null) {
                return List.of();
            }
            final String lastWord = lastToken(input);
            final SuggestionInfo<S, CTX> info = new SuggestionInfo<S, CTX>(context, cmdArgs, lastWord);

            final List<Suggestions<S, CTX>> providers = cmd.tabComplete(info);
            if (providers == null || providers.isEmpty()) {
                return Collections.emptyList();
            }
            return aggregateSuggestions(providers, info, lastWord, config.maxTabCompletions());
        } catch (final Throwable ex) {
            final StringBuilder message = new StringBuilder("Unhandled exception during tab completion for command '/");
            message.append(context.command().name()).append(' ').append(fullInput)
                    .append("' in plugin ").append(ZenithProvider.instance().getFullName());
            throw new CommandException(message.toString(), ex);
        }
    }

    private CommandArguments parse(final CTX context, final StringReader reader, final AbstractCommand<?, S, CTX> cmd,
            final boolean strict) {
        final Map<String, ParsedArgument> parsedArgs = new LinkedHashMap<>();
        int index = 0;
        for (final Argument<?, ?, S, CTX> arg : cmd.arguments) {
            if (!arg.checkRequirements(context)) {
                if (strict) {
                    context.sendMessage(config.requirementFailedMessage());
                }
                return null;
            }
            reader.skipWhitespace();
            if (!reader.canRead()) {
                if (arg.isOptional()) {
                    index++;
                    continue;
                }
                if (strict) {
                    context.sendError(arg.createError(reader, ""));
                    return null;
                }
                parsedArgs.put(arg.name(), new ParsedArgument(arg.name(), index, "", null));
                index++;
                continue;
            }

            reader.point();
            try {
                parseAndValidate(arg, context, reader, parsedArgs, index);
                reader.revokePoint();
            } catch (final CommandSyntaxException e) {
                final String raw = reader.getLastRead();
                reader.resetCursor();
                if (strict) {
                    context.sendError(e);
                    return null;
                }
                // Consume the token so parsing can continue to the next argument.
                reader.point();
                readTokenOrEmpty(reader);
                reader.revokePoint();
                parsedArgs.put(arg.name(), new ParsedArgument(arg.name(), index, raw, null));
            } catch (final Exception e) {
                final String raw = reader.getLastRead();
                reader.resetCursor();
                if (strict) {
                    context.sendError(arg.createError(reader, raw));
                    return null;
                }
                reader.point();
                readTokenOrEmpty(reader);
                reader.revokePoint();
                parsedArgs.put(arg.name(), new ParsedArgument(arg.name(), index, raw, null));
            }
            index++;
        }
        return new CommandArguments(parsedArgs, reader.getString());
    }

    private static <S, CTX extends CommandContext<S, CTX>, T> void parseAndValidate(
            final Argument<T, ?, S, CTX> arg,
            final CTX context,
            final StringReader reader,
            final Map<String, ParsedArgument> parsedArgs,
            final int index) throws CommandSyntaxException {
        final T value = arg.parseArgument(context, reader, arg.name());
        arg.validate(context, reader, value);
        parsedArgs.put(arg.name(), new ParsedArgument(arg.name(), index, reader.getLastRead(), value));
    }

    private static String readTokenOrEmpty(final StringReader reader) {
        if (!reader.canRead()) {
            return "";
        }
        try {
            return reader.readString();
        } catch (final Exception ignored) {
            while (reader.canRead() && !Character.isWhitespace(reader.peek())) {
                reader.skip();
            }
            return "";
        }
    }

    private AbstractCommand<?, S, CTX> resolveSubCommand(final CTX context, final StringReader reader,
            final boolean strict, final boolean forCompletion) {
        AbstractCommand<?, S, CTX> thisCmd = context.command();
        while (true) {
            reader.skipWhitespace();
            if (!reader.canRead()) {
                return thisCmd;
            }
            reader.point();
            final String token = reader.readUnquotedString();
            if (token.isEmpty()) {
                reader.resetCursor();
                return thisCmd;
            }
            final AbstractCommand<?, S, CTX> sub = thisCmd.getSubcommand(token);
            if (sub == null) {
                reader.resetCursor();
                return thisCmd;
            }
            // For tab completion, don't resolve a subcommand token that is the last token
            // (no trailing content) so the user can still complete the subcommand name.
            if (forCompletion && !reader.canRead()) {
                reader.resetCursor();
                return thisCmd;
            }
            reader.revokePoint();
            if (!sub.checkRequirements(context)) {
                if (strict) {
                    context.sendMessage(config.requirementFailedMessage());
                }
                return null;
            }
            thisCmd = sub;
        }
    }

    private static String lastToken(final String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        if (Character.isWhitespace(input.charAt(input.length() - 1))) {
            return "";
        }
        int start = input.length() - 1;
        while (start >= 0 && !Character.isWhitespace(input.charAt(start))) {
            start--;
        }
        return input.substring(start + 1);
    }

    public boolean shouldHandle(final AbstractCommand<?, S, CTX> cmd, final S sender, final String label) {
        if (sender == null || cmd == null) {
            return false;
        }
        if (!ZenithProvider.instance().isEnabled()) {
            GlobalLogger.warn(
                    "Cannot execute command '" + cmd.name() + "' in plugin "
                            + ZenithProvider.instance().getDescription().getFullName() + " - plugin is disabled.");
            return false;
        }
        if (label == null || label.isBlank()) {
            return false;
        }
        final String normalized = StringUtils.lowercase(label);
        final String name = cmd.name() == null ? null : StringUtils.lowercase(cmd.name());
        return (name != null && name.equals(normalized)) || cmd.aliases().contains(normalized)
                || cmd.aliases().contains(label);
    }

    private static <S, CTX extends CommandContext<S, CTX>> List<String> aggregateSuggestions(
            final List<Suggestions<S, CTX>> providers,
            final SuggestionInfo<S, CTX> info,
            final String prefix,
            final int max) {
        if (max <= 0) {
            return Collections.emptyList();
        }
        final int providerCount = providers.size();
        String[] matches = new String[16];
        int size = 0;
        final boolean noFilter = prefix == null || prefix.isEmpty();

        for (int p = 0; p < providerCount; p++) {
            final Suggestions<S, CTX> provider = providers.get(p);
            if (provider == null) {
                continue;
            }
            final List<String> suggestions = provider.suggest(info);
            if (suggestions == null) {
                continue;
            }
            final int suggestionsCount = suggestions.size();
            if (suggestionsCount == 0) {
                continue;
            }
            for (int i = 0; i < suggestionsCount; i++) {
                final String value = suggestions.get(i);
                if (value != null && (noFilter || value.regionMatches(true, 0, prefix, 0, prefix.length()))) {
                    if (size == matches.length) {
                        matches = _grow(matches, size);
                    }
                    matches[size++] = value;
                }
            }
        }

        if (size == 0) {
            return Collections.emptyList();
        }
        if (size == 1) {
            return Collections.singletonList(matches[0]);
        }

        Arrays.sort(matches, 0, size, String.CASE_INSENSITIVE_ORDER);
        size = _dedupe(matches, size);
        final int end = Math.min(size, max);
        if (end == 1) {
            return Collections.singletonList(matches[0]);
        }
        final String[] copy = new String[end];
        System.arraycopy(matches, 0, copy, 0, end);
        return Arrays.asList(copy);
    }

    private static String[] _grow(final String[] src, final int size) {
        return Arrays.copyOf(src, size + (size >> 1) + 4);
    }

    private static int _dedupe(final String[] a, final int size) {
        int w = 1;
        String prev = a[0];
        for (int i = 1; i < size; i++) {
            final String v = a[i];
            if (!v.equalsIgnoreCase(prev)) {
                a[w++] = v;
                prev = v;
            }
        }
        return w;
    }
}
