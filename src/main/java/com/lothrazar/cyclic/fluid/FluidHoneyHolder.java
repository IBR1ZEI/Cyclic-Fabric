package com.lothrazar.cyclic.fluid;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.FluidRegistry;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.library.fluid.GenericFluidBlock;
import com.lothrazar.library.item.BucketItemFlib;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import com.lothrazar.cyclic.lib.fluids.SoundActions;
import com.lothrazar.cyclic.lib.fluids.BaseFlowingFluid;
import com.lothrazar.cyclic.lib.fluids.FluidType;
import com.lothrazar.cyclic.lib.registries.DeferredBlock;
import com.lothrazar.cyclic.lib.registries.DeferredHolder;
import com.lothrazar.cyclic.lib.registries.DeferredItem;

import java.util.List;

public class FluidHoneyHolder {

  private static final String ID = "honey";
  public static final Identifier FLUID_STILL = Identifier.fromNamespaceAndPath("minecraft", "block/honey_block_top");
  public static final Identifier FLUID_FLOW = Identifier.fromNamespaceAndPath("minecraft", "block/honey_block_side");
  public static final int COLOR = 0xFFFFFF;

  public static final DeferredHolder<FluidType, FluidType> TYPE = FluidRegistry.FLUID_TYPES.register(ID,
      () -> new FluidType(
          FluidType.Properties.create().density(FluidRegistry.DENSITY_WATER + 100).viscosity(FluidRegistry.VISCOSITY_WATER + 1000).temperature(FluidRegistry.TEMP_WATER - 50)
              .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
              .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));

  public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> STILL = FluidRegistry.FLUID.register(ID, () -> new BaseFlowingFluid.Source(makeProperties()));
  public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING = FluidRegistry.FLUID.register(ID + "_flowing", () -> new BaseFlowingFluid.Flowing(makeProperties()));

  public static final DeferredBlock<GenericFluidBlock> BLOCK = BlockRegistry.BLOCKS.registerBlock(ID + "_block",
      props -> new GenericFluidBlock(STILL, props.liquid().replaceable().noCollision().strength(100.0F).noLootTable(),
          List.of(ent -> {
            ent.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
            ent.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
            ent.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 5));
            ent.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 5));
          })));

  public static final DeferredItem<Item> BUCKET = ItemRegistry.ITEMS.registerItem(ID + "_bucket",
      props -> new BucketItemFlib(STILL.get(), props));

  private static BaseFlowingFluid.Properties makeProperties() {
    return new BaseFlowingFluid.Properties(TYPE, STILL, FLOWING)
        .bucket(() -> BUCKET.get())
        .block(() -> BLOCK.get());
  }
}
