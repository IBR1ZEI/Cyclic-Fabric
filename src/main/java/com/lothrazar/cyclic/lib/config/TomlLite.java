package com.lothrazar.cyclic.lib.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal TOML reader/writer: sections, booleans, numbers, strings and arrays of those.
 */
class TomlLite {

  static Map<String, Object> parse(String text) {
    Map<String, Object> out = new LinkedHashMap<>();
    String section = "";
    String[] lines = text.split("\r?\n");
    for (int i = 0; i < lines.length; i++) {
      String line = stripComment(lines[i]).trim();
      if (line.isEmpty()) {
        continue;
      }
      if (line.startsWith("[") && !line.contains("=")) {
        section = unquoteKey(line.substring(1, line.lastIndexOf(']')).trim());
        continue;
      }
      int eq = indexOfUnquoted(line, '=');
      if (eq < 0) {
        continue;
      }
      String key = unquoteKey(line.substring(0, eq).trim());
      String val = line.substring(eq + 1).trim();
      if (val.startsWith("[")) {
        //multi line arrays
        StringBuilder sb = new StringBuilder(val);
        while (!balanced(sb.toString()) && i + 1 < lines.length) {
          i++;
          sb.append(' ').append(stripComment(lines[i]).trim());
        }
        val = sb.toString();
      }
      String full = section.isEmpty() ? key : section + "." + key;
      out.put(full, parseValue(val));
    }
    return out;
  }

  private static boolean balanced(String s) {
    int depth = 0;
    boolean q = false;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) {
        q = !q;
      }
      else if (!q && c == '[') {
        depth++;
      }
      else if (!q && c == ']') {
        depth--;
      }
    }
    return depth <= 0;
  }

  private static String unquoteKey(String k) {
    if (k.startsWith("\"") && k.endsWith("\"") && k.length() >= 2) {
      return k.substring(1, k.length() - 1);
    }
    return k.replace("\"", "");
  }

  private static int indexOfUnquoted(String s, char ch) {
    boolean q = false;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '"') {
        q = !q;
      }
      else if (c == ch && !q) {
        return i;
      }
    }
    return -1;
  }

  private static String stripComment(String line) {
    boolean q = false;
    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c == '"' && (i == 0 || line.charAt(i - 1) != '\\')) {
        q = !q;
      }
      else if (c == '#' && !q) {
        return line.substring(0, i);
      }
    }
    return line;
  }

  private static Object parseValue(String v) {
    v = v.trim();
    if (v.startsWith("[")) {
      List<Object> list = new ArrayList<>();
      String inner = v.substring(1, v.lastIndexOf(']'));
      StringBuilder cur = new StringBuilder();
      boolean q = false;
      for (int i = 0; i < inner.length(); i++) {
        char c = inner.charAt(i);
        if (c == '"' && (i == 0 || inner.charAt(i - 1) != '\\')) {
          q = !q;
          cur.append(c);
        }
        else if (c == ',' && !q) {
          if (!cur.toString().isBlank()) {
            list.add(parseValue(cur.toString()));
          }
          cur.setLength(0);
        }
        else {
          cur.append(c);
        }
      }
      if (!cur.toString().isBlank()) {
        list.add(parseValue(cur.toString()));
      }
      return list;
    }
    if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
      return v.substring(1, v.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");
    }
    if (v.equals("true") || v.equals("false")) {
      return Boolean.parseBoolean(v);
    }
    try {
      if (v.contains(".") || v.contains("e") || v.contains("E")) {
        return Double.parseDouble(v);
      }
      return Long.parseLong(v);
    }
    catch (NumberFormatException e) {
      return v;
    }
  }

  static String write(List<ModConfigSpec.ConfigValue<?>> values, Map<String, String> sectionComments) {
    StringBuilder sb = new StringBuilder();
    String currentSection = null;
    for (ModConfigSpec.ConfigValue<?> v : values) {
      String path = v.getPath();
      int dot = path.lastIndexOf('.');
      String section = dot < 0 ? "" : path.substring(0, dot);
      String key = dot < 0 ? path : path.substring(dot + 1);
      if (!section.equals(currentSection)) {
        currentSection = section;
        if (!section.isEmpty()) {
          sb.append('\n');
          String sc = sectionComments.get(section);
          if (sc != null) {
            for (String l : sc.split("\n")) {
              sb.append('#').append(l.startsWith(" ") ? "" : " ").append(l).append('\n');
            }
          }
          sb.append('[').append(section).append("]\n");
        }
      }
      if (v.getComment() != null) {
        for (String l : v.getComment().split("\n")) {
          sb.append("\t#").append(l.startsWith(" ") ? "" : " ").append(l).append('\n');
        }
      }
      if (v.rangeComment() != null) {
        sb.append("\t# ").append(v.rangeComment()).append('\n');
      }
      sb.append('\t').append(key).append(" = ").append(format(v.toRaw())).append('\n');
    }
    return sb.toString();
  }

  private static String format(Object o) {
    if (o instanceof String s) {
      return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
    if (o instanceof List<?> list) {
      StringBuilder sb = new StringBuilder("[");
      for (int i = 0; i < list.size(); i++) {
        if (i > 0) {
          sb.append(", ");
        }
        sb.append(format(list.get(i)));
      }
      return sb.append(']').toString();
    }
    return String.valueOf(o);
  }
}
