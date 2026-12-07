package com.dbzmod.capability;

import net.minecraft.nbt.CompoundTag;

public class PlayerStats {
    private Race race = Race.NONE;
    private Transformation transformation = Transformation.BASE;
    private KiPower selectedPower = KiPower.KI_BLAST;

    private int str = 5;
    private int dex = 5;
    private int con = 5;
    private int spi = 5;
    private int mnd = 5;
    private int tp = 15;

    private float currentKi = 100f;
    private boolean chargingKi = false;

    public Race getRace() { return race; }
    public void setRace(Race race) { this.race = race; }

    public Transformation getTransformation() { return transformation; }
    public void setTransformation(Transformation transformation) { this.transformation = transformation; }

    public KiPower getSelectedPower() { return selectedPower; }
    public void setSelectedPower(KiPower selectedPower) { this.selectedPower = selectedPower; }

    public int getStr() { return str; }
    public void setStr(int str) { this.str = str; }

    public int getDex() { return dex; }
    public void setDex(int dex) { this.dex = dex; }

    public int getCon() { return con; }
    public void setCon(int con) { this.con = con; }

    public int getSpi() { return spi; }
    public void setSpi(int spi) { this.spi = spi; }

    public int getMnd() { return mnd; }
    public void setMnd(int mnd) { this.mnd = mnd; }

    public int getTp() { return tp; }
    public void setTp(int tp) { this.tp = tp; }
    public void addTp(int amount) { this.tp += amount; }

    public float getCurrentKi() { return currentKi; }
    public void setCurrentKi(float currentKi) {
        this.currentKi = Math.max(0f, Math.min(currentKi, getMaxKi()));
    }

    public boolean isChargingKi() { return chargingKi; }
    public void setChargingKi(boolean chargingKi) { this.chargingKi = chargingKi; }

    public float getMaxKi() {
        return 100f + (spi + mnd) * 18f;
    }

    public int getPowerLevel() {
        int totalStats = str + dex + con + spi + mnd;
        return Math.round(totalStats * transformation.getPowerMultiplier());
    }

    public int getUpgradeCost(int currentStatValue) {
        return Math.max(2, currentStatValue / 3);
    }

    public void copyFrom(PlayerStats source) {
        this.race = source.race;
        this.transformation = source.transformation;
        this.selectedPower = source.selectedPower;
        this.str = source.str;
        this.dex = source.dex;
        this.con = source.con;
        this.spi = source.spi;
        this.mnd = source.mnd;
        this.tp = source.tp;
        this.currentKi = source.currentKi;
        this.chargingKi = false;
    }

    public void saveNBTData(CompoundTag nbt) {
        nbt.putString("race", race.name());
        nbt.putString("transformation", transformation.name());
        nbt.putString("selectedPower", selectedPower.name());
        nbt.putInt("str", str);
        nbt.putInt("dex", dex);
        nbt.putInt("con", con);
        nbt.putInt("spi", spi);
        nbt.putInt("mnd", mnd);
        nbt.putInt("tp", tp);
        nbt.putFloat("currentKi", currentKi);
        nbt.putBoolean("chargingKi", chargingKi);
    }

    public void loadNBTData(CompoundTag nbt) {
        try {
            race = Race.valueOf(nbt.getString("race"));
        } catch (IllegalArgumentException e) {
            race = Race.NONE;
        }
        try {
            transformation = Transformation.valueOf(nbt.getString("transformation"));
        } catch (IllegalArgumentException e) {
            transformation = Transformation.BASE;
        }
        try {
            selectedPower = KiPower.valueOf(nbt.getString("selectedPower"));
        } catch (IllegalArgumentException e) {
            selectedPower = KiPower.KI_BLAST;
        }
        str = nbt.contains("str") ? nbt.getInt("str") : 5;
        dex = nbt.contains("dex") ? nbt.getInt("dex") : 5;
        con = nbt.contains("con") ? nbt.getInt("con") : 5;
        spi = nbt.contains("spi") ? nbt.getInt("spi") : 5;
        mnd = nbt.contains("mnd") ? nbt.getInt("mnd") : 5;
        tp = nbt.contains("tp") ? nbt.getInt("tp") : 15;
        currentKi = nbt.contains("currentKi") ? nbt.getFloat("currentKi") : 100f;
        chargingKi = nbt.getBoolean("chargingKi");
    }
}
