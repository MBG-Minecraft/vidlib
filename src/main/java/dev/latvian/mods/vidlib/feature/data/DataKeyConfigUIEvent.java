package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.vidlib.feature.imgui.builder.BooleanImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.DoubleImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.EnumImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.FloatImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.ImBuilderType;
import dev.latvian.mods.vidlib.feature.imgui.builder.IntImBuilder;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.neoforged.bus.api.Event;
import org.jspecify.annotations.Nullable;

public abstract class DataKeyConfigUIEvent<K> extends Event {
	@FunctionalInterface
	public interface Callback<K> {
		<T> void add(DataKey<K, @Nullable T> key, String name, @Nullable ImBuilderType<T> builder, boolean immutable);
	}

	public static class Server extends DataKeyConfigUIEvent<CommonSessionData> {
		public Server(Callback<CommonSessionData> callback) {
			super(callback);
		}
	}

	public static class Level extends DataKeyConfigUIEvent<LevelSessionData<?>> {
		public Level(Callback<LevelSessionData<?>> callback) {
			super(callback);
		}
	}

	public static class Player extends DataKeyConfigUIEvent<PlayerSessionData> {
		public Player(Callback<PlayerSessionData> callback) {
			super(callback);
		}
	}

	private final Callback<K> callback;

	public DataKeyConfigUIEvent(Callback<K> callback) {
		this.callback = callback;
	}

	public void addGroup(String name) {
		callback.add(null, name, null, true);
	}

	public <T> void add(DataKey<K, T> key, String name, @Nullable ImBuilderType<T> builder, boolean immutable) {
		callback.add(key, name, builder, immutable);
	}

	public <T> void add(DataKey<K, T> key, String name, @Nullable ImBuilderType<T> builder) {
		add(key, name, builder, false);
	}

	public <T> void addImmutable(DataKey<K, T> key, String name, @Nullable ImBuilderType<T> builder) {
		add(key, name, builder, true);
	}

	public void addBoolean(DataKey<K, Boolean> key, String name) {
		add(key, name, BooleanImBuilder.TYPE);
	}

	public void addInt(DataKey<K, Integer> key, String name, int min, int max) {
		add(key, name, IntImBuilder.type(min, max));
	}

	public void addFloat(DataKey<K, Float> key, String name, float min, float max) {
		add(key, name, FloatImBuilder.type(min, max));
	}

	public void addLogarithmicFloat(DataKey<K, Float> key, String name, float min, float max) {
		add(key, name, FloatImBuilder.type(min, max, true));
	}

	public void addDouble(DataKey<K, Double> key, String name, double min, double max) {
		add(key, name, DoubleImBuilder.type(min, max));
	}

	public <E> void addEnum(DataKey<K, E> key, String name, E[] options) {
		add(key, name, () -> new EnumImBuilder<>(options, key.getDefaultValue()));
	}
}
