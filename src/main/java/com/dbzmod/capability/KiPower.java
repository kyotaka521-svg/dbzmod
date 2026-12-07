package com.dbzmod.capability;

public enum KiPower {
    KI_BLAST("Rajada de Ki", 20, 6.0f, 0x55CCFF, 0.8f, 0),
    INSTANT_TRANSMISSION("Teletransporte", 35, 0.0f, 0xFFFFFF, 0.5f, 90),
    EXPLOSIVE_WAVE("Onda Explosiva", 55, 14.0f, 0xFFDD44, 2.0f, 110),
    KAMEHAMEHA("Kamehameha", 60, 16.0f, 0x22AAFF, 1.4f, 130),
    GALICK_GUN("Galick Ho", 65, 17.0f, 0xBB44FF, 1.4f, 150),
    MASENKO("Masenko", 68, 18.0f, 0xFFEE44, 1.4f, 165),
    KIENZAN("Kienzan", 75, 20.0f, 0xFFEE22, 1.2f, 180),
    DODON_RAY("Raio Dodon", 50, 15.0f, 0xFF8833, 1.0f, 195),
    MAKANKOSAPPO("Makankosappo", 90, 24.0f, 0xCC66FF, 1.6f, 220),
    HELLZONE_GRENADE("Granada Infernal", 100, 26.0f, 0xFFAA22, 1.7f, 260),
    BIG_BANG("Big Bang Attack", 110, 28.0f, 0x44DDFF, 1.8f, 300),
    DEATH_BEAM("Raio da Morte", 95, 27.0f, 0xFF44AA, 1.2f, 340),
    FINAL_FLASH("Resplendor Final", 140, 35.0f, 0xFFDD00, 2.0f, 400),
    SOLAR_FLARE("Taiyoken (Clarão)", 45, 8.0f, 0xFFFFFF, 2.2f, 430),
    SUPER_KAMEHAMEHA("Super Kamehameha", 150, 39.0f, 0x1188FF, 2.1f, 470),
    SUPERNOVA("Supernova", 170, 44.0f, 0xFF4400, 2.6f, 520),
    DEATH_BALL("Esfera da Morte", 175, 46.0f, 0xCC22FF, 2.6f, 580),
    SPIRIT_BOMB("Genki Dama", 190, 50.0f, 0x88EEFF, 2.8f, 650),
    DRAGON_FIST("Punho do Dragão", 175, 48.0f, 0xFFAA00, 2.2f, 800),
    KAMEHAMEHA_X10("Kamehameha x10", 195, 54.0f, 0xFF2233, 2.3f, 900),
    DIVINE_KAMEHAMEHA("Kamehameha Divino", 210, 58.0f, 0x44FFFF, 2.4f, 1000),
    ROSE_LASSO("Lâmina Rosé", 205, 56.0f, 0xFF4499, 2.2f, 1100),
    HAKAI("Hakai", 240, 68.0f, 0x9911FF, 2.6f, 1250),
    BIG_BANG_KAME("Big Bang Kamehameha", 250, 74.0f, 0x33EEFF, 2.8f, 1450),
    FINAL_KAMEHAMEHA("Kamehameha Final", 270, 82.0f, 0xFFEE44, 3.0f, 1700),
    TIME_SKIP("Salto no Tempo (Hit)", 160, 45.0f, 0xBB44FF, 1.8f, 1900),
    POWER_IMPACT("Impacto Supremo (Jiren)", 280, 90.0f, 0xFF3322, 3.0f, 2200),
    UNIVERSAL_DESTRUCTION("Destruição Universal", 320, 110.0f, 0xFFFFFF, 3.5f, 2800);

    private final String displayName;
    private final int kiCost;
    private final float baseDamage;
    private final int color;
    private final float size;
    private final int requiredBasePower;

    KiPower(String displayName, int kiCost, float baseDamage, int color, float size, int requiredBasePower) {
        this.displayName = displayName;
        this.kiCost = kiCost;
        this.baseDamage = baseDamage;
        this.color = color;
        this.size = size;
        this.requiredBasePower = requiredBasePower;
    }

    public String getDisplayName() { return displayName; }
    public int getKiCost() { return kiCost; }
    public float getBaseDamage() { return baseDamage; }
    public int getColor() { return color; }
    public float getSize() { return size; }
    public int getRequiredBasePower() { return requiredBasePower; }

    public boolean isUnlocked(PlayerStats stats) {
        return stats.getBasePowerLevel() >= requiredBasePower;
    }

    public KiPower next() {
        KiPower[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
