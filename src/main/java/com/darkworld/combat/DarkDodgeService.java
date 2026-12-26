package com.darkworld.combat;

import com.darkworld.core.PlayerData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.Vec3d;

/** Server-authoritative short evasive burst with a small, bounded combat iframe window. */
public final class DarkDodgeService {
    private static final String COOLDOWN_KEY = "dark_dodge_cooldown";
    private static final String IFRAME_KEY = "dark_dodge_iframes";
    private static final int COOLDOWN_TICKS = 30;
    private static final int IFRAME_TICKS = 4;
    private static final float STAMINA_COST = 22.0F;

    private DarkDodgeService() { }

    public static void tryDodge(EntityPlayerMP player) {
        if (player == null || player.world.isRemote || player.isDead
                || player.isCreative() || player.isSpectator()
                || player.isRiding() || player.capabilities.isFlying
                || !player.onGround || !player.hasCapability(PlayerData.CAPABILITY, null)) return;

        NBTTagCompound dataTag = player.getEntityData();
        if (dataTag.getInteger(COOLDOWN_KEY) > 0) return;
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        if (!data.consumeStamina(STAMINA_COST)) return;

        float yaw = player.rotationYaw * 0.017453292F;
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0.0D, Math.cos(yaw));
        Vec3d right = new Vec3d(Math.cos(yaw), 0.0D, Math.sin(yaw));
        Vec3d direction = forward.scale(player.moveForward).add(right.scale(player.moveStrafing));
        if (direction.lengthSquared() < 0.01D) direction = forward.scale(-1.0D);
        direction = direction.normalize();

        player.motionX += direction.x * 0.72D;
        player.motionY = Math.max(player.motionY, 0.12D);
        player.motionZ += direction.z * 0.72D;
        player.velocityChanged = true;
        player.fallDistance = 0.0F;
        dataTag.setInteger(COOLDOWN_KEY, COOLDOWN_TICKS);
        dataTag.setInteger(IFRAME_KEY, IFRAME_TICKS);
    }

    public static boolean hasCombatIFrames(EntityPlayerMP player) {
        return player != null && player.getEntityData().getInteger(IFRAME_KEY) > 0;
    }

    public static void tick(EntityPlayerMP player) {
        NBTTagCompound tag = player.getEntityData();
        int cooldown = tag.getInteger(COOLDOWN_KEY);
        int iframes = tag.getInteger(IFRAME_KEY);
        if (cooldown > 0) tag.setInteger(COOLDOWN_KEY, cooldown - 1);
        if (iframes > 0) tag.setInteger(IFRAME_KEY, iframes - 1);
    }
}
