package com.darkworld.entity;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class EntitySettlementNPC extends EntityCreature {
    private SettlementProfession profession = SettlementProfession.TRADER;

    public EntitySettlementNPC(World world) {
        super(world);
        setSize(0.6F, 1.8F);
        enablePersistence();
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(5, new EntityAIWander(this, 0.65D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.22D);
    }

    public SettlementProfession getProfession() { return profession; }

    public void setProfession(SettlementProfession value) {
        profession = value == null ? SettlementProfession.TRADER : value;
        setCustomNameTag(new TextComponentTranslation(
                "entity.dark.settlement_npc." + profession.getKey()).getUnformattedText());
        enablePersistence();
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (world.isRemote) return true;
        player.sendMessage(new TextComponentTranslation("message.dark.npc." + profession.getKey()));
        return true;
    }

    @Override
    protected void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setProfession(SettlementProfession.byId(compound.getInteger("DarkProfession")));
    }

    @Override
    protected void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("DarkProfession", profession.getId());
    }
}
