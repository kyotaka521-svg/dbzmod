package com.dbzmod.capability;

public enum KiPower {
    KI_BLAST("Rajada de Ki", 20, 6.0f, 0x55CCFF, 0.8f),
    KAMEHAMEHA("Kamehameha", 60, 16.0f, 0x22AAFF, 1.4f),
    GALICK_GUN("Galick Ho", 65, 17.0f, 0xBB44FF, 1.4f),
    KIENZAN("Kienzan", 75, 20.0f, 0xFFEE22, 1.2f),
    MAKANKOSAPPO("Makankosappo", 90, 24.0f, 0xCC66FF, 1.6f),
    BIG_BANG("Big Bang Attack", 110, 28.0f, 0x44DDFF, 1.8f),
    FINAL_FLASH("Resplendor Final", 140, 35.0f, 0xFFDD00, 2.0f),
    SPIRIT_BOMB("Genki Dama", 180, 48.0f, 0x88EEFF, 2.8f),
    DRAGON_FIST("Punho do Dragão", 160, 42.0f, 0xFFAA00, 2.2f),
    HAKAI("Hakai", 220, 60.0f, 0x9911FF, 2.5f),
    INSTANT_TRANSMISSION("Teletransporte", 35, 0.0f, 0xFFFFFF, 0.5f);

    private final String displayName;
    private final int kiCost;
    private final float baseDamage;
    private final int color;
    private final float size;

    KiPower(String displayName, int kiCost, float baseDamage, int color, float size) {
        this.displayName = displayName;
        this.kiCost = kiCost;
        this.baseDamage = baseDamage;
        this.color = color;
        this.size = size;
    }

    public String getDisplayName() { return displayName; }
    public int getKiCost() { return kiCost; }
    public float getBaseDamage() { return baseDamage; }
    public int getColor() { return color; }
    public float getSize() { return size; }

    public KiPower next() {
        KiPower[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
