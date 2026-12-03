package com.lemonlightmc.zenith.additive.files;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.additive.logger.GlobalLogger;

/**
 * Provides file reading, writing, copying, moving, and stream-creation operations.
 */
class FileOperations extends FileDatas {

  /**
   * Reads the entire contents of a file as a UTF-8 string.
   *
   * @param path the path to read
   * @return the file contents, or {@code null} if the path is {@code null} or the file cannot be read
   */
  public static String readString(final Path path) {
    if (path == null) {
      return null;
    }
    try {
      return Files.readString(path, StandardCharsets.UTF_8);
    } catch (final Exception ex) {
      return null;
    }
  }

  /**
   * Reads the entire contents of a file as a UTF-8 string.
   *
   * @param file the file to read
   * @return the file contents, or {@code null} if the file is {@code null} or cannot be read
   */
  public static String readString(final File file) {
    if (file == null) {
      return null;
    }
    try {
      return Files.readString(file.toPath(), StandardCharsets.UTF_8);
    } catch (final Exception ex) {
      return null;
    }
  }

  /**
   * Reads all lines from a file using UTF-8 encoding.
   *
   * @param path the path to read
   * @return the file lines, or {@code null} if the path is {@code null} or the file cannot be read
   */
  public static List<String> readLines(final Path path) {
    if (path == null) {
      return null;
    }
    try {
      return Files.readAllLines(path, StandardCharsets.UTF_8);
    } catch (final Exception ex) {
      return null;
    }
  }

  /**
   * Reads all lines from a file using UTF-8 encoding.
   *
   * @param file the file to read
   * @return the file lines, or {@code null} if the file is {@code null} or cannot be read
   */
  public static List<String> readLines(final File file) {
    if (file == null) {
      return null;
    }
    try {
      return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
    } catch (final Exception ex) {
      return null;
    }
  }

  /**
   * Reads all bytes from a file.
   *
   * @param path the path to read
   * @return the file bytes, or {@code null} if the path is {@code null} or the file cannot be read
   */
  public static byte[] readBytes(final Path path) {
    if (path == null) {
      return null;
    }
    try {
      return Files.readAllBytes(path);
    } catch (final Exception ex) {
      return null;
    }
  }

  /**
   * Reads a file as a UTF-8 string, preserving line breaks as {@code '\n'}.
   *
   * @param path the path to read
   * @return the file contents, or {@code null} if the path is {@code null} or the file cannot be read
   */
  public static String readFile(final Path path) {
    return readFile(path, StandardCharsets.UTF_8);
  }

  /**
   * Reads a file using the given charset, preserving line breaks as {@code '\n'}.
   *
   * @param path the path to read
   * @param charset the charset to use when decoding the file
   * @return the file contents, or {@code null} if the path is {@code null} or the file cannot be read
   */
  public static String readFile(final Path path, final Charset charset) {
    if (path == null) {
      return null;
    }
    try (BufferedReader input = createReader(path, charset)) {
      final StringBuilder builder = new StringBuilder();
      String line;
      while ((line = input.readLine()) != null) {
        builder.append(line);
        builder.append('\n');
      }
      input.close();
      return builder.toString();
    } catch (final Exception e) {
      GlobalLogger.warn("Failed to read File: " + path.toString());
      return null;
    }
  }

