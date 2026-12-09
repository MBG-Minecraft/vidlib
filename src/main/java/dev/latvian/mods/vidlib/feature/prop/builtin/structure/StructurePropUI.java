package dev.latvian.mods.vidlib.feature.prop.builtin.structure;

import dev.latvian.mods.klib.block.BlockUtils;
import dev.latvian.mods.klib.block.PositionedBlock;
import dev.latvian.mods.vidlib.feature.auto.ClientAutoRegister;
import dev.latvian.mods.vidlib.feature.imgui.ImColorVariant;
import dev.latvian.mods.vidlib.feature.imgui.ImGraphics;
import dev.latvian.mods.vidlib.feature.imgui.ImGuiUtils;
import dev.latvian.mods.vidlib.feature.imgui.ImUpdate;
import dev.latvian.mods.vidlib.feature.imgui.builder.ResourceLocationImBuilder;
import dev.latvian.mods.vidlib.feature.prop.Prop;
import dev.latvian.mods.vidlib.feature.prop.PropData;
import dev.latvian.mods.vidlib.feature.prop.PropUI;
import dev.latvian.mods.vidlib.feature.structure.StructureChanges;
import dev.latvian.mods.vidlib.feature.structure.StructureHolder;
import dev.latvian.mods.vidlib.feature.structure.StructureStorage;
import imgui.ImGui;
import imgui.flag.ImGuiTableFlags;
import imgui.type.ImString;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StructurePropUI<P extends StructureProp> extends PropUI<P> {
	@ClientAutoRegister
	public static final Factory<StructureProp> FACTORY = new Factory<>(StructureProp.TYPE, StructurePropUI::new);

	private final ResourceLocationImBuilder structureBuilder = new ResourceLocationImBuilder(true);

	@Nullable
	private Identifier builderValue;

	private final ImString search = ImGuiUtils.resizableString();
	private final ImString blockInput = ImGuiUtils.resizableString();
	private boolean blockInputSynced;
	private int blockX;
	private int blockY;
	private int blockZ;

	public StructurePropUI(P prop) {
		super(prop);
	}

	@Override
	public void imgui(ImGraphics graphics, float delta) {
		super.imgui(graphics, delta);

		if (ImGui.beginTable("###structure_data", 2, ImGuiTableFlags.SizingStretchProp | ImGuiTableFlags.Borders)) {
			ImGui.tableNextRow();
			ImGui.tableNextColumn();
			ImGui.alignTextToFramePadding();
			ImGui.text("structure");
			ImGui.tableNextColumn();
			ImGui.pushItemWidth(-1F);

			if (!prop.structure.equals(builderValue)) {
				builderValue = prop.structure;
				structureBuilder.set(prop.structure);
			}

			var update = structureBuilder.imgui(graphics);
			ImGui.popItemWidth();

			if (update.isAny() && structureBuilder.isValid()) {
				prop.c2sEdit(StructureProp.STRUCTURE, structureBuilder.build(), update.isFull());
			}

			var keys = new ArrayList<Identifier>(StructureStorage.CLIENT.size());

			for (var key : StructureStorage.CLIENT.keySet()) {
				try {
					keys.add(Identifier.parse(key));
				} catch (Exception ignored) {
					// Skip malformed registry keys rather than breaking the selector
				}
			}

			if (!keys.isEmpty()) {
				keys.sort(Identifier::compareNamespaced);

				ImGui.tableNextRow();
				ImGui.tableNextColumn();
				ImGui.alignTextToFramePadding();
				ImGui.textDisabled("available");
				ImGui.tableNextColumn();
				ImGui.pushItemWidth(-1F);

				var selected = new Identifier[]{prop.structure};

				if (graphics.combo("###available", selected, "", keys, Identifier::toString, search).isAny() && selected[0] != null && !selected[0].equals(prop.structure)) {
					prop.c2sEdit(StructureProp.STRUCTURE, selected[0], true);
				}

				ImGui.popItemWidth();
			}

			booleanRow("solid", StructureProp.SOLID, prop.solid);
			booleanRow("center_x", StructureProp.CENTER_X, prop.centerX);
			booleanRow("center_y", StructureProp.CENTER_Y, prop.centerY);
			booleanRow("center_z", StructureProp.CENTER_Z, prop.centerZ);
			booleanRow("cull", StructureProp.CULL, prop.cull);
			positionRow("x", 0);
			positionRow("y", 1);
			positionRow("z", 2);
			lightRow("sky_light", StructureProp.SKY_LIGHT, prop.skyLight);
			lightRow("block_light", StructureProp.BLOCK_LIGHT, prop.blockLight);
			extraRows(graphics);

			ImGui.endTable();
		}

		structureBlockSection(graphics);
	}

	protected void extraRows(ImGraphics graphics) {
	}

	private void structureBlockSection(ImGraphics graphics) {
		var holder = prop.getHolder();

		if (holder == null || holder.empty()) {
			ImGui.textDisabled("structure not loaded");
			return;
		}

		var size = holder.size();
		var maxX = size.getX() - 1;
		var maxY = size.getY() - 1;
		var maxZ = size.getZ() - 1;

		blockX = Mth.clamp(blockX, 0, maxX);
		blockY = Mth.clamp(blockY, 0, maxY);
		blockZ = Mth.clamp(blockZ, 0, maxZ);

		if (ImGui.beginTable("###structure_blocks", 2, ImGuiTableFlags.SizingStretchProp | ImGuiTableFlags.Borders)) {
			ImGui.tableNextRow();
			ImGui.tableNextColumn();
			ImGui.alignTextToFramePadding();
			ImGui.textDisabled("structure size");
			ImGui.tableNextColumn();
			ImGui.text("%d x %d x %d".formatted(size.getX(), size.getY(), size.getZ()));

			var moved = intSlider("block_x", 0, maxX, blockX);
			moved |= intSlider("block_y", 0, maxY, blockY);
			moved |= intSlider("block_z", 0, maxZ, blockZ);

			if (moved || !blockInputSynced) {
				blockInputSynced = true;
				blockInput.set(stateString(getBlock(holder)));
			}

			ImGui.tableNextRow();
			ImGui.tableNextColumn();
			ImGui.alignTextToFramePadding();
			ImGui.textDisabled("current");
			ImGui.tableNextColumn();
			ImGui.text(stateString(getBlock(holder)));

			ImGui.tableNextRow();
			ImGui.tableNextColumn();
			ImGui.alignTextToFramePadding();
			ImGui.text("block state");
			ImGui.tableNextColumn();
			ImGui.pushItemWidth(-1F);
			ImGui.inputText("###block_state", blockInput);
			ImGui.popItemWidth();

			var parsed = parseBlockState(blockInput.get());

			if (!blockInput.get().isBlank() && parsed == null) {
				ImGui.tableNextRow();
				ImGui.tableNextColumn();
				ImGui.tableNextColumn();
				graphics.redTextIf("invalid block state!", true);
			}

			ImGui.tableNextRow();
			ImGui.tableNextColumn();
			ImGui.tableNextColumn();

			if (parsed == null) {
				graphics.beginDisabled();
			}

			if (graphics.button("set block", ImColorVariant.LIME)) {
				applyBlock(parsed);
			}

			if (parsed == null) {
				graphics.endDisabled();
			}

			ImGui.sameLine();

			if (graphics.button("remove block", ImColorVariant.RED)) {
				applyBlock(null);
			}

			ImGui.sameLine();

			if (graphics.button("use current", ImColorVariant.BLUE)) {
				blockInput.set(stateString(getBlock(holder)));
			}

			ImGui.endTable();
		}
	}

	private boolean intSlider(String label, int min, int max, int value) {
		ImGui.tableNextRow();
		ImGui.tableNextColumn();
		ImGui.alignTextToFramePadding();
		ImGui.text(label);
		ImGui.tableNextColumn();

		if (min >= max) {
			ImGui.text(Integer.toString(min));
			return false;
		}

		ImGui.pushItemWidth(-1F);
		ImGuiUtils.INT.set(value);
		ImGui.sliderInt("###" + label, ImGuiUtils.INT.getData(), min, max);
		var update = ImUpdate.itemEdit();
		ImGui.popItemWidth();

		if (update.isAny()) {
			switch (label) {
				case "block_x" -> blockX = ImGuiUtils.INT.get();
				case "block_y" -> blockY = ImGuiUtils.INT.get();
				case "block_z" -> blockZ = ImGuiUtils.INT.get();
			}
		}

		return update.isAny();
	}

	@Nullable
	private BlockState getBlock(StructureHolder holder) {
		var pos = new BlockPos(blockX, blockY, blockZ);
		var mod = findModification(pos);

		if (mod != null) {
			return mod.state();
		}

		return holder.blocks().get(BlockPos.asLong(blockX, blockY, blockZ));
	}

	@Nullable
	private PositionedBlock findModification(BlockPos pos) {
		var key = BlockPos.asLong(pos.getX(), pos.getY(), pos.getZ());

		for (var mod : prop.changes.modifications()) {
			if (BlockPos.asLong(mod.pos().getX(), mod.pos().getY(), mod.pos().getZ()) == key) {
				return mod;
			}
		}

		return null;
	}

	private void applyBlock(@Nullable BlockState state) {
		var pos = new BlockPos(blockX, blockY, blockZ);
		var modifications = new ArrayList<PositionedBlock>();

		for (var mod : prop.changes.modifications()) {
			if (!mod.pos().equals(pos)) {
				modifications.add(mod);
			}
		}

		modifications.add(new PositionedBlock(pos, state == null || state.isAir() ? Blocks.AIR.defaultBlockState() : state));

		var newChanges = new StructureChanges(List.copyOf(modifications));

		if (!newChanges.equals(prop.changes)) {
			prop.c2sEdit(StructureProp.CHANGES, newChanges, true);
		}
	}

	private static String stateString(@Nullable BlockState state) {
		if (state == null || state.isAir()) {
			return "minecraft:air";
		}

		return BlockUtils.toString(state);
	}

	@Nullable
	private static BlockState parseBlockState(String text) {
		var trimmed = text.trim();

		if (trimmed.isEmpty()) {
			return null;
		}

		try {
			return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, trimmed, false).blockState();
		} catch (Exception ex) {
			return null;
		}
	}

	private void positionRow(String label, int axis) {
		ImGui.tableNextRow();
		ImGui.tableNextColumn();
		ImGui.alignTextToFramePadding();
		ImGui.text(label);
		ImGui.tableNextColumn();
		ImGui.pushItemWidth(-1F);
		ImGuiUtils.FLOAT.set((float) (axis == 0 ? prop.pos.x : axis == 1 ? prop.pos.y : prop.pos.z));
		ImGui.dragFloat("###pos_" + label, ImGuiUtils.FLOAT.getData(), 0.0625F, -30000000F, 30000000F, "%.4f");
		var update = ImUpdate.itemEdit();
		ImGui.popItemWidth();

		if (update.isAny()) {
			double x = axis == 0 ? ImGuiUtils.FLOAT.get() : prop.pos.x;
			double y = axis == 1 ? ImGuiUtils.FLOAT.get() : prop.pos.y;
			double z = axis == 2 ? ImGuiUtils.FLOAT.get() : prop.pos.z;
			prop.c2sEdit(Prop.POSITION, new Vector3d(x, y, z), update.isFull());
		}
	}

	private void booleanRow(String label, PropData<StructureProp, Boolean> data, boolean value) {
		ImGui.tableNextRow();
		ImGui.tableNextColumn();
		ImGui.alignTextToFramePadding();
		ImGui.text(label);
		ImGui.tableNextColumn();

		if (ImGui.checkbox("###" + label, value)) {
			prop.c2sEdit(data, !value, true);
		}
	}

	private void lightRow(String label, PropData<StructureProp, Integer> data, int value) {
		ImGui.tableNextRow();
		ImGui.tableNextColumn();
		ImGui.alignTextToFramePadding();
		ImGui.text(label);
		ImGui.tableNextColumn();
		ImGui.pushItemWidth(-1F);
		ImGuiUtils.INT.set(value);
		ImGui.sliderInt("###" + label, ImGuiUtils.INT.getData(), 0, 15);

		if (ImGuiUtils.INT.get() != value) {
			prop.c2sEdit(data, ImGuiUtils.INT.get(), true);
		}

		ImGui.popItemWidth();
	}
}
