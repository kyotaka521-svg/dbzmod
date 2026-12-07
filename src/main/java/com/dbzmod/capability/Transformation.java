package com.dbzmod.capability;

public enum Transformation {
    BASE("Forma Base", 1.0f, 0.0f, 0x55CCFF, 0, false, false),
    KAIOKEN("Kaioken", 1.8f, 0.25f, 0xFF3333, 0, false, false),
    KAIOKEN_X20("Kaioken x20", 3.0f, 0.5f, 0xFF1111, 10, false, false),
    OOZARU("Oozaru", 4.0f, 0.4f, 0xCC7722, 15, false, false),
    FALSE_SSJ("Falso Super Saiyajin", 5.5f, 0.6f, 0xFFAA00, 20, true, false),
    SSJ("Super Saiyajin", 7.5f, 0.55f, 0xFFE633, 25, true, false),
    SSJ_GRADE_2("Super Saiyajin Grau 2", 9.5f, 0.75f, 0xFFEE55, 35, true, false),
    SSJ2("Super Saiyajin 2", 12.5f, 0.8f, 0xFFF066, 45, true, true),
    SSJ3("Super Saiyajin 3", 18.0f, 1.1f, 0xFFD000, 60, true, true),
    SSJ4("Super Saiyajin 4", 24.0f, 1.0f, 0xFF3355, 80, true, true),
    SSJ_GOD("Super Saiyajin Deus", 32.0f, 0.9f, 0xFF2244, 100, false, false),
    SSJ_BLUE("Super Saiyajin Blue", 42.0f, 1.2f, 0x22DDFF, 125, true, true),
    SSJ_BLUE_KAIOKEN("SSJ Blue Kaioken x20", 52.0f, 1.6f, 0x4488FF, 150, true, true),
    SSJ_ROSE("Super Saiyajin Rosé", 46.0f, 1.2f, 0xFF55AA, 140, true, true),
    SSJ_LEGENDARY("Super Saiyajin Lendário", 50.0f, 1.3f, 0x44FF55, 160, true, true),
    GOLDEN_FRIEZA("Forma Dourada", 44.0f, 1.15f, 0xFFD700, 130, false, false),
    BLACK_FRIEZA("Black Freeza", 68.0f, 1.4f, 0x9933FF, 200, false, true),
    ORANGE_PICCOLO("Piccolo Laranja", 54.0f, 1.1f, 0xFF8800, 170, false, false),
    BEAST("Forma Bestial", 64.0f, 1.45f, 0xDDDDFF, 190, true, true),
    ULTRA_INSTINCT_SIGN("Instinto Superior (Presságio)", 72.0f, 1.5f, 0x88CCFF, 220, false, true),
    ULTRA_INSTINCT("Instinto Superior Completo", 88.0f, 1.7f, 0xFFFFFF, 260, true, true),
    ULTRA_EGO("Ego Superior", 84.0f, 1.65f, 0xBB33FF, 250, true, true);

    private final String displayName;
    private final float multiplier;
    private final float kiDrainPerTick;
    private final int auraColor;
    private final int requiredTpCost;
    private final boolean spikyAura;
    private final boolean lightning;

    Transformation(String displayName, float multiplier, float kiDrainPerTick, int auraColor, int requiredTpCost, boolean spikyAura, boolean lightning) {
        this.displayName = displayName;
        this.multiplier = multiplier;
        this.kiDrainPerTick = kiDrainPerTick;
        this.auraColor = auraColor;
        this.requiredTpCost = requiredTpCost;
        this.spikyAura = spikyAura;
        this.lightning = lightning;
    }

    public String getDisplayName() { return displayName; }
    public float getMultiplier() { return multiplier; }
    public float getKiDrainPerTick() { return kiDrainPerTick; }
    public int getAuraColor() { return auraColor; }
    public int getRequiredTpCost() { return requiredTpCost; }
    public boolean hasSpikyAura() { return spikyAura; }
    public boolean hasLightning() { return lightning; }

    public Transformation next() {
        Transformation[] vals = values();
        int idx = this.ordinal() + 1;
        return idx < vals.length ? vals[idx] : this;
    }

    public Transformation previous() {
        Transformation[] vals = values();
        int idx = this.ordinal() - 1;
        return idx >= 0 ? vals[idx] : BASE;
    }
}
