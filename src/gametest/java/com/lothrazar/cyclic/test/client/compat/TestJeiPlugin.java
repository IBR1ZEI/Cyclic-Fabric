package com.lothrazar.cyclic.test.client.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** Test-only JEI plugin: hands the JEI runtime to {@link JeiCheck}. Registered under jei_mod_plugin. */
public class TestJeiPlugin implements IModPlugin {

  static volatile @Nullable IJeiRuntime runtime;

  @Override
  public Identifier getPluginUid() {
    return Identifier.fromNamespaceAndPath("cyclic-tests", "runtime");
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
    runtime = jeiRuntime;
  }

  @Override
  public void onRuntimeUnavailable() {
    runtime = null;
  }
}
