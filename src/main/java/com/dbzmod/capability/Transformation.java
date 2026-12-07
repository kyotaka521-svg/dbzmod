package com.dbzmod.capability;

public enum Transformation {
    BASE("Forma Base", 1.0f, 0.0f, 0.45f, 0.75f, 1.0f, false, 0),
    KAIOKEN("Kaioken", 1.5f, 0.35f, 0.95f, 0.15f, 0.15f, false, 5),
    KAIOKEN_X20("Kaioken x20", 2.4f, 0.65f, 1.0f, 0.05f, 0.10f, true, 18),
    OOZARU("Oozaru", 3.2f, 0.30f, 0.85f, 0.45f, 0.10f, false, 8),
    SSJ1("Super Saiyajin", 2.2f, 0.25f, 1.0f, 0.85f, 0.15f, false, 10),
    SSJ2("Super Saiyajin 2", 3.0f, 0.40f, 1.0f, 0.90f, 0.25f, true, 20),
    SSJ3("Super Saiyajin 3", 4.2f, 0.65f, 1.0f, 0.80f, 0.10f, true, 35),
    SSJ4("Super Saiyajin 4", 6.2f, 0.55f, 0.95f, 0.15f, 0.25f, true, 48),
    SSJ_GOD("Super Saiyajin Deus", 5.8f, 0.50f, 0.95f, 0.15f, 0.20f, false, 45),
    SSJ_BLUE("Super Saiyajin Blue", 7.5f, 0.75f, 0.10f, 0.75f, 1.0f, true, 65),
    LSSJ("Super Saiyajin Lendário", 8.0f, 0.80f, 0.15f, 1.0f, 0.35f, true, 75),
    SSJ_ROSE("Super Saiyajin Rosé", 8.4f, 0.80f, 1.0f, 0.25f, 0.65f, true, 80),
    BEAST("Forma Bestial", 9.2f, 0.85f, 0.88f, 0.82f, 1.0f, true, 90),
    ULTRA_EGO("Ego Superior", 10.2f, 0.95f, 0.60f, 0.10f, 0.95f, true, 100),
    ULTRA_INSTINCT("Instinto Superior", 11.0f, 1.05f, 0.92f, 0.96f, 1.0f, true, 110),
    MYSTIC("Potencial Liberado", 4.5f, 0.35f, 0.95f, 0.95f, 1.0f, false, 30),
    GIANT_NAMEK("Forma Gigante", 3.0f, 0.30f, 0.20f, 0.90f, 0.30f, false, 15),
    ORANGE_NAMEK("Namekuseijin Laranja", 6.8f, 0.55f, 1.0f, 0.45f, 0.05f, true, 55),
    FINAL_FORM("Forma Final", 3.2f, 0.25f, 0.75f, 0.25f, 0.95f, false, 15),
    GOLDEN("Forma Dourada", 7.2f, 0.75f, 1.0f, 0.80f, 0.10f, true, 65),
    BLACK_FRIEZA("Black Form", 9.8f, 0.95f, 0.25f, 0.10f, 0.35f, true, 95),
    SUPER_MAJIN("Super Majin", 3.6f, 0.35f, 1.0f, 0.40f, 0.75f, false, 20),
    PURE_MAJIN("Majin Puro", 6.8f, 0.60f, 0.95f, 0.20f, 0.65f, true, 55);

    private final String displayName;
    private final float powerMultiplier;
    private final float kiDrainPerTick;
    private final float r, g, b;
    private final boolean hasLightning;
    private final int requiredLevel;

    Transformation(String displayName, float powerMultiplier, float kiDrainPerTick,
                   float r, float g, float b, boolean hasLightning, int requiredLevel) {
        this.displayName = displayName;
        this.powerMultiplier = powerMultiplier;
        this.kiDrainPerTick = kiDrainPerTick;
        this.r = r;
        this.g = g;
        this.b = b;
        this.hasLightning = hasLightning;
        this.requiredLevel = requiredLevel;
    }

    public String getDisplayName() { return displayName; }
    public float getPowerMultiplier() { return powerMultiplier; }
    public float getKiDrainPerTick() { return kiDrainPerTick; }
    public float getR() { return r; }
    public float getG() { return g; }
    public float getB() { return b; }
    public boolean hasLightning() { return hasLightning; }
    public int getRequiredLevel() { return requiredLevel; }
}
