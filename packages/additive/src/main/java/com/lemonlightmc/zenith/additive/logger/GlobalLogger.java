package com.lemonlightmc.zenith.additive.logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.event.Level;

import com.lemonlightmc.zenith.additive.Lazy;
import com.lemonlightmc.zenith.additive.Reflect;

/**
 * Central access point for creating and using shared logger instances.
 */
public final class GlobalLogger {
  private static final ConcurrentMap<String, LoggerAdapter> loggerRegistry;
  private static final String JUL_ROOT_LOGGER_NAME = "";
  private static Level defaultLevel = Level.INFO;
  private static Map<String, Level> logLevelMap = null;
  private static Lazy<LoggerAdapter> globalLogger = Lazy.of(() -> getLogger(""));

  static {
    loggerRegistry = new ConcurrentHashMap<String, LoggerAdapter>();

    // ensure jul initialization.
    java.util.logging.Logger.getLogger("");
  }

  /**
   * Sets the backing JUL root logger used by the global logger.
   *
   * @param logger the JUL logger to use as the root logger
   */
  public static void setRootLogger(final java.util.logging.Logger logger) {
    globalLogger = Lazy.of(() -> globalLogger.get().setParent(logger));
  }

  /**
   * Returns the shared root logger adapter.
   *
   * @return the root logger adapter
   */
  public static LoggerAdapter getRootLogger() {
    return globalLogger.get();
  }

  /**
   * Sets the default log level used when creating new loggers.
   *
   * @param level the default log level
   * @throws IllegalArgumentException if {@code level} is {@code null}
   */
  public static void setDefaultLogLevel(final Level level) {
    if (level == null) {
      throw new IllegalArgumentException("Default LogLevel of GlobalLogger cannot be null!");
    }
    GlobalLogger.defaultLevel = level;
  }

  /**
   * Sets the mapping of logger names to log levels.
   *
   * @param logLevelMap the logger level mapping
   */
  public static void setLogLevelMapping(final Map<String, Level> logLevelMap) {
    GlobalLogger.logLevelMap = logLevelMap;
  }

  /**
   * Returns a Logger with the name of the calling class.
   *
   * @return The Logger for the calling class.
   * @throws UnsupportedOperationException if the calling class cannot be
   *                                       determined.
   */
  public static LoggerAdapter getLogger() {
    return getLogger(Reflect.getCallerClass(2), null);
  }

  /**
   * Gets an Logger.
   * 
   * @param name The name of the Logger to return.
   * @return The logger with the specified name.
   */
  public static LoggerAdapter getLogger(final String name) {
    return name != null
        ? createLogger(name, null, null)
        : getLogger(Reflect.getCallerClass(2), null);
  }

  /**
   * Gets an Logger.
   * 
   * @param name  The name of the Logger to return.
   * @param level The Level to use for the logger.
   * @return The logger with the specified name.
   */
  public static LoggerAdapter getLogger(final String name, final Level level) {
    return name != null
        ? createLogger(name, level, null)
        : getLogger(Reflect.getCallerClass(2), level);
  }

  /**
   * Returns a Logger using the fully qualified class name of the value as the
   * Logger name.
   *
   * @param value The value whose class name should be used as the Logger name. If
   *              null the name of the calling class
   *              will be used as the logger name.
   * @return The Logger.
   * @throws UnsupportedOperationException if {@code value} is {@code null} and
   *                                       the calling class cannot be
   *                                       determined.
   */
  public static LoggerAdapter getLogger(final Object value) {
    return getLogger(value != null ? value.getClass() : Reflect.getCallerClass(2), null);
  }

  /**
   * Returns a Logger using the fully qualified class name of the value as the
   * Logger name.
   *
   * @param value The value whose class name should be used as the Logger name. If
   *              null the name of the calling class
   *              will be used as the logger name.
   * @param level The Level to use for the logger.
   * @return The Logger.
   * @throws UnsupportedOperationException if {@code value} is {@code null} and
   *                                       the calling class cannot be
   *                                       determined.
   */
  public static LoggerAdapter getLogger(final Object value, final Level level) {
    return getLogger(value != null ? value.getClass() : Reflect.getCallerClass(2), level);
  }

  /**
   * Gets an Logger using the fully qualified name of the Class as the
   * Logger name.
   * 
   * @param cls The Class whose name should be used as the Logger name.
   * @return The logger.
   */
  public static LoggerAdapter getLogger(Class<?> cls) {
    if (cls == null) {
      cls = Reflect.getCallerClass(2);
      if (cls == null) {
        throw new IllegalArgumentException("No class provided, and an appropriate one cannot be found.");
      }
    }
    final String canonicalName = cls.getCanonicalName();
    return createLogger(canonicalName != null ? canonicalName : cls.getName(), null, null);
  }

