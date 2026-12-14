package dev.latvian.mods.vidlib.feature.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.knumber.KNumber;
import dev.latvian.mods.klib.registry.Ref;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record ChancedParticle(ParticleOptions particle, Ref<KNumber> chance) {
	public static final Codec<ChancedParticle> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ParticleTypes.CODEC.fieldOf("particle").forGetter(ChancedParticle::particle),
		KNumber.CODEC.optionalFieldOf("chance", KNumber.ONE).forGetter(ChancedParticle::chance)
	).apply(instance, ChancedParticle::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ChancedParticle> STREAM_CODEC = CompositeStreamCodec.of(
		ParticleTypes.STREAM_CODEC, ChancedParticle::particle,
		KNumber.STREAM_CODEC, ChancedParticle::chance,
		ChancedParticle::new
	);

	public static final DataType<ChancedParticle> DATA_TYPE = DataType.of("chanced_particle", CODEC, STREAM_CODEC);
	public static final DataType<List<ChancedParticle>> LIST_DATA_TYPE = DATA_TYPE.listOf("chanced_particle_list");

	public static final List<ChancedParticle> SOUL_SAND_VALLEY = List.of(new ChancedParticle(ParticleTypes.ASH, KNumber.of(0.00625D).ref()));
	public static final List<ChancedParticle> BASALT_DELTAS = List.of(new ChancedParticle(ParticleTypes.WHITE_ASH, KNumber.of(0.118093334D).ref()));
	public static final List<ChancedParticle> CRIMSON_FOREST = List.of(new ChancedParticle(ParticleTypes.CRIMSON_SPORE, KNumber.of(0.025D).ref()));
	public static final List<ChancedParticle> WARPED_FOREST = List.of(new ChancedParticle(ParticleTypes.WARPED_SPORE, KNumber.of(0.01428D).ref()));
}
