package com.lemonlightmc.zenith.commands.exceptions;

/**
 * Exception thrown when an argument branch cannot be created.
 */
public class InvalidArgumentBranchException extends CommandException {
  public InvalidArgumentBranchException(final String reason, final String argName) {
    super(
        "Branch cant be created due " + reason + " for Argument '" + argName + "'");
  }
}
