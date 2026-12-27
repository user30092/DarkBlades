package com.darkworld.entity;

import com.darkworld.item.DarkItems;
import com.darkworld.core.DarkFaction;
import com.darkworld.core.DarkFactionStanding;
import com.darkworld.core.DarkFactionRelations;
import com.darkworld.core.PlayerData;
import com.darkworld.item.DarkWeaponItems;
import com.darkworld.network.NetworkHandler;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import java.util.ArrayList;
import java.util.List;

public class EntitySettlementNPC extends EntityCreature {
    private SettlementProfession profession = SettlementProfession.TRADER;
    private BlockPos homePosition = BlockPos.ORIGIN;
    private BlockPos workPosition = BlockPos.ORIGIN;
    private boolean hasRoutinePositions;
    private final SettlementTradeStock tradeStock = new SettlementTradeStock();

    public EntitySettlementNPC(World world) {
        super(world);
        setSize(0.6F, 1.8F);
        enablePersistence();
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(4, new EntityAISettlementRoutine(this));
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

    public void setRoutinePositions(BlockPos home, BlockPos work) {
        if (home == null || work == null) return;
        homePosition = home.toImmutable();
        workPosition = work.toImmutable();
        hasRoutinePositions = true;
    }

    public boolean hasRoutinePositions() { return hasRoutinePositions; }
    public BlockPos getHomePosition() { return homePosition; }
    public BlockPos getWorkPosition() { return workPosition; }

    /** Resolve the NPC's display name on the client, where language resources are available. */
    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation("entity.dark.settlement_npc." + profession.getKey());
    }

    public void setProfession(SettlementProfession value) {
        profession = value == null ? SettlementProfession.TRADER : value;
        setCustomNameTag(new TextComponentTranslation(
                "entity.dark.settlement_npc." + profession.getKey()).getUnformattedText());
        enablePersistence();
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (world.isRemote) return true;
        if (player.isSneaking() && tryDonate(player, hand)) return true;
        openDialogue(player);
        return true;
    }