  /**
   * Writes bytes to a file, creating parent directories and replacing any existing content.
   *
   * @param path the destination path
   * @param text the bytes to write
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult write(final Path path, final byte[] text) {
    if (path == null) {
      return FileResult.invalid("Path must not be null");
    }
    if (text == null) {
      return FileResult.invalid("Text must not be null");
    }
    try {
      mkdirs(path.toFile());
      Files.write(path, text, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
      return FileResult.successful();
    } catch (final Exception ex) {
      return FileResult.failed("Failed to write to file: " + ex.getMessage());
    }
  }

  /**
   * Writes lines of text to a file using UTF-8, creating parent directories and replacing any existing content.
   *
   * @param path the destination path
   * @param text the lines to write
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult write(final Path path, final Iterable<? extends CharSequence> text) {
    if (path == null) {
      return FileResult.invalid("Path must not be null");
    }
    if (text == null) {
      return FileResult.invalid("Text must not be null");
    }
    try {
      mkdirs(path.toFile());
      Files.write(path, text, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING,
          StandardOpenOption.CREATE);
      return FileResult.successful();
    } catch (final Exception ex) {
      return FileResult.failed("Failed to write to file: " + ex.getMessage());
    }
  }

  /**
   * Writes text to a file using UTF-8, creating parent directories and replacing any existing content.
   *
   * @param path the destination path
   * @param text the text to write
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult write(final Path path, final String text) {
    if (path == null) {
      return FileResult.invalid("Path must not be null");
    }
    if (text == null) {
      return FileResult.invalid("Text must not be null");
    }
    try {
      mkdirs(path.toFile());
      Files.writeString(path, text, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING,
          StandardOpenOption.CREATE);
      return FileResult.successful();
    } catch (final Exception ex) {
      return FileResult.failed("Failed to write to file: " + ex.getMessage());
    }
  }

  /**
   * Appends bytes to a file, creating parent directories and the file if necessary.
   *
   * @param path the destination path
   * @param text the bytes to append
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult append(final Path path, final byte[] text) {
    if (path == null) {
      return FileResult.invalid("Path must not be null");
    }
    if (text == null) {
      return FileResult.invalid("Text must not be null");
    }
    try {
      mkdirs(path.toFile());
      Files.write(path, text, StandardOpenOption.APPEND, StandardOpenOption.CREATE);
      return FileResult.successful();
    } catch (final Exception ex) {
      return FileResult.failed("Failed to append to file: " + ex.getMessage());
    }
  }

  /**
   * Appends lines of text to a file using UTF-8, creating parent directories and the file if necessary.
   *
   * @param path the destination path
   * @param text the lines to append
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult append(final Path path, final Iterable<? extends CharSequence> text) {
    if (path == null) {
      return FileResult.invalid("Path must not be null");
    }
    if (text == null) {
      return FileResult.invalid("Text must not be null");
    }
    try {
      mkdirs(path.toFile());
      Files.write(path, text, StandardCharsets.UTF_8, StandardOpenOption.APPEND, StandardOpenOption.CREATE);
      return FileResult.successful();
    } catch (final Exception ex) {
      return FileResult.failed("Failed to append to file: " + ex.getMessage());
    }
  }

  /**
   * Appends text to a file using UTF-8, creating parent directories and the file if necessary.
   *
   * @param path the destination path
   * @param text the text to append
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult append(final Path path, final String text) {
    if (path == null) {
      return FileResult.invalid("Path must not be null");
    }
    if (text == null) {
      return FileResult.invalid("Text must not be null");
    }
    try {
      mkdirs(path.toFile());
      Files.writeString(path, text, StandardCharsets.UTF_8, StandardOpenOption.APPEND, StandardOpenOption.CREATE);
      return FileResult.successful();
    } catch (final Exception ex) {
      return FileResult.failed("Failed to append to file: " + ex.getMessage());
    }
  }

  /**
   * Deletes a file or directory recursively.
   *
   * <p>Symbolic links are deleted as links rather than traversed. Missing paths are treated as successful.
   *
   * @param path the path to delete
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult delete(final Path path) {
    try {
      if (path == null || Files.notExists(path)) {
        return FileResult.successful();
      }
      if (Files.isDirectory(path) && !FileUtils.isSymbolicLink(path)) {
        for (final File f : FileUtils.listFiles(path.toFile())) {
          if (!FileUtils.isSymbolicLink(f.toPath()) && !delete(f.toPath()).success()) {
            return FileResult.failed("Failed to delete file (in directory): " + f);
          }
        }
      }
      Files.delete(path);
      return FileResult.successful();
    } catch (final Exception e) {
      return FileResult.failed("Failed to delete file: " + e.getMessage());
    }
  }

  /**
   * Ensures that the parent directories for the given file path exist.
   *
   * @param file the file path whose parent directories should be created
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult mkdirs(final String file) {
    if (file == null || file.isEmpty()) {
      return FileResult.invalid("File path must not be null or empty");
    }
    return mkdirs(new File(file));
  }

  /**
   * Ensures that the parent directories for the given path exist.
   *
   * @param file the path whose parent directories should be created
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult mkdirs(final Path file) {
    if (file == null) {
      return FileResult.invalid("File path must not be null");
    }
    return mkdirs(file.toFile());
  }

  /**
   * Ensures that the parent directories for the given file exist.
   *
   * @param file the file whose parent directories should be created
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult mkdirs(final File file) {
    if (file == null) {
      return FileResult.invalid("File path must not be null");
    }
    try {
      if (file.exists()) {
        return FileResult.successful();
      }
      final File canonFile = file.getCanonicalFile();
      final File parent = canonFile.getParentFile();
      if (parent != null && (parent.mkdirs() || parent.exists())) {
        return FileResult.successful();
      } else {
        return FileResult.failed("Failed to create parent directories: " + file);
      }
    } catch (final Exception ex) {
      return FileResult.failed("Failed to create parent directories: " + ex.getMessage());
    }
  }

  /**
   * Moves a file or directory to a new location.
   *
   * @param srcFile the source path
   * @param destFile the destination path
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult moveFile(final Path srcFile, final Path destFile) {
    if (srcFile == null) {
      return FileResult.invalid("Source Path must exist and not be null");
    }
    if (destFile == null) {
      return FileResult.invalid("Destination Path must not be null");
    }
    return moveFile(srcFile.toFile(), destFile.toFile(), StandardCopyOption.COPY_ATTRIBUTES);
  }

  /**
   * Moves a file or directory to a new location using the provided copy options when a copy fallback is needed.
   *
   * @param srcFile the source path
   * @param destFile the destination path
   * @param copyOptions the copy options used if the move falls back to copying
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult moveFile(final Path srcFile, final Path destFile, final CopyOption... copyOptions) {
    if (srcFile == null) {
      return FileResult.invalid("Source Path must exist and not be null");
    }
    if (destFile == null) {
      return FileResult.invalid("Destination Path must not be null");
    }
    return moveFile(srcFile.toFile(), destFile.toFile(), copyOptions);
  }

  /**
   * Moves a file or directory to a new location.
   *
   * @param srcFile the source file
   * @param destFile the destination file
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult moveFile(final File srcFile, final File destFile) {
    return moveFile(srcFile, destFile, StandardCopyOption.COPY_ATTRIBUTES);
  }

  /**
   * Moves a file or directory to a new location using the provided copy options when a copy fallback is needed.
   *
   * <p>If a direct rename fails, the implementation attempts to copy the source to the destination and then delete the
   * source.
   *
   * @param srcFile the source file
   * @param destFile the destination file
   * @param copyOptions the copy options used if the move falls back to copying
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult moveFile(final File srcFile, final File destFile, final CopyOption... copyOptions) {
    if (srcFile == null || !srcFile.exists()) {
      return FileResult.invalid("Source File must exist and not be null");
    }
    if (destFile == null) {
      return FileResult.invalid("Destination File must not be null");
    }
    if (destFile.exists()) {
      delete(destFile.toPath());
    }
    final boolean rename = srcFile.renameTo(destFile);
    if (!rename) {
      if (!copy(srcFile, destFile, copyOptions).success() && !srcFile.delete()) {
        delete(destFile.toPath());
        return FileResult.failed("Failed to delete original file '" + srcFile + "' after copy to '" + destFile + "'");
      }
    }
    return FileResult.successful();
  }

  /**
   * Copies a file or directory to a destination, replacing existing files by default.
   *
   * @param src the source file or directory
   * @param dest the destination file or directory
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult copy(final File src, final File dest) {
    return copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
  }

  /**
   * Copies data from an input stream to a destination file, replacing existing files by default.
   *
   * @param src the input stream to read from
   * @param dest the destination file
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult copy(final InputStream src, final File dest) {
    return copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
  }

  /**
   * Copies a file or directory to a destination using the provided copy options.
   *
   * <p>When copying directories into a descendant path, the implementation builds an exclusion list to avoid recursive
   * copying of the destination tree.
   *
   * @param src the source file or directory
   * @param dest the destination file or directory
   * @param copyOptions the copy options passed to the underlying file copy operations
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult copy(final File src, final File dest, final CopyOption... copyOptions) {
    if (src == null) {
      return FileResult.invalid("Source File must not be null");
    }
    if (!src.exists()) {
      return FileResult.invalid("Source File must exist");
    }
    if (dest == null) {
      return FileResult.invalid("Destination File must not be null");
    }
    final String destCanonicalPath = getCanonical(src);
    final String srcCanonicalPath = getCanonical(dest);
    if (srcCanonicalPath != null && srcCanonicalPath.equals(destCanonicalPath)) {
      return FileResult.invalid("Source '" + src + "' and destination '" + dest + "' are the same");
    }
    final FileResult result = mkdirs(dest);
    if (!result.success())
      return result;

    if (src.isFile()) {
      try {
        if (dest.exists() && dest.isDirectory()) {
          return FileResult.invalid("Destination '" + dest + "' exists but is a directory");
        }
        Files.copy(src.toPath(), dest.toPath(), copyOptions);
        return FileResult.successful();
      } catch (final Exception e) {
        return FileResult.failed("Failed to copy file: " + e.getMessage());
      }
    } else if (src.isDirectory()) {
      if (dest.exists() && !dest.isDirectory()) {
        return FileResult.invalid("Destination '" + dest + "' exists but is not a directory");
      }
      try {
        final List<String> exclusionList = destCanonicalPath != null && srcCanonicalPath != null
            && destCanonicalPath.startsWith(srcCanonicalPath)
                ? createCopyExclusionList(src, dest)
                : null;
        doCopyDirectory(src, dest, exclusionList, copyOptions);
        return FileResult.successful();
      } catch (final Exception e) {
        return FileResult.failed("Failed to copy directory: " + e.getMessage());
      }
    } else {
      return FileResult.invalid("Source is neither a file nor a directory");
    }
  }

  /**
   * Copies data from an input stream to a destination file using the provided copy options.
   *
   * @param in the input stream to read from
   * @param dest the destination file
   * @param copyOptions the copy options passed to the underlying file copy operation
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult copy(final InputStream in, final File dest, final CopyOption... copyOptions) {
    if (in == null) {
      return FileResult.invalid("InputStream must not be null");
    }
    if (dest == null) {
      return FileResult.invalid("Destination File must not be null");
    }
    final FileResult result = mkdirs(dest);
    if (!result.success())
      return result;

    try {
      Files.copy(in, dest.toPath(), copyOptions);
      return FileResult.successful();
    } catch (final Exception e) {
      return FileResult.failed("Failed to copy file: " + e.getMessage());
    }
  }

  /**
   * Copies data from an input stream to a destination path using the provided copy options.
   *
   * @param in the input stream to read from
   * @param dest the destination path
   * @param copyOptions the copy options passed to the underlying file copy operation
   * @return a {@link FileResult} describing the outcome of the operation
   */
  public static FileResult copy(final InputStream in, final Path dest, final CopyOption... copyOptions) {
    if (in == null) {
      return FileResult.invalid("InputStream must not be null");
    }
    if (dest == null) {
      return FileResult.invalid("Destination File must not be null");
    }
    final FileResult result = mkdirs(dest.toFile());
    if (!result.success())
      return result;

    try {
      Files.copy(in, dest, copyOptions);
      return FileResult.successful();
    } catch (final Exception e) {
      return FileResult.failed("Failed to copy file: " + e.getMessage());
    }
  }

