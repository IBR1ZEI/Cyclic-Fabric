package com.lothrazar.cyclic.lib.event;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Tiny annotation driven event bus. Events are posted from mixins and Fabric callbacks.
 */
public class IEventBus {

  private static final Logger LOGGER = LoggerFactory.getLogger("cyclic-events");

  private record Listener(EventPriority priority, boolean receiveCanceled, Class<?> type, Consumer<Event> call) {}

  private final List<Listener> listeners = new ArrayList<>();
  private final Map<Class<?>, Listener[]> cache = new ConcurrentHashMap<>();

  /** register all {@link SubscribeEvent} methods of the object, or static methods if a class is passed */
  public void register(Object target) {
    boolean isStatic = target instanceof Class<?>;
    Class<?> clazz = isStatic ? (Class<?>) target : target.getClass();
    MethodHandles.Lookup lookup = MethodHandles.lookup();
    for (Method m : clazz.getMethods()) {
      SubscribeEvent ann = m.getAnnotation(SubscribeEvent.class);
      if (ann == null || m.getParameterCount() != 1 || Modifier.isStatic(m.getModifiers()) != isStatic) {
        continue;
      }
      Class<?> type = m.getParameterTypes()[0];
      if (!Event.class.isAssignableFrom(type)) {
        continue;
      }
      try {
        m.setAccessible(true);
        MethodHandle mh = lookup.unreflect(m);
        if (!isStatic) {
          mh = mh.bindTo(target);
        }
        final MethodHandle handle = mh;
        addListener(ann.priority(), ann.receiveCanceled(), type, e -> {
          try {
            handle.invoke(e);
          }
          catch (RuntimeException ex) {
            throw ex;
          }
          catch (Throwable t) {
            throw new RuntimeException(t);
          }
        });
      }
      catch (IllegalAccessException e) {
        LOGGER.error("Cannot register event handler " + m, e);
      }
    }
  }

  @SuppressWarnings("unchecked")
  public <T extends Event> void addListener(Class<T> type, Consumer<T> consumer) {
    addListener(EventPriority.NORMAL, false, type, e -> consumer.accept((T) e));
  }

  @SuppressWarnings("unchecked")
  public <T extends Event> void addListener(EventPriority priority, Class<T> type, Consumer<T> consumer) {
    addListener(priority, false, type, e -> consumer.accept((T) e));
  }

  private synchronized void addListener(EventPriority p, boolean rc, Class<?> type, Consumer<Event> call) {
    listeners.add(new Listener(p, rc, type, call));
    listeners.sort(Comparator.comparing(Listener::priority));
    cache.clear();
  }

  public <T extends Event> T post(T event) {
    Listener[] ls = cache.computeIfAbsent(event.getClass(), c -> listeners.stream().filter(l -> l.type().isAssignableFrom(c)).toArray(Listener[]::new));
    for (Listener l : ls) {
      if (!l.receiveCanceled() && event instanceof ICancellableEvent ce && ce.isCanceled()) {
        continue;
      }
      l.call().accept(event);
    }
    return event;
  }
}
