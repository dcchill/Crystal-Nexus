package net.crystalnexus.processing;

import net.minecraft.util.StringRepresentable;

public enum IndustrialPlantKind implements StringRepresentable {
    DISTILLATION("distillation", 1, 3, true),
    BOILER("boiler", 2, 2, false),
    HEAT_EXCHANGER("heat_exchanger", 2, 2, false),
    TURBINE("turbine", 1, 1, true),
    CENTRIFUGE("centrifuge", 1, 1, false);

    private final String name;
    private final int inputs;
    private final int outputs;
    private final boolean multiblock;

    IndustrialPlantKind(String name, int inputs, int outputs, boolean multiblock) {
        this.name = name;
        this.inputs = inputs;
        this.outputs = outputs;
        this.multiblock = multiblock;
    }

    @Override public String getSerializedName() { return name; }
    public int inputs() { return inputs; }
    public int outputs() { return outputs; }
    public boolean multiblock() { return multiblock; }
    public int itemOutputs() { return this == CENTRIFUGE ? 3 : 0; }
}
