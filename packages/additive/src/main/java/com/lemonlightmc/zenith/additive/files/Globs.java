package com.lemonlightmc.zenith.additive.files;

import java.util.regex.PatternSyntaxException;

/**
 * Utility methods for converting glob patterns into regular expressions.
 */
public class Globs {
  /**
   * Prevents instantiation of this utility class.
   */
  private Globs() {
  }

  /** Characters that have special meaning in regular expressions and may require escaping. */
  private static final String regexMetaChars = ".^$+{[]|()";
  /** Characters that have special meaning in glob patterns. */
  private static final String globMetaChars = "\\*?[{";
  /** Sentinel value returned when reading past the end of a glob pattern. */
  private static char EOL = 0; // TBD

  /**
   * Checks whether a character is a regular-expression metacharacter.
   *
   * @param c the character to test
   * @return {@code true} if the character has special meaning in regular expressions
   */
  private static boolean isRegexMeta(final char c) {
    return regexMetaChars.indexOf(c) != -1;
  }

  /**
   * Checks whether a character is a glob metacharacter.
   *
   * @param c the character to test
   * @return {@code true} if the character has special meaning in glob patterns
   */
  private static boolean isGlobMeta(final char c) {
    return globMetaChars.indexOf(c) != -1;
  }

  /**
   * Returns the next character in a glob pattern, or the end-of-line sentinel.
   *
   * @param glob the glob pattern being parsed
   * @param i the index to read
   * @return the character at the given index, or {@link #EOL} if the index is past the end
   */
  private static char next(final String glob, final int i) {
    if (i < glob.length()) {
      return glob.charAt(i);
    }
    return EOL;
  }

  /**
   * Creates a regex pattern from the given glob expression.
   *
   * @param globPattern the glob expression to convert
   * @param isDos whether to use DOS-style path separators
   * @return the generated regular expression pattern
   * @throws PatternSyntaxException if the glob expression is malformed
   */
  public static String toRegexPattern(final String globPattern, final boolean isDos) {
    boolean inGroup = false;
    final StringBuilder regex = new StringBuilder("^");

    int i = 0;
    final int len = globPattern.length();
    while (i < len) {
      char c = globPattern.charAt(i++);
      switch (c) {
        case '\\':
          // escape special characters
          if (i == len) {
            throw new PatternSyntaxException("No character to escape",
                globPattern, i - 1);
          }
          final char next = globPattern.charAt(i++);
          if (isGlobMeta(next) || isRegexMeta(next)) {
            regex.append('\\');
          }
          regex.append(next);
          break;
        case '/':
          if (isDos) {
            regex.append("\\\\");
          } else {
            regex.append(c);
          }
          break;
        case '[':
          // don't match name separator in class
          if (isDos) {
            regex.append("[[^\\\\]&&[");
          } else {
            regex.append("[[^/]&&[");
          }
          if (next(globPattern, i) == '^') {
            // escape the regex negation char if it appears
            regex.append("\\^");
            i++;
          } else {
            // negation
            if (next(globPattern, i) == '!') {
              regex.append('^');
              i++;
            }
            // hyphen allowed at start
            if (next(globPattern, i) == '-') {
              regex.append('-');
              i++;
            }
          }
          boolean hasRangeStart = false;
          char last = 0;
          while (i < len) {
            c = globPattern.charAt(i++);
            if (c == ']') {
              break;
            }
            if (c == '/' || (isDos && c == '\\')) {
              throw new PatternSyntaxException("Explicit 'name separator' in class",
                  globPattern, i - 1);
            }
            // TBD: how to specify ']' in a class?
            if (c == '\\' || c == '[' ||
                c == '&' && next(globPattern, i) == '&') {
              // escape '\', '[' or "&&" for regex class
              regex.append('\\');
            }
            regex.append(c);

            if (c == '-') {
              if (!hasRangeStart) {
                throw new PatternSyntaxException("Invalid range",
                    globPattern, i - 1);
              }
              if ((c = next(globPattern, i++)) == EOL || c == ']') {
                break;
              }
              if (c < last) {
                throw new PatternSyntaxException("Invalid range",
                    globPattern, i - 3);
              }
              regex.append(c);
              hasRangeStart = false;
            } else {
              hasRangeStart = true;
              last = c;
            }
          }
          if (c != ']') {
            throw new PatternSyntaxException("Missing ']", globPattern, i - 1);
          }
          regex.append("]]");
          break;
        case '{':
          if (inGroup) {
            throw new PatternSyntaxException("Cannot nest groups",
                globPattern, i - 1);
          }
          regex.append("(?:(?:");
          inGroup = true;
          break;
        case '}':
          if (inGroup) {
            regex.append("))");
            inGroup = false;
          } else {
            regex.append('}');
          }
          break;
        case ',':
          if (inGroup) {
            regex.append(")|(?:");
          } else {
            regex.append(',');
          }
          break;
        case '*':
          if (next(globPattern, i) == '*') {
            // crosses directory boundaries
            regex.append(".*");
            i++;
          } else {
            // within directory boundary
            if (isDos) {
              regex.append("[^\\\\]*");
            } else {
              regex.append("[^/]*");
            }
          }
          break;
        case '?':
          if (isDos) {
            regex.append("[^\\\\]");
          } else {
            regex.append("[^/]");
          }
          break;

        default:
          if (isRegexMeta(c)) {
            regex.append('\\');
          }
          regex.append(c);
      }
    }

    if (inGroup) {
      throw new PatternSyntaxException("Missing '}", globPattern, i - 1);
    }

    return regex.append('$').toString();
  }
}
