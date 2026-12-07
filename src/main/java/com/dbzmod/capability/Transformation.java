package com.dbzmod.capability;

public enum Transformation {
    BASE("Forma Base", 1.0f, 0.0f, 0x55CCFF, 0, "", false, false, false),
    KAIOKEN_X2("Kaioken x2", 1.8f, 0.2f, 0xFF3333, 55, "", false, false, false),
    KAIOKEN_X3("Kaioken x3", 2.2f, 0.25f, 0xFF2828, 70, "", false, false, false),
    KAIOKEN_X4("Kaioken x4", 2.6f, 0.3f, 0xFF2222, 85, "", false, false, false),
    KAIOKEN_X5("Kaioken x5", 3.0f, 0.35f, 0xFF1A1A, 100, "first_training", false, false, false),
    KAIOKEN_X10("Kaioken x10", 3.8f, 0.4f, 0xFF1111, 120, "first_training", false, false, false),
    KAIOKEN_X20("Kaioken x20", 4.6f, 0.48f, 0xEE0000, 145, "first_training", false, true, false),
    KAIOKEN_X50("Kaioken x50", 6.0f, 0.6f, 0xDD0022, 180, "ki_mastery", true, true, false),
    KAIOKEN_X100("Kaioken x100", 8.0f, 0.75f, 0xCC0044, 220, "ki_mastery", true, true, false),
    OOZARU("Oozaru", 5.0f, 0.4f, 0xCC7722, 130, "saiyan_arrival", false, false, false),
    GOLDEN_OOZARU("Oozaru Dourado", 16.0f, 0.8f, 0xFFCC22, 440, "time_chamber", true, true, false),
    ROSE_OOZARU("Oozaru Rosé", 34.0f, 1.1f, 0xFF55AA, 780, "god_of_destruction", true, true, true),
    LEGENDARY_OOZARU("Oozaru Lendário", 38.0f, 1.2f, 0x44FF55, 850, "legendary_broly", true, true, false),
    DIVINE_OOZARU("Oozaru Divino", 52.0f, 1.35f, 0x33DDFF, 1150, "god_of_destruction", true, true, true),
    FALSE_SSJ("Falso Super Saiyajin", 5.8f, 0.5f, 0xFFAA00, 160, "ki_mastery", true, false, false),
    SSJ("Super Saiyajin", 8.5f, 0.55f, 0xFFE633, 240, "emperor_frieza", true, false, false),
    SSJ_GRADE_2("Super Saiyajin Grau 2", 10.5f, 0.65f, 0xFFEE55, 290, "saiyan_arrival", true, false, false),
    SSJ_GRADE_3("Super Saiyajin Grau 3", 12.0f, 0.75f, 0xFFF266, 320, "saiyan_arrival", true, false, false),
    SSJ_FULL_POWER("SSJ Full Power", 13.5f, 0.5f, 0xFFF688, 350, "emperor_frieza", true, false, false),
    SSJ2("Super Saiyajin 2", 15.0f, 0.75f, 0xFFF066, 380, "time_chamber", true, true, false),
    SSJ2_RAGE("SSJ2 Fúria", 17.5f, 0.85f, 0xFFDD22, 420, "time_chamber", true, true, false),
    SSJ3("Super Saiyajin 3", 21.0f, 1.0f, 0xFFD000, 500, "time_chamber", true, true, false),
    SSJ3_FULL_POWER("SSJ3 Full Power", 24.0f, 0.9f, 0xFFCC00, 560, "time_chamber", true, true, false),
    SSJ4("Super Saiyajin 4", 28.0f, 0.95f, 0xFF3355, 620, "time_chamber", true, true, false),
    SSJ4_FULL_POWER("SSJ4 Full Power", 32.0f, 1.0f, 0xFF2244, 700, "time_chamber", true, true, false),
    SSJ4_LIMIT_BREAKER("SSJ4 Limit Breaker", 40.0f, 1.15f, 0xFF4488, 880, "legendary_broly", true, true, true),
    SSJ5("Super Saiyajin 5 (AF)", 45.0f, 1.2f, 0xDDDDFF, 980, "legendary_broly", true, true, true),
    SSJ6("Super Saiyajin 6", 50.0f, 1.25f, 0x99DDFF, 1080, "legendary_broly", true, true, true),
    SSJ7("Super Saiyajin 7", 55.0f, 1.3f, 0x55AAFF, 1180, "legendary_broly", true, true, true),
    SSJ8("Super Saiyajin 8", 60.0f, 1.35f, 0x8855FF, 1280, "god_of_destruction", true, true, true),
    SSJ9("Super Saiyajin 9", 66.0f, 1.4f, 0xCC44FF, 1400, "god_of_destruction", true, true, true),
    SSJ10("Super Saiyajin 10", 74.0f, 1.45f, 0xFFFFFF, 1550, "god_of_destruction", true, true, true),
    SSJ_RAGE("Super Saiyajin Rage", 36.0f, 1.05f, 0x4499FF, 800, "emperor_frieza", true, true, false),
    SSJ_WRATHFUL("Saiyajin Irado (Ikari)", 30.0f, 0.95f, 0x88EE33, 660, "legendary_broly", true, true, false),
    SSJ_GOD("Super Saiyajin Deus", 34.0f, 0.85f, 0xFF2244, 750, "god_of_destruction", false, false, true),
    SSJ_GOD_LIMIT("SSJ Deus Limite", 39.0f, 0.95f, 0xFF1155, 840, "god_of_destruction", true, false, true),
    SSJ_BLUE("Super Saiyajin Blue", 46.0f, 1.1f, 0x22DDFF, 950, "god_of_destruction", true, true, true),
    SSJ_BLUE_EVOLUTION("SSJ Blue Evolution", 54.0f, 1.25f, 0x1166FF, 1120, "god_of_destruction", true, true, true),
    SSJ_BLUE_KAIOKEN_X10("SSJ Blue Kaioken x10", 58.0f, 1.4f, 0x3399FF, 1220, "god_of_destruction", true, true, true),
    SSJ_BLUE_KAIOKEN_X20("SSJ Blue Kaioken x20", 64.0f, 1.55f, 0x5577FF, 1350, "god_of_destruction", true, true, true),
    SSJ_BLUE_UNIVERSAL("SSJ Blue Universal", 76.0f, 1.6f, 0x66FFFF, 1600, "god_of_destruction", true, true, true),
    SSJ_ROSE("Super Saiyajin Rosé", 48.0f, 1.15f, 0xFF55AA, 1000, "god_of_destruction", true, true, true),
    SSJ_ROSE_2("SSJ Rosé 2", 56.0f, 1.3f, 0xFF3399, 1180, "god_of_destruction", true, true, true),
    SSJ_ROSE_3("SSJ Rosé 3", 65.0f, 1.45f, 0xEE2288, 1380, "god_of_destruction", true, true, true),
    SSJ_ROSE_FULL("SSJ Rosé Full Power", 75.0f, 1.55f, 0xFF77CC, 1580, "god_of_destruction", true, true, true),
    SSJ_LEGENDARY("Super Saiyajin Lendário", 52.0f, 1.25f, 0x44FF55, 1100, "legendary_broly", true, true, false),
    SSJ_LEGENDARY_2("SSJ Lendário 2", 60.0f, 1.35f, 0x33EE44, 1280, "legendary_broly", true, true, false),
    SSJ_LEGENDARY_3("SSJ Lendário 3", 68.0f, 1.45f, 0x22DD33, 1450, "legendary_broly", true, true, true),
    SSJ_LEGENDARY_4("SSJ Lendário 4", 78.0f, 1.55f, 0x11CC44, 1680, "legendary_broly", true, true, true),
    SSJ_BERSERK("SSJ Berserk", 57.0f, 1.4f, 0x66FF44, 1200, "legendary_broly", true, true, false),
    SSJ_OMNI("Super Saiyajin Omni", 92.0f, 1.75f, 0xFFFFFF, 2200, "god_of_destruction", true, true, true),
    GOD_SAIYAN_OMNI("Deus Saiyajin Supremo", 98.0f, 1.85f, 0xFFEEDD, 2500, "god_of_destruction", true, true, true),
    NAMEK_GIANT("Namekuseijin Gigante", 6.5f, 0.45f, 0x44DD55, 150, "namek_journey", false, false, false),
    NAMEK_AWAKENED("Namek Despertado", 12.0f, 0.55f, 0x66FF77, 280, "namek_journey", false, false, false),
    SUPER_NAMEK("Super Namekuseijin", 19.0f, 0.7f, 0x33FF66, 420, "namek_journey", true, false, false),
    NAMEK_SAGE("Sábio de Namekusei", 26.0f, 0.8f, 0x55FFAA, 580, "namek_journey", false, true, true),
    POTENTIAL_PICCOLO("Piccolo Potencial Liberado", 34.0f, 0.85f, 0xCCEE44, 740, "namek_journey", true, false, false),
    ORANGE_PICCOLO("Piccolo Laranja", 56.0f, 1.1f, 0xFF8800, 1200, "namek_journey", true, true, true),
    ORANGE_PICCOLO_GIANT("Piccolo Laranja Gigante", 66.0f, 1.25f, 0xFF6600, 1420, "namek_journey", true, true, true),
    DIVINE_NAMEK("Namekuseijin Divino", 78.0f, 1.4f, 0x44FFCC, 1700, "god_of_destruction", true, true, true),
    DRAGON_NAMEK("Avatar de Shenlong", 88.0f, 1.6f, 0xFFD700, 2050, "god_of_destruction", true, true, true),
    NAMEK_ETERNAL("Namek Eterno", 95.0f, 1.7f, 0x88FF88, 2400, "god_of_destruction", true, true, true),
    FROST_2ND("2ª Forma (Gelo)", 4.5f, 0.35f, 0xAA55FF, 110, "saiyan_arrival", false, false, false),
    FROST_3RD("3ª Forma (Gelo)", 7.0f, 0.45f, 0xBB66FF, 170, "saiyan_arrival", false, false, false),
    FINAL_FORM("Forma Final", 14.0f, 0.55f, 0xCC99FF, 320, "emperor_frieza", false, false, false),
    FULL_POWER_100("100% de Poder", 20.0f, 0.8f, 0xDD88FF, 460, "emperor_frieza", true, true, false),
    MECHA_FORM("Forma Mecha", 24.0f, 0.75f, 0xBBBBCC, 540, "emperor_frieza", false, true, false),
    FIFTH_FORM_COOLER("5ª Forma (Cooler)", 32.0f, 0.9f, 0x9933CC, 700, "time_chamber", true, true, false),
    GOLDEN_FRIEZA("Forma Dourada", 44.0f, 1.1f, 0xFFD700, 900, "emperor_frieza", true, false, true),
    GOLDEN_100("Dourada 100%", 54.0f, 1.25f, 0xFFEE33, 1140, "emperor_frieza", true, true, true),
    BLACK_FRIEZA("Black Freeza", 74.0f, 1.4f, 0x9933FF, 1620, "god_of_destruction", true, true, true),
    BLACK_FRIEZA_FULL("Black Freeza Full Power", 84.0f, 1.55f, 0x7711DD, 1900, "god_of_destruction", true, true, true),
    PLATINUM_FRIEZA("Platina Freeza", 91.0f, 1.65f, 0xDDEEFF, 2150, "god_of_destruction", true, true, true),
    GOD_EMPEROR("Imperador Divino", 99.0f, 1.8f, 0xFF44FF, 2550, "god_of_destruction", true, true, true),
    EVIL_MAJIN("Majin Maligno", 9.0f, 0.5f, 0xFF66AA, 210, "time_chamber", false, false, false),
    SUPER_MAJIN("Super Majin", 22.0f, 0.85f, 0xFF55BB, 480, "time_chamber", true, true, false),
    KID_MAJIN("Majin Puro (Kid Boo)", 28.0f, 0.95f, 0xFF4499, 620, "time_chamber", true, true, false),
    MAJIN_ABSORB("Majin Absorção Suprema", 40.0f, 1.05f, 0xFF77CC, 860, "legendary_broly", true, true, true),
    ULTRA_MAJIN("Ultra Majin", 62.0f, 1.3f, 0xFF22AA, 1320, "god_of_destruction", true, true, true),
    DIVINE_MAJIN("Majin Divino", 80.0f, 1.5f, 0xEE66FF, 1750, "god_of_destruction", true, true, true),
    CELL_SEMI("Cell Semi-Perfeito", 11.0f, 0.55f, 0x55BB33, 250, "saiyan_arrival", false, false, false),
    CELL_PERFECT("Cell Perfeito", 18.0f, 0.7f, 0x44CC44, 400, "time_chamber", true, true, false),
    CELL_SUPER_PERFECT("Cell Super Perfeito", 27.0f, 0.9f, 0x66EE44, 600, "time_chamber", true, true, false),
    CELL_MAX("Cell Max", 62.0f, 1.4f, 0xFF3322, 1340, "legendary_broly", true, true, false),
    SUPER_ANDROID("Super Androide", 35.0f, 0.8f, 0x33CCFF, 760, "time_chamber", true, true, false),
    INFINITE_ANDROID("Modo Energia Infinita", 70.0f, 0.2f, 0x44FFFF, 1500, "god_of_destruction", true, true, true),
    MAX_POWER_HUMAN("Poder Máximo (Kame)", 7.5f, 0.45f, 0xFFCC44, 170, "first_training", false, false, false),
    NO_EGO_ZONE("Zona Sem Ego (Kuririn)", 15.0f, 0.55f, 0x88EEFF, 330, "ki_mastery", false, false, true),
    TRI_FORM_FOCUS("Foco Três Olhos", 20.0f, 0.65f, 0xFFEE66, 440, "time_chamber", true, false, false),
    POTENTIAL_UNLEASHED("Potencial Liberado", 25.0f, 0.7f, 0xEEEEEE, 550, "namek_journey", true, false, false),
    MYSTIC_GOHAN("Modo Místico", 36.0f, 0.85f, 0xFFFFFF, 780, "time_chamber", true, true, true),
    MYSTIC_AWAKENED("Místico Despertado", 48.0f, 1.0f, 0xDDEEFF, 1020, "legendary_broly", true, true, true),
    BEAST("Forma Bestial (Beast)", 68.0f, 1.35f, 0xDDDDFF, 1480, "legendary_broly", true, true, true),
    BEAST_FURY("Bestial Fúria", 79.0f, 1.5f, 0xFF88AA, 1720, "god_of_destruction", true, true, true),
    BEAST_SUPREME("Bestial Suprema", 90.0f, 1.65f, 0xFFCCCC, 2100, "god_of_destruction", true, true, true),
    SPIRIT_CONTROL("Controle Espiritual (Yardrat)", 42.0f, 0.75f, 0x55FFDD, 880, "namek_journey", false, false, true),
    Z_WARRIOR_ASCENDED("Guerreiro Z Ascendido", 58.0f, 1.15f, 0xFFAA44, 1240, "legendary_broly", true, true, true),
    HUMAN_GOD("Humano Transcendente", 86.0f, 1.55f, 0x99FFFF, 1950, "god_of_destruction", true, true, true),
    ULTRA_INSTINCT_SIGN("Instinto Superior (Presságio)", 78.0f, 1.45f, 0x88CCFF, 1850, "god_of_destruction", false, true, true),
    ULTRA_INSTINCT("Instinto Superior Completo", 94.0f, 1.65f, 0xFFFFFF, 2300, "god_of_destruction", true, true, true),
    TRUE_ULTRA_INSTINCT("Instinto Superior Verdadeiro", 100.0f, 1.75f, 0xCCEEFF, 2600, "god_of_destruction", true, true, true),
    SUPREME_ULTRA_INSTINCT("Instinto Superior Supremo", 110.0f, 1.9f, 0xE6F7FF, 3000, "god_of_destruction", true, true, true),
    ULTRA_EGO("Ego Superior", 86.0f, 1.55f, 0xBB33FF, 2000, "god_of_destruction", true, true, true),
    ULTRA_EGO_FULL("Ego Superior Full Power", 96.0f, 1.7f, 0x9911EE, 2450, "god_of_destruction", true, true, true),
    ULTRA_EGO_DESTRUCTOR("Ego Superior Destruidor", 108.0f, 1.85f, 0x7700CC, 2900, "god_of_destruction", true, true, true),
    DESTROYER_MODE("Modo Deus da Destruição", 104.0f, 1.8f, 0xAA22FF, 2750, "god_of_destruction", true, true, true),
    ANGEL_AWAKENING("Despertar dos Anjos", 115.0f, 1.95f, 0xBBFFFF, 3300, "god_of_destruction", true, true, true),
    GRAND_PRIEST_AURA("Aura do Sumo Sacerdote", 125.0f, 2.1f, 0x77EEFF, 3800, "god_of_destruction", true, true, true),
    ZEN_O_BLESSING("Bênção do Rei de Tudo", 135.0f, 2.2f, 0xFFEE88, 4300, "god_of_destruction", true, true, true),
    UNIVERSAL_FUSION("Fusão Universal (Vegetto/Gogeta)", 145.0f, 2.35f, 0x44AAFF, 4800, "god_of_destruction", true, true, true),
    OMNI_DRAGON_GOD("Deus Dragão Onipotente", 160.0f, 2.5f, 0xFFD700, 5500, "god_of_destruction", true, true, true);

