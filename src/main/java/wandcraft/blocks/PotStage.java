package wandcraft.blocks;

import net.minecraft.util.StringRepresentable;

public enum PotStage implements StringRepresentable {

    EMPTY("empty"),
    SPELL("spell"),
    SPELLTYPE("spell_type"),
    SPELLMOD("spell_mod"),
    BREWING("brewing"),
    READY("ready");

    private final String name;

    PotStage(String name) {
        this.name = name;
    }
    @Override
    public String getSerializedName() {
        return name;
    }
}
