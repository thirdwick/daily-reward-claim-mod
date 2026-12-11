package com.thirdwick.loginloot;

import java.io.IOException;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class RewardPickerScreen extends GuiScreen {
    private static final int MAX_WIDTH = 520;
    private static final int MAX_HEIGHT = 340;
    private static final long REVEAL_DURATION_MS = 420L;
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<String, ResourceLocation>();
    private final RewardFlow flow;
    private final RewardFlow.Offer offer;
    private final long[] revealStarted;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int cardWidth;
    private int cardHeight;
    private int cardGap;
    private int cardStartX;
    private int cardY;
    private int buttonY;
    private int selected = -1;

    public RewardPickerScreen(RewardFlow flow, RewardFlow.Offer offer) {
        this.flow = flow;
        this.offer = offer;
        this.revealStarted = new long[offer.options.size()];
    }

    @Override
    public void initGui() {
        panelWidth = Math.min(MAX_WIDTH, width - 16);
        panelHeight = Math.min(MAX_HEIGHT, height - 16);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        cardGap = 10;
        int count = offer.options.size();
        cardWidth = Math.min(140, (panelWidth - 36 - Math.max(0, count - 1) * cardGap) / count);
        cardHeight = Math.max(40, Math.min(166, panelHeight - 136));
        int rowWidth = count * cardWidth + Math.max(0, count - 1) * cardGap;
        cardStartX = (width - rowWidth) / 2;
        cardY = panelY + 76;
        buttonY = panelY + panelHeight - 48;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || flow.isSubmitting()) {
            return;
        }
        for (int i = 0; i < offer.options.size(); i++) {
            int cardX = cardStartX + i * (cardWidth + cardGap);
            if (inside(mouseX, mouseY, cardX, cardY, cardWidth, cardHeight)) {
                selected = i;
                if (revealStarted[i] == 0L) {
                    revealStarted[i] = System.currentTimeMillis();
                }
                playClick();
                return;
            }
        }
        if (selected >= 0 && isRevealed(selected)
                && inside(mouseX, mouseY, panelX + 18, buttonY, panelWidth - 36, 26)) {
            flow.claim(selected);
            playClick();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        Gui.drawRect(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF20D1722);
        Gui.drawRect(panelX, panelY, panelX + panelWidth, panelY + 3, 0xFF53D6B2);
        Gui.drawRect(panelX + 10, panelY + 63, panelX + panelWidth - 10, panelY + 64, 0xFF344553);
        drawCenteredString(fontRendererObj, "DAILY BEACON", width / 2, panelY + 14, 0xFF53D6B2);
        drawCenteredString(fontRendererObj, "Reveal each card, then choose the reward to claim", width / 2, panelY + 33,
                0xFFCDD7E0);

        int revealedCount = 0;
        for (int i = 0; i < offer.options.size(); i++) {
            if (isRevealed(i)) {
                revealedCount++;
            }
            drawCard(i, cardStartX + i * (cardWidth + cardGap), cardY);
        }

        drawCenteredString(fontRendererObj, "REVEALED " + revealedCount + " / " + offer.options.size(), width / 2,
                panelY + 51, 0xFF8AABB5);
        boolean canClaim = selected >= 0 && isRevealed(selected) && !flow.isSubmitting();
        String label = flow.isSubmitting() ? "Submitting..."
                : canClaim ? "Claim selected reward"
                        : selected >= 0 && !isRevealed(selected) ? "Revealing..." : "Reveal and select a card";
        Gui.drawRect(panelX + 18, buttonY, panelX + panelWidth - 18, buttonY + 26, canClaim ? 0xFF17836F : 0xFF303A43);
        drawCenteredString(fontRendererObj, label, width / 2, buttonY + 9, 0xFFFFFFFF);
        drawCenteredString(fontRendererObj, EnumChatFormatting.GRAY + "Esc to close", width / 2,
                panelY + panelHeight - 14, 0xFF8A98A4);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawCard(int index, int x, int y) {
        long started = revealStarted[index];
        boolean revealed = isRevealed(index);
        float progress = started == 0L ? 0.0F
                : Math.min(1.0F, (System.currentTimeMillis() - started) / (float) REVEAL_DURATION_MS);
        boolean animating = started > 0L && !revealed;
        int visibleWidth = animating ? Math.max(4, Math.round(cardWidth * Math.abs(1.0F - progress * 2.0F)))
                : cardWidth;
        int visibleX = x + (cardWidth - visibleWidth) / 2;
        if (revealed || (animating && progress >= 0.5F)) {
            drawFace(index, visibleX, y, visibleWidth);
        } else {
            drawBack(index, visibleX, y, visibleWidth);
        }
        if (index == selected) {
            Gui.drawRect(x - 2, y - 2, x + cardWidth + 2, y, 0xFFFFD166);
            Gui.drawRect(x - 2, y + cardHeight, x + cardWidth + 2, y + cardHeight + 2, 0xFFFFD166);
            Gui.drawRect(x - 2, y, x, y + cardHeight, 0xFFFFD166);
            Gui.drawRect(x + cardWidth, y, x + cardWidth + 2, y + cardHeight, 0xFFFFD166);
        }
    }

    private void drawBack(int index, int x, int y, int visibleWidth) {
        int accent = index % 2 == 0 ? 0xFF53D6B2 : 0xFF65A9FF;
        Gui.drawRect(x, y, x + visibleWidth, y + cardHeight, 0xFF172738);
        Gui.drawRect(x, y, x + visibleWidth, y + 3, accent);
        Gui.drawRect(x, y + cardHeight - 3, x + visibleWidth, y + cardHeight, accent);
        if (visibleWidth >= 48) {
            drawCenteredString(fontRendererObj, String.format("%02d", index + 1), x + visibleWidth / 2, y + 16, accent);
        }
        if (visibleWidth >= 74) {
            drawCenteredString(fontRendererObj, "?", x + visibleWidth / 2, y + cardHeight / 2 - 8, 0xFFFFFFFF);
            drawCenteredString(fontRendererObj, "CLICK TO REVEAL", x + visibleWidth / 2, y + cardHeight - 24,
                    0xFFB6C7D2);
        }
        long shimmer = System.currentTimeMillis() / 400L;
        if (visibleWidth >= 90 && (shimmer + index) % 2 == 0) {
            Gui.drawRect(x + 12, y + 42, x + 15, y + 45, accent);
            Gui.drawRect(x + visibleWidth - 16, y + cardHeight - 45, x + visibleWidth - 13, y + cardHeight - 42,
                    accent);
        }
    }

    private void drawFace(int index, int x, int y, int visibleWidth) {
        RewardFlow.RewardOption option = offer.options.get(index);
        int rarityColor = getRarityColor(option.rarity);
        Gui.drawRect(x, y, x + visibleWidth, y + cardHeight, 0xFF1D2E38);
        Gui.drawRect(x, y, x + visibleWidth, y + 3, rarityColor);
        Gui.drawRect(x, y + cardHeight - 2, x + visibleWidth, y + cardHeight, rarityColor);
        if (visibleWidth < 58) {
            return;
        }
        int iconSize = Math.min(48, cardHeight / 3);
        int iconX = x + (visibleWidth - iconSize) / 2;
        int iconY = y + 34;
        if (option.housingBackground != null) {
            int backgroundSize = Math.min(54, iconSize + 10);
            drawImage(option.housingBackground, option.housingBackgroundAsset, x + (visibleWidth - backgroundSize) / 2,
                    iconY - 5, backgroundSize, backgroundSize);
        }
        if (option.itemIcon != null) {
            drawImage(option.itemIcon, option.itemAsset, iconX, iconY, iconSize, iconSize);
        }
        if (option.gameIcon != null) {
            drawImage(option.gameIcon, option.gameAsset, x + visibleWidth - 26, y + 34, 20, 20);
        }
        drawCenteredString(fontRendererObj, option.rarity.toUpperCase(Locale.ROOT) + " REWARD", x + visibleWidth / 2,
                y + 10, rarityColor);
        List<String> lines = fontRendererObj.listFormattedStringToWidth(option.label, visibleWidth - 12);
        int textY = y + Math.max(60, cardHeight - Math.min(3, lines.size()) * 10 - 12);
        for (int line = 0; line < Math.min(3, lines.size()); line++) {
            drawCenteredString(fontRendererObj, lines.get(line), x + visibleWidth / 2, textY + line * 10, 0xFFEAF2F4);
        }
    }

    private boolean drawImage(BufferedImage image, String asset, int x, int y, int drawWidth, int drawHeight) {
        ResourceLocation texture = getTexture(asset, image);
        if (texture == null) {
            return false;
        }
        mc.getTextureManager().bindTexture(texture);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F, drawWidth, drawHeight, drawWidth, drawHeight);
        GlStateManager.disableBlend();
        return true;
    }

    private ResourceLocation getTexture(String asset, BufferedImage image) {
        if (asset == null || image == null) {
            return null;
        }
        ResourceLocation texture = TEXTURES.get(asset);
        if (texture == null) {
            String textureName = asset.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
            texture = new ResourceLocation("loginloot", "hypixel/" + textureName);
            if (mc.getTextureManager().loadTexture(texture, new DynamicTexture(image))) {
                TEXTURES.put(asset, texture);
            } else {
                return null;
            }
        }
        return texture;
    }

    private int getRarityColor(String rarity) {
        if ("legendary".equalsIgnoreCase(rarity)) {
            return 0xFFE2B751;
        }
        if ("epic".equalsIgnoreCase(rarity)) {
            return 0xFFC633E8;
        }
        if ("rare".equalsIgnoreCase(rarity)) {
            return 0xFF62E2DE;
        }
        return 0xFFFFB45C;
    }

    private boolean isRevealed(int index) {
        return revealStarted[index] > 0L && System.currentTimeMillis() - revealStarted[index] >= REVEAL_DURATION_MS;
    }

    private boolean inside(int x, int y, int left, int top, int boxWidth, int boxHeight) {
        return x >= left && x < left + boxWidth && y >= top && y < top + boxHeight;
    }

    private void playClick() {
        if (mc.thePlayer != null) {
            mc.thePlayer.playSound("random.click", 0.55F, 1.0F);
        }
    }
}
