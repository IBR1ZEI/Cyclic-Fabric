package com.lothrazar.cyclic.test.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.registry.TextureRegistry;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.resources.Identifier;

/**
 * Every texture in {@link TextureRegistry} must exist in the loaded resources. A missing one renders as the
 * magenta and black placeholder (the fluid cable filter slot once pointed at a file that was never added).
 */
@SuppressWarnings("UnstableApiUsage")
public class TexturesClientGameTest implements FabricClientGameTest {

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    List<String> missing = context.computeOnClient(mc -> {
      List<String> found = new ArrayList<>();
      for (Field field : TextureRegistry.class.getFields()) {
        if (!Modifier.isStatic(field.getModifiers()) || field.getType() != Identifier.class) {
          continue;
        }
        Identifier id;
        try {
          id = (Identifier) field.get(null);
        }
        catch (IllegalAccessException e) {
          throw new AssertionError("cannot read TextureRegistry." + field.getName(), e);
        }
        if (mc.getResourceManager().getResource(id).isEmpty()) {
          found.add(field.getName() + " -> " + id);
        }
      }
      return found;
    });
    if (!missing.isEmpty()) {
      throw new AssertionError(missing.size() + " missing texture(s):\n  " + String.join("\n  ", missing));
    }
  }
}
