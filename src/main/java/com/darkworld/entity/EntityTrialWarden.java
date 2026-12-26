package com.darkworld.entity;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;

/**
 * Optional guardian of the rare Trial Ground. Its two readable area attacks
 * are server-authoritative; the boss bar follows normal entity tracking.
 */
public final class EntityTrialWarden extends EntityMob {
    private static final float MAX_HEALTH = 160.0F;
    private static final int SHOCKWAVE_WARNING_TICKS = 30;
    private final BossInfoServer bossInfo = new BossInfoServer(
            new TextComponentTranslation("entity.dark.trial_warden"),
            BossInfo.Color.PURPLE, BossInfo.Overlay.PROGRESS);
    private int shockwaveWindup;
    private int shockwaveCooldown = 80;

    public EntityTrialWarden(World world) {
        super(world);
        setSize(1.05F, 2.85F);
        experienceValue = 40;
        enablePersistence();
        setCustomNameTag(new TextComponentTranslation("entity.dark.trial_warden").getUnformattedText());
        setAlwaysRenderNameTag(true);
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(1, new EntityTelegraphedMeleeAI(this, 0.9D, 26, 34, 32.0D));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(
                this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(MAX_HEALTH);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.24D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(8.0D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
        getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(8.0D);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.75D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote) return;

        bossInfo.setPercent(MathHelper.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        if (!isEntityAlive()) return;

        Entity target = getAttackTarget();
        if (!(target instanceof EntityPlayer) || !target.isEntityAlive()) return;

        if (shockwaveWindup > 0) {
            shockwaveWindup--;
            if (shockwaveWindup == 0) releaseShockwave();
            return;
        }

        if (shockwaveCooldown > 0) shockwaveCooldown--;
        if (shockwaveCooldown == 0 && getDistanceSq(target) <= 8.0D * 8.0D) {
            shockwaveWindup = SHOCKWAVE_WARNING_TICKS;
            world.setEntityState(this, (byte) 4);
        }
    }

    private void releaseShockwave() {
        TrialWardenCombatProfile profile = TrialWardenCombatProfile.forHealth(getHealth(), getMaxHealth());
        double radius = profile.getShockwaveRadius();
        double radiusSq = radius * radius;
        List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class,
                getEntityBoundingBox().grow(radius, 2.0D, radius));
        for (EntityPlayer player : players) {
            if (!player.isEntityAlive() || getDistanceSq(player) > radiusSq
                    || !getEntitySenses().canSee(player)) continue;
            if (player.attackEntityFrom(DamageSource.causeMobDamage(this), profile.getShockwaveDamage())) {
                player.knockBack(this, profile.getKnockback(),
                        player.posX - posX, player.posZ - posZ);
            }
        }
        world.setEntityState(this, (byte) 5);
        world.playSound(null, getPosition(), net.minecraft.init.SoundEvents.ENTITY_IRONGOLEM_ATTACK,
                SoundCategory.HOSTILE, 1.0F,
                profile == TrialWardenCombatProfile.ENRAGED ? 0.65F : 0.8F);
        shockwaveCooldown = profile.getShockwaveCooldown();
    }

    @Override
    public void handleStatusUpdate(byte id) {
        if (id == 4 || id == 5) {
            boolean impact = id == 5;
            if (world.isRemote) {
                int count = impact ? 34 : 22;
                double radius = impact ? 5.2D : 3.8D;
                for (int i = 0; i < count; i++) {
                    double angle = (Math.PI * 2.0D * i) / count;
                    double px = posX + Math.cos(angle) * radius;
                    double pz = posZ + Math.sin(angle) * radius;
                    world.spawnParticle(impact ? EnumParticleTypes.CRIT_MAGIC : EnumParticleTypes.SPELL_WITCH,
                            px, posY + 0.12D, pz, 0.0D, impact ? 0.12D : 0.02D, 0.0D);
                }
                world.playSound(posX, posY, posZ,
                        net.minecraft.init.SoundEvents.ENTITY_IRONGOLEM_ATTACK,
                        SoundCategory.HOSTILE, impact ? 0.9F : 0.45F,
                        impact ? 0.65F : 0.95F, false);
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override
    public void addTrackingPlayer(EntityPlayerMP player) {
        super.addTrackingPlayer(player);
        bossInfo.addPlayer(player);
    }

    @Override
    public void removeTrackingPlayer(EntityPlayerMP player) {
        super.removeTrackingPlayer(player);
        bossInfo.removePlayer(player);
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        dropItem(com.darkworld.item.DarkItems.ANCIENT_SEAL, 1);
        dropItem(com.darkworld.item.DarkItems.DARK_ALLOY, 2 + rand.nextInt(3));
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        shockwaveCooldown = Math.max(0, Math.min(200, compound.getInteger("ShockwaveCooldown")));
        shockwaveWindup = Math.max(0, Math.min(SHOCKWAVE_WARNING_TICKS,
                compound.getInteger("ShockwaveWindup")));
    }

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("ShockwaveCooldown", shockwaveCooldown);
        compound.setInteger("ShockwaveWindup", shockwaveWindup);
    }
}
