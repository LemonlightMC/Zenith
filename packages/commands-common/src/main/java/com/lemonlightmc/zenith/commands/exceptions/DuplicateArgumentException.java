package com.lemonlightmc.zenith.commands.exceptions;

/**
 * Exception thrown when a command registers an argument with a duplicate name.
 */
public class DuplicateArgumentException extends CommandException {

  public DuplicateArgumentException(final String argName) {
    super("Failed to register argument '" + argName + "' because it is a duplicate!");
  }
}