  /**
   * Creates a buffered reader for the given path using UTF-8.
   *
   * @param path the path to read
   * @return a buffered reader for the path
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the path is {@code null} or does not exist
   */
  public static BufferedReader createReader(final Path path) throws FileNotFoundException {
    return createReader(path, StandardCharsets.UTF_8);
  }

  /**
   * Creates a buffered reader for the given path using the provided charset.
   *
   * <p>If {@code charset} is non-null, the current implementation passes {@code null} to the underlying
   * {@link InputStreamReader}, which uses the platform default charset.
   *
   * @param path the path to read
   * @param charset the charset to use, or {@code null} to use UTF-8
   * @return a buffered reader for the path
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the path is {@code null} or does not exist
   */
  public static BufferedReader createReader(final Path path, final Charset charset) throws FileNotFoundException {
    if (path == null || FileUtils.notExists(path)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedReader(
        new InputStreamReader(new FileInputStream(path.toFile()), charset == null ? StandardCharsets.UTF_8 : null));
  }

  /**
   * Creates a buffered reader for the given file using UTF-8.
   *
   * @param file the file to read
   * @return a buffered reader for the file
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the file is {@code null} or does not exist
   */
  public static BufferedReader createReader(final File file) throws FileNotFoundException {
    return createReader(file, StandardCharsets.UTF_8);
  }

  /**
   * Creates a buffered reader for the given file using the provided charset.
   *
   * <p>If {@code charset} is non-null, the current implementation passes {@code null} to the underlying
   * {@link InputStreamReader}, which uses the platform default charset.
   *
   * @param file the file to read
   * @param charset the charset to use, or {@code null} to use UTF-8
   * @return a buffered reader for the file
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the file is {@code null} or does not exist
   */
  public static BufferedReader createReader(final File file, final Charset charset) throws FileNotFoundException {
    if (file == null || FileUtils.notExists(file)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedReader(
        new InputStreamReader(new FileInputStream(file), charset == null ? StandardCharsets.UTF_8 : null));
  }

  /**
   * Creates a buffered reader for the given input stream using UTF-8.
   *
   * @param stream the input stream to read
   * @return a buffered reader for the stream
   * @throws FileNotFoundException if the stream cannot be wrapped as declared by the method signature
   * @throws IllegalArgumentException if the stream is {@code null}
   */
  public static BufferedReader createReader(final InputStream stream) throws FileNotFoundException {
    return createReader(stream, StandardCharsets.UTF_8);
  }

  /**
   * Creates a buffered reader for the given input stream using the provided charset.
   *
   * <p>If {@code charset} is non-null, the current implementation passes {@code null} to the underlying
   * {@link InputStreamReader}, which uses the platform default charset.
   *
   * @param stream the input stream to read
   * @param charset the charset to use, or {@code null} to use UTF-8
   * @return a buffered reader for the stream
   * @throws FileNotFoundException if the stream cannot be wrapped as declared by the method signature
   * @throws IllegalArgumentException if the stream is {@code null}
   */
  public static BufferedReader createReader(final InputStream stream, final Charset charset)
      throws FileNotFoundException {
    if (stream == null) {
      throw new IllegalArgumentException("Stream must not be null");
    }
    return new BufferedReader(new InputStreamReader(stream, charset == null ? StandardCharsets.UTF_8 : null));
  }

  /**
   * Creates a buffered writer for the given path using UTF-8.
   *
   * @param path the path to write
   * @return a buffered writer for the path
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the path is {@code null} or does not exist
   */
  public static BufferedWriter createWriter(final Path path) throws FileNotFoundException {
    return createWriter(path, StandardCharsets.UTF_8);
  }

  /**
   * Creates a buffered writer for the given path using the provided charset.
   *
   * <p>If {@code charset} is non-null, the current implementation passes {@code null} to the underlying
   * {@link OutputStreamWriter}, which uses the platform default charset.
   *
   * @param path the path to write
   * @param charset the charset to use, or {@code null} to use UTF-8
   * @return a buffered writer for the path
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the path is {@code null} or does not exist
   */
  public static BufferedWriter createWriter(final Path path, final Charset charset) throws FileNotFoundException {
    if (path == null || FileUtils.notExists(path)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(path.toFile()), charset == null ? StandardCharsets.UTF_8 : null));
  }

  /**
   * Creates a buffered writer for the given file using UTF-8.
   *
   * @param file the file to write
   * @return a buffered writer for the file
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the file is {@code null} or does not exist
   */
  public static BufferedWriter createWriter(final File file) throws FileNotFoundException {
    return createWriter(file, StandardCharsets.UTF_8);
  }

  /**
   * Creates a buffered writer for the given file using the provided charset.
   *
   * <p>If {@code charset} is non-null, the current implementation passes {@code null} to the underlying
   * {@link OutputStreamWriter}, which uses the platform default charset.
   *
   * @param file the file to write
   * @param charset the charset to use, or {@code null} to use UTF-8
   * @return a buffered writer for the file
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the file is {@code null} or does not exist
   */
  public static BufferedWriter createWriter(final File file, final Charset charset) throws FileNotFoundException {
    if (file == null || FileUtils.notExists(file)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(file), charset == null ? StandardCharsets.UTF_8 : null));
  }

