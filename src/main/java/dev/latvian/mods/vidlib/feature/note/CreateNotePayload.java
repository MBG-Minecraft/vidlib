package dev.latvian.mods.vidlib.feature.note;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record CreateNotePayload(Note note) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<CreateNotePayload> TYPE = CustomPayloadType.vidlib("create_note", Note.STREAM_CODEC.map(CreateNotePayload::new, CreateNotePayload::note));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).createNote(note);
	}
}
