package dev.latvian.mods.vidlib.feature.prop.builtin.image;

import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.math.Rotation;
import dev.latvian.mods.klib.texture.SpriteKey;
import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.client.VidLibTextures;
import dev.latvian.mods.vidlib.feature.prop.Prop;
import dev.latvian.mods.vidlib.feature.prop.PropContext;
import dev.latvian.mods.vidlib.feature.prop.PropData;
import dev.latvian.mods.vidlib.feature.prop.PropType;
import net.minecraft.client.Minecraft;

public class ImageProp extends Prop {
	public static final PropData<ImageProp, SpriteKey> TEXTURE = PropData.create(ImageProp.class, "texture", SpriteKey.DATA_TYPE, p -> p.texture, (p, v) -> p.texture = v);
	public static final PropData<ImageProp, Color> TINT = PropData.create(ImageProp.class, "tint", Color.DATA_TYPE, p -> p.tint, (p, v) -> p.tint = v);
	public static final PropData<ImageProp, Boolean> SEE_THROUGH = PropData.createBoolean(ImageProp.class, "see_through", p -> p.seeThrough, (p, v) -> p.seeThrough = v);
	public static final PropData<ImageProp, Boolean> FULL_BRIGHT = PropData.createBoolean(ImageProp.class, "full_bright", p -> p.fullBright, (p, v) -> p.fullBright = v);
	public static final PropData<ImageProp, Boolean> CENTERED = PropData.createBoolean(ImageProp.class, "centered", p -> p.centered, (p, v) -> p.centered = v);
	public static final PropData<ImageProp, Boolean> AUTO_ROTATE_YAW = PropData.createBoolean(ImageProp.class, "auto_rotate_yaw", p -> p.autoRotateYaw, (p, v) -> p.autoRotateYaw = v);
	public static final PropData<ImageProp, Boolean> AUTO_ROTATE_PITCH = PropData.createBoolean(ImageProp.class, "auto_rotate_pitch", p -> p.autoRotatePitch, (p, v) -> p.autoRotatePitch = v);
	public static final PropData<ImageProp, Boolean> TRANSLUCENT = PropData.createBoolean(ImageProp.class, "translucent", p -> p.translucent, (p, v) -> p.translucent = v);

	@AutoRegister
	public static final PropType<ImageProp> TYPE = PropType.create("image", ImageProp::new,
		POSITION,
		YAW,
		PITCH,
		WIDTH,
		HEIGHT,
		TEXTURE,
		TINT,
		SEE_THROUGH,
		FULL_BRIGHT,
		CENTERED,
		AUTO_ROTATE_YAW,
		AUTO_ROTATE_PITCH,
		TRANSLUCENT
	);

	public SpriteKey texture;
	public Color tint;
	public boolean seeThrough;
	public boolean fullBright;
	public boolean centered;
	public boolean autoRotateYaw;
	public boolean autoRotatePitch;
	public boolean translucent;

	public ImageProp(PropContext<?> ctx) {
		super(ctx);
		this.width = 1F;
		this.height = 1F;
		this.texture = SpriteKey.special(VidLibTextures.LOGO);
		this.tint = Color.WHITE;
		this.seeThrough = false;
		this.fullBright = true;
		this.centered = true;
		this.autoRotateYaw = false;
		this.autoRotatePitch = false;
		this.translucent = true;
	}

	@Override
	public void tick() {
		super.tick();

		if (level.isClientSide()) {
			clientTick();
		}
	}

	private void clientTick() {
		if (autoRotateYaw || autoRotatePitch) {
			var r = Rotation.compute(getPos(1F), Minecraft.getInstance().gameRenderer.mainCamera().position());

			if (autoRotateYaw) {
				rotation.y = r.yawDeg();
			}

			if (autoRotatePitch) {
				rotation.x = -r.pitchDeg();
			}
		}
	}
}
