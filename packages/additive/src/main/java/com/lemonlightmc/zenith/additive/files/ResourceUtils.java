package com.lemonlightmc.zenith.additive.files;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStream;
import java.io.Reader;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.ResourceBundle;

import com.lemonlightmc.zenith.additive.logger.GlobalLogger;

/**
 * Utility methods for accessing and managing classpath resources and properties.
 */
public class ResourceUtils {

  /**
   * Resolves a classpath resource to a URL.
   *
   * @param path the classpath resource path
   * @return the resource URL, or {@code null} if the path is invalid or the resource cannot be resolved
   */
  public static URL getResourceURL(final String path) {
    if (path == null || path.isEmpty()) {
      return null;
    }
    try {
      return ResourceUtils.class.getClassLoader().getResource(path);
    } catch (final Exception e) {
      return null;
    }
  }

  /**
   * Resolves a classpath resource to a URL.
   *
   * @param path the classpath resource path
   * @return the resource URL, or {@code null} if the path is {@code null} or the resource cannot be resolved
   */
  public static URL getResourceURL(final Path path) {
    return path == null ? null : getResourceURL(path.toString());
  }

  /**
   * Resolves a classpath resource to a file.
   *
   * @param path the classpath resource path
   * @return the resource file, or {@code null} if the resource cannot be resolved as a file
   */
  public static File getResourceFile(final String path) {
    try {
      final URL url = getResourceURL(path);
      return url == null ? null : new File(url.toURI());
    } catch (final Exception e) {
      return null;
    }
  }

  /**
   * Resolves a classpath resource to a file.
   *
   * @param path the classpath resource path
   * @return the resource file, or {@code null} if the path is {@code null} or the resource cannot be resolved
   */
  public static File getResourceFile(final Path path) {
    return path == null ? null : getResourceFile(path.toString());
  }

  /**
   * Opens a buffered input stream for a classpath resource.
   *
   * @param path the classpath resource path
   * @return a buffered input stream for the resource, or {@code null} if the resource cannot be opened
   */
  public static BufferedInputStream getResourceStream(final String path) {
    try {
      final URL url = getResourceURL(path);
      return url == null ? null : FileUtils.createInputStream(url.openStream());
    } catch (final Exception e) {
      return null;
    }
  }

  /**
   * Opens a reader for a classpath resource.
   *
   * @param path the classpath resource path
   * @return a reader for the resource, or {@code null} if the resource cannot be opened
   */
  public static Reader getResourceReader(final String path) {
    try {
      final URL url = getResourceURL(path);
      if (url == null) {
        return null;
      }
      return FileUtils.createReader(url.openStream());
    } catch (final Exception e) {
      return null;
    }
  }

  /**
   * Copies a resource file to a target file.
   *
   * @param inFile the source file
   * @param target the destination file
   * @return a {@link FileResult} describing the outcome of the copy operation
   */
  public static FileResult saveResource(final File inFile, final File target) {
    return FileUtils.copy(inFile, target);
  }

  /**
   * Copies a resource stream to a target file.
   *
   * @param in the source input stream
   * @param target the destination file
   * @return a {@link FileResult} describing the outcome of the copy operation
   */
  public static FileResult saveResource(final InputStream in, final File target) {
    return FileUtils.copy(in, target);
  }

  /**
   * Checks whether a classpath resource exists at the given path.
   *
   * @param path the classpath resource path
   * @return {@code true} if the resource exists
   */
  public static boolean hasResource(final String path) {
    return getResourceURL(path) != null;
  }

  /**
   * Checks whether a classpath resource exists at the given path.
   *
   * @param path the classpath resource path
   * @return {@code true} if the path is not {@code null} and the resource exists
   */
  public static boolean hasResource(final Path path) {
    return path != null && getResourceURL(path.toString()) != null;
  }

  /**
   * Resolves all classpath resources matching the given path.
   *
   * @param path the classpath resource path
   * @return a list of matching resource URLs, or an empty list if none are found
   */
  public static List<URL> getResourcesURLs(final String path) {
    final Iterator<URL> urls = getResourcesIterator(path);
    if (urls == null) {
      return List.of();
    }
    final ArrayList<URL> l = new ArrayList<>();
    while (urls.hasNext())
      l.add(urls.next());
    return l;
  }

  /**
   * Returns an iterator over classpath resources matching the given path.
   *
   * @param path the classpath resource path
   * @return an iterator over matching resource URLs, or an empty iterator if the path is invalid or lookup fails
   */
  public static Iterator<URL> getResourcesIterator(final String path) {
    if (path == null || path.isEmpty()) {
      return Collections.emptyListIterator();
    }
    try {
      return ResourceUtils.class.getClassLoader().getResources(path).asIterator();
    } catch (final Exception e) {
      return Collections.emptyListIterator();
    }
  }

  /**
   * Lists files contained in the resolved classpath resource directory for the given path.
   *
   * @param path the classpath resource path
   * @return a list of files in the resolved resource directory, or an empty list if it cannot be resolved
   */
  public static List<File> getResourcesFiles(final String path) {
    return FileUtils.listFiles(getResourceFile(path));
  }

