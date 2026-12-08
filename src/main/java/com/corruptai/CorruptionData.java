package com.corruptai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.saveddata.SavedData;

/** Nivel de corrupción del mundo (0-100), guardado con el mundo. */
public class CorruptionData extends SavedData {
    public int level;

    public static CorruptionData load(CompoundTag t) {
        CorruptionData d = new CorruptionData();
        d.level = t.getInt("level");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        t.putInt("level", level);
        return t;
    }

    public void set(int v) {
        level = Mth.clamp(v, 0, 100);
        setDirty();
    }
}
