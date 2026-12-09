package dev.latvian.mods.vidlib.feature.imgui.builder;

import dev.latvian.mods.vidlib.feature.imgui.ImGraphics;
import dev.latvian.mods.vidlib.feature.imgui.ImUpdate;
import imgui.ImGui;
import imgui.flag.ImGuiSliderFlags;

public class DoubleImBuilder implements ImBuilder<Double> {
	public static ImBuilderType<Double> type(double min, double max, boolean logarithmic) {
		return () -> new DoubleImBuilder(min, max, logarithmic);
	}

	public static ImBuilderType<Double> type(double min, double max) {
		return type(min, max, false);
	}

	public static final ImBuilderType<Double> TYPE = type(0D, 1D);

	public final float[] value;
	public final double min, max;
	public final boolean logarithmic;

	public DoubleImBuilder(double min, double max, boolean logarithmic) {
		this.value = new float[]{0F};
		this.min = min;
		this.max = max;
		this.logarithmic = logarithmic;
	}

	public DoubleImBuilder(double min, double max) {
		this(min, max, false);
	}

	@Override
	public void set(Double v) {
		value[0] = v.floatValue();
	}

	@Override
	public ImUpdate imgui(ImGraphics graphics) {
		int flags = logarithmic ? ImGuiSliderFlags.Logarithmic : 0;
		ImGui.dragFloat("###double", value, 0.0625F, (float) min, (float) max, "%.4f", flags);
		return ImUpdate.itemEdit();
	}

	@Override
	public Double build() {
		return (double) value[0];
	}

	@Override
	public boolean equals(Double a, Double b) {
		return Math.abs(a - b) < 0.0001D;
	}
}
