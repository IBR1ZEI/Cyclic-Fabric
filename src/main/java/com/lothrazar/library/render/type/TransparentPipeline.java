package com.lothrazar.library.render.type;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import com.lothrazar.library.FutureLibMod;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.resources.Identifier;

/**
 * 26.4: with the "Improved Transparency" option on, all blended custom geometry is drawn in the order-independent
 * transparency passes, and a render type without a pipeline for each {@link OitStage} throws there. So every blended
 * pipeline of this mod is a family: the classic one plus one per stage.
 */
public final class TransparentPipeline implements Function<@Nullable OitStage, RenderPipeline> {

  private final RenderPipeline classic;
  private final Map<OitStage, RenderPipeline> oit = new EnumMap<>(OitStage.class);

  /**
   * @param base
   *          supplies a fresh builder with the shader, vertex format and culling
   * @param depth
   *          depth state of the classic pipeline, empty for no depth test
   * @param seeThrough
   *          if the geometry is visible through blocks; the OIT stages never write depth
   */
  private TransparentPipeline(String name, Supplier<RenderPipeline.Builder> base, BlendFunction blend, Optional<DepthStencilState> depth, boolean seeThrough) {
    this.classic = base.get()
        .withLocation(Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "pipeline/" + name))
        .withColorTargetState(new ColorTargetState(blend))
        .withDepthStencilState(depth)
        .build();
    for (OitStage stage : OitStage.values()) {
      RenderPipeline.Builder builder = base.get()
          .withSnippet(switch (stage) {
            case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
            case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
            case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
          })
          .withLocation(Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "pipeline/oit_" + stage.name().toLowerCase(Locale.ROOT) + "_" + name));
      if (seeThrough) {
        builder.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false));
      }
      this.oit.put(stage, builder.build());
    }
  }

  /** Depth tested like the rest of the world. */
  public static TransparentPipeline depthTested(String name, Supplier<RenderPipeline.Builder> base, BlendFunction blend) {
    return new TransparentPipeline(name, base, blend, Optional.of(DepthStencilState.DEFAULT), false);
  }

  /** Always visible, and leaves the depth buffer alone. */
  public static TransparentPipeline noDepth(String name, Supplier<RenderPipeline.Builder> base, BlendFunction blend) {
    return new TransparentPipeline(name, base, blend, Optional.empty(), true);
  }

  /** Always visible, but writes its depth. */
  public static TransparentPipeline alwaysPass(String name, Supplier<RenderPipeline.Builder> base, BlendFunction blend) {
    return new TransparentPipeline(name, base, blend, Optional.of(new DepthStencilState(CompareOp.ALWAYS_PASS, true)), true);
  }

  /** The vanilla world text pipeline (see RenderPipelines.text): textured, lit by the lightmap and fogged. */
  public static RenderPipeline.Builder worldText() {
    return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withBindGroupLayout(BindGroupLayouts.FOG)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
        .withVertexShader("core/text")
        .withFragmentShader("core/text")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withShaderDefine("AFFECTED_BY_FOG_AND_LIGHT");
  }

  /** The vanilla lines pipeline (see RenderPipelines.lines). */
  public static RenderPipeline.Builder lines() {
    return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/rendertype_lines")
        .withFragmentShader("core/rendertype_lines")
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
        .withPrimitiveTopology(PrimitiveTopology.LINES);
  }

  @Override
  public RenderPipeline apply(@Nullable OitStage stage) {
    return stage == null ? classic : oit.get(stage);
  }

  public RenderSetup.RenderSetupBuilder setup() {
    return RenderSetup.builder(this);
  }

  public void register(com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent event) {
    event.registerPipeline(classic);
    oit.values().forEach(event::registerPipeline);
  }
}
