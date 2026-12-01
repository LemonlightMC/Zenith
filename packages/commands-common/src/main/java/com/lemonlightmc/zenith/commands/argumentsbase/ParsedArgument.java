package com.lemonlightmc.zenith.commands.argumentsbase;

public record ParsedArgument(
                String name,
                int position,
                String raw,
                Object value) {
}
