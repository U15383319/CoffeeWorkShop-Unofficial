package net.langball.coffee.menu;

import net.langball.coffee.block.MachineBlock.Kind;

/** Shared menu, screen and JEI geometry, in logical pixels. */
public record MachineGuiLayout(Kind kind) {
    public static MachineGuiLayout forKind(Kind kind) {
        return new MachineGuiLayout(kind);
    }

    public boolean soda() { return kind == Kind.SODA_MACHINE; }
    public boolean hasFuelSlot() { return !soda() && kind != Kind.COFFEE_MACHINE; }
    public int machineSlotCount() { return soda() ? 4 : hasFuelSlot() ? 3 : 2; }
    public int inputX() { return kind == Kind.COFFEE_MACHINE ? 41 : 56; }
    public int inputY() { return kind == Kind.COFFEE_MACHINE ? 35 : 17; }
    public int secondaryX() { return 56; }
    public int secondaryY() { return 53; }
    public int waterX() { return 8; }
    public int waterY() { return 35; }
    public int outputX() { return 116; }
    public int outputY() { return 35; }
    public int progressX() { return 79; }
    public int progressY() { return 34; }
    public int progressWidth() { return 24; }
    public int progressHeight() { return 16; }
}
