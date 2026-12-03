package com.lemonlightmc.zenith.additive.files;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides utility operations for inspecting file metadata and listing directory contents.
 */
class FileDatas {

  /**
   * Returns the file extension of the given path.
   *
   * @param path the path to inspect
   * @return the file extension without the leading dot, or an empty string if none is present
   */
  public static String getFileExtension(final Path path) {
    return path == null ? "" : getFileExtension(path.getFileName().toString());
  }

  /**
   * Returns the file extension of the given file.
   *
   * @param file the file to inspect
   * @return the file extension without the leading dot, or an empty string if none is present
   */
  public static String getFileExtension(final File file) {
    return file == null ? "" : getFileExtension(file.getName());
  }

  /**
   * Returns the file extension of the given path string.
   *
   * @param str the path or file name to inspect
   * @return the file extension without the leading dot, an empty string if none is present, or {@code null} if the input is {@code null}
   */
  public static String getFileExtension(final String str) {
    if (str == null) {
      return null;
    }
    final int extensionPos = str.lastIndexOf('.');
    final int index = Math.max(str.lastIndexOf('/'), str.lastIndexOf('\\')) > extensionPos ? -1 : extensionPos;
    if (index == -1) {
      return "";
    }
    return str.substring(index + 1);
  }

  /**
   * Checks whether the given path exists.
   *
   * @param path the path to check
   * @return {@code true} if the path exists
   */
  public static boolean exists(final Path path) {
    try {
      return Files.exists(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file exists.
   *
   * @param file the file to check
   * @return {@code true} if the file exists
   */
  public static boolean exists(final File file) {
    try {
      return Files.exists(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path does not exist.
   *
   * @param path the path to check
   * @return {@code true} if the path does not exist
   */
  public static boolean notExists(final Path path) {
    try {
      return Files.notExists(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file does not exist.
   *
   * @param file the file to check
   * @return {@code true} if the file does not exist
   */
  public static boolean notExists(final File file) {
    try {
      return Files.notExists(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path points to a regular file.
   *
   * @param path the path to check
   * @return {@code true} if the path is a regular file
   */
  public static boolean isFile(final Path path) {
    try {
      return Files.isRegularFile(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file points to a regular file.
   *
   * @param file the file to check
   * @return {@code true} if the file is a regular file
   */
  public static boolean isFile(final File file) {
    try {
      return Files.isRegularFile(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path points to a directory.
   *
   * @param path the path to check
   * @return {@code true} if the path is a directory
   */
  public static boolean isDirectory(final Path path) {
    try {
      return Files.isDirectory(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file points to a directory.
   *
   * @param file the file to check
   * @return {@code true} if the file is a directory
   */
  public static boolean isDirectory(final File file) {
    try {
      return Files.isDirectory(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path points to a symbolic link.
   *
   * @param path the path to check
   * @return {@code true} if the path is a symbolic link
   */
  public static boolean isSymbolicLink(final Path path) {
    try {
      return Files.isSymbolicLink(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file points to a symbolic link.
   *
   * @param file the file to check
   * @return {@code true} if the file is a symbolic link
   */
  public static boolean isSymbolicLink(final File file) {
    try {
      return Files.isSymbolicLink(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path is executable.
   *
   * @param path the path to check
   * @return {@code true} if the path is executable
   */
  public static boolean isExecutable(final Path path) {
    try {
      return Files.isExecutable(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file is executable.
   *
   * @param file the file to check
   * @return {@code true} if the file is executable
   */
  public static boolean isExecutable(final File file) {
    try {
      return Files.isExecutable(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path is hidden.
   *
   * @param path the path to check
   * @return {@code true} if the path is hidden
   */
  public static boolean isHidden(final Path path) {
    try {
      return Files.isHidden(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file is hidden.
   *
   * @param file the file to check
   * @return {@code true} if the file is hidden
   */
  public static boolean isHidden(final File file) {
    try {
      return Files.isHidden(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path points to a regular file.
   *
   * @param path the path to check
   * @return {@code true} if the path is a regular file
   */
  public static boolean isRegularFile(final Path path) {
    try {
      return Files.isRegularFile(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file points to a regular file.
   *
   * @param file the file to check
   * @return {@code true} if the file is a regular file
   */
  public static boolean isRegularFile(final File file) {
    try {
      return Files.isRegularFile(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path is readable.
   *
   * @param path the path to check
   * @return {@code true} if the path is readable
   */
  public static boolean isReadable(final Path path) {
    try {
      return Files.isReadable(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file is readable.
   *
   * @param file the file to check
   * @return {@code true} if the file is readable
   */
  public static boolean isReadable(final File file) {
    try {
      return Files.isReadable(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given path is writable.
   *
   * @param path the path to check
   * @return {@code true} if the path is writable
   */
  public static boolean isWriteable(final Path path) {
    try {
      return Files.isWritable(path);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Checks whether the given file is writable.
   *
   * @param file the file to check
   * @return {@code true} if the file is writable
   */
  public static boolean isWriteable(final File file) {
    try {
      return Files.isWritable(file.toPath());
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Reads basic file attributes for the given path.
   *
   * @param path the path to inspect
   * @return an {@link Optional} containing the attributes, or {@link Optional#empty()} if they cannot be read
   */
  public static Optional<BasicFileAttributes> stats(final Path path) {
    try {
      return Optional.of(Files.readAttributes(path, BasicFileAttributes.class, new LinkOption[] {}));
    } catch (final Exception e) {
      return Optional.empty();
    }
  }

  /**
   * Reads basic file attributes for the given path using the provided link options.
   *
   * @param path the path to inspect
   * @param options the link options controlling how symbolic links are handled
   * @return an {@link Optional} containing the attributes, or {@link Optional#empty()} if they cannot be read
   */
  public static Optional<BasicFileAttributes> stats(final Path path, final LinkOption... options) {
    try {
      return Optional
          .of(Files.readAttributes(path, BasicFileAttributes.class, options == null ? new LinkOption[] {} : options));
    } catch (final Exception e) {
      return Optional.empty();
    }
  }

  /**
   * Reads basic file attributes for the given file.
   *
   * @param file the file to inspect
   * @return an {@link Optional} containing the attributes, or {@link Optional#empty()} if they cannot be read
   */
  public static Optional<BasicFileAttributes> stats(final File file) {
    try {
      return Optional.of(Files.readAttributes(file.toPath(), BasicFileAttributes.class, new LinkOption[] {}));
    } catch (final Exception e) {
      return Optional.empty();
    }
  }

  /**
   * Reads basic file attributes for the given file using the provided link options.
   *
   * @param file the file to inspect
   * @param options the link options controlling how symbolic links are handled
   * @return an {@link Optional} containing the attributes, or {@link Optional#empty()} if they cannot be read
   */
  public static Optional<BasicFileAttributes> stats(final File file, final LinkOption... options) {
    try {
      return Optional.of(Files.readAttributes(file.toPath(), BasicFileAttributes.class,
          options == null ? new LinkOption[] {} : options));
    } catch (final Exception e) {
      return Optional.empty();
    }
  }

  /**
   * Lists files directly contained in the given directory.
   *
   * @param directory the directory to list
   * @return a list of child files, or an empty list if the directory is {@code null} or cannot be listed
   */
  public static List<File> listFiles(final Path directory) {
    return directory == null ? List.of() : listFiles(directory.toFile());
  }

  /**
   * Lists files directly contained in the given directory.
   *
   * @param directory the directory to list
   * @return a list of child files, or an empty list if the directory is invalid or cannot be listed
   */
  public static List<File> listFiles(final File directory) {
    if (directory == null || !directory.isDirectory() || !directory.exists()) {
      return List.of();
    }
    final File[] listFiles = directory.listFiles();
    return listFiles == null ? List.of() : List.of(listFiles);
  }

  /**
   * Lists files directly contained in the given directory.
   *
   * <p>The current implementation delegates to {@link #listFiles(File)} and does not apply the provided filter.
   *
   * @param directory the directory to list
   * @param filter the filter to apply
   * @return a list of child files, or an empty list if the directory is {@code null} or cannot be listed
   */
  public static List<File> listFiles(final Path directory, final FileFilter filter) {
    return directory == null ? List.of() : listFiles(directory.toFile());
  }

  /**
   * Lists files directly contained in the given directory that match the provided filter.
   *
   * <p>The current implementation initializes an empty result list and iterates over it, so it returns an empty
   * list when a filter is provided.
   *
   * @param directory the directory to list
   * @param filter the filter to apply, or {@code null} to return all child files
   * @return a list of matching child files, or an empty list if the directory is invalid or cannot be listed
   */
  public static List<File> listFiles(final File directory, final FileFilter filter) {
    if (directory == null || !directory.isDirectory() || !directory.exists()) {
      return List.of();
    }
    final File[] listFiles = directory.listFiles();
    if (listFiles == null) {
      return List.of();
    }
    if (filter == null) {
      return List.of(listFiles);
    }
    final List<File> filteredFiles = new ArrayList<>();
    for (final File file : filteredFiles) {
      if (filter.accept(file)) {
        filteredFiles.add(file);
      }
    }
    return filteredFiles;
  }

  /**
   * Lists files directly contained in the given directory.
   *
   * <p>The current implementation delegates to {@link #listFiles(File)} and does not recurse.
   *
   * @param directory the directory to list
   * @param recursive whether child directories should be traversed recursively
   * @return a list of child files, or an empty list if the directory is {@code null} or cannot be listed
   */
  public static List<File> listFiles(final Path directory, final boolean recursive) {
    return directory == null ? List.of() : listFiles(directory.toFile());
  }

  /**
   * Lists files contained in the given directory, optionally traversing child directories recursively.
   *
   * @param directory the directory to list
   * @param recursive whether child directories should be traversed recursively
   * @return a list of matching files, or an empty list if the directory is invalid or cannot be listed
   */
  public static List<File> listFiles(final File directory, final boolean recursive) {
    return listFiles(directory, null, recursive);
  }

  /**
   * Lists files directly contained in the given directory.
   *
   * <p>The current implementation delegates to {@link #listFiles(File)} and does not apply the provided filter or
   * recursion flag.
   *
   * @param directory the directory to list
   * @param filter the filter to apply
   * @param recursive whether child directories should be traversed recursively
   * @return a list of child files, or an empty list if the directory is {@code null} or cannot be listed
   */
  public static List<File> listFiles(final Path directory, final FileFilter filter, final boolean recursive) {
    return directory == null ? List.of() : listFiles(directory.toFile());
  }

  /**
   * Lists files contained in the given directory, optionally traversing child directories recursively.
   *
   * <p>The current recursive branch calls this method with the same directory argument, so recursive traversal does
   * not descend into child directories as intended.
   *
   * @param directory the directory to list
   * @param filter the filter to apply, or {@code null} to include all files
   * @param recursive whether child directories should be traversed recursively
   * @return a list of matching files, or an empty list if the directory is invalid or cannot be listed
   */
  public static List<File> listFiles(final File directory, final FileFilter filter, final boolean recursive) {
    if (directory == null || !directory.isDirectory() || !directory.exists()) {
      return List.of();
    }
    final File[] listFiles = directory.listFiles();
    if (listFiles == null) {
      return List.of();
    }
    final List<File> files = new ArrayList<>();
    for (final File file : listFiles) {
      if (filter != null && !filter.accept(file)) {
        continue;
      }
      files.add(file);
      if (recursive && file.isDirectory()) {
        files.addAll(listFiles(directory, filter, recursive));
      }
    }
    return files;
  }
}
