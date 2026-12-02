package com.lemonlightmc.zenith.commands.executors;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.lemonlightmc.zenith.ZenithProvider;
import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.commands.argumentsbase.Argument;
import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.argumentsbase.ParsedArgument;
import com.lemonlightmc.zenith.commands.argumentsbase.StringReader;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.CommandContextFactory;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;

/**
 * Handles command parsing, execution dispatch, and tab completion.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
public class CommandHandler<S, CTX extends CommandContext<S, CTX>> {
    public static final int DEFAULT_MAX_TABCOMPLETIONS = 128;

    private final CommandContextFactory<S, CTX> sourceFactory;
    private final CommandAPIConfig<?, S, CTX> config;

    /**
     * Creates a new command handler.
     *
     * @param sourceFactory the command context factory
     * @param config the command API configuration
     */
    public CommandHandler(final CommandContextFactory<S, CTX> sourceFactory, final CommandAPIConfig<?, S, CTX> config) {
        this.sourceFactory = sourceFactory;
        this.config = config;
    }

    private int maxTabCompletions() {
        if (config == null) {
            return DEFAULT_MAX_TABCOMPLETIONS;
        }
        final int v = config.maxTabCompletions();
        return v <= 0 ? DEFAULT_MAX_TABCOMPLETIONS : v;
    }

    private String requirementFailedMessage() {
        if (config == null) {
            return null;
        }
        final String msg = config.requirementFailedMessage();
        if (msg == null || msg.isBlank()) {
            return null;
        }
        return msg;
    }

    /**
     * Creates a command context for the given sender.
     *
     * @param cmd the command being executed
     * @param label the command label
     * @param sender the command sender
     * @return the created command context
     */
    public CTX createCommandSource(final AbstractCommand<?, S, CTX> cmd, final String label, final S sender) {
        if (sender == null) {
            throw new IllegalArgumentException("Command Sender cannot be null");
        }
        try {
            S mapped = sender;
            if (config != null && config.sourceMapper() != null) {
                mapped = (S) config.sourceMapper().wrap(sender);
            }
            return sourceFactory.create(cmd, label, mapped);
        } catch (final Exception e) {
            throw new CommandException("Failed to create CommandContext for Sender " + sender, e);
        }
    }

    /**
     * Splits raw command input into arguments.
     *
     * @param rawInput the raw command input
     * @return the split arguments, or {@code null} if input is empty
     */
    public String[] splitArgs(String rawInput) {
        rawInput = StringUtils.prepare(rawInput);
        return rawInput == null ? null : rawInput.split("\\s+");
    }

    /**
     * Normalizes an argument array by removing a leading slash token when present.
     *
     * @param args the raw argument array
     * @return the normalized argument array
     */
    public String[] prepareArgsStripped(final String[] args) {
        if (args == null) {
            return null;
        }
        int len = args.length;
        if (len == 0) {
            return null;
        }
        if (len == 1 && (args[0] == null || args[0].isEmpty())) {
            return null;
        }
        if (!args[0].startsWith("/")) {
            return args;
        }
        len -= 1;
        final String[] newArgs = new String[len];
        System.arraycopy(args, 1, newArgs, 0, len);
        return newArgs;
    }

    /**
     * Parses and executes a command for the given context.
     *
     * @param context the command context
     * @param args the command arguments
     */
    public void run(final CTX context, final String[] args) {
        try {
            final CommandArguments cmdArgs = args == null ? CommandArguments.EMPTY : parse(context, args);
            if (cmdArgs == null) {
                return;
            }
            context.command().run(context, cmdArgs, 0);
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

    /**
     * Returns tab-completion suggestions for the given context and arguments.
     *
     * @param context the command context
     * @param args the command arguments
     * @return the matching tab-completion suggestions
     */
    public List<String> tabComplete(final CTX context, String[] args) {
        if (args == null) {
            args = new String[0];
        }
        try {
            if (!context.command().checkRequirements(context)) {
                return List.of();
            }
            final CommandArguments cmdArgs = parse(context, args);
            if (cmdArgs == null) {
                return List.of();
            }
            final String token = args.length > 0 ? args[args.length - 1] : "";
            final com.lemonlightmc.zenith.commands.suggestions.SuggestionInfo<S, CTX> info = new com.lemonlightmc.zenith.commands.suggestions.SuggestionInfo<S, CTX>(
                    context, cmdArgs, token);

            final List<com.lemonlightmc.zenith.commands.suggestions.Suggestions<S, CTX>> temp = context.command()
                    .tabComplete(info, 0);
            if (temp == null) {
                return List.of();
            }
            final List<String> tabCompletions = new ArrayList<>();
            for (final com.lemonlightmc.zenith.commands.suggestions.Suggestions<S, CTX> suggestion : temp) {
                if (suggestion != null) {
                    final Collection<String> list = suggestion.suggest(info);
                    if (list != null && !list.isEmpty()) {
                        tabCompletions.addAll(list);
                    }
                }
            }
            tabCompletions.removeIf(s -> s == null || s.isEmpty() || !startsWithIgnoreCase(s, token));
            final int maxTabCompletions = maxTabCompletions();
            if (tabCompletions.size() > maxTabCompletions) {
                return new ArrayList<>(tabCompletions.subList(0, maxTabCompletions));
            } else {
                return tabCompletions;
            }

        } catch (final Throwable ex) {
            final StringBuilder message = new StringBuilder("Unhandled exception during tab completion for command '/");
            message.append(context.command().name()).append(' ').append(String.join(" ", args))
                    .append("' in plugin ").append(ZenithProvider.instance().getFullName());
            throw new CommandException(message.toString(), ex);
        }
    }

    private CommandArguments parse(final CTX context, final String[] args) {
        final StringReader reader = new StringReader(String.join(" ", args));
        int i = 0;
        AbstractCommand<?, S, CTX> thisCmd = context.command();
        while (i++ < args.length) {
            final AbstractCommand<?, S, CTX> sub = thisCmd.getSubcommand(args[i]);
            if (sub == null) {
                break;
            }
            if (!sub.checkRequirements(context)) {
                final String requirementFailedMessage = requirementFailedMessage();
                if (requirementFailedMessage != null) {
                    context.sendMessage(requirementFailedMessage);
                }
                return null;
            }

            thisCmd = sub;
        }

        final Map<String, ParsedArgument> parsedArgs = new LinkedHashMap<>();
        for (int j = 0; j < thisCmd.arguments().size(); j++) {
            Argument<?, ?, S, CTX> arg = thisCmd.arguments().get(i);

            if (!arg.checkRequirements(context)) {
                final String requirementFailedMessage = requirementFailedMessage();
                if (requirementFailedMessage != null) {
                    context.sendMessage(requirementFailedMessage);
                }
                return null;
            }
            reader.skipWhitespace();
            final Object value = _parseArg(reader, context, arg);
            parsedArgs.put(arg.name(), new ParsedArgument(arg.name(), i, reader.getLastRead(), value));
        }
        return new CommandArguments(parsedArgs, reader.getString());
    }

    private Object _parseArg(final StringReader reader, final CTX source, final Argument<?, ?, S, CTX> arg) {
        reader.point();
        try {
            final Object value = arg.parseArgument(source, reader, arg.name());
            reader.revokePoint();
            return value;
        } catch (final com.lemonlightmc.zenith.commands.exceptions.CommandSyntaxException e) {
            source.sendError(e);
            reader.resetCursor();
        } catch (final Exception e) {
            source.sendError(arg.createError(reader, reader.getLastRead()));
            reader.resetCursor();
        }
        return null;
    }

    private static boolean startsWithIgnoreCase(final String string, final String prefix) {
        if (prefix == null || prefix.length() == 0)
            return true;
        if (string == null || string.length() == 0)
            return false;
        if (string.length() < prefix.length()) {
            return false;
        }
        return string.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    public boolean shouldHandle(final AbstractCommand<?, S, CTX> cmd, final S sender, final String label) {
        if (sender == null || cmd == null) {
            return false;
        }
        if (!ZenithProvider.instance().isEnabled()) {
            com.lemonlightmc.zenith.additive.logger.GlobalLogger.warn(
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
}