  /**
   * Gets an Logger using the fully qualified name of the Class as the
   * Logger name.
   * 
   * @param cls   The Class whose name should be used as the Logger name.
   * @param level The Level to use for the logger.
   * @return The logger.
   */
  public static LoggerAdapter getLogger(Class<?> cls, final Level level) {
    if (cls == null) {
      cls = Reflect.getCallerClass(2);
      if (cls == null) {
        throw new IllegalArgumentException("No class provided, and an appropriate one cannot be found.");
      }
    }
    final String canonicalName = cls.getCanonicalName();
    return createLogger(canonicalName != null ? canonicalName : cls.getName(), level, null);
  }

  /**
   * Gets an Logger.
   * 
   * @param parent The parent logger to use.
   * @param name   The name of the Logger to return.
   * @return The logger with the specified name.
   */
  public static LoggerAdapter getLogger(final Logger parent, final String name) {
    return name != null
        ? createLogger(name, null, parent)
        : getLogger(parent, Reflect.getCallerClass(2), null);
  }

  /**
   * Gets an Logger.
   * 
   * @param parent The parent logger to use.
   * @param name   The name of the Logger to return.
   * @param level  The Level to use for the logger.
   * @return The logger with the specified name.
   */
  public static LoggerAdapter getLogger(final Logger parent, final String name, final Level level) {
    return name != null
        ? createLogger(name, level, parent)
        : getLogger(parent, Reflect.getCallerClass(2), level);
  }

  /**
   * Returns a Logger using the fully qualified class name of the value as the
   * Logger name.
   *
   * @param parent The parent logger to use.
   * @param value  The value whose class name should be used as the Logger name.
   *               If
   *               null the name of the calling class
   *               will be used as the logger name.
   * @return The Logger.
   * @throws UnsupportedOperationException if {@code value} is {@code null} and
   *                                       the calling class cannot be
   *                                       determined.
   */
  public static LoggerAdapter getLogger(final Logger parent, final Object value) {
    return getLogger(parent, value != null ? value.getClass() : Reflect.getCallerClass(2), null);
  }

  /**
   * Returns a Logger using the fully qualified class name of the value as the
   * Logger name.
   *
   * @param parent The parent logger to use.
   * @param value  The value whose class name should be used as the Logger name.
   *               If
   *               null the name of the calling class
   *               will be used as the logger name.
   * @param level  The Level to use for the logger.
   * @return The Logger.
   * @throws UnsupportedOperationException if {@code value} is {@code null} and
   *                                       the calling class cannot be
   *                                       determined.
   */
  public static LoggerAdapter getLogger(final Logger parent, final Object value, final Level level) {
    return getLogger(parent, value != null ? value.getClass() : Reflect.getCallerClass(2), level);
  }

  /**
   * Gets an Logger using the fully qualified name of the Class as the
   * Logger name.
   *
   * @param parent The parent logger to use.
   * @param cls    The Class whose name should be used as the Logger name.
   * @return The logger.
   */
  public static LoggerAdapter getLogger(final Logger parent, Class<?> cls) {
    if (cls == null) {
      cls = Reflect.getCallerClass(2);
      if (cls == null) {
        throw new IllegalArgumentException("No class provided, and an appropriate one cannot be found.");
      }
    }
    final String canonicalName = cls.getCanonicalName();
    return createLogger(canonicalName != null ? canonicalName : cls.getName(), null, parent);
  }

  /**
   * Gets an Logger using the fully qualified name of the Class as the
   * Logger name.
   * 
   * @param parent The parent logger to use.
   * @param cls    The Class whose name should be used as the Logger name.
   * @param level  The Level to use for the logger.
   * @return The logger.
   */
  public static LoggerAdapter getLogger(final Logger parent, Class<?> cls, final Level level) {
    if (cls == null) {
      cls = Reflect.getCallerClass(2);
      if (cls == null) {
        throw new IllegalArgumentException("No class provided, and an appropriate one cannot be found.");
      }
    }
    final String canonicalName = cls.getCanonicalName();
    return createLogger(canonicalName != null ? canonicalName : cls.getName(), level, null);
  }

