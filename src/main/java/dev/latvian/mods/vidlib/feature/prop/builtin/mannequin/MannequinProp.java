package dev.latvian.mods.vidlib.feature.prop.builtin.mannequin;

import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.data.DataTypes;
import dev.latvian.mods.klib.math.Identity;
import dev.latvian.mods.klib.util.Empty;
import dev.latvian.mods.klib.util.SkinTexture;
import dev.latvian.mods.klib.util.SpreadType;
import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.clothing.PlayerClothing;
import dev.latvian.mods.vidlib.feature.entity.PlayerProfile;
import dev.latvian.mods.vidlib.feature.prop.Prop;
import dev.latvian.mods.vidlib.feature.prop.PropContext;
import dev.latvian.mods.vidlib.feature.prop.PropData;
import dev.latvian.mods.vidlib.feature.prop.PropType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;

public class MannequinProp extends Prop {
	public static final Pose[] POSES = Pose.values();
	public static final Pose[] VALID_POSES = {Pose.STANDING, Pose.CROUCHING, Pose.SLEEPING, Pose.SWIMMING, Pose.SITTING};

	public static final PropData<MannequinProp, Component> NAME = PropData.create(MannequinProp.class, "name", DataTypes.TEXT_COMPONENT, p -> p.name, (p, v) -> p.name = v);
	public static final PropData<MannequinProp, Boolean> STONE = PropData.createBoolean(MannequinProp.class, "stone", p -> p.stone, (p, v) -> p.stone = v);
	public static final PropData<MannequinProp, NameAndId> PROFILE = PropData.create(MannequinProp.class, "profile", DataTypes.NAME_AND_ID, p -> p.profile, (p, v) -> p.profile = v);
	public static final PropData<MannequinProp, Integer> COUNT = PropData.createInt(MannequinProp.class, "count", p -> p.count, (p, v) -> {
		p.count = v;
		p.instances = null;
	}, 1, 1000);
	public static final PropData<MannequinProp, SpreadType> SPREAD = PropData.create(MannequinProp.class, "spread", SpreadType.DATA_TYPE, p -> p.spread, (p, v) -> {
		p.spread = v;
		p.instances = null;
	});
	public static final PropData<MannequinProp, Float> BODY_PITCH = PropData.createFloat(MannequinProp.class, "body_pitch", p -> p.bodyPitch, (p, v) -> p.bodyPitch = v, -90F, 90F);
	public static final PropData<MannequinProp, Float> SPREAD_RADIUS = PropData.createFloat(MannequinProp.class, "spread_radius", p -> p.spreadRadius, (p, v) -> p.spreadRadius = v, 0F, 200F);
	public static final PropData<MannequinProp, Float> RANDOM_OFFSET = PropData.createFloat(MannequinProp.class, "random_offset", p -> p.randomOffset, (p, v) -> p.randomOffset = v, 0F, 50F);
	public static final PropData<MannequinProp, Float> RANDOM_YAW = PropData.createFloat(MannequinProp.class, "random_yaw", p -> p.randomYaw, (p, v) -> p.randomYaw = v, 0F, 180F);
	public static final PropData<MannequinProp, Float> RANDOM_HEAD_PITCH = PropData.createFloat(MannequinProp.class, "random_head_pitch", p -> p.randomPitch, (p, v) -> p.randomPitch = v, 0F, 90F);
	public static final PropData<MannequinProp, Float> ROTATION = PropData.createFloat(MannequinProp.class, "rotation", p -> p.rotation, (p, v) -> {
		p.rotation = v;
		p.instances = null;
	}, 0F, 360F);
	public static final PropData<MannequinProp, PlayerClothing> CLOTHING = PropData.create(MannequinProp.class, "clothing", PlayerClothing.DATA_TYPE, p -> p.clothing, (p, v) -> p.clothing = v);
	public static final PropData<MannequinProp, Integer> JUMPING = PropData.createInt(MannequinProp.class, "jumping", p -> p.jumping, (p, v) -> p.jumping = v, 0, 100);
	public static final PropData<MannequinProp, Integer> PUNCHING = PropData.createInt(MannequinProp.class, "punching", p -> p.punching, (p, v) -> p.punching = v, 0, 100);
	public static final PropData<MannequinProp, ItemStack> MAIN_HAND_ITEM = PropData.create(MannequinProp.class, "main_hand_item", DataTypes.ITEM_STACK, p -> p.mainHandItem, (p, v) -> p.mainHandItem = v);
	public static final PropData<MannequinProp, ItemStack> OFF_HAND_ITEM = PropData.create(MannequinProp.class, "off_hand_item", DataTypes.ITEM_STACK, p -> p.offHandItem, (p, v) -> p.offHandItem = v);
	public static final PropData<MannequinProp, ItemStack> HEAD_ITEM = PropData.create(MannequinProp.class, "head_item", DataTypes.ITEM_STACK, p -> p.headItem, (p, v) -> p.headItem = v);
	public static final PropData<MannequinProp, ItemStack> CHEST_ITEM = PropData.create(MannequinProp.class, "chest_item", DataTypes.ITEM_STACK, p -> p.chestItem, (p, v) -> p.chestItem = v);
	public static final PropData<MannequinProp, ItemStack> LEGS_ITEM = PropData.create(MannequinProp.class, "legs_item", DataTypes.ITEM_STACK, p -> p.legsItem, (p, v) -> p.legsItem = v);
	public static final PropData<MannequinProp, ItemStack> FEET_ITEM = PropData.create(MannequinProp.class, "feet_item", DataTypes.ITEM_STACK, p -> p.feetItem, (p, v) -> p.feetItem = v);
	public static final PropData<MannequinProp, Pose> POSE = PropData.create(MannequinProp.class, "pose", DataTypes.POSE, p -> p.pose, (p, v) -> p.pose = v);
	public static final PropData<MannequinProp, Boolean> BREATHING = PropData.createBoolean(MannequinProp.class, "breathing", p -> p.breathing, (p, v) -> p.breathing = v);
	public static final PropData<MannequinProp, Float> RUNNING_DISTANCE = PropData.createFloat(MannequinProp.class, "running_distance", p -> p.runningDistance, (p, v) -> p.runningDistance = v, 0F, 200F);
	public static final PropData<MannequinProp, Float> RENDER_DISTANCE = PropData.createFloat(MannequinProp.class, "render_distance", p -> p.renderDistance, (p, v) -> p.renderDistance = v, 0F, 1024F);
	public static final PropData<MannequinProp, Float> ADDITIONAL_HEAD_YAW = PropData.createFloat(MannequinProp.class, "additional_head_yaw", p -> p.additionalHeadYaw, (p, v) -> p.additionalHeadYaw = v, -90F, 90F);
	public static final PropData<MannequinProp, Boolean> RANDOM_SKIN = PropData.createBoolean(MannequinProp.class, "random_skin", p -> p.randomSkin, (p, v) -> p.randomSkin = v);
	public static final PropData<MannequinProp, Set<SkinTexture>> RANDOM_SKINS = PropData.create(MannequinProp.class, "random_skins", SkinTexture.SET_DATA_TYPE, p -> p.randomSkins, (p, v) -> {
		p.randomSkins.clear();
		p.randomSkins.addAll(v);
	});
	public static final PropData<MannequinProp, Color> OUTLINE_COLOR = PropData.create(MannequinProp.class, "outline_color", Color.DATA_TYPE, p -> p.outlineColor, (p, v) -> p.outlineColor = v);

