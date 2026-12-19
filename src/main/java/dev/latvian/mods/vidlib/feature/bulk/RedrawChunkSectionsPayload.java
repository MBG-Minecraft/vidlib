package dev.latvian.mods.vidlib.feature.bulk;

import dev.latvian.mods.klib.codec.CollectionStreamCodecs;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.network.codec.ByteBufCodecs;

public record RedrawChunkSectionsPayload(LongList sections, boolean mainThread) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<RedrawChunkSectionsPayload> TYPE = CustomPayloadType.vidlib("redraw_chunk_sections", CompositeStreamCodec.of(
		CollectionStreamCodecs.LONG_LIST, RedrawChunkSectionsPayload::sections,
		ByteBufCodecs.BOOL, RedrawChunkSectionsPayload::mainThread,
		RedrawChunkSectionsPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).redrawSections(sections, mainThread);
	}
}
