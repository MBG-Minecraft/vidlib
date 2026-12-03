package dev.latvian.mods.vidlib.feature.prop.builtin.decal;

import dev.latvian.mods.klib.math.FrustumCheck;
import dev.latvian.mods.vidlib.feature.client.VidLibExtractContext;
import dev.latvian.mods.vidlib.feature.decal.Decal;
import dev.latvian.mods.vidlib.feature.prop.PropRenderState;
import org.joml.Vector3d;

public class DecalPropRenderState extends PropRenderState<DecalProp> {
	public final Vector3d position = new Vector3d();

	@Override
	public void extractCore(DecalProp prop, VidLibExtractContext ctx) {
		invisible = true;

		var decal = new Decal(prop.decal);
		decal.parent = null;
		var pos = prop.getPos(ctx.worldPartialTick());
		position.set(pos.x, pos.y, pos.z);
		decal.position = position;
		ctx.visuals().add(decal);
	}

	@Override
	public boolean isVisibleInFrustum(FrustumCheck frustum) {
		return true;
	}
}
