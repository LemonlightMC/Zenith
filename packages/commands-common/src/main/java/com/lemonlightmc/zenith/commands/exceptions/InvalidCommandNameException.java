package com.lemonlightmc.zenith.commands.exceptions;

/**
 * Exception thrown when a command name is invalid for registration.
 */
public class InvalidCommandNameException extends CommandException {

  public InvalidCommandNameException(final String commandName) {
    super(
        "Invalid command with name '" + commandName + "' cannot be registered!");
  }
}
