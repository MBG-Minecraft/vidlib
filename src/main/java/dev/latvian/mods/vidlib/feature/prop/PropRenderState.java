package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.gradient.Gradient;
import dev.latvian.mods.klib.math.FrustumCheck;
import dev.latvian.mods.klib.math.Vec3f;
import dev.latvian.mods.klib.render.SubmitContext;
import dev.latvian.mods.klib.render.Submittable;
import dev.latvian.mods.klib.shape.ColoredShape;
import dev.latvian.mods.klib.shape.CuboidShape;
import dev.latvian.mods.klib.util.Lazy;
import dev.latvian.mods.vidlib.feature.client.VidLibExtractContext;
import dev.latvian.mods.vidlib.feature.visual.Visuals;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.renderstate.BaseRenderState;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.NonNull;

import java.util.Comparator;
import java.util.Map;

public class PropRenderState<P extends Prop> extends BaseRenderState implements Submittable, Comparable<PropRenderState<?>> {
	public static final Comparator<PropRenderState<?>> COMPARATOR = PropRenderState::compareTo;
	public static final Lazy<Map<PropType<?>, PropRenderStateFactory<?, ?>>> BY_TYPE = Lazy.identityMap(map -> NeoForge.EVENT_BUS.post(new PropRenderStateRegistryEvent(map::put)));

	public boolean invisible = false;
	public double x = 0D;
	public double y = 0D;
	public double z = 0D;
	public double centerY = 0D;
	public float width = 0F;
	public float height = 0F;
	public float depth = 0F;
	public double squaredDistanceToCamera = 0D;
	public boolean shouldSort = false;

	/**
	 * Extract core info, used by {@link PropRenderState#isVisible(FrustumCheck, Vec3)} check
	 * <p>
	 * Set {@link invisible} to {@code true} to prevent prop from rendering
	 */
	public void extractCore(P prop, VidLibExtractContext ctx) {
		invisible = false;
		double delta = ctx.worldPartialTick();
		x = Mth.lerp(delta, prop.prevPos.x, prop.pos.x);
		y = Mth.lerp(delta, prop.prevPos.y, prop.pos.y);
		z = Mth.lerp(delta, prop.prevPos.z, prop.pos.z);
		centerY = y + prop.getCenterYOffset();
		width = (float) prop.width;
		height = (float) prop.height;
		depth = (float) prop.getDepth();
		squaredDistanceToCamera = ctx.cameraPos().distanceToSqr(x, centerY, z);
	}

	/**
	 * Extract post-check rendering info
	 * <p>
	 * Set {@link invisible} to {@code true} to prevent prop from rendering
	 */
	public void extract(P prop, VidLibExtractContext ctx) {
	}

	public boolean isVisible(FrustumCheck frustum, Vec3 cameraPos) {
		return isWithingRenderDistance() && isVisibleInFrustum(frustum);
	}

	public boolean isWithingRenderDistance() {
		var r = getMaxRenderDistance();
		return r >= Double.MAX_VALUE || squaredDistanceToCamera <= r * r;
	}

	public double getMaxRenderDistance() {
		return 8192D;
	}

	public boolean isVisibleInFrustum(FrustumCheck frustum) {
		double w = width / 2D;
		double d = depth / 2D;
		return frustum.isVisible(x - w, y, z - d, x + w, y + height, z + d);
	}

	@Override
	public void submit(SubmitContext ctx) {
	}

	public void debugVisuals(Visuals visuals, boolean selected) {
		if (selected) {
			visuals.add(new ColoredShape(new CuboidShape(Vec3f.of(width + 0.125F, height + 0.125F, depth + 0.125F)).ref(), Gradient.EMPTY, Gradient.YELLOW).at(x, y + height / 2D, z));
		} else {
			visuals.add(new ColoredShape(new CuboidShape(Vec3f.of(width, height, depth)).ref(), Gradient.EMPTY, Gradient.WHITE).at(x, y + height / 2D, z));
		}
	}

	@Override
	public int compareTo(@NonNull PropRenderState<?> o) {
		return Double.compare(o.squaredDistanceToCamera, squaredDistanceToCamera);
	}
}