    private final String displayName;
    private final float multiplier;
    private final float kiDrainPerTick;
    private final int auraColor;
    private final int requiredBasePower;
    private final String requiredQuestId;
    private final boolean spikyAura;
    private final boolean lightning;
    private final boolean divineHalo;

    Transformation(String displayName, float multiplier, float kiDrainPerTick, int auraColor,
                   int requiredBasePower, String requiredQuestId, boolean spikyAura, boolean lightning, boolean divineHalo) {
        this.displayName = displayName;
        this.multiplier = multiplier;
        this.kiDrainPerTick = kiDrainPerTick;
        this.auraColor = auraColor;
        this.requiredBasePower = requiredBasePower;
        this.requiredQuestId = requiredQuestId;
        this.spikyAura = spikyAura;
        this.lightning = lightning;
        this.divineHalo = divineHalo;
    }

    public String getDisplayName() { return displayName; }
    public float getMultiplier() { return multiplier; }
    public float getKiDrainPerTick() { return kiDrainPerTick; }
    public int getAuraColor() { return auraColor; }
    public int getRequiredBasePower() { return requiredBasePower; }
    public String getRequiredQuestId() { return requiredQuestId; }
    public boolean hasSpikyAura() { return spikyAura; }
    public boolean hasLightning() { return lightning; }
    public boolean hasDivineHalo() { return divineHalo; }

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
                sb.append(" + ").append(q.getTitle());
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
