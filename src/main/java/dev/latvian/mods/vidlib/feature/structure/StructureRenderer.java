package dev.latvian.mods.vidlib.feature.structure;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.serialization.Codec;
import dev.latvian.mods.klib.render.KLibRenderTypes;
import dev.latvian.mods.klib.render.SubmitContext;
import dev.latvian.mods.klib.render.Submittable;
import dev.latvian.mods.klib.util.Async;
import dev.latvian.mods.klib.util.ID;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.util.VLBiomes;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class StructureRenderer {
	public static final Codec<StructureRenderer> GHOST_CODEC = ID.CODEC.xmap(StructureRenderer::createGhost, r -> r.id);
	private static final RenderType CUTOUT_STRUCTURE = createStructureRenderType("cutout_structure", RenderPipelines.CUTOUT_BLOCK, false);
	private static final RenderType TRANSLUCENT_STRUCTURE = createStructureRenderType("translucent_structure", RenderPipelines.TRANSLUCENT_BLOCK, true);
	private static final RenderType OUTLINE = KLibRenderTypes.outlineCull(TextureAtlas.LOCATION_BLOCKS);
	private static final Map<Identifier, StructureRenderer> RUNTIME_RENDERERS = new HashMap<>();
	private static final State EMPTY = new State(List.of(), List.of(), List.of(), List.of(), null, null, 0);
	private static Integer renderingAll = null;
	public final Identifier id;
	private final Supplier<StructureHolder> structureProvider;
	private final Map<Biome, State> buildCache = new Reference2ObjectOpenHashMap<>();
	public BlockPos origin;
	private State state;
	private Biome builtBiome;
	private boolean rendering;
	private int generation;
	public int outlineColor;

	private StructureRenderer(Identifier id, Supplier<StructureHolder> structureProvider) {
		this.id = id;
		this.structureProvider = structureProvider;
		this.origin = BlockPos.ZERO;
		this.outlineColor = 0;
	}

	private static RenderType createStructureRenderType(String name, RenderPipeline pipeline, boolean translucent) {
		var setup = RenderSetup.builder(pipeline)
			.useLightmap()
			.withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS, () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, false))
			.affectsCrumbling()
			.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE);

		if (translucent) {
			setup.sortOnUpload().setOitPipelines(RenderPipelines.OIT_TRANSLUCENT_BLOCK);
		}

		return RenderType.create(name, setup.createRenderSetup());
	}

	public static StructureRenderer create(Identifier id, Supplier<StructureHolder> structure) {
		var oldRenderer = RUNTIME_RENDERERS.get(id);

		if (oldRenderer != null) {
			oldRenderer.redraw();
		}

		var renderer = new StructureRenderer(id, structure);
		RUNTIME_RENDERERS.put(id, renderer);
		renderingAll = null;
		return renderer;
	}

	public static StructureRenderer create(Identifier id, Identifier structure) {
		return create(id, StructureHolder.refSupplier(structure));
	}

	private static StructureRenderer createGhost(Identifier structure) {
		return new StructureRenderer(structure, StructureHolder.refSupplier(structure));
	}

	@AutoInit(AutoInit.Type.CHUNKS_RELOADED)
	public static void redrawAll() {
		for (var renderer : RUNTIME_RENDERERS.values()) {
			renderer.redraw();
		}

		for (var ghostStructure : GhostStructure.LIST) {
			for (var part : ghostStructure.structures()) {
				part.structure().redraw();
			}
		}

		renderingAll = null;
	}

	public static void softRedrawAll() {
		for (var renderer : RUNTIME_RENDERERS.values()) {
			renderer.softRedraw();
		}

		for (var ghostStructure : GhostStructure.LIST) {
			for (var part : ghostStructure.structures()) {
				part.structure().softRedraw();
			}
		}

		renderingAll = null;
	}

	public static int getRenderingAll() {
		if (renderingAll == null) {
			int count = 0;

			for (var ghostStructure : GhostStructure.LIST) {
				for (var part : ghostStructure.structures()) {
					if (part.structure().rendering) {
						count++;
					}
				}
			}

			renderingAll = count;
		}

		return renderingAll;
	}

	public void preRender(StructureRendererData data) {
		ensureBuilt(data);
	}

	@Nullable
	public StructureHolder getStructure() {
		return structureProvider.get();
	}

	private void ensureBuilt(StructureRendererData data) {
		var biome = resolveBiome();

		if (state != null && builtBiome == biome) {
			return;
		}

		if (rendering) {
			return;
		}

		var cached = buildCache.get(biome);

		if (cached != null) {
			state = cached;
			builtBiome = biome;
			return;
		}

		var structure = structureProvider.get();

		if (structure == null || structure.empty()) {
			state = EMPTY;
			builtBiome = biome;
			return;
		}

		rendering = true;
		int currentGeneration = generation;
		var buildBiome = biome;

		Async.supply(() -> {
			try {
				return build(structure, data, buildBiome);
			} catch (Throwable ex) {
				VidLib.LOGGER.error("Error building structure renderer " + id, ex);
				return EMPTY;
			}
		}).thenAccept(result -> Minecraft.getInstance().execute(() -> {
			if (generation != currentGeneration) {
				return;
			}

			buildCache.put(buildBiome, result);
			state = result;
			builtBiome = buildBiome;
			rendering = false;
			renderingAll = null;
		}));
	}

	@Nullable
	public State getState() {
		return state;
	}

	private Biome resolveBiome() {
		var level = Minecraft.getInstance().level;

		if (level != null) {
			var holder = level.getBiome(origin);

			if (holder.isBound()) {
				return holder.value();
			}
		}

		return VLBiomes.VOID;
	}

	private State build(StructureHolder structure, StructureRendererData data, Biome biome) {
		var mc = Minecraft.getInstance();
		var quads = new ArrayList<CachedQuad>();
		var fluids = new ArrayList<FluidBlock>();
		var translucentQuads = new ArrayList<CachedQuad>();
		var translucentFluids = new ArrayList<FluidBlock>();
		var level = new StructureRendererLevel(structure.blocks(), data.skyLight(), data.blockLight(), biome);
		var modelRenderer = new ModelBlockRenderer(mc.options.ambientOcclusion().get(), data.cull(), mc.getBlockColors());
		var models = mc.getModelManager().getBlockStateModelSet();
		var fluidModels = mc.getModelManager().getFluidStateModelSet();
		var fluidRenderer = new FluidRenderer(fluidModels);

		float centerX = data.centerX() ? -structure.size().getX() / 2F : 0F;
		float centerY = data.centerY() ? -structure.size().getY() / 2F : 0F;
		float centerZ = data.centerZ() ? -structure.size().getZ() / 2F : 0F;

		for (var entry : structure.blocks().long2ObjectEntrySet()) {
			var pos = BlockPos.of(entry.getLongKey());
			var state = entry.getValue();
			var model = models.get(state);
			long seed = state.getSeed(pos);

			BlockQuadOutput output = (x, y, z, quad, instance) -> {
				var target = quad.materialInfo().layer() == ChunkSectionLayer.TRANSLUCENT ? translucentQuads : quads;
				target.add(CachedQuad.of(x + centerX, y + centerY, z + centerZ, quad, instance));
			};

			try {
				modelRenderer.tesselateBlock(output, pos.getX(), pos.getY(), pos.getZ(), level, pos, state, model, seed);
			} catch (Throwable ex) {
				VidLib.LOGGER.info("Error rendering structure block at " + pos, ex);
			}

			var fluid = state.getFluidState();

			if (!fluid.isEmpty()) {
				var translucent = fluidModels.get(fluid).layer() == ChunkSectionLayer.TRANSLUCENT;
				(translucent ? translucentFluids : fluids).add(new FluidBlock(pos, state, fluid));
			}
		}

		return new State(quads, fluids, translucentQuads, translucentFluids, level, fluidRenderer, outlineColor);
	}

	public void redraw() {
		softRedraw();
		state = null;
	}

	public void softRedraw() {
		generation++;
		buildCache.clear();
		builtBiome = null;
		rendering = false;
	}

	public record CachedQuad(
		float x, float y, float z,
		BakedQuad quad,
		int color0, int color1, int color2, int color3,
		int light0, int light1, int light2, int light3,
		int overlay
	) {
		private static CachedQuad of(float x, float y, float z, BakedQuad quad, QuadInstance instance) {
			return new CachedQuad(
				x, y, z, quad,
				instance.getColor(0),
				instance.getColor(1),
				instance.getColor(2),
				instance.getColor(3),
				instance.getLightCoords(0),
				instance.getLightCoords(1),
				instance.getLightCoords(2),
				instance.getLightCoords(3),
				instance.overlayCoords()
			);
		}
	}

	public record FluidBlock(BlockPos pos, BlockState state, FluidState fluid) {
	}

	public record State(
		List<CachedQuad> quads,
		List<FluidBlock> fluids,
		List<CachedQuad> translucentQuads,
		List<FluidBlock> translucentFluids,
		StructureRendererLevel level,
		FluidRenderer fluidRenderer,
		int outlineColor
	) implements Submittable {
		@Override
		public void submit(SubmitContext ctx) {
			submitPass(ctx, quads, fluids, CUTOUT_STRUCTURE);
			submitPass(ctx, translucentQuads, translucentFluids, TRANSLUCENT_STRUCTURE);
		}

		private void submitPass(SubmitContext ctx, List<CachedQuad> quads, List<FluidBlock> fluids, RenderType renderType) {
			if (!quads.isEmpty()) {
				ctx.submit(renderType, (pose, buffer) -> {
					var poseStack = new PoseStack();
					poseStack.mulPose(pose.pose());
					var instance = new QuadInstance();

					for (var quad : quads) {
						instance.setColor(0, quad.color0());
						instance.setColor(1, quad.color1());
						instance.setColor(2, quad.color2());
						instance.setColor(3, quad.color3());
						instance.setLightCoords(0, quad.light0());
						instance.setLightCoords(1, quad.light1());
						instance.setLightCoords(2, quad.light2());
						instance.setLightCoords(3, quad.light3());
						instance.setOverlayCoords(quad.overlay());

						poseStack.pushPose();
						poseStack.translate(quad.x(), quad.y(), quad.z());
						buffer.putBakedQuad(poseStack.last(), quad.quad(), instance);
						poseStack.popPose();
					}
				});

				if (outlineColor != 0) {
					ctx.submit(OUTLINE, (pose, buffer) -> {
						var poseStack = new PoseStack();
						poseStack.mulPose(pose.pose());
						var instance = new QuadInstance();
						instance.setColor(0, outlineColor);
						instance.setColor(1, outlineColor);
						instance.setColor(2, outlineColor);
						instance.setColor(3, outlineColor);
						instance.setLightCoords(0, LightCoordsUtil.FULL_BRIGHT);
						instance.setLightCoords(1, LightCoordsUtil.FULL_BRIGHT);
						instance.setLightCoords(2, LightCoordsUtil.FULL_BRIGHT);
						instance.setLightCoords(3, LightCoordsUtil.FULL_BRIGHT);
						instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);

						for (var quad : quads) {
							poseStack.pushPose();
							poseStack.translate(quad.x(), quad.y(), quad.z());
							buffer.putBakedQuad(poseStack.last(), quad.quad(), instance);
							poseStack.popPose();
						}
					});
				}
			}

			if (!fluids.isEmpty()) {
				ctx.submit(renderType, (pose, buffer) -> {
					// FIXME: pose?

					for (var fluid : fluids) {
						fluidRenderer.tesselate(level, fluid.pos(), _ -> buffer, fluid.state(), fluid.fluid());
					}
				});
			}
		}
	}
}