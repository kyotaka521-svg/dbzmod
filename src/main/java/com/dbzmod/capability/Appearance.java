package com.dbzmod.capability;

public class Appearance {
    public enum HairStyle {
        SPIKY("Espetado (Goku)"),
        ROYAL("Real (Vegeta)"),
        LONG("Longo (Raditz)"),
        SHORT("Curto (Gohan)"),
        BALD("Careca (Kuririn/Piccolo)");

        private final String displayName;
        HairStyle(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
        public HairStyle next() {
            HairStyle[] v = values();
            return v[(this.ordinal() + 1) % v.length];
        }
    }

    public enum OutfitStyle {
        GI("Gi de Luta"),
        SAIYAN_ARMOR("Armadura Saiyajin"),
        NAMEK_ROBE("Traje Namekusei"),
        MAJIN_VEST("Colete Majin"),
        CASUAL("Roupa Casual");

        private final String displayName;
        OutfitStyle(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
        public OutfitStyle next() {
            OutfitStyle[] v = values();
            return v[(this.ordinal() + 1) % v.length];
        }
    }

    public enum ColorOption {
        BLACK("Preto", 0x1A1A22),
        ORANGE("Laranja", 0xFF6600),
        BLUE("Azul", 0x2266FF),
        PURPLE("Roxo", 0x8833CC),
        GOLD("Dourado", 0xFFD700),
        RED("Vermelho", 0xDD2222),
        GREEN("Verde", 0x33BB44),
        PINK("Rosa", 0xFF55AA),
        WHITE("Branco", 0xEEEEEE);

        private final String displayName;
        private final int rgb;
        ColorOption(String displayName, int rgb) {
            this.displayName = displayName;
            this.rgb = rgb;
        }
        public String getDisplayName() { return displayName; }
        public int getRgb() { return rgb; }
        public ColorOption next() {
            ColorOption[] v = values();
            return v[(this.ordinal() + 1) % v.length];
        }
    }
}
