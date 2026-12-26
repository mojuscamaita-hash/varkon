package com.varkon;

import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VarkonEntity extends HostileEntity {
    private final ServerBossBar barra = new ServerBossBar(getDisplayName(), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);
    private int fase = 0;
    private int recarga = 80;
    private int ataque = 0;

    public VarkonEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 500;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16f));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld mundo = (ServerWorld) getWorld();
        float vida = getHealth() / getMaxHealth();
        barra.setPercent(vida);
        mundo.spawnParticles(ParticleTypes.WITCH, getX(), getY() + 3.0, getZ(), 2, 0.3, 0.05, 0.3, 0);

        LivingEntity objetivo = getTarget();
        if (objetivo == null) return;

        if (fase == 0) {
            fase = 1;
            invocar(VarkonMod.GOLEM, 2);
        } else if (fase == 1 && vida <= 0.66f) {
            fase = 2;
            invocar(VarkonMod.BRUJA, 3);
        } else if (fase == 2 && vida <= 0.33f) {
            fase = 3;
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(VarkonMod.MARTILLO));
            setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
        }

        if (fase == 3 && --recarga <= 0) {
            recarga = 80;
            switch (ataque++ % 3) {
                case 0 -> meteoritos(mundo, objetivo);
                case 1 -> cadena(mundo, objetivo);
                default -> golpeSuelo(mundo);
            }
        }
    }

    private void invocar(EntityType<?> tipo, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            double angulo = Math.PI * 2 * i / cantidad;
            tipo.spawn((ServerWorld) getWorld(),
                getBlockPos().add((int) Math.round(Math.cos(angulo) * 3), 0, (int) Math.round(Math.sin(angulo) * 3)),
                SpawnReason.MOB_SUMMONED);
        }
    }

    private void meteoritos(ServerWorld mundo, LivingEntity objetivo) {
        for (int i = 0; i < 4; i++) {
            FireballEntity bola = new FireballEntity(mundo, this, new Vec3d(0, -1, 0), 1);
            bola.setPosition(objetivo.getX() + random.nextInt(7) - 3, objetivo.getY() + 14 + i * 2,
                objetivo.getZ() + random.nextInt(7) - 3);
            mundo.spawnEntity(bola);
        }
    }

    private void cadena(ServerWorld mundo, LivingEntity objetivo) {
        Vec3d tiron = getPos().subtract(objetivo.getPos()).normalize().multiply(1.6);
        objetivo.setVelocity(tiron.x, 0.4, tiron.z);
        objetivo.velocityModified = true;
        objetivo.setOnFireFor(3f);
        mundo.spawnParticles(ParticleTypes.LAVA, objetivo.getX(), objetivo.getY() + 1, objetivo.getZ(), 30, 0.4, 0.6, 0.4, 0);
    }

    private void golpeSuelo(ServerWorld mundo) {
        mundo.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 12, 3, 0.2, 3, 0);
        for (PlayerEntity p : mundo.getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(6), LivingEntity::isAlive)) {
            if (p.damage(getDamageSources().mobAttack(this), 10f)) {
                p.addVelocity(0, 1.0, 0);
                p.velocityModified = true;
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // Fase 1: escudo mientras queden golems
        if (fase == 1 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !getWorld().getEntitiesByClass(GolemObsidiana.class, getBoundingBox().expand(48), LivingEntity::isAlive).isEmpty()) {
            return false;
        }
        // Sus propios meteoritos no le hacen daño
        if (source.getAttacker() == this) return false;
        return super.damage(source, amount);
    }

    @Override
    protected void dropEquipment(ServerWorld world, DamageSource source, boolean causedByPlayer) {
        super.dropEquipment(world, source, causedByPlayer);
        dropStack(new ItemStack(VarkonMod.MARTILLO));
    }

    @Override
    public boolean cannotDespawn() { return true; }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        barra.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        barra.removePlayer(player);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Fase", fase);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        fase = nbt.getInt("Fase");
    }
}
