package com.darkworld.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import com.darkworld.network.NetworkHandler;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.TextFormatting;
import org.lwjgl.input.Mouse;

/** Persistent atlas of discovered settlements, centered on the player's current position. */
public final class DarkSettlementMapScreen extends GuiScreen {
    private static final int MAP_SIZE = 190;
    private static final double DEFAULT_PIXELS_PER_BLOCK = 0.12D;
    private static final double MIN_PIXELS_PER_BLOCK = 0.02D;
    private static final double MAX_PIXELS_PER_BLOCK = 0.32D;
    private final List<Marker> markers = new ArrayList<Marker>();
    private int playerX;
    private int playerZ;
    private int dimension;
    private double viewCenterX;
    private double viewCenterZ;
    private double pixelsPerBlock = DEFAULT_PIXELS_PER_BLOCK;
    private int dragLastX;
    private int dragLastY;
    private boolean viewInitialized;
    private boolean dragging;
    private boolean received;

    @Override public void initGui() {
        if (mc.player != null && mc.world != null) NetworkHandler.requestSettlementMap();
    }

    public void setMapData(NBTTagCompound payload) {
        if (payload == null || !payload.hasKey("Settlements", 9)) return;
        int incomingDimension = payload.getInteger("Dimension");
        if (mc.world == null || mc.world.provider.getDimension() != incomingDimension) return;
        playerX = payload.getInteger("PlayerX");
        playerZ = payload.getInteger("PlayerZ");
        dimension = incomingDimension;
        if (!viewInitialized) {
            viewCenterX = playerX;
            viewCenterZ = playerZ;
            viewInitialized = true;
        }
        markers.clear();
        NBTTagList list = payload.getTagList("Settlements", 10);
        for (int i = 0; i < list.tagCount() && markers.size() < 512; i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            String name = tag.getString("Name");
            if (name.isEmpty() || name.length() > 48) continue;
            markers.add(new Marker(tag.getInteger("X"), tag.getInteger("Z"),
                name, tag.getString("Region")));
        }
        Collections.sort(markers, new Comparator<Marker>() {
            @Override public int compare(Marker a, Marker b) {
                long da = distanceSquared(a.x, a.z, playerX, playerZ);
                long db = distanceSquared(b.x, b.z, playerX, playerZ);
                return Long.compare(da, db);
            }
        });
        received = true;
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left = width / 2 - 155;
        int top = height / 2 - 112;
        drawCenteredString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.atlas.title"),
            width / 2, top - 15, 0xFFFFFF);

        int mapX = left;
        int mapY = top;
        drawRect(mapX - 2, mapY - 2, mapX + MAP_SIZE + 2, mapY + MAP_SIZE + 2, 0xFF211B18);
        drawRect(mapX, mapY, mapX + MAP_SIZE, mapY + MAP_SIZE, 0xFF594936);
        drawRect(mapX + 2, mapY + 2, mapX + MAP_SIZE - 2, mapY + MAP_SIZE - 2, 0xFF786344);

        for (int i = 1; i < 4; i++) {
            int offset = i * MAP_SIZE / 4;
            drawRect(mapX + offset, mapY + 4, mapX + offset + 1, mapY + MAP_SIZE - 4, 0x557F725B);
            drawRect(mapX + 4, mapY + offset, mapX + MAP_SIZE - 4, mapY + offset + 1, 0x557F725B);
        }
        drawRect(mapX + MAP_SIZE / 2, mapY + 5, mapX + MAP_SIZE / 2 + 1,
            mapY + MAP_SIZE - 5, 0x887F725B);
        drawRect(mapX + 5, mapY + MAP_SIZE / 2, mapX + MAP_SIZE - 5,
            mapY + MAP_SIZE / 2 + 1, 0x887F725B);

        int centerX = mapX + MAP_SIZE / 2;
        int centerY = mapY + MAP_SIZE / 2;
        for (Marker marker : markers) {
            int px = centerX + (int) Math.round((marker.x - viewCenterX) * pixelsPerBlock);
            int py = centerY + (int) Math.round((marker.z - viewCenterZ) * pixelsPerBlock);
            if (px < mapX + 5 || px > mapX + MAP_SIZE - 5
                || py < mapY + 5 || py > mapY + MAP_SIZE - 5) continue;
            drawRect(px - 3, py - 3, px + 4, py + 4, 0xFF20150F);
            drawRect(px - 2, py - 2, px + 3, py + 3, 0xFFE5C47A);
        }

