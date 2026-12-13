package com.lothrazar.cyclic.lib.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Small TOML backed config spec with the same builder style as the forge/neoforge config spec.
 */
public class ModConfigSpec {

  private static final Logger LOGGER = LoggerFactory.getLogger("cyclic-config");
  private final List<ConfigValue<?>> values;
  private final Map<String, String> sectionComments;
  private Path path;

  private ModConfigSpec(List<ConfigValue<?>> values, Map<String, String> sectionComments) {
    this.values = values;
    this.sectionComments = sectionComments;
  }

  public List<ConfigValue<?>> getValues() {
    return values;
  }

  /** read from the file (if it exists), then write it back so new keys and comments are present */
  public void load(Path file) {
    this.path = file;
    Map<String, Object> raw = new LinkedHashMap<>();
    if (Files.exists(file)) {
      try {
        raw = TomlLite.parse(Files.readString(file, StandardCharsets.UTF_8));
      }
      catch (Exception e) {
        LOGGER.error("Could not read config file " + file + ", using defaults", e);
      }
    }
    for (ConfigValue<?> v : values) {
      Object o = raw.get(v.getPath());
      v.loadRaw(o);
    }
    save();
  }

  public void save() {
    if (path == null) {
      return;
    }
    try {
      Files.createDirectories(path.getParent());
      Files.writeString(path, TomlLite.write(values, sectionComments), StandardCharsets.UTF_8);
    }
    catch (IOException e) {
      LOGGER.error("Could not write config file " + path, e);
    }
  }

  public boolean isLoaded() {
    return path != null;
  }

  /** values 1.20.1 had hardcoded: same type as a config value but not part of any config file */
  public static IntValue fixed(int v) {
    return new IntValue("", v, v, v);
  }

  public static DoubleValue fixed(double v) {
    return new DoubleValue("", v, v, v);
  }

  public static BooleanValue fixed(boolean v) {
    return new BooleanValue("", v);
  }

  public static ConfigValue<String> fixed(String v) {
    return new ConfigValue<>("", v, String.class);
  }

  public static class Builder {

    private final List<ConfigValue<?>> values = new ArrayList<>();
    private final List<String> currentPath = new ArrayList<>();
    private final Map<String, String> sectionComments = new LinkedHashMap<>();
    private String pendingComment = null;

    public Builder comment(String... comment) {
      String c = String.join("\n", comment);
      pendingComment = pendingComment == null ? c : pendingComment + "\n" + c;
      return this;
    }

    public Builder translation(String key) {
      return this;
    }

    public Builder worldRestart() {
      return this;
    }

    public Builder gameRestart() {
      return this;
    }

    public Builder push(String path) {
      for (String p : path.split("\\.")) {
        currentPath.add(p);
      }
      if (pendingComment != null) {
        sectionComments.put(String.join(".", currentPath), pendingComment);
        pendingComment = null;
      }
      return this;
    }

    public Builder push(List<String> path) {
      return push(String.join(".", path));
    }

    public Builder pop() {
      return pop(1);
    }

    public Builder pop(int count) {
      for (int i = 0; i < count; i++) {
        currentPath.remove(currentPath.size() - 1);
      }
      return this;
    }

    private String fullPath(String key) {
      if (currentPath.isEmpty()) {
        return key;
      }
      return String.join(".", currentPath) + "." + key;
    }

    private <V extends ConfigValue<?>> V add(V v) {
      v.comment = pendingComment;
      pendingComment = null;
      values.add(v);
      return v;
    }

    public BooleanValue define(String path, boolean defaultValue) {
      return add(new BooleanValue(fullPath(path), defaultValue));
    }

    public ConfigValue<String> define(String path, String defaultValue) {
      return add(new ConfigValue<>(fullPath(path), defaultValue, String.class));
    }

    @SuppressWarnings("unchecked")
    public <T> ConfigValue<T> define(String path, T defaultValue) {
      if (defaultValue instanceof Boolean b) {
        return (ConfigValue<T>) define(path, b.booleanValue());
      }
      return add(new ConfigValue<>(fullPath(path), defaultValue, (Class<T>) defaultValue.getClass()));
    }

    public IntValue defineInRange(String path, int defaultValue, int min, int max) {
      return add(new IntValue(fullPath(path), defaultValue, min, max));
    }

    public LongValue defineInRange(String path, long defaultValue, long min, long max) {
      return add(new LongValue(fullPath(path), defaultValue, min, max));
    }

    public DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
      return add(new DoubleValue(fullPath(path), defaultValue, min, max));
    }

