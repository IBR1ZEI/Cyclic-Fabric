package com.lothrazar.cyclic.test.client;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Fabric only filters client game tests by mod id, and all of ours share one. This picks tests by class name:
 * {@code -Dcyclic.clientTests=screens,worldrender} (set by {@code gradlew runClientGameTest -PclientTests=...}).
 * A name is the class simple name without the {@code ClientGameTest} suffix, case ignored. Unset runs all.
 */
public final class ClientTestFilter {

  public static final String PROPERTY = "cyclic.clientTests";
  private static final String SUFFIX = "clientgametest";
  private static final Logger LOGGER = LoggerFactory.getLogger("cyclic-tests");

  private ClientTestFilter() {}

  /** Call first in runTest: returns true (and logs) when the test is filtered out. */
  public static boolean skip(FabricClientGameTest test) {
    String value = System.getProperty(PROPERTY);
    if (value == null || value.isBlank()) {
      return false;
    }
    Set<String> wanted = Arrays.stream(value.split(","))
        .map(s -> s.trim().toLowerCase(Locale.ROOT))
        .filter(s -> !s.isEmpty())
        .collect(Collectors.toSet());
    // a typo would otherwise skip everything and still pass
    Set<String> known = FabricLoader.getInstance()
        .getEntrypointContainers("fabric-client-gametest", FabricClientGameTest.class).stream()
        .map(c -> shortName(c.getEntrypoint()))
        .collect(Collectors.toSet());
    for (String name : wanted) {
      if (!known.contains(name)) {
        throw new IllegalArgumentException("Unknown client game test '" + name + "' in " + PROPERTY + "; known: " + known);
      }
    }
    if (wanted.contains(shortName(test))) {
      return false;
    }
    LOGGER.info("Skipping client game test {} ({}={})", test.getClass().getSimpleName(), PROPERTY, value);
    return true;
  }

  private static String shortName(FabricClientGameTest test) {
    String name = test.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    return name.endsWith(SUFFIX) ? name.substring(0, name.length() - SUFFIX.length()) : name;
  }
}
