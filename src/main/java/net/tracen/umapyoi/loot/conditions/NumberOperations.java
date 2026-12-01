package net.tracen.umapyoi.loot.conditions;

import net.minecraft.util.StringRepresentable;

import javax.annotation.Nonnull;

public enum NumberOperations implements StringRepresentable {
    GREATER(">"),
    GREATER_OR_EQUAL(">="),
    EQUAL("="),
    LESS_OR_EQUAL("<="),
    LESS("<");

    NumberOperations(String serializedName) {
        this.serializedName = serializedName;
    }
    private final String serializedName;
    public static final EnumCodec<NumberOperations> CODEC = StringRepresentable.fromEnum(NumberOperations::values);

    @Nonnull
    @Override
    public String getSerializedName() {
        return this.serializedName;
    }
}
