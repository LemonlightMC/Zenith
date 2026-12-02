package com.lemonlightmc.zenith.commands.argumentsbase;

/**
 * Represents a single parsed command argument.
 *
 * @param name the argument name
 * @param position the argument position in the input
 * @param raw the raw input text for the argument
 * @param value the parsed argument value
 */
public record ParsedArgument(
                String name,
                int position,
                String raw,
                Object value) {
}
