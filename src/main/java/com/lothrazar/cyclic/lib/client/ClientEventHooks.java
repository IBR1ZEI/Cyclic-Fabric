package com.lothrazar.cyclic.lib.client;

import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import com.lothrazar.cyclic.lib.client.event.CustomBlockOutlineRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import com.lothrazar.cyclic.lib.client.event.ExtractBlockOutlineRenderStateEvent;
import com.lothrazar.cyclic.lib.client.event.RenderLevelStageEvent;
import com.lothrazar.cyclic.lib.client.event.ScreenEvent;
import com.lothrazar.cyclic.lib.event.NeoForge;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Fires cyclic's client event shims from Fabric API callbacks.
 */
public class ClientEventHooks {

  public static void init() {
    ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> {
      if (be instanceof TileBlockEntityCyclic t) {
        t.onLoad();
      }
    });
    ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, level) -> {
      if (be instanceof TileBlockEntityCyclic t) {
        t.onChunkUnloaded();
      }
    });
    // 26.2: END_MAIN runs after the frame's submits were drawn and has no buffer source any more; world overlays
    // are submitted in COLLECT_SUBMITS instead, after entities and block entities.
    LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> NeoForge.EVENT_BUS.post(new RenderLevelStageEvent.AfterLevel(ctx.levelRenderer(), ctx.levelState(), ctx.poseStack(), ctx.submitNodeCollector())));
    LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((ctx, outline) -> {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit)) {
        return true;
      }
      ExtractBlockOutlineRenderStateEvent event = new ExtractBlockOutlineRenderStateEvent(ctx.levelRenderer(), mc.level, outline.pos(), mc.level.getBlockState(outline.pos()),
          hit, outline.isTranslucent(), mc.gameRenderer.mainCamera(), ctx.levelState());
      NeoForge.EVENT_BUS.post(event);
      boolean suppress = event.isCanceled();
      for (CustomBlockOutlineRenderer r : event.getCustomRenderers()) {
        suppress |= r.render(outline, ctx.submitNodeCollector(), ctx.poseStack(), outline.isTranslucent(), ctx.levelState());
      }
      return !suppress;
    });
    ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
      ScreenMouseEvents.allowMouseClick(screen).register((s, info) -> !NeoForge.EVENT_BUS.post(new ScreenEvent.MouseButtonPressed.Pre(s, info)).isCanceled());
      ScreenMouseEvents.allowMouseRelease(screen).register((s, info) -> !NeoForge.EVENT_BUS.post(new ScreenEvent.MouseButtonReleased.Pre(s, info)).isCanceled());
    });
  }
}
