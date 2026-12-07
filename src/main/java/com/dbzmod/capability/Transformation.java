package com.dbzmod.capability;

public enum Transformation {
    BASE("Forma Base", 1.0f, 0.0f, 0x55CCFF, 0, "", false, false),
    KAIOKEN("Kaioken", 1.8f, 0.25f, 0xFF3333, 60, "", false, false),
    KAIOKEN_X20("Kaioken x20", 3.0f, 0.45f, 0xFF1111, 100, "first_training", false, false),
    OOZARU("Oozaru", 4.2f, 0.4f, 0xCC7722, 130, "saiyan_arrival", false, false),
    FALSE_SSJ("Falso Super Saiyajin", 5.5f, 0.55f, 0xFFAA00, 160, "ki_mastery", true, false),
    SUPER_NAMEK("Super Namekuseijin", 7.0f, 0.5f, 0x33FF66, 200, "namek_journey", false, false),
    SSJ("Super Saiyajin", 8.0f, 0.55f, 0xFFE633, 240, "emperor_frieza", true, false),
    FINAL_FORM("Forma Final", 9.0f, 0.55f, 0xCC99FF, 260, "emperor_frieza", false, false),
    SSJ_GRADE_2("Super Saiyajin Grau 2", 10.5f, 0.7f, 0xFFEE55, 300, "saiyan_arrival", true, false),
    SSJ2("Super Saiyajin 2", 14.0f, 0.8f, 0xFFF066, 360, "time_chamber", true, true),
    ULTIMATE("Potencial Liberado", 17.0f, 0.75f, 0xEEEEEE, 420, "namek_journey", true, false),
    SSJ3("Super Saiyajin 3", 20.0f, 1.05f, 0xFFD000, 500, "time_chamber", true, true),
    SUPER_MAJIN("Super Majin", 22.0f, 0.95f, 0xFF66CC, 540, "time_chamber", false, true),
    SSJ4("Super Saiyajin 4", 26.0f, 1.0f, 0xFF3355, 620, "time_chamber", true, true),
    SSJ_GOD("Super Saiyajin Deus", 34.0f, 0.9f, 0xFF2244, 750, "god_of_destruction", false, false),
    GOLDEN_FRIEZA("Forma Dourada", 42.0f, 1.1f, 0xFFD700, 850, "emperor_frieza", false, false),
    SSJ_BLUE("Super Saiyajin Blue", 46.0f, 1.15f, 0x22DDFF, 950, "god_of_destruction", true, true),
    SSJ_ROSE("Super Saiyajin Rosé", 48.0f, 1.15f, 0xFF55AA, 1000, "god_of_destruction", true, true),
    SSJ_LEGENDARY("Super Saiyajin Lendário", 52.0f, 1.25f, 0x44FF55, 1100, "legendary_broly", true, true),
    ORANGE_PICCOLO("Piccolo Laranja", 56.0f, 1.1f, 0xFF8800, 1200, "namek_journey", false, false),
    SSJ_BLUE_KAIOKEN("SSJ Blue Kaioken x20", 60.0f, 1.55f, 0x4488FF, 1350, "god_of_destruction", true, true),
    BEAST("Forma Bestial", 68.0f, 1.4f, 0xDDDDFF, 1500, "legendary_broly", true, true),
    BLACK_FRIEZA("Black Freeza", 72.0f, 1.4f, 0x9933FF, 1650, "god_of_destruction", false, true),
    ULTRA_INSTINCT_SIGN("Instinto Superior (Presságio)", 78.0f, 1.5f, 0x88CCFF, 1850, "god_of_destruction", false, true),
    ULTRA_EGO("Ego Superior", 86.0f, 1.6f, 0xBB33FF, 2000, "god_of_destruction", true, true),
    ULTRA_INSTINCT("Instinto Superior Completo", 95.0f, 1.7f, 0xFFFFFF, 2300, "god_of_destruction", true, true);

    private final String displayName;
    private final float multiplier;
    private final float kiDrainPerTick;
    private final int auraColor;
    private final int requiredBasePower;
    private final String requiredQuestId;
    private final boolean spikyAura;
    private final boolean lightning;

    Transformation(String displayName, float multiplier, float kiDrainPerTick, int auraColor,
                   int requiredBasePower, String requiredQuestId, boolean spikyAura, boolean lightning) {
        this.displayName = displayName;
        this.multiplier = multiplier;
        this.kiDrainPerTick = kiDrainPerTick;
        this.auraColor = auraColor;
        this.requiredBasePower = requiredBasePower;
        this.requiredQuestId = requiredQuestId;
        this.spikyAura = spikyAura;
        this.lightning = lightning;
    }

    public String getDisplayName() { return displayName; }
    public float getMultiplier() { return multiplier; }
    public float getKiDrainPerTick() { return kiDrainPerTick; }
    public int getAuraColor() { return auraColor; }
    public int getRequiredBasePower() { return requiredBasePower; }
    public String getRequiredQuestId() { return requiredQuestId; }
    public boolean hasSpikyAura() { return spikyAura; }
    public boolean hasLightning() { return lightning; }

    public boolean isUnlocked(PlayerStats stats) {
        if (this == BASE) return true;
        if (stats.getBasePowerLevel() < requiredBasePower) return false;
        if (requiredQuestId != null && !requiredQuestId.isEmpty() && !stats.isQuestClaimed(requiredQuestId)) {
            return false;
        }
        return true;
    }

    public String getRequirementText() {
        if (this == BASE) return "Sempre disponível";
        StringBuilder sb = new StringBuilder("PL Base: " + requiredBasePower);
        if (requiredQuestId != null && !requiredQuestId.isEmpty()) {
            Quest q = Quest.byId(requiredQuestId);
            if (q != null) {
                sb.append(" + Missão: ").append(q.getTitle());
            }
        }
        return sb.toString();
    }

    public Transformation nextUnlocked(PlayerStats stats) {
        Transformation[] vals = values();
        for (int i = this.ordinal() + 1; i < vals.length; i++) {
            if (vals[i].isUnlocked(stats)) return vals[i];
        }
        return this;
    }
}
