package com.lemonlightmc.zenith.additive.files;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Provides high-level file utility methods for creating readers, writers, and streams.
 */
public class FileUtils extends FileOperations {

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
    if (path == null || notExists(path)) {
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
    if (file == null || notExists(file)) {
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
    if (path == null || notExists(path)) {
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
    if (file == null || notExists(file)) {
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
    if (path == null || notExists(path)) {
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
    if (file == null || notExists(file)) {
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
    if (path == null || notExists(path)) {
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
    if (file == null || notExists(file)) {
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
}