  /**
   * Creates or retrieves a logger adapter with the given name, level, and optional parent.
   *
   * @param name the logger name
   * @param level the requested log level, or {@code null} to resolve from defaults
   * @param parent the optional parent SLF4J logger
   * @return an existing or newly created logger adapter
   */
  private static LoggerAdapter createLogger(String name, Level level, final Logger parent) {
    // the root logger is called "" in JUL
    if (name.equalsIgnoreCase(Logger.ROOT_LOGGER_NAME)) {
      name = JUL_ROOT_LOGGER_NAME;
    }
    if (level == null) {
      level = logLevelMap == null || logLevelMap.isEmpty() ? defaultLevel : logLevelMap.get(name);
      if (level == null) {
        level = defaultLevel;
      }
    }

    final LoggerAdapter oldLogger = loggerRegistry.get(name);
    if (oldLogger != null)
      return oldLogger;
    else {
      final LoggerAdapter newInstance = new LoggerAdapter(java.util.logging.Logger.getLogger(name), name, level);
      newInstance.setParent(parent);
      final LoggerAdapter oldInstance = loggerRegistry.putIfAbsent(name, newInstance);
      return oldInstance == null ? newInstance : oldInstance;
    }
  }

  /**
   * Returns whether a logger with the given name has already been created.
   *
   * @param name the logger name
   * @return {@code true} if a logger with the given name exists in the registry
   */
  public static boolean hasLogger(String name) {
    // the root logger is called "" in JUL
    if (name.equalsIgnoreCase(Logger.ROOT_LOGGER_NAME)) {
      name = JUL_ROOT_LOGGER_NAME;
    }
    return loggerRegistry.containsKey(name);
  }

  /**
   * Logs a trace-level message using the shared root logger.
   *
   * @param msg the message to log
   */
  public static void trace(final String msg) {
    globalLogger.get().trace(msg);
  }

  /**
   * Logs a trace-level formatted message with one argument using the shared root logger.
   *
   * @param msg the message format string
   * @param arg the message argument
   */
  public static void trace(final String msg, final Object arg) {
    globalLogger.get().trace(msg, arg);
  }

  /**
   * Logs a trace-level formatted message with two arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arg1 the first message argument
   * @param arg2 the second message argument
   */
  public static void trace(final String msg, final Object arg1, final Object arg2) {
    globalLogger.get().trace(msg, arg1, arg2);
  }

  /**
   * Logs a trace-level formatted message with arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arguments the message arguments
   */
  public static void trace(final String msg, final Object... arguments) {
    globalLogger.get().trace(msg, arguments);
  }

  /**
   * Logs a trace-level message supplied lazily using the shared root logger.
   *
   * @param msgSupplier the supplier providing the log message
   */
  public static void trace(final Supplier<?> msgSupplier) {
    globalLogger.get().trace(msgSupplier);
  }

  /**
   * Logs a trace-level formatted message with lazily supplied parameters using the shared root logger.
   *
   * @param msg the message format string
   * @param paramSuppliers the suppliers providing parameter values
   */
  public static void trace(final String msg, final Supplier<?>... paramSuppliers) {
    globalLogger.get().trace(msg, paramSuppliers);
  }

  /**
   * Logs a debug-level message using the shared root logger.
   *
   * @param msg the message to log
   */
  public static void debug(final String msg) {
    globalLogger.get().debug(msg);
  }

  /**
   * Logs a debug-level formatted message with one argument using the shared root logger.
   *
   * @param msg the message format string
   * @param arg the message argument
   */
  public static void debug(final String msg, final Object arg) {
    globalLogger.get().debug(msg, arg);
  }

  /**
   * Logs a debug-level formatted message with two arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arg1 the first message argument
   * @param arg2 the second message argument
   */
  public static void debug(final String msg, final Object arg1, final Object arg2) {
    globalLogger.get().debug(msg, arg1, arg2);
  }

  /**
   * Logs a debug-level formatted message with arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arguments the message arguments
   */
  public static void debug(final String msg, final Object... arguments) {
    globalLogger.get().debug(msg, arguments);
  }

  /**
   * Logs a debug-level message supplied lazily using the shared root logger.
   *
   * @param msgSupplier the supplier providing the log message
   */
  public static void debug(final Supplier<?> msgSupplier) {
    globalLogger.get().debug(msgSupplier);
  }

  /**
   * Logs a debug-level formatted message with lazily supplied parameters using the shared root logger.
   *
   * @param msg the message format string
   * @param paramSuppliers the suppliers providing parameter values
   */
  public static void debug(final String msg, final Supplier<?>... paramSuppliers) {
    globalLogger.get().debug(msg, paramSuppliers);
  }