	@AutoRegister
	public static final PropType<MannequinProp> TYPE = PropType.create("mannequin", MannequinProp::new,
		TICK,
		POSITION,
		HEIGHT,
		YAW,
		PITCH,
		ROLL,
		NAME,
		STONE,
		PROFILE,
		COUNT,
		SPREAD,
		BODY_PITCH,
		SPREAD_RADIUS,
		RANDOM_OFFSET,
		RANDOM_YAW,
		RANDOM_HEAD_PITCH,
		ROTATION,
		CLOTHING,
		JUMPING,
		PUNCHING,
		MAIN_HAND_ITEM,
		OFF_HAND_ITEM,
		HEAD_ITEM,
		CHEST_ITEM,
		LEGS_ITEM,
		FEET_ITEM,
		POSE,
		BREATHING,
		RUNNING_DISTANCE,
		RENDER_DISTANCE,
		ADDITIONAL_HEAD_YAW,
		RANDOM_SKIN,
		RANDOM_SKINS,
		OUTLINE_COLOR
	);

	public static MannequinProp createCloneFrom(Player player) {
		var props = LevelSessionData.of(player.level()).props;
		return props.add(TYPE, prop -> prop.cloneFrom(player));
	}

	public Component name;
	public boolean stone;
	public NameAndId profile;
	public float bodyPitch;
	public int count;
	public SpreadType spread;
	public float spreadRadius;
	public float randomOffset;
	public float randomYaw;
	public float randomPitch;
	public PlayerClothing clothing;
	public boolean randomSkin;
	public final Set<SkinTexture> randomSkins;
	public int jumping;
	public int punching;
	public ItemStack mainHandItem;
	public ItemStack offHandItem;
	public ItemStack headItem;
	public ItemStack chestItem;
	public ItemStack legsItem;
	public ItemStack feetItem;
	public Pose pose;
	public boolean breathing;
	public float runningDistance;
	public float additionalHeadYaw;
	public float rotation;
	public Color outlineColor;

	public float renderDistance = 256F;
	public MannequinPropInstance[] instances;

