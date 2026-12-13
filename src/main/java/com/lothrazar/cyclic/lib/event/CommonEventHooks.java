package com.lothrazar.cyclic.lib.event;

import com.lothrazar.cyclic.lib.event.entity.living.LivingDeathEvent;
import com.lothrazar.cyclic.lib.event.entity.player.AttackEntityEvent;
import com.lothrazar.cyclic.lib.event.entity.player.PlayerEvent;
import com.lothrazar.cyclic.lib.event.entity.player.PlayerInteractEvent;
import com.lothrazar.cyclic.lib.event.level.block.BreakBlockEvent;
import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.minecraft.world.InteractionResult;

/**
 * Fires cyclic's (NeoForge-shaped) gameplay events from Fabric API callbacks.
 * Events that have no Fabric callback are fired from mixins in com.lothrazar.cyclic.mixin.
 */
public class CommonEventHooks {

  public static void init() {
    ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> {
      if (be instanceof TileBlockEntityCyclic t) {
        t.onLoad();
      }
    });
    ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, level) -> {
      if (be instanceof TileBlockEntityCyclic t) {
        t.onChunkUnloaded();
      }
    });
    CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(dispatcher, selection, context)));
    AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, entity)).isCanceled() ? InteractionResult.FAIL : InteractionResult.PASS);
    UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
      PlayerInteractEvent.RightClickBlock ev = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos(), hit));
      return ev.isCanceled() ? ev.getCancellationResult() : InteractionResult.PASS;
    });
    UseItemCallback.EVENT.register((player, level, hand) -> {
      PlayerInteractEvent.RightClickItem ev = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickItem(player, hand));
      return ev.isCanceled() ? ev.getCancellationResult() : InteractionResult.PASS;
    });
    UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
      PlayerInteractEvent.EntityInteract ev = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, hand, entity));
      return ev.isCanceled() ? ev.getCancellationResult() : InteractionResult.PASS;
    });
    AttackBlockCallback.EVENT.register((player, level, hand, pos, dir) -> {
      PlayerInteractEvent.LeftClickBlock ev = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, dir));
      return ev.isCanceled() ? InteractionResult.FAIL : InteractionResult.PASS;
    });
    PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) -> !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, player)).isCanceled());
    ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !NeoForge.EVENT_BUS.post(new LivingDeathEvent(entity, source)).isCanceled());
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> NeoForge.EVENT_BUS.post(new PlayerEvent.Clone(newPlayer, oldPlayer, !alive)));
    EntityTrackingEvents.START_TRACKING.register((target, player) -> NeoForge.EVENT_BUS.post(new PlayerEvent.StartTracking(player, target)));
  }
}
