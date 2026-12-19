package dev.latvian.mods.vidlib.feature.item;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.data.DataTypes;
import dev.latvian.mods.klib.item.ItemUtils;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;

public record UpdateItemDataPayload(InteractionHand hand, CompoundTag tag) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<UpdateItemDataPayload> TYPE = CustomPayloadType.vidlib("update_item_data", CompositeStreamCodec.of(
		DataTypes.HAND.streamCodec(), UpdateItemDataPayload::hand,
		MCStreamCodecs.COMPOUND_TAG, UpdateItemDataPayload::tag,
		UpdateItemDataPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ctx.isAdmin()) {
			ItemUtils.partiallyMergeCustomData(ctx.player().getItemInHand(hand), tag);
		}
	}
}
