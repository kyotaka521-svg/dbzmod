package com.dbzmod.capability;

import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerStats {
    private Race race = Race.SAIYAN;
    private Transformation transformation = Transformation.BASE;
    private KiPower selectedPower = KiPower.KI_BLAST;

    private int strength = 9;
    private int dexterity = 7;
    private int constitution = 7;
    private int spirit = 7;
    private int mind = 5;

    private float currentKi = 350.0f;
    private int tp = 30;

    private boolean chargingKi = false;
    private int transformAnimTicks = 0;

    private final Map<String, Integer> questProgress = new HashMap<>();
    private final Set<String> claimedQuests = new HashSet<>();

    public Race getRace() { return race; }
    public void setRace(Race race) {
        this.race = race;
        this.strength = race.getBaseStr();
        this.dexterity = race.getBaseDex();
        this.constitution = race.getBaseCon();
        this.spirit = race.getBaseSpi();
        this.mind = race.getBaseMnd();
        this.currentKi = getMaxKi();
    }

    public Transformation getTransformation() { return transformation; }
    public void setTransformation(Transformation transformation) { this.transformation = transformation; }

    public KiPower getSelectedPower() { return selectedPower; }
    public void setSelectedPower(KiPower selectedPower) { this.selectedPower = selectedPower; }

    public int getStrength() { return strength; }
    public int getDexterity() { return dexterity; }
    public int getConstitution() { return constitution; }
    public int getSpirit() { return spirit; }
    public int getMind() { return mind; }

    public float getCurrentKi() { return currentKi; }
    public void setCurrentKi(float currentKi) { this.currentKi = Math.max(0, Math.min(currentKi, getMaxKi())); }

    public float getMaxKi() {
        return 100.0f + (spirit * 30.0f) + (mind * 20.0f);
    }

    public int getTp() { return tp; }
    public void setTp(int tp) { this.tp = Math.max(0, tp); }
    public void addTp(int amount) { this.tp = Math.max(0, this.tp + amount); }

    public boolean isChargingKi() { return chargingKi; }
    public void setChargingKi(boolean chargingKi) { this.chargingKi = chargingKi; }

    public int getTransformAnimTicks() { return transformAnimTicks; }
    public void setTransformAnimTicks(int transformAnimTicks) { this.transformAnimTicks = Math.max(0, transformAnimTicks); }

    public int getBasePowerLevel() {
        return (strength + dexterity + constitution + spirit + mind) * 2;
    }

    public int getPowerLevel() {
        return Math.round(getBasePowerLevel() * transformation.getMultiplier());
    }

    public int getUpgradeCost(int currentVal) {
        return Math.max(2, currentVal / 3);
    }

    public boolean upgradeStat(String stat) {
        int current;
        switch (stat) {
            case "STR": current = strength; break;
            case "DEX": current = dexterity; break;
            case "CON": current = constitution; break;
            case "SPI": current = spirit; break;
            case "MND": current = mind; break;
            default: return false;
        }
        int cost = getUpgradeCost(current);
        if (tp < cost) return false;
        tp -= cost;
        switch (stat) {
            case "STR": strength++; break;
            case "DEX": dexterity++; break;
            case "CON": constitution++; break;
            case "SPI": spirit++; currentKi = Math.min(getMaxKi(), currentKi + 30); break;
            case "MND": mind++; currentKi = Math.min(getMaxKi(), currentKi + 20); break;
        }
        return true;
    }

    public int getQuestProgress(Quest q) {
        if (q == Quest.KI_MASTERY) {
            return Math.min(q.getTargetCount(), getBasePowerLevel());
        }
        return questProgress.getOrDefault(q.getId(), 0);
    }

    public void addQuestProgress(String questId, int amount) {
        Quest q = Quest.byId(questId);
        if (q == null) return;
        int cur = questProgress.getOrDefault(questId, 0);
        questProgress.put(questId, Math.min(q.getTargetCount(), cur + amount));
    }

    public boolean isQuestClaimed(String questId) {
        return claimedQuests.contains(questId);
    }

    public boolean isQuestReady(Quest q) {
        return !isQuestClaimed(q.getId()) && getQuestProgress(q) >= q.getTargetCount();
    }

    public boolean claimQuest(Quest q) {
        if (!isQuestReady(q)) return false;
        claimedQuests.add(q.getId());
        addTp(q.getRewardTp());
        return true;
    }

    public void copyFrom(PlayerStats source) {
        this.race = source.race;
        this.transformation = source.transformation;
        this.selectedPower = source.selectedPower;
        this.strength = source.strength;
        this.dexterity = source.dexterity;
        this.constitution = source.constitution;
        this.spirit = source.spirit;
        this.mind = source.mind;
        this.currentKi = source.currentKi;
        this.tp = source.tp;
        this.chargingKi = source.chargingKi;
        this.transformAnimTicks = source.transformAnimTicks;
        this.questProgress.clear();
        this.questProgress.putAll(source.questProgress);
        this.claimedQuests.clear();
        this.claimedQuests.addAll(source.claimedQuests);
    }

    public void saveNBTData(CompoundTag nbt) {
        nbt.putInt("race", race.ordinal());
        nbt.putInt("transformation", transformation.ordinal());
        nbt.putInt("selectedPower", selectedPower.ordinal());
        nbt.putInt("strength", strength);
        nbt.putInt("dexterity", dexterity);
        nbt.putInt("constitution", constitution);
        nbt.putInt("spirit", spirit);
        nbt.putInt("mind", mind);
        nbt.putFloat("currentKi", currentKi);
        nbt.putInt("tp", tp);
        nbt.putBoolean("chargingKi", chargingKi);
        nbt.putInt("transformAnimTicks", transformAnimTicks);

        CompoundTag qp = new CompoundTag();
        for (Map.Entry<String, Integer> e : questProgress.entrySet()) {
            qp.putInt(e.getKey(), e.getValue());
        }
        nbt.put("questProgress", qp);

        CompoundTag cq = new CompoundTag();
        for (String id : claimedQuests) {
            cq.putBoolean(id, true);
        }
        nbt.put("claimedQuests", cq);
    }

    public void loadNBTData(CompoundTag nbt) {
        Race[] races = Race.values();
        int rIdx = nbt.getInt("race");
        race = (rIdx >= 0 && rIdx < races.length) ? races[rIdx] : Race.SAIYAN;

        Transformation[] forms = Transformation.values();
        int tIdx = nbt.getInt("transformation");
        transformation = (tIdx >= 0 && tIdx < forms.length) ? forms[tIdx] : Transformation.BASE;

        KiPower[] powers = KiPower.values();
        int pIdx = nbt.getInt("selectedPower");
        selectedPower = (pIdx >= 0 && pIdx < powers.length) ? powers[pIdx] : KiPower.KI_BLAST;

        strength = nbt.contains("strength") ? nbt.getInt("strength") : race.getBaseStr();
        dexterity = nbt.contains("dexterity") ? nbt.getInt("dexterity") : race.getBaseDex();
        constitution = nbt.contains("constitution") ? nbt.getInt("constitution") : race.getBaseCon();
        spirit = nbt.contains("spirit") ? nbt.getInt("spirit") : race.getBaseSpi();
        mind = nbt.contains("mind") ? nbt.getInt("mind") : race.getBaseMnd();
        currentKi = nbt.contains("currentKi") ? nbt.getFloat("currentKi") : getMaxKi();
        tp = nbt.contains("tp") ? nbt.getInt("tp") : 30;
        chargingKi = nbt.getBoolean("chargingKi");
        transformAnimTicks = nbt.getInt("transformAnimTicks");

        questProgress.clear();
        if (nbt.contains("questProgress")) {
            CompoundTag qp = nbt.getCompound("questProgress");
            for (String key : qp.getAllKeys()) {
                questProgress.put(key, qp.getInt(key));
            }
        }
        claimedQuests.clear();
        if (nbt.contains("claimedQuests")) {
            CompoundTag cq = nbt.getCompound("claimedQuests");
            for (String key : cq.getAllKeys()) {
                if (cq.getBoolean(key)) claimedQuests.add(key);
            }
        }
    }
}
