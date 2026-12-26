package com.varkon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class GolemObsidiana extends IronGolemEntity {
    public GolemObsidiana(EntityType<? extends IronGolemEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.6));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target == null || target instanceof PlayerEntity) super.setTarget(target);
    }

    @Override
    public boolean cannotDespawn() { return true; }
}
