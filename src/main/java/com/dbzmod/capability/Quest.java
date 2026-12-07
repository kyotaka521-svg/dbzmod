package com.dbzmod.capability;

public enum Quest {
    FIRST_TRAINING("first_training", "Início do Treino", "Derrote 5 criaturas no mundo", 5, 40, "Libera Kaioken x20"),
    KI_MASTERY("ki_mastery", "Controle de Ki", "Alcance PL Base 120 (upe no menu Status)", 120, 60, "Libera Falso SSJ"),
    SAIYAN_ARRIVAL("saiyan_arrival", "A Chegada do Príncipe", "Derrote o chefe Vegeta", 1, 100, "Libera Oozaru e SSJ Grau 2"),
    NAMEK_JOURNEY("namek_journey", "Viagem a Namekusei", "Use a Nave Espacial para ir a Namekusei", 1, 120, "Libera Super Namek e Piccolo Laranja"),
    EMPEROR_FRIEZA("emperor_frieza", "Imperador do Mal", "Derrote o chefe Freeza", 1, 180, "Libera Super Saiyajin e Forma Dourada"),
    TIME_CHAMBER("time_chamber", "Sala do Tempo", "Entre na Sala do Tempo com o Orbe", 1, 200, "Libera SSJ2, SSJ3 e SSJ4"),
    LEGENDARY_BROLY("legendary_broly", "O Lendário Saiyajin", "Derrote o chefe Broly", 1, 300, "Libera SSJ Lendário e Forma Bestial"),
    GOD_OF_DESTRUCTION("god_of_destruction", "Desafio Divino", "Derrote o Deus da Destruição Bills", 1, 500, "Libera SSJ Deus, Blue, Instinto e Ego");

    private final String id;
    private final String title;
    private final String description;
    private final int targetCount;
    private final int rewardTp;
    private final String unlockHint;

    Quest(String id, String title, String description, int targetCount, int rewardTp, String unlockHint) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.targetCount = targetCount;
        this.rewardTp = rewardTp;
        this.unlockHint = unlockHint;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getTargetCount() { return targetCount; }
    public int getRewardTp() { return rewardTp; }
    public String getUnlockHint() { return unlockHint; }

    public static Quest byId(String id) {
        for (Quest q : values()) {
            if (q.id.equals(id)) return q;
        }
        return null;
    }
}