  /**
   * Creates a buffered writer for the given output stream using UTF-8.
   *
   * @param stream the output stream to write to
   * @return a buffered writer for the stream
   * @throws FileNotFoundException if the stream cannot be wrapped as declared by the method signature
   * @throws IllegalArgumentException if the stream is {@code null}
   */
  public static BufferedWriter createWriter(final OutputStream stream) throws FileNotFoundException {
    return createWriter(stream, StandardCharsets.UTF_8);
  }

  /**
   * Creates a buffered writer for the given output stream using the provided charset.
   *
   * <p>If {@code charset} is non-null, the current implementation passes {@code null} to the underlying
   * {@link OutputStreamWriter}, which uses the platform default charset.
   *
   * @param stream the output stream to write to
   * @param charset the charset to use, or {@code null} to use UTF-8
   * @return a buffered writer for the stream
   * @throws FileNotFoundException if the stream cannot be wrapped as declared by the method signature
   * @throws IllegalArgumentException if the stream is {@code null}
   */
  public static BufferedWriter createWriter(final OutputStream stream, final Charset charset)
      throws FileNotFoundException {
    if (stream == null) {
      throw new IllegalArgumentException("Stream must not be null");
    }
    return new BufferedWriter(new OutputStreamWriter(stream, charset == null ? StandardCharsets.UTF_8 : null));
  }