  /**
   * Logs an info-level message using the shared root logger.
   *
   * @param msg the message to log
   */
  public static void info(final String msg) {
    globalLogger.get().info(msg);
  }

  /**
   * Logs an info-level formatted message with one argument using the shared root logger.
   *
   * @param msg the message format string
   * @param arg the message argument
   */
  public static void info(final String msg, final Object arg) {
    globalLogger.get().info(msg, arg);
  }

  /**
   * Logs an info-level formatted message with two arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arg1 the first message argument
   * @param arg2 the second message argument
   */
  public static void info(final String msg, final Object arg1, final Object arg2) {
    globalLogger.get().info(msg, arg1, arg2);
  }

  /**
   * Logs an info-level formatted message with arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arguments the message arguments
   */
  public static void info(final String msg, final Object... arguments) {
    globalLogger.get().info(msg, arguments);
  }

  /**
   * Logs an info-level message supplied lazily using the shared root logger.
   *
   * @param msgSupplier the supplier providing the log message
   */
  public static void info(final Supplier<?> msgSupplier) {
    globalLogger.get().info(msgSupplier);
  }

  /**
   * Logs an info-level formatted message with lazily supplied parameters using the shared root logger.
   *
   * @param msg the message format string
   * @param paramSuppliers the suppliers providing parameter values
   */
  public static void info(final String msg, final Supplier<?>... paramSuppliers) {
    globalLogger.get().info(msg, paramSuppliers);
  }

  /**
   * Logs a warn-level message using the shared root logger.
   *
   * @param msg the message to log
   */
  public static void warn(final String msg) {
    globalLogger.get().warn(msg);
  }

  /**
   * Logs a warn-level formatted message with one argument using the shared root logger.
   *
   * @param msg the message format string
   * @param arg the message argument
   */
  public static void warn(final String msg, final Object arg) {
    globalLogger.get().warn(msg, arg);
  }

  /**
   * Logs a warn-level formatted message with two arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arg1 the first message argument
   * @param arg2 the second message argument
   */
  public static void warn(final String msg, final Object arg1, final Object arg2) {
    globalLogger.get().warn(msg, arg1, arg2);
  }

  /**
   * Logs a warn-level formatted message with arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arguments the message arguments
   */
  public static void warn(final String msg, final Object... arguments) {
    globalLogger.get().warn(msg, arguments);
  }

  /**
   * Logs a warn-level message supplied lazily using the shared root logger.
   *
   * @param msgSupplier the supplier providing the log message
   */
  public static void warn(final Supplier<?> msgSupplier) {
    globalLogger.get().warn(msgSupplier);
  }

  /**
   * Logs a warn-level formatted message with lazily supplied parameters using the shared root logger.
   *
   * @param msg the message format string
   * @param paramSuppliers the suppliers providing parameter values
   */
  public static void warn(final String msg, final Supplier<?>... paramSuppliers) {
    globalLogger.get().warn(msg, paramSuppliers);
  }

  /**
   * Logs an error-level message using the shared root logger.
   *
   * @param msg the message to log
   */
  public static void error(final String msg) {
    globalLogger.get().error(msg);
  }

  /**
   * Logs an error-level formatted message with one argument using the shared root logger.
   *
   * @param msg the message format string
   * @param arg the message argument
   */
  public static void error(final String msg, final Object arg) {
    globalLogger.get().error(msg, arg);
  }

  /**
   * Logs an error-level formatted message with two arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arg1 the first message argument
   * @param arg2 the second message argument
   */
  public static void error(final String msg, final Object arg1, final Object arg2) {
    globalLogger.get().error(msg, arg1, arg2);
  }

  /**
   * Logs an error-level formatted message with arguments using the shared root logger.
   *
   * @param msg the message format string
   * @param arguments the message arguments
   */
  public static void error(final String msg, final Object... arguments) {
    globalLogger.get().error(msg, arguments);
  }

  /**
   * Logs an error-level message supplied lazily using the shared root logger.
   *
   * @param msgSupplier the supplier providing the log message
   */
  public static void error(final Supplier<?> msgSupplier) {
    globalLogger.get().error(msgSupplier);
  }

  /**
   * Logs an error-level formatted message with lazily supplied parameters using the shared root logger.
   *
   * @param msg the message format string
   * @param paramSuppliers the suppliers providing parameter values
   */
  public static void error(final String msg, final Supplier<?>... paramSuppliers) {
    globalLogger.get().error(msg, paramSuppliers);
  }
}