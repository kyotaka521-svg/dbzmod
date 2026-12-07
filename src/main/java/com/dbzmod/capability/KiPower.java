package com.dbzmod.capability;

public enum KiPower {
    KI_BLAST("Rajada de Ki", 20, 6.0f, 1.6f, 0.9f, 0.9f, 0.2f, 0.8f),
    KAMEHAMEHA("Kamehameha", 60, 16.0f, 2.2f, 0.2f, 0.75f, 1.0f, 2.2f),
    GALICK_GUN("Galick Ho", 65, 17.5f, 2.1f, 0.75f, 0.2f, 1.0f, 2.2f),
    KIENZAN("Kienzan (Disco Destruidor)", 50, 22.0f, 2.5f, 1.0f, 0.9f, 0.1f, 1.2f),
    MAKANKOSAPPO("Makankosappo", 75, 26.0f, 3.0f, 0.7f, 0.15f, 1.0f, 1.8f),
    BIG_BANG("Big Bang Attack", 90, 28.0f, 1.8f, 0.1f, 0.65f, 1.0f, 3.5f),
    FINAL_FLASH("Final Flash", 100, 30.0f, 2.4f, 1.0f, 0.9f, 0.1f, 3.2f),
    DRAGON_FIST("Punho do Dragão", 110, 34.0f, 2.6f, 1.0f, 0.75f, 0.05f, 3.8f),
    SPIRIT_BOMB("Genki Dama", 150, 44.0f, 1.1f, 0.4f, 0.95f, 1.0f, 5.5f),
    HAKAI("Hakai (Destruição)", 180, 58.0f, 1.5f, 0.55f, 0.05f, 0.85f, 4.5f),
    INSTANT_TRANSMISSION("Teletransporte", 35, 0.0f, 0.0f, 0.2f, 1.0f, 0.9f, 0.0f);

    private final String displayName;
    private final float kiCost;
    private final float baseDamage;
    private final float speed;
    private final float r, g, b;
    private final float explosionRadius;

    KiPower(String displayName, float kiCost, float baseDamage, float speed,
            float r, float g, float b, float explosionRadius) {
        this.displayName = displayName;
        this.kiCost = kiCost;
        this.baseDamage = baseDamage;
        this.speed = speed;
        this.r = r;
        this.g = g;
        this.b = b;
        this.explosionRadius = explosionRadius;
    }

    public String getDisplayName() { return displayName; }
    public float getKiCost() { return kiCost; }
    public float getBaseDamage() { return baseDamage; }
    public float getSpeed() { return speed; }
    public float getR() { return r; }
    public float getG() { return g; }
    public float getB() { return b; }
    public float getExplosionRadius() { return explosionRadius; }
}