    public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
      return add(new ListValue<T>(fullPath(path), defaultValue, elementValidator));
    }

    public <T> ConfigValue<List<? extends T>> defineList(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
      return defineList(path, defaultSupplier.get(), elementValidator);
    }

    public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Supplier<T> newElement, Predicate<Object> elementValidator) {
      return defineList(path, defaultValue, elementValidator);
    }

    public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue, Supplier<T> newElement, Predicate<Object> elementValidator) {
      return defineList(path, defaultValue, elementValidator);
    }

    public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
      return defineList(path, defaultValue, elementValidator);
    }

    public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue) {
      return add(new EnumValue<>(fullPath(path), defaultValue));
    }

    public ModConfigSpec build() {
      return new ModConfigSpec(Collections.unmodifiableList(new ArrayList<>(values)), sectionComments);
    }
  }

  public static class ConfigValue<T> implements Supplier<T> {

    protected final String path;
    protected final T defaultValue;
    protected final Class<?> type;
    protected T value;
    String comment;

    ConfigValue(String path, T defaultValue, Class<?> type) {
      this.path = path;
      this.defaultValue = defaultValue;
      this.type = type;
      this.value = defaultValue;
    }

    public String getPath() {
      return path;
    }

    public List<String> getPathList() {
      return Arrays.asList(path.split("\\."));
    }

    public String getComment() {
      return comment;
    }

    @Override
    public T get() {
      return value;
    }

    public T getAsBoolean() {
      return value;
    }

    public T getDefault() {
      return defaultValue;
    }

    public void set(T value) {
      this.value = value;
    }

    public void save() {}

    @SuppressWarnings("unchecked")
    void loadRaw(Object raw) {
      if (raw == null) {
        value = defaultValue;
        return;
      }
      Object conv = convert(raw);
      if (conv == null) {
        LOGGER.warn("Invalid config value for " + path + ": " + raw + ", using default");
        value = defaultValue;
      }
      else {
        value = (T) conv;
      }
    }

    protected Object convert(Object raw) {
      if (type.isInstance(raw)) {
        return raw;
      }
      if (type == String.class) {
        return String.valueOf(raw);
      }
      return null;
    }

    public Object toRaw() {
      return value;
    }

    public String rangeComment() {
      return null;
    }
  }

  public static class BooleanValue extends ConfigValue<Boolean> {

    BooleanValue(String path, boolean defaultValue) {
      super(path, defaultValue, Boolean.class);
    }

    public boolean getAsBooleanValue() {
      return get();
    }

    @Override
    protected Object convert(Object raw) {
      if (raw instanceof Boolean) {
        return raw;
      }
      if (raw instanceof String s && (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false"))) {
        return Boolean.parseBoolean(s);
      }
      return null;
    }
  }

  public static class IntValue extends ConfigValue<Integer> {

    final int min, max;

    IntValue(String path, int defaultValue, int min, int max) {
      super(path, defaultValue, Integer.class);
      this.min = min;
      this.max = max;
    }

    public int getAsInt() {
      return get();
    }

    @Override
    protected Object convert(Object raw) {
      if (raw instanceof Number n) {
        long l = n.longValue();
        if (l < min || l > max) {
          return null;
        }
        return (int) l;
      }
      return null;
    }

    @Override
    public String rangeComment() {
      return "Range: " + (min == Integer.MIN_VALUE ? "> " + min : min + " ~ " + max);
    }
  }

  public static class LongValue extends ConfigValue<Long> {

    final long min, max;

    LongValue(String path, long defaultValue, long min, long max) {
      super(path, defaultValue, Long.class);
      this.min = min;
      this.max = max;
    }

    public long getAsLong() {
      return get();
    }

    @Override
    protected Object convert(Object raw) {
      if (raw instanceof Number n) {
        long l = n.longValue();
        if (l < min || l > max) {
          return null;
        }
        return l;
      }
      return null;
    }

    @Override
    public String rangeComment() {
      return "Range: " + min + " ~ " + max;
    }
  }

  public static class DoubleValue extends ConfigValue<Double> {

    final double min, max;

    DoubleValue(String path, double defaultValue, double min, double max) {
      super(path, defaultValue, Double.class);
      this.min = min;
      this.max = max;
    }

    public double getAsDouble() {
      return get();
    }

    @Override
    protected Object convert(Object raw) {
      if (raw instanceof Number n) {
        double d = n.doubleValue();
        if (d < min || d > max) {
          return null;
        }
        return d;
      }
      return null;
    }

    @Override
    public String rangeComment() {
      return "Range: " + min + " ~ " + max;
    }
  }

  public static class EnumValue<V extends Enum<V>> extends ConfigValue<V> {

    EnumValue(String path, V defaultValue) {
      super(path, defaultValue, defaultValue.getDeclaringClass());
    }

    @Override
    protected Object convert(Object raw) {
      if (raw instanceof String s) {
        for (Object c : type.getEnumConstants()) {
          if (((Enum<?>) c).name().equalsIgnoreCase(s)) {
            return c;
          }
        }
      }
      return null;
    }

    @Override
    public Object toRaw() {
      return value.name();
    }

    @Override
    public String rangeComment() {
      return "Allowed Values: " + String.join(", ", Arrays.stream(type.getEnumConstants()).map(e -> ((Enum<?>) e).name()).toList());
    }
  }

  public static class ListValue<T> extends ConfigValue<List<? extends T>> {

    private final Predicate<Object> validator;

    ListValue(String path, List<? extends T> defaultValue, Predicate<Object> validator) {
      super(path, Collections.unmodifiableList(new ArrayList<>(defaultValue)), List.class);
      this.validator = validator;
    }

    @Override
    protected Object convert(Object raw) {
      if (raw instanceof List<?> list) {
        List<Object> out = new ArrayList<>();
        for (Object o : list) {
          if (validator.test(o)) {
            out.add(o);
          }
        }
        return Collections.unmodifiableList(out);
      }
      return null;
    }
  }
}