  /**
   * Loads properties from a classpath resource.
   *
   * @param resourcePath the classpath resource path
   * @return the loaded properties, or {@code null} if the resource cannot be found or read
   */
  public static Properties loadPropertiesFromJar(final String resourcePath) {
    final Properties props = new Properties();
    try (InputStream in = getResourceStream(resourcePath)) {
      if (in == null)
        return null;
      props.load(FileUtils.createReader(in));
      return props;
    } catch (final Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Loads properties from a {@code .properties} file.
   *
   * @param file the file to load
   * @return the loaded properties, or {@code null} if the file is invalid or cannot be read
   */
  public static Properties loadProperties(final File file) {
    if (!file.exists() || !file.isFile() || !file.getAbsolutePath().endsWith(".properties")) {
      return null;
    }
    final Properties props = new Properties();
    try (BufferedReader reader = FileUtils.createReader(file)) {
      props.load(reader);
      return props;
    } catch (final Exception e) {
      GlobalLogger.warn("Failed to read properties from: " + file.getPath());
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Loads properties from a {@code .properties} path.
   *
   * <p>The current implementation returns {@code null} when {@link FileUtils#isFile(Path)} reports that the path is a
   * file, so it only proceeds for paths that exist, are not reported as files, and end with {@code .properties}.
   *
   * @param path the path to load
   * @return the loaded properties, or {@code null} if the path is rejected or cannot be read
   */
  public static Properties loadProperties(final Path path) {
    if (!FileUtils.exists(path) || FileUtils.isFile(path) || !path.toAbsolutePath().endsWith(".properties")) {
      return null;
    }
    final Properties props = new Properties();
    try (BufferedReader reader = FileUtils.createReader(path)) {
      props.load(reader);
      return props;
    } catch (final Exception e) {
      GlobalLogger.warn("Failed to read properties from: " + path);
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Saves properties to an existing {@code .properties} file in sorted key order.
   *
   * <p>The current implementation only writes when the target file already exists, is a regular file, and has a
   * {@code .properties} extension.
   *
   * @param props the properties to save
   * @param file the destination file
   */
  public static void savePropertiesToFile(final Properties props, final File file) {
    if (!file.exists() || !file.isFile() || !file.getAbsolutePath().endsWith(".properties")) {
      return;
    }
    try (BufferedWriter writer = FileUtils.createWriter(file)) {
      final List<String> keys = new ArrayList<>(props.stringPropertyNames());
      Collections.sort(keys);
      for (final String key : keys) {
        writer.write(key + "=" + props.getProperty(key));
        writer.newLine();
      }
    } catch (final Exception e) {
      GlobalLogger.warn("Failed to save properties to: " + file.getPath());
      e.printStackTrace();
    }
  }

  /**
   * Retrieves a string value from a resource bundle.
   *
   * @param bundle the resource bundle to read from
   * @param key the key to look up
   * @return the string value, or {@code null} if the key cannot be resolved
   */
  public static String getResourceBundleString(final ResourceBundle bundle, final String key) {
    try {
      return bundle.getString(key);
    } catch (final Exception e) {
      return null;
    }
  }

  /**
   * Retrieves a string value from a resource bundle, falling back to a default value.
   *
   * @param bundle the resource bundle to read from
   * @param key the key to look up
   * @param def the default value to return when the key cannot be resolved or resolves to {@code null}
   * @return the resolved string value, or {@code def} if unavailable
   */
  public static String getResourceBundleString(final ResourceBundle bundle, final String key, final String def) {
    try {
      final String value = bundle.getString(key);
      return value != null ? value : def;
    } catch (final Exception e) {
      return def;
    }
  }

  /**
   * Checks whether a resource bundle contains the given key.
   *
   * @param bundle the resource bundle to inspect
   * @param key the key to look up
   * @return {@code true} if the bundle contains the key; {@code false} if not or if lookup fails
   */
  public static boolean resourceBundleContainsKey(final ResourceBundle bundle, final String key) {
    try {
      return bundle.containsKey(key);
    } catch (final Exception e) {
      return false;
    }
  }

  /**
   * Returns the number of keys in a resource bundle.
   *
   * @param bundle the resource bundle to inspect
   * @return the number of keys, or {@code 0} if the bundle cannot be inspected
   */
  public static int getResourceBundleSize(final ResourceBundle bundle) {
    try {
      return bundle.keySet().size();
    } catch (final Exception e) {
      return 0;
    }
  }

  /**
   * Returns the keys contained in a resource bundle.
   *
   * @param bundle the resource bundle to inspect
   * @return a list of bundle keys, or an empty list if the bundle cannot be inspected
   */
  public static List<String> getResourceBundleKeys(final ResourceBundle bundle) {
    try {
      return new ArrayList<>(bundle.keySet());
    } catch (final Exception e) {
      return List.of();
    }
  }

  /**
   * Returns the values contained in a resource bundle in key-set iteration order.
   *
   * @param bundle the resource bundle to inspect
   * @return a list of bundle values, or an empty list if the bundle cannot be inspected
   */
  public static List<String> getResourceBundleValues(final ResourceBundle bundle) {
    try {
      final List<String> values = new ArrayList<>();
      for (final String key : bundle.keySet()) {
        values.add(bundle.getString(key));
      }
      return values;
    } catch (final Exception e) {
      return List.of();
    }
  }

  /**
   * Converts a resource bundle to a {@link Properties} instance.
   *
   * @param bundle the resource bundle to convert
   * @return a properties instance containing the bundle entries, or {@code null} if conversion fails
   */
  public static Properties resourceBundleToProperties(final ResourceBundle bundle) {
    final Properties props = new Properties();
    try {
      for (final String key : bundle.keySet()) {
        props.setProperty(key, bundle.getString(key));
      }
    } catch (final Exception e) {
      return null;
    }
    return props;
  }
}