        int playerMapX = centerX + (int) Math.round((playerX - viewCenterX) * pixelsPerBlock);
        int playerMapY = centerY + (int) Math.round((playerZ - viewCenterZ) * pixelsPerBlock);
        if (playerMapX >= mapX + 3 && playerMapX <= mapX + MAP_SIZE - 3
                && playerMapY >= mapY + 3 && playerMapY <= mapY + MAP_SIZE - 3) {
            drawRect(playerMapX - 3, playerMapY - 3, playerMapX + 4, playerMapY + 4, 0xFFB52D24);
            drawRect(playerMapX - 1, playerMapY - 1, playerMapX + 2, playerMapY + 2, 0xFFFFE6C0);
        }

        int listX = left + MAP_SIZE + 13;
        int y = top + 2;
        drawString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.atlas.known_places"), listX, y, 0xFFFFFF);
        y += 15;
        if (!received) {
            drawString(fontRenderer, TextFormatting.GRAY + I18n.format("gui.dark.atlas.loading"), listX, y, 0xCCCCCC);
        } else if (markers.isEmpty()) {
            drawString(fontRenderer, I18n.format("gui.dark.atlas.empty"), listX, y, 0xAAAAAA);
        } else {
            int shown = Math.min(10, markers.size());
            for (int i = 0; i < shown; i++) {
                Marker marker = markers.get(i);
                drawString(fontRenderer, TextFormatting.YELLOW + marker.name,
                    listX, y, 0xFFFFFF);
                y += 10;
                drawString(fontRenderer, TextFormatting.DARK_GRAY + regionLabel(marker.region),
                    listX + 3, y, 0xBBBBBB);
                y += 10;
                drawString(fontRenderer, TextFormatting.GRAY.toString() + marker.x + ", " + marker.z,
                    listX + 3, y, 0xBBBBBB);
                y += 15;
            }
            if (markers.size() > shown)
                drawString(fontRenderer, I18n.format("gui.dark.atlas.more", markers.size() - shown),
                    listX, y, 0xAAAAAA);
        }

        drawString(fontRenderer, I18n.format("gui.dark.atlas.player_legend"), left, top + MAP_SIZE + 8, 0xDDDDDD);
        drawString(fontRenderer, I18n.format("gui.dark.atlas.settlement_legend"), left + 78, top + MAP_SIZE + 8, 0xDDDDDD);
        drawString(fontRenderer, I18n.format("gui.dark.atlas.zoom", Math.round(pixelsPerBlock * 100.0D)),
            left + 170, top + MAP_SIZE + 8, 0xDDDDDD);
        drawCenteredString(fontRenderer, TextFormatting.GRAY + I18n.format("gui.dark.atlas.controls"),
            width / 2, top + MAP_SIZE + 25, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private static String regionLabel(String region) {
        if (region == null || region.isEmpty()) return I18n.format("gui.dark.atlas.region.unknown");
        String key = region.startsWith("dark:") ? region.substring("dark:".length()) : region;
        return I18n.format("gui.dark.atlas.region." + key);
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            double factor = wheel > 0 ? 1.2D : (1.0D / 1.2D);
            pixelsPerBlock = Math.max(MIN_PIXELS_PER_BLOCK,
                    Math.min(MAX_PIXELS_PER_BLOCK, pixelsPerBlock * factor));
        }
    }

    @Override protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        int left = width / 2 - 155;
        int top = height / 2 - 112;
        if (mouseButton == 0 && mouseX >= left && mouseX <= left + MAP_SIZE
                && mouseY >= top && mouseY <= top + MAP_SIZE) {
            dragging = true;
            dragLastX = mouseX;
            dragLastY = mouseY;
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton,
                                              long timeSinceLastClick) {
        if (dragging && clickedMouseButton == 0 && pixelsPerBlock > 0.0D) {
            viewCenterX -= (mouseX - dragLastX) / pixelsPerBlock;
            viewCenterZ -= (mouseY - dragLastY) / pixelsPerBlock;
            dragLastX = mouseX;
            dragLastY = mouseY;
            return;
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = false;
        super.mouseReleased(mouseX, mouseY, state);
    }

    private static long distanceSquared(int x1, int z1, int x2, int z2) {
        long dx = (long) x1 - x2;
        long dz = (long) z1 - z2;
        return dx * dx + dz * dz;
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1 || keyCode == org.lwjgl.input.Keyboard.KEY_M) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    private static final class Marker {
        final int x, z;
        final String name, region;
        Marker(int x, int z, String name, String region) {
            this.x = x; this.z = z; this.name = name; this.region = region;
        }
    }
}
