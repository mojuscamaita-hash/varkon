package com.varkon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.world.World;

public class BrujaForja extends WitchEntity {
    public BrujaForja(EntityType<? extends WitchEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (age % 40 == 0) {
            for (VarkonEntity jefe : getWorld().getEntitiesByClass(VarkonEntity.class,
                    getBoundingBox().expand(24), LivingEntity::isAlive)) {
                jefe.heal(2f);
            }
        }
    }

    @Override
    public boolean cannotDespawn() { return true; }
}
