package dev.latvian.mods.vidlib.feature.note;

import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

import java.util.UUID;

public record DeleteNotePayload(UUID id) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<DeleteNotePayload> TYPE = CustomPayloadType.vidlib("delete_note", KLibStreamCodecs.UUID.map(DeleteNotePayload::new, DeleteNotePayload::id));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).deleteNote(id);
	}
}
