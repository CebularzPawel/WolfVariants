package net.cebularz.morewolfs.client.tome;

import net.cebularz.morewolfs.MoreWolfs;
import net.cebularz.morewolfs.tome.TomeData;
import net.cebularz.morewolfs.tome.TomeData.RuleInfo;
import net.cebularz.morewolfs.tome.TomeData.VariantInfo;
import net.cebularz.morewolfs.tome.TomeNames;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.WolfVariant;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * Two-page book listing every wolf variant the player has discovered (all of them in creative).
 * Clicking a variant opens its page: rotating model, how to obtain it and its known offspring.
 */
public class WolfTomeScreen extends Screen {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID, "textures/gui/wolf_tome.png");
    private static final int BOOK_WIDTH = 250;
    private static final int BOOK_HEIGHT = 156;
    private static final int PAGE_Y = 8;
    private static final int PAGE_WIDTH = 108;
    private static final int PAGE_HEIGHT = 137;
    private static final int LEFT_PAGE_X = 12;
    private static final int RIGHT_PAGE_X = 130;
    private static final int BUTTON_AREA = 18;

    private static final int LIST_TOP = 16;
    private static final int ROW_HEIGHT = 18;
    private static final int ROWS_PER_PAGE = (PAGE_HEIGHT - LIST_TOP - BUTTON_AREA) / ROW_HEIGHT;
    private static final int ROWS_PER_SPREAD = ROWS_PER_PAGE * 2;

    private static final int ICON = 16;
    private static final int TEXT_DARK = 0xFF3F2A14;
    private static final int TEXT_MID = 0xFF7A5C3A;
    private static final int TEXT_LIGHT = 0xFFA08660;
    private static final int HOVER = 0x305A3A1A;
    private static final int UNKNOWN_BOX = 0xFF8C7556;

    private static final float SPIN_SPEED = (float) Math.toRadians(20.0) / 1000.0F;

    private int leftPos;
    private int topPos;
    private int spread;
    private ResourceLocation openVariant;
    private final Deque<ResourceLocation> history = new ArrayDeque<>();
    private PageButton previousButton;
    private PageButton nextButton;
    private WolfHeadIcon headIcon;

    private Wolf previewWolf;
    private float previewYaw;
    private float previewPitch;
    private boolean dragging;
    private long lastFrame;

    private double scroll;
    private int contentHeight;

    public WolfTomeScreen() {
        super(Component.translatable("gui.morewolfs.tome.title"));
    }

    @Override
    protected void init() {
        leftPos = (width - BOOK_WIDTH) / 2;
        topPos = (height - BOOK_HEIGHT) / 2;
        headIcon = new WolfHeadIcon();
        int buttonY = topPos + PAGE_Y + PAGE_HEIGHT - 15;
        previousButton = addRenderableWidget(new PageButton(leftPos + LEFT_PAGE_X + 2, buttonY, false,
                button -> turnBackward(), true));
        nextButton = addRenderableWidget(new PageButton(leftPos + RIGHT_PAGE_X + PAGE_WIDTH - 25, buttonY, true,
                button -> turnForward(), true));
        updateButtons();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        if (headIcon != null) {
            headIcon.close();
        }
        super.removed();
    }

    // ---------------------------------------------------------------- data

    private boolean seesEverything() {
        return minecraft != null && minecraft.player != null && minecraft.player.isCreative();
    }

    private boolean isDiscovered(ResourceLocation id) {
        return seesEverything() || TomeData.discovered().contains(id);
    }

    /** Every variant (locked ones are drawn grayed out): vanilla first, then natural spawns, then crossbreed-only. */
    private List<VariantInfo> visibleVariants() {
        List<VariantInfo> list = new ArrayList<>(TomeData.variants());
        list.sort(Comparator
                .comparing((VariantInfo info) -> !info.id().getNamespace().equals("minecraft"))
                .thenComparing(info -> info.biomes().isEmpty()));
        return list;
    }

    private int spreadCount() {
        return Math.max(1, (visibleVariants().size() + ROWS_PER_SPREAD - 1) / ROWS_PER_SPREAD);
    }

    private Optional<Holder.Reference<WolfVariant>> variantHolder(ResourceLocation id) {
        if (minecraft == null || minecraft.level == null) {
            return Optional.empty();
        }
        return minecraft.level.registryAccess().registryOrThrow(Registries.WOLF_VARIANT)
                .getHolder(ResourceKey.create(Registries.WOLF_VARIANT, id));
    }

    // ---------------------------------------------------------------- navigation

    private void openVariant(ResourceLocation id, boolean remember) {
        if (remember && openVariant != null) {
            history.push(openVariant);
        }
        openVariant = id;
        previewWolf = null;
        previewYaw = (float) Math.toRadians(-35.0);
        previewPitch = (float) Math.toRadians(-10.0);
        dragging = false;
        scroll = 0;
        playPageSound();
        updateButtons();
    }

    private void turnBackward() {
        if (openVariant != null) {
            if (!history.isEmpty()) {
                openVariant(history.pop(), false);
                return;
            }
            openVariant = null;
            previewWolf = null;
        } else if (spread > 0) {
            spread--;
        }
        updateButtons();
    }

    private void turnForward() {
        if (openVariant == null && spread + 1 < spreadCount()) {
            spread++;
        }
        updateButtons();
    }

    private void updateButtons() {
        if (previousButton != null) {
            previousButton.visible = openVariant != null || spread > 0;
        }
        if (nextButton != null) {
            nextButton.visible = openVariant == null && spread + 1 < spreadCount();
        }
    }

    private void playPageSound() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        }
    }

    // ---------------------------------------------------------------- rendering

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, BOOK_WIDTH, BOOK_HEIGHT, BOOK_WIDTH, BOOK_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        updateButtons();
        if (openVariant == null) {
            renderContents(graphics, mouseX, mouseY);
        } else {
            renderVariantPage(graphics, mouseX, mouseY);
        }
    }

    private void renderContents(GuiGraphics graphics, int mouseX, int mouseY) {
        int leftX = leftPos + LEFT_PAGE_X;
        int rightX = leftPos + RIGHT_PAGE_X;
        int pageTop = topPos + PAGE_Y;
        List<VariantInfo> visible = visibleVariants();

        centered(graphics, title, leftX + PAGE_WIDTH / 2, pageTop + 4, TEXT_DARK);
        // Counts variants really tamed, also in creative where every page is open.
        int discoveredCount = 0;
        for (VariantInfo info : visible) {
            if (TomeData.discovered().contains(info.id())) {
                discoveredCount++;
            }
        }
        Component progress = Component.translatable("gui.morewolfs.tome.progress",
                discoveredCount, visible.size());
        centered(graphics, progress, rightX + PAGE_WIDTH / 2, pageTop + 4, TEXT_MID);

        if (visible.isEmpty()) {
            List<FormattedCharSequence> lines = font.split(
                    Component.translatable("gui.morewolfs.tome.empty"), PAGE_WIDTH - 8);
            int y = pageTop + LIST_TOP + 10;
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, leftX + 4, y, TEXT_MID, false);
                y += 10;
            }
            return;
        }

        if (spread >= spreadCount()) {
            spread = spreadCount() - 1;
        }
        int first = spread * ROWS_PER_SPREAD;
        for (int page = 0; page < 2; page++) {
            int pageX = page == 0 ? leftX : rightX;
            for (int row = 0; row < ROWS_PER_PAGE; row++) {
                int index = first + page * ROWS_PER_PAGE + row;
                if (index >= visible.size()) {
                    break;
                }
                VariantInfo info = visible.get(index);
                int rowY = pageTop + LIST_TOP + row * ROW_HEIGHT;
                boolean discovered = isDiscovered(info.id());
                if (discovered && contains(mouseX, mouseY, pageX, rowY, PAGE_WIDTH, ROW_HEIGHT - 1)) {
                    graphics.fill(pageX, rowY, pageX + PAGE_WIDTH, rowY + ROW_HEIGHT - 1, HOVER);
                }
                drawHead(graphics, info.id(), pageX + 2, rowY);
                String name = discovered
                        ? fit(TomeNames.variantName(info.id()).getString(), PAGE_WIDTH - 24)
                        : Component.translatable("gui.morewolfs.tome.unknown").getString();
                graphics.drawString(font, name, pageX + 22, rowY + 5, discovered ? TEXT_DARK : TEXT_LIGHT, false);
            }
        }
    }

    private void renderVariantPage(GuiGraphics graphics, int mouseX, int mouseY) {
        int leftX = leftPos + LEFT_PAGE_X;
        int pageTop = topPos + PAGE_Y;

        // Left page: name and model.
        int y = pageTop + 4;
        for (FormattedCharSequence line : font.split(TomeNames.variantName(openVariant), PAGE_WIDTH - 8)) {
            centered(graphics, line, leftX + PAGE_WIDTH / 2, y, TEXT_DARK);
            y += 10;
        }
        String idText = openVariant.toString();
        graphics.pose().pushPose();
        graphics.pose().translate(leftX + PAGE_WIDTH / 2.0F - font.width(idText) * 0.25F, y, 0);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, idText, 0, 0, TEXT_LIGHT, false);
        graphics.pose().popPose();
        y += 7;
        boolean tamed = TomeData.discovered().contains(openVariant);
        Component tamedText = Component.translatable(tamed ? "gui.morewolfs.tome.tamed" : "gui.morewolfs.tome.not_tamed");
        centered(graphics, tamedText, leftX + PAGE_WIDTH / 2, y,TEXT_LIGHT);

        int boxX0 = leftX + 4;
        int boxY0 = y + 10;
        int boxX1 = leftX + PAGE_WIDTH - 4;
        int boxY1 = pageTop + PAGE_HEIGHT - BUTTON_AREA - 10;
        updateSpin(contains(mouseX, mouseY, boxX0, boxY0, boxX1 - boxX0, boxY1 - boxY0));
        drawPreview(graphics, boxX0, boxY0, boxX1, boxY1);
        centered(graphics, Component.translatable("gui.morewolfs.tome.drag_hint"),
                leftX + PAGE_WIDTH / 2, boxY1 + 2, TEXT_LIGHT);

        // Right page: scrollable info.
        List<Entry> entries = buildEntries();
        int areaX = leftPos + RIGHT_PAGE_X;
        int areaY = pageTop + 2;
        int areaBottom = pageTop + PAGE_HEIGHT - BUTTON_AREA;
        contentHeight = 0;
        for (Entry entry : entries) {
            contentHeight += entry.height();
        }
        double maxScroll = Math.max(0, contentHeight - (areaBottom - areaY));
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        Component tooltip = null;
        ResourceLocation tooltipId = null;
        graphics.enableScissor(areaX, areaY, areaX + PAGE_WIDTH, areaBottom);
        int entryY = areaY - (int) scroll;
        for (Entry entry : entries) {
            if (entryY + entry.height() > areaY && entryY < areaBottom) {
                Hover hover = entry.render(this, graphics, areaX, entryY, mouseX, mouseY,
                        mouseY >= areaY && mouseY < areaBottom);
                if (hover != null) {
                    tooltip = hover.text();
                    tooltipId = hover.id();
                }
            }
            entryY += entry.height();
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int trackHeight = areaBottom - areaY;
            int thumbHeight = Math.max(10, (int) (trackHeight * (trackHeight / (double) contentHeight)));
            int thumbY = areaY + (int) ((trackHeight - thumbHeight) * (scroll / maxScroll));
            int barX = areaX + PAGE_WIDTH + 1;
            graphics.fill(barX, areaY, barX + 2, areaBottom, 0x40000000);
            graphics.fill(barX, thumbY, barX + 2, thumbY + thumbHeight, TEXT_MID);
        }

        if (tooltip != null) {
            List<Component> lines = new ArrayList<>();
            lines.add(tooltip);
            if (tooltipId != null) {
                lines.add(Component.translatable("gui.morewolfs.tome.click_to_open").withStyle(ChatFormatting.GRAY));
            }
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    private void updateSpin(boolean hovered) {
        long now = Util.getMillis();
        if (lastFrame == 0L) {
            lastFrame = now;
            return;
        }
        long elapsed = Math.min(now - lastFrame, 100L);
        lastFrame = now;
        if (!hovered && !dragging) {
            previewYaw += elapsed * SPIN_SPEED;
        }
    }

    private void drawPreview(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        if (previewWolf == null) {
            Optional<Holder.Reference<WolfVariant>> holder = variantHolder(openVariant);
            if (holder.isEmpty() || minecraft == null || minecraft.level == null) {
                return;
            }
            previewWolf = EntityType.WOLF.create(minecraft.level);
            if (previewWolf == null) {
                return;
            }
            previewWolf.setVariant(holder.get());
        }
        previewWolf.setYRot(180.0F);
        previewWolf.yBodyRot = 180.0F;
        previewWolf.yBodyRotO = 180.0F;
        previewWolf.yHeadRot = 180.0F;
        previewWolf.yHeadRotO = 180.0F;
        previewWolf.setXRot(0.0F);

        float scale = Math.min(x1 - x0, y1 - y0) * 0.55F;
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).rotateX(previewPitch).rotateY(previewYaw);
        Vector3f offset = new Vector3f(0.0F, previewWolf.getBbHeight() / 2.0F, 0.0F);
        graphics.enableScissor(x0, y0, x1, y1);
        InventoryScreen.renderEntityInInventory(graphics, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, scale,
                offset, rotation, null, previewWolf);
        graphics.disableScissor();
    }

    /** Head icon of a variant: in colour when discovered, grayed out when not ("?" box if it can't be drawn). */
    void drawHead(GuiGraphics graphics, ResourceLocation id, int x, int y) {
        Optional<Holder.Reference<WolfVariant>> holder = variantHolder(id);
        if (holder.isPresent() && isDiscovered(id)) {
            headIcon.render(graphics, holder.get().value().wildTexture(), x, y, ICON);
        } else if (holder.isEmpty() || !headIcon.renderGray(graphics, holder.get().value().wildTexture(), x, y, ICON)) {
            graphics.fill(x + 1, y + 1, x + ICON - 1, y + ICON - 1, UNKNOWN_BOX);
            graphics.drawString(font, "?", x + (ICON - font.width("?")) / 2, y + 4, 0xFFF3E7C9, false);
        }
    }

    // ---------------------------------------------------------------- right page entries

    private record Hover(Component text, ResourceLocation id) {
    }

    private interface Entry {
        int height();

        /** Draws the entry and returns what the mouse is over (for tooltips), if anything. */
        Hover render(WolfTomeScreen screen, GuiGraphics graphics, int x, int y, int mouseX, int mouseY, boolean mouseInArea);

        /** Variant to open when clicked at this point, or null. */
        default ResourceLocation clicked(WolfTomeScreen screen, int x, int y, double mouseX, double mouseY) {
            return null;
        }
    }

    private record TextEntry(FormattedCharSequence text, int color, int indent) implements Entry {
        @Override
        public int height() {
            return 10;
        }

        @Override
        public Hover render(WolfTomeScreen screen, GuiGraphics graphics, int x, int y, int mouseX, int mouseY, boolean mouseInArea) {
            graphics.drawString(screen.font, text, x + 2 + indent, y + 1, color, false);
            return null;
        }
    }

    private record GapEntry(int height) implements Entry {
        @Override
        public Hover render(WolfTomeScreen screen, GuiGraphics graphics, int x, int y, int mouseX, int mouseY, boolean mouseInArea) {
            return null;
        }
    }

    /**
     * A recipe row of head icons. "Obtain" rows: [A] + [B]  chance.
     * "Offspring" rows: + [other] = [result]  chance.
     */
    private record RecipeEntry(ResourceLocation first, ResourceLocation second, boolean offspring, float chance) implements Entry {
        private static final int FIRST_X = 14;
        private static final int SECOND_X = 40;

        @Override
        public int height() {
            return ROW_HEIGHT;
        }

        @Override
        public Hover render(WolfTomeScreen screen, GuiGraphics graphics, int x, int y, int mouseX, int mouseY, boolean mouseInArea) {
            if (offspring) {
                graphics.drawString(screen.font, "+", x + 5, y + 5, TEXT_MID, false);
            }
            screen.drawHead(graphics, first, x + FIRST_X, y);
            graphics.drawString(screen.font, offspring ? "=" : "+", x + 32, y + 5, TEXT_MID, false);
            screen.drawHead(graphics, second, x + SECOND_X, y);
            String chanceText = Math.round(chance * 100.0F) + "%";
            graphics.drawString(screen.font, chanceText, x + PAGE_WIDTH - 4 - screen.font.width(chanceText), y + 5, TEXT_MID, false);

            if (!mouseInArea) {
                return null;
            }
            for (int i = 0; i < 2; i++) {
                ResourceLocation id = i == 0 ? first : second;
                int iconX = x + (i == 0 ? FIRST_X : SECOND_X);
                if (contains(mouseX, mouseY, iconX, y, ICON, ICON)) {
                    if (screen.isDiscovered(id)) {
                        boolean link = !id.equals(screen.openVariant);
                        return new Hover(TomeNames.variantName(id), link ? id : null);
                    }
                    return new Hover(Component.translatable("gui.morewolfs.tome.unknown"), null);
                }
            }
            if (contains(mouseX, mouseY, x + PAGE_WIDTH - 30, y, 30, ICON)) {
                return new Hover(Component.translatable("gui.morewolfs.tome.chance_tooltip", chanceText), null);
            }
            return null;
        }

        @Override
        public ResourceLocation clicked(WolfTomeScreen screen, int x, int y, double mouseX, double mouseY) {
            for (int i = 0; i < 2; i++) {
                ResourceLocation id = i == 0 ? first : second;
                int iconX = x + (i == 0 ? FIRST_X : SECOND_X);
                if (contains(mouseX, mouseY, iconX, y, ICON, ICON) && screen.isDiscovered(id)
                        && !id.equals(screen.openVariant)) {
                    return id;
                }
            }
            return null;
        }
    }

    private void addText(List<Entry> entries, Component text, int color, int indent) {
        for (FormattedCharSequence line : font.split(text, PAGE_WIDTH - 6 - indent)) {
            entries.add(new TextEntry(line, color, indent));
        }
    }

    private List<Entry> buildEntries() {
        List<Entry> entries = new ArrayList<>();
        VariantInfo info = TomeData.variant(openVariant);

        // How to obtain
        addText(entries, Component.translatable("gui.morewolfs.tome.obtain").withStyle(ChatFormatting.UNDERLINE), TEXT_DARK, 0);
        entries.add(new GapEntry(2));
        if (info != null && !info.biomes().isEmpty()) {
            addText(entries, Component.translatable("gui.morewolfs.tome.spawns_in"), TEXT_DARK, 0);
            for (ResourceLocation biome : info.biomes()) {
                addText(entries, Component.literal("- ").append(TomeNames.biomeName(biome)), TEXT_MID, 4);
            }
        } else {
            addText(entries, Component.translatable("gui.morewolfs.tome.crossbreed_only"), TEXT_MID, 0);
        }
        List<RuleInfo> producing = TomeData.rulesProducing(openVariant);
        if (!producing.isEmpty()) {
            entries.add(new GapEntry(4));
            addText(entries, Component.translatable("gui.morewolfs.tome.crossbreeding").withStyle(ChatFormatting.UNDERLINE), TEXT_DARK, 0);
            for (RuleInfo rule : producing) {
                entries.add(new RecipeEntry(rule.parentA(), rule.parentB(), false, rule.chance()));
            }
        }

        // Offspring: only recipes whose other parent the player has discovered.
        entries.add(new GapEntry(6));
        addText(entries, Component.translatable("gui.morewolfs.tome.offspring").withStyle(ChatFormatting.UNDERLINE), TEXT_DARK, 0);
        entries.add(new GapEntry(2));
        int shown = 0;
        for (RuleInfo rule : TomeData.rulesWithParent(openVariant)) {
            ResourceLocation other = rule.otherParent(openVariant);
            if (isDiscovered(other)) {
                entries.add(new RecipeEntry(other, rule.result(), true, rule.chance()));
                shown++;
            }
        }
        if (shown == 0) {
            addText(entries, Component.translatable("gui.morewolfs.tome.no_offspring"), TEXT_MID, 0);
        }
        return entries;
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (openVariant == null) {
                ResourceLocation clicked = contentsEntryAt(mouseX, mouseY);
                if (clicked != null) {
                    history.clear();
                    openVariant(clicked, false);
                    return true;
                }
            } else {
                int pageTop = topPos + PAGE_Y;
                int areaX = leftPos + RIGHT_PAGE_X;
                int areaY = pageTop + 2;
                int areaBottom = pageTop + PAGE_HEIGHT - BUTTON_AREA;
                if (contains(mouseX, mouseY, areaX, areaY, PAGE_WIDTH, areaBottom - areaY)) {
                    int entryY = areaY - (int) scroll;
                    for (Entry entry : buildEntries()) {
                        if (mouseY >= entryY && mouseY < entryY + entry.height()) {
                            ResourceLocation target = entry.clicked(this, areaX, entryY, mouseX, mouseY);
                            if (target != null) {
                                openVariant(target, true);
                                return true;
                            }
                        }
                        entryY += entry.height();
                    }
                }
                int leftX = leftPos + LEFT_PAGE_X;
                if (contains(mouseX, mouseY, leftX + 4, pageTop + 20, PAGE_WIDTH - 8, PAGE_HEIGHT - BUTTON_AREA - 30)) {
                    dragging = true;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            previewYaw += (float) dragX * 0.02F;
            previewPitch = Math.max(-1.2F, Math.min(1.2F, previewPitch + (float) dragY * 0.02F));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging && button == 0) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (openVariant != null) {
            scroll -= scrollY * 12.0;
            return true;
        }
        if (scrollY < 0) {
            turnForward();
        } else if (scrollY > 0 && spread > 0) {
            turnBackward();
        }
        return true;
    }

    private ResourceLocation contentsEntryAt(double mouseX, double mouseY) {
        List<VariantInfo> visible = visibleVariants();
        int pageTop = topPos + PAGE_Y;
        int first = spread * ROWS_PER_SPREAD;
        for (int page = 0; page < 2; page++) {
            int pageX = leftPos + (page == 0 ? LEFT_PAGE_X : RIGHT_PAGE_X);
            for (int row = 0; row < ROWS_PER_PAGE; row++) {
                int index = first + page * ROWS_PER_PAGE + row;
                if (index >= visible.size()) {
                    break;
                }
                if (contains(mouseX, mouseY, pageX, pageTop + LIST_TOP + row * ROW_HEIGHT, PAGE_WIDTH, ROW_HEIGHT - 1)) {
                    ResourceLocation id = visible.get(index).id();
                    return isDiscovered(id) ? id : null;
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- helpers

    private String fit(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) {
            return value;
        }
        return font.plainSubstrByWidth(value, Math.max(0, maxWidth - font.width("..."))) + "...";
    }

    private void centered(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        centered(graphics, text.getVisualOrderText(), centerX, y, color);
    }

    private void centered(GuiGraphics graphics, FormattedCharSequence text, int centerX, int y, int color) {
        graphics.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
    }

    private static boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
