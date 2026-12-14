package dev.latvian.mods.vidlib.feature.imgui;

import com.mojang.serialization.DataResult;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.vidlib.feature.data.DataKey;
import dev.latvian.mods.vidlib.feature.data.DataKeyConfigUIEvent;
import dev.latvian.mods.vidlib.feature.data.DataMap;
import dev.latvian.mods.vidlib.feature.imgui.builder.ImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.ImBuilderType;
import dev.latvian.mods.vidlib.feature.imgui.icon.ImIcons;
import imgui.ImGui;
import imgui.flag.ImGuiTableFlags;
import imgui.flag.ImGuiTableRowFlags;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class DataMapConfigPanel<K> extends Panel {
	private record DataMapBuilderEntry<K, T>(
		@Nullable DataKey<K, @Nullable T> key,
		String name,
		@Nullable T defaultValue,
		@Nullable ImBuilder<T> builder,
		boolean immutable
	) {
	}

	private final List<DataMapBuilderEntry<K, ?>> entries;

	public DataMapConfigPanel(String label) {
		super("data-map-config", label);
		this.entries = new ArrayList<>();
	}

	public abstract DataKeyConfigUIEvent<K> createEvent(DataKeyConfigUIEvent.Callback<K> callback);

	public abstract DataMap<K> getDataMap(Minecraft mc);

	public abstract <T> void sendUpdate(Minecraft mc, DataKey<K, T> key, T value);

	@Override
	public void onOpened() {
		super.onOpened();
		entries.clear();

		NeoForge.EVENT_BUS.post(createEvent(new DataKeyConfigUIEvent.Callback<>() {
			@Override
			public <T> void add(@Nullable DataKey<K, @Nullable T> key, String name, @Nullable ImBuilderType<T> builder, boolean immutable) {
				entries.add(new DataMapBuilderEntry<>(
					key,
					name,
					key == null ? null : key.getDefaultValue(),
					builder == null ? null : builder.get(),
					immutable
				));
			}
		}));
	}

	@Override
	public void content(ImGraphics graphics) {
		if (!graphics.inGame) {
			close();
			return;
		}

		if (ImGui.beginTable("###data", 3, ImGuiTableFlags.SizingStretchProp | ImGuiTableFlags.Borders)) {
			var dataMap = getDataMap(graphics.mc);

			int count = 0;

			for (var entry : entries) {
				ImGui.pushID(++count);

				if (entry.key == null) {
					ImGui.tableNextRow(ImGuiTableRowFlags.Headers);
					ImGui.tableNextColumn();
					ImGui.tableNextColumn();

					if (!entry.name.isEmpty()) {
						ImGui.alignTextToFramePadding();
						ImGui.text(entry.name);
					}

					ImGui.tableNextColumn();
					ImGui.popID();
					continue;
				}

				var defaultValue = entry.defaultValue;
				var currentValue = dataMap.get(entry.key);
				boolean isDefault = entry.immutable || (graphics.isReplay ? !dataMap.hasSuperOverride(entry.key) : Objects.equals(defaultValue, currentValue));

				if (entry.builder != null) {
					try {
						entry.builder.set(Cast.to(currentValue));
					} catch (Throwable ex) {
						ex.printStackTrace();
					}
				}

				ImGui.tableNextRow();

				ImGui.tableNextColumn();
				ImGui.alignTextToFramePadding();

				if (isDefault) {
					graphics.beginDisabled();
				}

				if (ImGui.smallButton((entry.immutable ? ImIcons.ASTERIX : ImIcons.UNDO) + "###reset")) {
					if (graphics.isReplay) {
						dataMap.removeSuperOverride(entry.key);

						if (entry.builder != null) {
							entry.builder.set(Cast.to(dataMap.get(entry.key)));
						}
					} else {
						dataMap.set(entry.key, Cast.to(defaultValue));

						if (entry.builder != null) {
							entry.builder.set(Cast.to(defaultValue));
						}
					}

					if (!graphics.isReplay) {
						sendUpdate(graphics.mc, entry.key, Cast.to(defaultValue));
					}
				}

				if (!isDefault && ImGui.isItemHovered()) {
					if (entry.builder != null) {
						graphics.tooltip("Reset to " + entry.builder.toString(graphics.nbtOps, Cast.to(defaultValue)));
					} else {
						try {
							graphics.tooltip("Reset to " + entry.key.codec().encodeStart(graphics.nbtOps, Cast.to(defaultValue)).getOrThrow());
						} catch (Exception ex) {
							graphics.tooltip("Reset to the default value");
						}
					}
				}

				if (isDefault) {
					graphics.endDisabled();
				}

				ImGui.tableNextColumn();
				ImGui.alignTextToFramePadding();

				if (!isDefault) {
					graphics.pushStack();
					graphics.setWarningText();
				}

				ImGui.text(entry.name);

				if (!isDefault) {
					graphics.popStack();
				}

				ImGui.tableNextColumn();
				ImGui.pushItemWidth(-1F);

				ImGui.pushID("###value");

				if (entry.builder == null) {
					DataResult<Tag> result = null;
					Object value = null;

					try {
						value = dataMap.get(entry.key);

						if (value == null) {
							ImGui.text("null");
						} else {
							result = entry.key.codec().encodeStart(graphics.nbtOps, Cast.to(value));
							var string = result.getOrThrow().toString();

							if (string.length() <= 50) {
								ImGui.text(string);
							} else {
								if (ImGui.button("NBT###value-nbt")) {
									ImGui.setClipboardText(string);
								}

								graphics.hoveredTooltip(string);
							}
						}
					} catch (Throwable ex) {
						graphics.redTextIf("Unable to encode NBT", true);

						if (result instanceof DataResult.Error<Tag> error) {
							graphics.redTextIf(error.message(), true);
						}

						if (value != null) {
							graphics.redTextIf("Value: " + value, true);
						}

						graphics.stackTrace(ex);
					}
				}

				if (entry.immutable) {
					graphics.beginDisabled();
				}

				ImGui.beginGroup();
				var update = entry.builder == null ? ImUpdate.NONE : entry.builder.imgui(graphics);
				ImGui.endGroup();

				if (entry.immutable) {
					graphics.endDisabled();
					graphics.hoveredTooltip("Server managed value");
				}

				ImGui.popID();

				if (entry.builder != null && !entry.immutable && update.isAny() && entry.builder.isValid()) {
					var value = entry.builder.build();

					if (graphics.isReplay) {
						dataMap.setSuperOverride(entry.key, value);
					} else {
						dataMap.set(entry.key, Cast.to(value));
					}

					if (!graphics.isReplay && update.isFull()) {
						sendUpdate(graphics.mc, entry.key, Cast.to(value));
					}
				}

				ImGui.popItemWidth();
				ImGui.popID();
			}

			ImGui.endTable();
		}
	}
}
