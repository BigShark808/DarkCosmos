package com.darkcosmos.mind;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/**
 * Per-player state. Never shared between players and never changed by another player.
 * A Dormant player has Sanity switched off and is ignored by every Dark Cosmos system.
 */
public class PlayerMind {
    public static final float MAX_SANITY = 100f;
    public static final int MAX_INSIGHT = 5;

    private float sanity = MAX_SANITY;
    private int insight = 0;
    private boolean awakened = false;
    private boolean dirty = true;

    public float getSanity() { return sanity; }
    public int getInsight() { return insight; }
    public boolean isAwakened() { return awakened; }
    public SanityStage getStage() { return awakened ? SanityStage.of(sanity) : SanityStage.LUCID; }

    public void setSanity(float value) {
        float v = Mth.clamp(value, 0f, MAX_SANITY);
        if ((int) v != (int) sanity) dirty = true;
        sanity = v;
    }

    public void addSanity(float delta) {
        if (!awakened) return;
        setSanity(sanity + delta);
    }

    public void setInsight(int value) {
        insight = Mth.clamp(value, 0, MAX_INSIGHT);
        dirty = true;
    }

    public void setAwakened(boolean value) {
        awakened = value;
        dirty = true;
    }

    /** Called on death: Sanity back to full, Insight and Awakened kept. */
    public void copyOnDeath(PlayerMind old) {
        this.insight = old.insight;
        this.awakened = old.awakened;
        this.sanity = MAX_SANITY;
        this.dirty = true;
    }

    public void copyAll(PlayerMind old) {
        this.insight = old.insight;
        this.awakened = old.awakened;
        this.sanity = old.sanity;
        this.dirty = true;
    }

    public boolean consumeDirty() {
        boolean d = dirty;
        dirty = false;
        return d;
    }

    public void markDirty() { dirty = true; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Sanity", sanity);
        tag.putInt("Insight", insight);
        tag.putBoolean("Awakened", awakened);
        return tag;
    }

    public void load(CompoundTag tag) {
        sanity = tag.contains("Sanity") ? Mth.clamp(tag.getFloat("Sanity"), 0f, MAX_SANITY) : MAX_SANITY;
        insight = Mth.clamp(tag.getInt("Insight"), 0, MAX_INSIGHT);
        awakened = tag.getBoolean("Awakened");
        dirty = true;
    }

    /** Client-side copy, filled from sync packets. */
    public void applySync(float sanity, int insight, boolean awakened) {
        this.sanity = sanity;
        this.insight = insight;
        this.awakened = awakened;
    }
}
