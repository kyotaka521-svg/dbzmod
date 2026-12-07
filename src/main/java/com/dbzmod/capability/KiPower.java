package com.dbzmod.capability;

public enum KiPower {
    KI_BLAST("Rajada de Ki", 20, 6.0f, 0x55CCFF, 0.8f, 0),
    INSTANT_TRANSMISSION("Teletransporte", 35, 0.0f, 0xFFFFFF, 0.5f, 90),
    EXPLOSIVE_WAVE("Onda Explosiva", 55, 14.0f, 0xFFDD44, 2.0f, 110),
    KAMEHAMEHA("Kamehameha", 60, 16.0f, 0x22AAFF, 1.4f, 130),
    GALICK_GUN("Galick Ho", 65, 17.0f, 0xBB44FF, 1.4f, 150),
    KIENZAN("Kienzan", 75, 20.0f, 0xFFEE22, 1.2f, 180),
    MAKANKOSAPPO("Makankosappo", 90, 24.0f, 0xCC66FF, 1.6f, 220),
    BIG_BANG("Big Bang Attack", 110, 28.0f, 0x44DDFF, 1.8f, 300),
    FINAL_FLASH("Resplendor Final", 140, 35.0f, 0xFFDD00, 2.0f, 400),
    SUPERNOVA("Supernova", 170, 44.0f, 0xFF4400, 2.6f, 520),
    SPIRIT_BOMB("Genki Dama", 190, 50.0f, 0x88EEFF, 2.8f, 650),
    DRAGON_FIST("Punho do Dragão", 175, 46.0f, 0xFFAA00, 2.2f, 800),
    DIVINE_KAMEHAMEHA("Kamehameha Divino", 210, 58.0f, 0x44FFFF, 2.4f, 1000),
    HAKAI("Hakai", 240, 68.0f, 0x9911FF, 2.6f, 1250);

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