	public MannequinProp(PropContext<?> ctx) {
		super(ctx);
		this.width = 0.6F;
		this.height = 1.92F;
		this.name = Empty.COMPONENT;
		this.stone = false;
		this.profile = PlayerProfile.EMPTY_NAME_AND_ID;
		this.bodyPitch = 0F;
		this.count = 1;
		this.spread = SpreadType.FILLED_SQUARE;
		this.spreadRadius = 16F;
		this.randomOffset = 0F;
		this.randomYaw = 0F;
		this.randomPitch = 0F;
		this.clothing = PlayerClothing.NONE;
		this.randomSkin = false;
		this.randomSkins = new HashSet<>();
		this.jumping = 0; // 60
		this.punching = 0; // 40
		this.mainHandItem = ItemStack.EMPTY;
		this.offHandItem = ItemStack.EMPTY;
		this.headItem = ItemStack.EMPTY;
		this.chestItem = ItemStack.EMPTY;
		this.legsItem = ItemStack.EMPTY;
		this.feetItem = ItemStack.EMPTY;
		this.pose = Pose.STANDING;
		this.breathing = false;
		this.runningDistance = 0F;
		this.additionalHeadYaw = 0F;
		this.rotation = 0F;
		this.outlineColor = Color.TRANSPARENT;
	}

	public void cloneFrom(Player player) {
		setPos(player.position());
		name = player.getDisplayName();
		profile = new net.minecraft.server.players.NameAndId(player.getUUID(), player.getGameProfile().name());
		clothing = PlayerSessionData.of(player).getClothing();
		mainHandItem = player.getMainHandItem();
		offHandItem = player.getOffhandItem();
		headItem = player.getItemBySlot(EquipmentSlot.HEAD);
		chestItem = player.getItemBySlot(EquipmentSlot.CHEST);
		legsItem = player.getItemBySlot(EquipmentSlot.LEGS);
		feetItem = player.getItemBySlot(EquipmentSlot.FEET);
		pose = player.getPose();
		breathing = true;
		setYaw(player.yBodyRot);
		setPitch(player.getXRot());
		additionalHeadYaw = Mth.wrapDegrees(player.getYRot() - player.yBodyRot);
	}

	@Override
	public void snap() {
		super.snap();

		if (level.isClientSide()) {
			var instances = getInstances();

			for (var npc : instances) {
				npc.prevY = npc.y;
				npc.prevPunching = npc.punching;
			}
		}
	}

	@Override
	public void tick() {
		super.tick();

		if (!paused && level.isClientSide()) {
			var instances = getInstances();

			for (var npc : instances) {
				npc.y += npc.jump;

				if (npc.y > 0F) {
					npc.jump -= 0.08F;
				} else {
					npc.y = 0F;
					npc.jump = 0F;
				}

				if (npc.punching >= 1 && npc.punching++ >= 6) {
					npc.punching = 0;
					npc.prevPunching = 0;
				}

				if (jumping > 0 && npc.y <= 0F && level.getRandom().nextInt(jumping) == 0) {
					npc.jump = 0.42F;
				}

				if (punching > 0 && (npc.punching == 0 || npc.punching >= 4) && level.getRandom().nextInt(punching) == 0) {
					npc.punching = 1;
				}
			}
		}
	}

	@Override
	@Nullable
	public Vec3 getInfoPos(float delta) {
		var pos = getPos(delta);
		var mat = new Matrix3f();
		mat.rotateY((float) Math.toRadians(getYaw(delta)));
		mat.rotateX((float) Math.toRadians(getPitch(delta)));
		var vec = mat.transform(new Vector3f(0F, (float) (height * 0.9D), 0F));
		return pos.add(vec.x, vec.y + height * 0.2D, vec.z);
	}

	@Override
	public Component getDisplayName() {
		return Empty.isEmpty(name) ? Component.literal(type.translationKey()) : name;
	}

	@Override
	public boolean shouldRenderDisplayName(Player to) {
		return !Empty.isEmpty(name);
	}

	public MannequinPropInstance[] getInstances() {
		var arr = instances;

		if (arr == null) {
			Vector2f[] spreadPositions;

			if (count <= 1) {
				spreadPositions = new Vector2f[]{Identity.UNSAFE_VEC_2};
			} else {
				spreadPositions = spread.spread(Math.clamp(count, 1, 10000), rotation);
			}

			arr = new MannequinPropInstance[spreadPositions.length];
			var random = new XoroshiroRandomSource(Double.doubleToLongBits(pos.x + id), Double.doubleToLongBits(pos.z + arr.length));

			for (int i = 0; i < arr.length; i++) {
				arr[i] = new MannequinPropInstance();
				arr[i].index = i;
				arr[i].profile = random.nextInt(Integer.MAX_VALUE);
				arr[i].x = spreadPositions[i].x();
				arr[i].z = spreadPositions[i].y();
				arr[i].randomOffsetX = random.nextFloat();
				arr[i].randomOffsetZ = random.nextFloat();
				arr[i].randomYaw = random.nextFloat();
				arr[i].randomPitch = random.nextFloat();
			}

			instances = arr;
		}

		return arr;
	}
}