  /**
   * Creates a buffered input stream for the given path.
   *
   * @param path the path to read
   * @return a buffered input stream for the path
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the path is {@code null} or does not exist
   */
  public static BufferedInputStream createInputStream(final Path path)
      throws FileNotFoundException {
    if (path == null || FileUtils.notExists(path)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedInputStream(new FileInputStream(path.toFile()));
  }

  /**
   * Creates a buffered input stream for the given file.
   *
   * @param file the file to read
   * @return a buffered input stream for the file
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the file is {@code null} or does not exist
   */
  public static BufferedInputStream createInputStream(final File file)
      throws FileNotFoundException {
    if (file == null || FileUtils.notExists(file)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedInputStream(new FileInputStream(file));
  }

  /**
   * Wraps the given input stream in a buffered input stream.
   *
   * @param stream the input stream to wrap
   * @return a buffered input stream wrapping the provided stream
   * @throws FileNotFoundException if the stream cannot be wrapped as declared by the method signature
   * @throws IllegalArgumentException if the stream is {@code null}
   */
  public static BufferedInputStream createInputStream(final InputStream stream)
      throws FileNotFoundException {
    if (stream == null) {
      throw new IllegalArgumentException("Path must not be null");
    }
    return new BufferedInputStream(stream);
  }

  /**
   * Creates a buffered output stream for the given path.
   *
   * @param path the path to write
   * @return a buffered output stream for the path
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the path is {@code null} or does not exist
   */
  public static BufferedOutputStream createOutputStream(final Path path)
      throws FileNotFoundException {
    if (path == null || FileUtils.notExists(path)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedOutputStream(new FileOutputStream(path.toFile()));
  }

  /**
   * Creates a buffered output stream for the given file.
   *
   * @param file the file to write
   * @return a buffered output stream for the file
   * @throws FileNotFoundException if the file cannot be opened
   * @throws IllegalArgumentException if the file is {@code null} or does not exist
   */
  public static BufferedOutputStream createOutputStream(final File file)
      throws FileNotFoundException {
    if (file == null || FileUtils.notExists(file)) {
      throw new IllegalArgumentException("Path must not be null and exist");
    }
    return new BufferedOutputStream(new FileOutputStream(file));
  }

  /**
   * Wraps the given output stream in a buffered output stream.
   *
   * @param stream the output stream to wrap
   * @return a buffered output stream wrapping the provided stream
   * @throws FileNotFoundException if the stream cannot be wrapped as declared by the method signature
   * @throws IllegalArgumentException if the stream is {@code null}
   */
  public static BufferedOutputStream createOutputStream(final OutputStream stream)
      throws FileNotFoundException {
    if (stream == null) {
      throw new IllegalArgumentException("Path must not be null");
    }
    return new BufferedOutputStream(stream);
  }

  /**
   * Builds a list of canonical destination paths to exclude when copying a directory into itself.
   *
   * @param srcDir the source directory being copied
   * @param destDir the destination directory
   * @return a list of canonical paths to exclude, or {@code null} if the source directory has no children
   */
  private static List<String> createCopyExclusionList(final File srcDir, final File destDir) {
    final List<File> srcFiles = FileUtils.listFiles(srcDir);
    if (srcFiles.size() == 0) {
      return null;
    }
    final List<String> exclusionList = new ArrayList<>(srcFiles.size());
    for (final File srcFile : srcFiles) {
      exclusionList.add(getCanonical(new File(destDir, srcFile.getName())));
    }
    return exclusionList;
  }

  /**
   * Recursively copies the contents of a directory to a destination directory.
   *
   * @param srcDir the source directory
   * @param destDir the destination directory
   * @param exclusionList the canonical paths to exclude during copying, or {@code null}
   * @param copyOptions the copy options passed to file copy operations
   * @throws IOException if an I/O error occurs while copying files
   */
  private static void doCopyDirectory(final File srcDir, final File destDir,
      final List<String> exclusionList, final CopyOption... copyOptions) throws IOException {
    for (final File srcFile : FileUtils.listFiles(srcDir)) {
      final File destFile = new File(destDir, srcFile.getName());
      if (exclusionList != null && exclusionList.contains(getCanonical(srcDir))) {
        continue;
      }
      if (srcFile.isDirectory()) {
        doCopyDirectory(srcFile, destFile, exclusionList, copyOptions);
      } else {
        Files.copy(srcFile.toPath(), destFile.toPath(), copyOptions);
      }
    }
  }

  /**
   * Returns the canonical path of a file, or {@code null} if it cannot be resolved.
   *
   * @param file the file to resolve
   * @return the canonical path, or {@code null} if resolution fails
   */
  private static String getCanonical(final File file) {
    try {
      return file.getCanonicalPath();
    } catch (final Exception e) {
      return null;
    }
  }

  /**
   * Computes the MD5 hash of the given file and returns it as a hexadecimal string.
   *
   * @param path the path to hash
   * @return the hexadecimal MD5 hash, or {@code null} if the file cannot be read or hashed
   */
  public static String getHash(final Path path) {
    byte[] digest;
    try {
      digest = MessageDigest.getInstance("MD5").digest(Files.readAllBytes(path));
    } catch (final Exception ex) {
      return null;
    }
    return StringUtils.bytesToHex(digest);
  }

}
