package com.dbzmod.capability;

public enum Race {
    SAIYAN("Saiyajin", 0xFFD700, 9, 7, 7, 7, 5),
    HUMAN("Humano", 0x55FFFF, 7, 8, 7, 8, 7),
    NAMEKIAN("Namekuseijin", 0x44FF55, 7, 7, 9, 8, 6),
    FROST_DEMON("Demônio do Gelo", 0xBB66FF, 8, 8, 8, 8, 5),
    MAJIN("Majin", 0xFF77BB, 8, 6, 10, 7, 6);

    private final String displayName;
    private final int color;
    private final int baseStr;
    private final int baseDex;
    private final int baseCon;
    private final int baseSpi;
    private final int baseMnd;

    Race(String displayName, int color, int baseStr, int baseDex, int baseCon, int baseSpi, int baseMnd) {
        this.displayName = displayName;
        this.color = color;
        this.baseStr = baseStr;
        this.baseDex = baseDex;
        this.baseCon = baseCon;
        this.baseSpi = baseSpi;
        this.baseMnd = baseMnd;
    }

    public String getDisplayName() { return displayName; }
    public int getColor() { return color; }
    public int getBaseStr() { return baseStr; }
    public int getBaseDex() { return baseDex; }
    public int getBaseCon() { return baseCon; }
    public int getBaseSpi() { return baseSpi; }
    public int getBaseMnd() { return baseMnd; }
}
