package com.dbzmod.capability;

import java.util.List;

public enum Race {
    NONE("Não Escolhida", 0, 0, 0, 0, 0, List.of(Transformation.BASE)),
    SAIYAN("Saiyajin", 4, 2, 2, 2, 0, List.of(
            Transformation.BASE, Transformation.OOZARU, Transformation.SSJ1, Transformation.SSJ2,
            Transformation.SSJ3, Transformation.SSJ4, Transformation.SSJ_GOD,
            Transformation.SSJ_BLUE, Transformation.LSSJ, Transformation.SSJ_ROSE,
            Transformation.ULTRA_EGO, Transformation.ULTRA_INSTINCT
    )),
    HUMAN("Humano", 2, 3, 2, 3, 2, List.of(
            Transformation.BASE, Transformation.KAIOKEN, Transformation.KAIOKEN_X20,
            Transformation.MYSTIC, Transformation.BEAST, Transformation.ULTRA_INSTINCT
    )),
    NAMEKIAN("Namekuseijin", 2, 2, 5, 3, 2, List.of(
            Transformation.BASE, Transformation.GIANT_NAMEK, Transformation.ORANGE_NAMEK, Transformation.BEAST
    )),
    ARCOSIAN("Demônio do Gelo", 3, 4, 1, 4, 1, List.of(
            Transformation.BASE, Transformation.FINAL_FORM, Transformation.GOLDEN, Transformation.BLACK_FRIEZA
    )),
    MAJIN("Majin", 3, 1, 5, 3, 2, List.of(
            Transformation.BASE, Transformation.SUPER_MAJIN, Transformation.PURE_MAJIN, Transformation.ULTRA_EGO
    ));

    private final String displayName;
    private final int bonusStr, bonusDex, bonusCon, bonusSpi, bonusMnd;
    private final List<Transformation> transformations;

    Race(String displayName, int bonusStr, int bonusDex, int bonusCon, int bonusSpi, int bonusMnd, List<Transformation> transformations) {
        this.displayName = displayName;
        this.bonusStr = bonusStr;
        this.bonusDex = bonusDex;
        this.bonusCon = bonusCon;
        this.bonusSpi = bonusSpi;
        this.bonusMnd = bonusMnd;
        this.transformations = transformations;
    }

    public String getDisplayName() { return displayName; }
    public int getBonusStr() { return bonusStr; }
    public int getBonusDex() { return bonusDex; }
    public int getBonusCon() { return bonusCon; }
    public int getBonusSpi() { return bonusSpi; }
    public int getBonusMnd() { return bonusMnd; }
    public List<Transformation> getTransformations() { return transformations; }
}
