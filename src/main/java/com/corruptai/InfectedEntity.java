package com.corruptai;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Un zombi corrompido por ASISTENTE-7: rojo, brillante, no se quema y te deja ciego. */
public class InfectedEntity extends Zombie {
    public InfectedEntity(EntityType<? extends InfectedEntity> type, Level level) {
        super(type, level);
    }

    @Override protected boolean isSunSensitive() { return false; }
    @Override public boolean isBaby() { return false; }
    @Override public boolean isCurrentlyGlowing() { return true; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENDERMAN_STARE; }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60));
            l.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120));
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource src, int looting, boolean recent) {
        super.dropCustomDeathLoot(src, looting, recent);
        if (this.random.nextFloat() < 0.4F) {
            ItemStack chip = new ItemStack(Items.REDSTONE);
            chip.setHoverName(Component.literal("§4§kXX§c Fragmento de datos §4§kXX"));
            this.spawnAtLocation(chip);
        }
    }
}