    private void openDialogue(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP)) return;
        PlayerData data = getPlayerData(player);
        DarkFaction faction = factionForProfession();
        DarkFactionStanding standing = data == null ? DarkFactionStanding.NEUTRAL
                : DarkFactionRelations.getEffectiveStanding(data, faction);
        String body = "message.dark.dialogue.body." + profession.getKey();
        if (profession == SettlementProfession.VOID_ACOLYTE || profession == SettlementProfession.ANCIENT_SENTINEL)
            body = "message.dark.npc.dialogue." + profession.getKey() + "." + standing.getKey();
        NetworkHandler.sendDialogue((EntityPlayerMP) player, getEntityId(),
                "entity.dark.settlement_npc." + profession.getKey(), body, getDialogueChoices(data, standing));
    }

    private List<String> getDialogueChoices(PlayerData data, DarkFactionStanding standing) {
        List<String> choices = new ArrayList<String>();
        choices.add("gui.dark.dialogue.ask");
        if (data != null && (data.getIntellect() >= 3.0D || data.getWillpower() >= 3.0D))
            choices.add("gui.dark.dialogue.insight");
        if (standing != DarkFactionStanding.HOSTILE) choices.add("gui.dark.dialogue.quest");
        if (profession == SettlementProfession.TRADER || profession == SettlementProfession.BLACKSMITH
                || profession == SettlementProfession.ASH_KEEPER) choices.add("gui.dark.dialogue.trade");
        return choices;
    }

    /** Rebuilds the choice list on the server; client-supplied indices never authorize a consequence. */
    public void handleDialogueChoice(EntityPlayer player, int choice) {
        if (world.isRemote || player == null || player.getDistanceSq(this) > 36.0D) return;
        PlayerData data = getPlayerData(player);
        DarkFactionStanding standing = data == null ? DarkFactionStanding.NEUTRAL
                : DarkFactionRelations.getEffectiveStanding(data, factionForProfession());
        List<String> choices = getDialogueChoices(data, standing);
        if (choice < 0 || choice >= choices.size()) return;
        String selected = choices.get(choice);
        if ("gui.dark.dialogue.ask".equals(selected)) {
            String memoryFlag = "heard_lore_" + profession.getKey();
            boolean heardBefore = data != null && data.getStoryFlag(memoryFlag);
            if (data != null) data.setStoryFlag(memoryFlag, true);
            if (profession == SettlementProfession.VOID_ACOLYTE || profession == SettlementProfession.ANCIENT_SENTINEL) {
                sendFactionDialogue(player);
                if (heardBefore) player.sendMessage(new TextComponentTranslation("message.dark.dialogue.remembered"));
            } else {
                player.sendMessage(new TextComponentTranslation(heardBefore
                        ? "message.dark.dialogue.lore_repeat." + profession.getKey()
                        : "message.dark.dialogue.lore." + profession.getKey()));
            }
            return;
        }
        if ("gui.dark.dialogue.insight".equals(selected)) {
            if (data == null || (data.getIntellect() < 3.0D && data.getWillpower() < 3.0D)) return;
            String flag = "insight_" + profession.getKey();
            if (data.getStoryFlag(flag)) {
                player.sendMessage(new TextComponentTranslation("message.dark.dialogue.insight_repeat"));
            } else {
                data.setStoryFlag(flag, true);
                player.sendMessage(new TextComponentTranslation("message.dark.dialogue.insight." + profession.getKey()));
            }
            return;
        }
        if ("gui.dark.dialogue.quest".equals(selected)) {
            switch (profession) {
                case TRADER: handleQuest(player, "last_rations", DarkItems.SCAVENGER_MEAT, 8, DarkItems.FIELD_RATION, 4, DarkFaction.LAST_HUMANS); break;
                case BLACKSMITH: handleQuest(player, "tempered_edge", DarkItems.ASHEN_ORE_CHUNK, 6, DarkItems.DARK_ALLOY, 2, DarkFaction.BLACKSMITHS); break;
                case ASH_KEEPER: handleQuest(player, "ashen_remnants", DarkItems.ASHEN_CORE, 3, DarkItems.WARD_CHARM, 1, DarkFaction.ASHEN_ORDER); break;
                case VOID_ACOLYTE: handleMultiStageQuest(player, "void_pilgrimage", DarkItems.GLOOM_SHARD, 3,
                        DarkItems.ASHEN_CORE, 2, DarkItems.CLEANSING_TONIC, 2, DarkFaction.VOID_CULT, 12); break;
                case ANCIENT_SENTINEL: handleMultiStageQuest(player, "oath_of_stone", DarkItems.FROST_CRYSTAL, 4,
                        DarkItems.DARK_ALLOY, 2, DarkItems.ANCIENT_SEAL, 1, DarkFaction.ANCIENT_GUARDIANS, 12); break;
                default: break;
            }
            return;
        }
        if ("gui.dark.dialogue.trade".equals(selected)) {
            if (!tryTrade(player))
                player.sendMessage(new TextComponentTranslation("message.dark.npc.trade_hint." + profession.getKey()));
        }
    }

    /**
     * Sneak-use while holding a profession-specific offering makes a donation.
     * Each faction accepts one offering per in-game day; this is also a controlled
     * way to recover from hostile standing without allowing unlimited reputation farming.
     */
    private boolean tryDonate(EntityPlayer player, EnumHand hand) {
        Item offering;
        DarkFaction faction = factionForProfession();
        int reputationGain;
        switch (profession) {
            case TRADER: offering = DarkItems.FIELD_RATION; reputationGain = 2; break;
            case BLACKSMITH: offering = DarkItems.DARK_ALLOY; reputationGain = 3; break;
            case ASH_KEEPER: offering = DarkItems.CLEANSING_TONIC; reputationGain = 2; break;
            default: return false;
        }
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty() || held.getItem() != offering) return false;
        PlayerData data = getPlayerData(player);
        if (data == null) return true;
        if (data.getFactionReputation(faction) >= 100) {
            player.sendMessage(new TextComponentTranslation("message.dark.donation.max_reputation"));
            return true;
        }
        if (!data.tryRecordFactionDonation(faction, world.getTotalWorldTime() / 24000L)) {
            player.sendMessage(new TextComponentTranslation("message.dark.donation.already_given"));
            return true;
        }
        held.shrink(1);
        if (held.isEmpty()) player.setHeldItem(hand, ItemStack.EMPTY);
        data.addFactionReputation(faction, reputationGain);
        player.inventoryContainer.detectAndSendChanges();
        player.sendMessage(new TextComponentTranslation("message.dark.donation.accepted",
                new TextComponentTranslation("faction.dark." + faction.getKey()), reputationGain));
        if (player instanceof EntityPlayerMP) {
            NetworkHandler.sendPlayerData((EntityPlayerMP) player, data);
        }
        return true;
    }


    private void sendFactionDialogue(EntityPlayer player) {
        DarkFaction faction = factionForProfession();
        PlayerData data = getPlayerData(player);
        DarkFactionStanding standing = data == null ? DarkFactionStanding.NEUTRAL
                : DarkFactionRelations.getEffectiveStanding(data, faction);
        String key = "message.dark.npc.dialogue." + profession.getKey() + "." + standing.getKey();
        player.sendMessage(new TextComponentTranslation(key));
        int state = data == null ? 0 : data.getQuestState(
                profession == SettlementProfession.VOID_ACOLYTE ? "void_pilgrimage" : "oath_of_stone");
        String stage = state == 0 ? "offer" : state == 1 ? "first" : state == 2 ? "second" : "complete";
        player.sendMessage(new TextComponentTranslation("message.dark.npc.dialogue.quest." + stage));
    }

    private void handleMultiStageQuest(EntityPlayer player, String questId,
            Item firstItem, int firstCount, Item secondItem, int secondCount,
            Item rewardItem, int rewardCount, DarkFaction faction, int reputationReward) {
        PlayerData data = getPlayerData(player);
        if (data == null) return;
        DarkFactionStanding standing = DarkFactionRelations.getEffectiveStanding(data, faction);
        if (standing == DarkFactionStanding.HOSTILE) {
            player.sendMessage(new TextComponentTranslation("message.dark.faction.hostile"));
            return;
        }
        int state = data.getQuestState(questId);
        if (state == 0) {
            data.setQuestState(questId, 1);
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".accepted"));
            return;
        }
        if (state == 3) {
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".completed"));
            return;
        }
        if (state == 1) {
            if (!hasItems(player, firstItem, firstCount)) {
                player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".first"));
                return;
            }
            removeItems(player, firstItem, firstCount);
            data.setQuestState(questId, 2);
            player.inventoryContainer.detectAndSendChanges();
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".stage_two"));
            return;
        }
        if (!hasItems(player, secondItem, secondCount)) {
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".second"));
            return;
        }
        removeItems(player, secondItem, secondCount);
        data.setQuestState(questId, 3);
        giveItem(player, new ItemStack(rewardItem, rewardCount));
        data.addFactionReputation(faction, reputationReward);
        player.inventoryContainer.detectAndSendChanges();
        player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".reward"));
        player.sendMessage(new TextComponentTranslation("message.dark.faction.reputation_gain",
                new TextComponentTranslation("faction.dark." + faction.getKey()), reputationReward));
        if (player instanceof EntityPlayerMP) NetworkHandler.sendPlayerData((EntityPlayerMP) player, data);
    }

    private boolean tryTrade(EntityPlayer player) {
        if (tradeStock.supports(profession)
                && !tradeStock.hasStock(profession, Math.floorDiv(world.getTotalWorldTime(), 24000L))) {
            player.sendMessage(new TextComponentTranslation("message.dark.npc.trade_restock"));
            return true;
        }
        switch (profession) {
            case TRADER:
                return exchange(player, DarkItems.SCAVENGER_MEAT, 2, DarkItems.FIELD_RATION, 1,
                        "message.dark.npc.trade.trader");
            case BLACKSMITH:
                return exchange(player, DarkItems.ASHEN_ORE_CHUNK, 4, DarkWeaponItems.RUSTED_SWORD, 1,
                        "message.dark.npc.trade.blacksmith");
            case ASH_KEEPER:
                return exchange(player, DarkItems.ASHEN_CORE, 1, DarkItems.CLEANSING_TONIC, 1,
                        "message.dark.npc.trade.ash_keeper");
            default:
                return false;
        }
    }

    private boolean exchange(EntityPlayer player, Item payment, int baseCost,
                             Item reward, int rewardCount, String messageKey) {
        DarkFaction faction = factionForProfession();
        PlayerData data = getPlayerData(player);
        DarkFactionStanding standing = data == null ? DarkFactionStanding.NEUTRAL
                : DarkFactionRelations.getEffectiveStanding(data, faction);
        if (standing == DarkFactionStanding.HOSTILE) {
            player.sendMessage(new TextComponentTranslation("message.dark.faction.hostile"));
            return true;
        }

        int cost = baseCost;
        if (standing == DarkFactionStanding.UNFRIENDLY) cost = baseCost + 1;
        else if (standing == DarkFactionStanding.FRIENDLY) cost = Math.max(1, baseCost - 1);
        else if (standing == DarkFactionStanding.ALLIED) cost = Math.max(1, baseCost - 2);

        if (!hasItems(player, payment, cost)) {
            player.sendMessage(new TextComponentTranslation("message.dark.npc.trade_cost", cost,
                    new ItemStack(payment).getDisplayName()));
            return true;
        }

        if (tradeStock.supports(profession)
                && !tradeStock.consume(profession, Math.floorDiv(world.getTotalWorldTime(), 24000L))) {
            player.sendMessage(new TextComponentTranslation("message.dark.npc.trade_restock"));
            return true;
        }
        removeItems(player, payment, cost);
        giveItem(player, new ItemStack(reward, rewardCount));
        player.inventoryContainer.detectAndSendChanges();
        player.sendMessage(new TextComponentTranslation(messageKey));
        if (data != null) {
            data.addFactionReputation(faction, 2);
            player.sendMessage(new TextComponentTranslation("message.dark.faction.reputation_gain",
                    new TextComponentTranslation("faction.dark." + faction.getKey()), 2));
        }
        return true;
    }

    /** Server-only quest transaction with reputation-gated access and one-time rewards. */
    private void handleQuest(EntityPlayer player, String questId, Item objective, int objectiveCount,
                             Item rewardItem, int rewardCount, DarkFaction faction) {
        PlayerData data = getPlayerData(player);
        if (data == null) return;
        DarkFactionStanding standing = DarkFactionRelations.getEffectiveStanding(data, faction);
        if (standing == DarkFactionStanding.HOSTILE) {
            player.sendMessage(new TextComponentTranslation("message.dark.faction.hostile"));
            return;
        }

        int state = data.getQuestState(questId);
        if (state == 0) {
            data.setQuestState(questId, 1);
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".accepted"));
            return;
        }
        if (state == 2) {
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".completed"));
            return;
        }
        if (!hasItems(player, objective, objectiveCount)) {
            player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".progress"));
            return;
        }

        removeItems(player, objective, objectiveCount);
        data.setQuestState(questId, 2);
        giveItem(player, new ItemStack(rewardItem, rewardCount));
        data.addFactionReputation(faction, 8);
        player.inventoryContainer.detectAndSendChanges();
        player.sendMessage(new TextComponentTranslation("message.dark.quest." + questId + ".reward"));
        player.sendMessage(new TextComponentTranslation("message.dark.faction.reputation_gain",
                new TextComponentTranslation("faction.dark." + faction.getKey()), 8));
    }

    private PlayerData getPlayerData(EntityPlayer player) {
        return player.hasCapability(PlayerData.CAPABILITY, null)
                ? player.getCapability(PlayerData.CAPABILITY, null) : null;
    }

    private void giveItem(EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) player.dropItem(stack, false);
    }

    private DarkFaction factionForProfession() {
        switch (profession) {
            case TRADER: return DarkFaction.LAST_HUMANS;
            case BLACKSMITH: return DarkFaction.BLACKSMITHS;
            case ASH_KEEPER: return DarkFaction.ASHEN_ORDER;
            case VOID_ACOLYTE: return DarkFaction.VOID_CULT;
            case ANCIENT_SENTINEL: return DarkFaction.ANCIENT_GUARDIANS;
            default: return DarkFaction.LAST_HUMANS;
        }
    }

    private boolean hasItems(EntityPlayer player, Item item, int count) {
        int found = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (!stack.isEmpty() && stack.getItem() == item) found += stack.getCount();
            if (found >= count) return true;
        }
        return false;
    }

    private void removeItems(EntityPlayer player, Item item, int count) {
        int remaining = count;
        for (int slot = 0; slot < player.inventory.mainInventory.size() && remaining > 0; slot++) {
            ItemStack stack = player.inventory.mainInventory.get(slot);
            if (stack.isEmpty() || stack.getItem() != item) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
            if (stack.isEmpty()) player.inventory.mainInventory.set(slot, ItemStack.EMPTY);
        }
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setProfession(SettlementProfession.byId(compound.getInteger("DarkProfession")));
        tradeStock.readFromNBT(compound);
        if (compound.getBoolean("HasRoutine")
                && compound.hasKey("HomeX", 3) && compound.hasKey("HomeY", 3) && compound.hasKey("HomeZ", 3)
                && compound.hasKey("WorkX", 3) && compound.hasKey("WorkY", 3) && compound.hasKey("WorkZ", 3)) {
            setRoutinePositions(
                    new BlockPos(compound.getInteger("HomeX"), compound.getInteger("HomeY"), compound.getInteger("HomeZ")),
                    new BlockPos(compound.getInteger("WorkX"), compound.getInteger("WorkY"), compound.getInteger("WorkZ")));
        }
    }

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("DarkProfession", profession.getId());
        tradeStock.writeToNBT(compound);
        compound.setBoolean("HasRoutine", hasRoutinePositions);
        if (hasRoutinePositions) {
            compound.setInteger("HomeX", homePosition.getX());
            compound.setInteger("HomeY", homePosition.getY());
            compound.setInteger("HomeZ", homePosition.getZ());
            compound.setInteger("WorkX", workPosition.getX());
            compound.setInteger("WorkY", workPosition.getY());
            compound.setInteger("WorkZ", workPosition.getZ());
        }
    }
}
