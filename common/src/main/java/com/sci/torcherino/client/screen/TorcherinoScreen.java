/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.client.screen;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.sci.torcherino.TorcherinoConfig;
import com.sci.torcherino.blocks.tiles.TileTorcherino;
import com.sci.torcherino.platform.Services;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/**
 * The Torcherino editor. A plain {@link Screen}: no menu, the block entity stays in place and the
 * values are sent back in one packet on close. Panel and slider artwork are in {@code textures/gui};
 * the panel is a nine slice, so one artwork covers every language.
 */
public class TorcherinoScreen extends Screen {

    // ---- textures ------------------------------------------------------------

    /** Pipeline every GUI texture is drawn with in this version. */
    private static final RenderPipeline GUI_TEXTURED = RenderPipelines.GUI_TEXTURED;

    /**
     * Panel frame: the vanilla container background, cut into a nine slice. Its border is copied
     * pixel for pixel, so the editor matches a chest screen at any panel size.
     */
    private static final Identifier PANEL_TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/inventory.png");
    /** Body colour of that background, identical to the pixels inside its frame. */
    private static final int PANEL_BODY_COLOR = 0xFFC6C6C6;
    /** Recessed track of a slider. */
    private static final Identifier TRACK_TEXTURE =
            Identifier.fromNamespaceAndPath("torcherino", "textures/gui/torcherino_slider_track.png");
    /** Raised handle of a slider. */
    private static final Identifier HANDLE_TEXTURE =
            Identifier.fromNamespaceAndPath("torcherino", "textures/gui/torcherino_slider_handle.png");
    /** Faint veil painted over a hovered slider; a texture so the whole UI stays textured. */
    private static final Identifier HOVER_TEXTURE =
            Identifier.fromNamespaceAndPath("torcherino", "textures/gui/torcherino_slider_hover.png");
    /** The hover veil is a flat 8x16 tile: used 1:1 vertically and stretched horizontally. */
    private static final int HOVER_TEXTURE_WIDTH = 8;
    private static final int HOVER_TEXTURE_HEIGHT = 16;

    /** Nine slice: 4 px corners, the border itself is 3 px; only the centre is filled. */
    private static final int PANEL_SLICE = 4;
    /** Size of the container background the frame is taken from. */
    private static final int PANEL_SOURCE_WIDTH = 176;
    private static final int PANEL_SOURCE_HEIGHT = 166;
    private static final int PANEL_FILE_WIDTH = 256;
    private static final int PANEL_FILE_HEIGHT = 256;

    /** The track texture is cut into a 2 px left cap, a stretched middle and a 2 px right cap. */
    private static final int TRACK_CAP = 2;
    private static final int TRACK_TEXTURE_WIDTH = 32;
    private static final int TRACK_TEXTURE_HEIGHT = 16;
    /** The handle texture is used 1:1. */
    private static final int HANDLE_WIDTH = 8;
    private static final int HANDLE_TEXTURE_WIDTH = 8;
    private static final int HANDLE_TEXTURE_HEIGHT = 16;

    // ---- layout --------------------------------------------------------------

    /** Margin between the panel edge and every piece of content. */
    private static final int PADDING = 9;
    /** Height of the title row. */
    private static final int TITLE_HEIGHT = 12;
    /** Height reserved for the owner line. */
    private static final int OWNER_HEIGHT = 10;
    private static final int SLIDER_HEIGHT = 16;
    /** Vertical distance between two slider rows. */
    private static final int SLIDER_STEP = 20;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_GAP = 4;
    /** The slider column never becomes narrower than this, whatever the buttons ask for. */
    private static final int MIN_SLIDER_WIDTH = 176;
    /** The panel never becomes narrower than this. */
    private static final int MIN_PANEL_WIDTH = 218;

    /**
     * Upper button row: "Unclaim", the permission switch and the redstone switch. Always measured
     * with all three, so a viewer who does not own the Torcherino sees the same panel.
     */
    private static final int OPTION_BUTTONS = 3;

    // ---- colours -------------------------------------------------------------

    private static final int COLOR_TITLE = 0xFF404040;
    private static final int COLOR_TEXT = 0xFF404040;
    private static final int COLOR_MUTED = 0xFF707070;
    private static final int COLOR_TRACK_TEXT = 0xFFFFFFFF;

    private final BlockPos pos;
    /** Translation key of the block this editor belongs to, e.g. a compressed Lanterino. */
    private final String titleKey;
    /** Tier factor (1 / 9 / 729) of the block, used for the percentage label. */
    private final int tierMultiplier;
    /** Display name of the owner, or an empty string while the Torcherino is unclaimed. */
    private String ownerDisplay;
    /** Whether players other than the owner may edit; only the owner may change it. */
    private boolean othersCanEdit;
    /** Whether the player looking at this screen is the recorded owner. */
    private boolean viewerIsOwner;
    /** Whether the server runs with the owner system enabled; off hides the whole owner row. */
    private final boolean ownerEnabled;

    private ValueSlider speedSlider;
    private ValueSlider xSlider;
    private ValueSlider zSlider;
    private ValueSlider ySlider;
    private Button redstoneButton;

    private int xRange;
    private int zRange;
    private int yRange;
    /** Speed in hundredths of a level, so the free multiplier can hold any value. */
    private int speedScaled;
    private int redstoneMode;

    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    /** Absolute y of the owner line, kept for the render pass. */
    private int ownerRowY;

    public TorcherinoScreen(BlockPos pos, String titleKey, int xRange, int zRange, int yRange, int speedScaled,
                            int redstoneMode, int tierMultiplier, String ownerDisplay, boolean othersCanEdit,
                            boolean viewerIsOwner, boolean ownerEnabled) {
        super(Component.translatable(titleKey));
        this.pos = pos;
        this.titleKey = titleKey;
        this.xRange = xRange;
        this.zRange = zRange;
        this.yRange = yRange;
        this.speedScaled = speedScaled;
        this.redstoneMode = redstoneMode;
        this.tierMultiplier = tierMultiplier;
        this.ownerDisplay = ownerDisplay == null ? "" : ownerDisplay;
        this.othersCanEdit = othersCanEdit;
        this.viewerIsOwner = viewerIsOwner;
        this.ownerEnabled = ownerEnabled;
        if (!ownerEnabled) {
            // The server never claims anything while the switch is off, so whatever an old
            // world still carries must not show up here either.
            this.ownerDisplay = "";
            this.viewerIsOwner = false;
        }
    }

    /**
     * @return {@code true} when this editor may change anything: an unclaimed Torcherino is
     *         open to everyone, a claimed one only to its owner (unless the owner allowed
     *         everyone).
     */
    private boolean editable() {
        return this.viewerIsOwner || this.ownerDisplay.isEmpty() || this.othersCanEdit;
    }

    /** "Owner: name", or "No owner" while the Torcherino is unclaimed. */
    private Component ownerLabel() {
        return this.ownerDisplay.isEmpty()
                ? Component.translatable("gui.torcherino.owner.none")
                : Component.translatable("gui.torcherino.owner", this.ownerDisplay);
    }

    /** Current state of the "other players may edit" switch, as the button label shows it. */
    private Component permissionLabel() {
        return Component.translatable(this.othersCanEdit
                ? "gui.torcherino.owner.editable"
                : "gui.torcherino.owner.locked");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Speed times the tier factor - the same number the action bar prints. */
    private Component speedLabel() {
        return Component.translatable("gui.torcherino.speed", this.speedScaled * this.tierMultiplier + "%");
    }

    private static Component rangeLabel(String axis, int range) {
        return Component.translatable("gui.torcherino.range", axis, range * 2 + 1);
    }

    private static Component redstoneModeName(int mode) {
        return Component.translatable(switch (mode) {
            case TileTorcherino.REDSTONE_INVERTED -> "gui.torcherino.redstone.inverted";
            case TileTorcherino.REDSTONE_IGNORED -> "gui.torcherino.redstone.ignored";
            case TileTorcherino.REDSTONE_OFF -> "gui.torcherino.redstone.off";
            default -> "gui.torcherino.redstone.normal";
        });
    }

    private static Component redstoneButtonLabel(int mode) {
        return Component.translatable("gui.torcherino.redstone", redstoneModeName(mode));
    }

    /** Pre-loads the four GUI textures so the very first rendered frame already has them. */
    private void warmUpTextures() {
        // Texture upload happens on first use; without this the opening frame can still be the
        // missing texture while the veil is already on screen, which reads as a flicker.
        final var textures = Minecraft.getInstance().getTextureManager();
        textures.getTexture(PANEL_TEXTURE);
        textures.getTexture(TRACK_TEXTURE);
        textures.getTexture(HANDLE_TEXTURE);
        textures.getTexture(HOVER_TEXTURE);
    }

    @Override
    protected void init() {
        this.warmUpTextures();
        final boolean editable = this.editable();
        // Speed: eight classic gears by default; with the free multiplier the slider offers
        // every hundredth of a level, i.e. any value from 0 % up to the tier maximum.
        final int speedSteps = TorcherinoConfig.freeSpeedMultiplier
                ? TileTorcherino.MAX_SPEED_SCALED : TileTorcherino.MAX_SPEED;
        final int speedFactor = TileTorcherino.MAX_SPEED_SCALED / speedSteps;

        // ---- the rows are measured with every button they can ever hold --------------
        // The two owner only buttons and every redstone mode name are included, so neither the
        // viewer's ownership nor the current redstone mode can change the panel size.
        int widestLabel = this.font.width(Component.translatable("gui.done"));
        widestLabel = Math.max(widestLabel, this.font.width(Component.translatable("gui.torcherino.reset")));
        widestLabel = Math.max(widestLabel,
                this.font.width(Component.translatable("gui.torcherino.owner.unclaim")));
        widestLabel = Math.max(widestLabel,
                this.font.width(Component.translatable("gui.torcherino.owner.editable")));
        widestLabel = Math.max(widestLabel,
                this.font.width(Component.translatable("gui.torcherino.owner.locked")));
        for (int mode = 0; mode < TileTorcherino.REDSTONE_MODES; mode++) {
            widestLabel = Math.max(widestLabel, this.font.width(redstoneButtonLabel(mode)));
        }
        final int naturalButtonWidth = widestLabel + 12;
        final int optionRowWidth = naturalButtonWidth * OPTION_BUTTONS + BUTTON_GAP * (OPTION_BUTTONS - 1);

        // ---- panel size --------------------------------------------------------------
        final Component title = this.getTitle();
        final int widestText = Math.max(this.font.width(title), optionRowWidth);
        this.panelWidth = Math.max(MIN_PANEL_WIDTH, Math.max(MIN_SLIDER_WIDTH, widestText) + PADDING * 2);
        this.panelWidth = Math.min(this.panelWidth, this.width - 16);
        final int sliderWidth = Math.max(40, this.panelWidth - PADDING * 2);
        // Every button fills the row it sits in: the redstone switch alone while the torch has no
        // owner, three equal ones otherwise; Done and Reset split the footer into halves.
        final int optionButtonCount = this.ownerEnabled && this.viewerIsOwner ? OPTION_BUTTONS : 1;
        final int optionButtonWidth = Math.max(20,
                (sliderWidth - BUTTON_GAP * (optionButtonCount - 1)) / optionButtonCount);
        final int footerButtonWidth = Math.max(20, (sliderWidth - BUTTON_GAP) / 2);

        // ---- rows --------------------------------------------------------------------
        final int ownerRow = PADDING + TITLE_HEIGHT + 2;
        // The owner row only exists while the server runs the owner system; the button row
        // width stays measured with every button either way, so the panel keeps its size.
        final int firstSliderRow = ownerRow + (this.ownerEnabled ? OWNER_HEIGHT + 6 : 6);
        final int optionRow = firstSliderRow + 3 * SLIDER_STEP + SLIDER_HEIGHT + 8;
        final int buttonRow = optionRow + BUTTON_HEIGHT + BUTTON_GAP;
        this.panelHeight = buttonRow + BUTTON_HEIGHT + PADDING;
        this.left = (this.width - this.panelWidth) / 2;
        this.top = (this.height - this.panelHeight) / 2;
        this.ownerRowY = this.top + ownerRow;

        // ---- sliders -----------------------------------------------------------------
        final int sliderLeft = this.left + PADDING;
        final int sliderTop = this.top + firstSliderRow;
        this.speedSlider = new ValueSlider(sliderLeft, sliderTop, sliderWidth,
                speedSteps, TorcherinoConfig.freeSpeedMultiplier, Math.round(this.speedScaled / (float) speedFactor),
                value -> this.speedScaled = value * speedFactor, value -> this.speedLabel());
        // The three ranges count whole blocks, so they always snap onto a step; a "3.5 block"
        // wide area would not mean anything.
        this.xSlider = new ValueSlider(sliderLeft, sliderTop + SLIDER_STEP, sliderWidth,
                TileTorcherino.MAX_XZ_RANGE, false, this.xRange, value -> this.xRange = value,
                value -> rangeLabel("X", value));
        this.zSlider = new ValueSlider(sliderLeft, sliderTop + SLIDER_STEP * 2, sliderWidth,
                TileTorcherino.MAX_XZ_RANGE, false, this.zRange, value -> this.zRange = value,
                value -> rangeLabel("Z", value));
        this.ySlider = new ValueSlider(sliderLeft, sliderTop + SLIDER_STEP * 3, sliderWidth,
                TileTorcherino.MAX_Y_RANGE, false, this.yRange, value -> this.yRange = value,
                value -> rangeLabel("Y", value));

        this.speedSlider.active = editable;
        this.xSlider.active = editable;
        this.zSlider.active = editable;
        this.ySlider.active = editable;
        this.addRenderableWidget(this.speedSlider);
        this.addRenderableWidget(this.xSlider);
        this.addRenderableWidget(this.zSlider);
        this.addRenderableWidget(this.ySlider);

        // ---- option row: the redstone switch, plus the two owner only buttons ----------
        final int optionY = this.top + optionRow;
        int x = this.left + PADDING;
        if (this.ownerEnabled && this.viewerIsOwner) {
            // Only the owner sees these two: everyone else just reads the owner line above.
            this.addRenderableWidget(Button.builder(Component.translatable("gui.torcherino.owner.unclaim"), button -> {
                this.ownerDisplay = "";
                this.viewerIsOwner = false;
                Services.PLATFORM.sendTorcherinoOwnerSettings(this.pos, true, true);
                // Rebuild so the owner only buttons disappear and the panel unlocks.
                this.rebuildWidgets();
            }).bounds(x, optionY, optionButtonWidth, BUTTON_HEIGHT)
                    .tooltip(Tooltip.create(Component.translatable("gui.torcherino.owner.unclaim.tip")))
                    .build());
            x += optionButtonWidth + BUTTON_GAP;
            this.addRenderableWidget(Button.builder(this.permissionLabel(), button -> {
                this.othersCanEdit = !this.othersCanEdit;
                button.setMessage(this.permissionLabel());
                Services.PLATFORM.sendTorcherinoOwnerSettings(this.pos, this.othersCanEdit, false);
            }).bounds(x, optionY, optionButtonWidth, BUTTON_HEIGHT)
                    .tooltip(Tooltip.create(Component.translatable("gui.torcherino.owner.permission.tip")))
                    .build());
            x += optionButtonWidth + BUTTON_GAP;
        }
        this.redstoneButton = Button.builder(redstoneButtonLabel(this.redstoneMode), button -> {
            this.redstoneMode = (this.redstoneMode + 1) % TileTorcherino.REDSTONE_MODES;
            button.setMessage(redstoneButtonLabel(this.redstoneMode));
        }).bounds(x, optionY, optionButtonWidth, BUTTON_HEIGHT)
                .build();
        this.redstoneButton.active = editable;
        this.addRenderableWidget(this.redstoneButton);

        // ---- footer: Done and Reset share the row, halved and separated by one gap ------
        final int buttonY = this.top + buttonRow;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(this.left + PADDING, buttonY, footerButtonWidth, BUTTON_HEIGHT).build());
        final Button reset = Button.builder(Component.translatable("gui.torcherino.reset"),
                        button -> this.resetSettings())
                .bounds(this.left + PADDING + footerButtonWidth + BUTTON_GAP, buttonY, footerButtonWidth, BUTTON_HEIGHT)
                .build();
        reset.active = editable;
        this.addRenderableWidget(reset);
    }

    /**
     * Background hook rather than {@code extractRenderState}: everything drawn before {@code nextStratum()}
     * lands in the blurred background stratum, so the panel is drawn here to stay sharp.
     */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Let the base class paint the veil: with isInGameUi() true that is exactly one
        // extractTransparentBackground() call, i.e. the same gradient a chest screen draws.
        // Drawing the panel into the same stratum keeps veil and panel in one batch, so the
        // overlay can no longer arrive a frame before the panel (that was the flash on open).
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        this.drawPanel(graphics);
    }

    /**
     * In-game screen, not a menu: this is what makes {@link #extractBackground} paint the plain
     * translucent veil instead of the panorama / blurred menu background.
     */
    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        // Title and owner line last: nothing may be painted over them.
        final Component title = this.getTitle();
        graphics.text(this.font, title, this.left + (this.panelWidth - this.font.width(title)) / 2,
                this.top + PADDING, COLOR_TITLE, false);
        // The owner line can never bleed over the frame, however long the name is.
        if (this.ownerEnabled) {
            graphics.enableScissor(this.left + 1, this.ownerRowY - 1, this.left + this.panelWidth - 1,
                    this.ownerRowY + 9);
            graphics.text(this.font, this.ownerLabel(), this.left + PADDING, this.ownerRowY,
                    this.ownerDisplay.isEmpty() ? COLOR_MUTED : COLOR_TEXT, false);
            graphics.disableScissor();
        }
    }

    /** Puts every control back to the state of a freshly crafted torch. */
    private void resetSettings() {
        this.xRange = 0;
        this.zRange = 0;
        this.yRange = 0;
        this.speedScaled = 0;
        this.redstoneMode = TileTorcherino.REDSTONE_NORMAL;
        this.speedSlider.setValue(0);
        this.xSlider.setValue(0);
        this.zSlider.setValue(0);
        this.ySlider.setValue(0);
        this.redstoneButton.setMessage(redstoneButtonLabel(this.redstoneMode));
    }

    /**
     * Draws the panel as a nine slice of the vanilla container background: four corners and four
     * edges around a filled centre. Only the centre grows, so the frame is the vanilla one at any
     * panel size.
     */
    private void drawPanel(GuiGraphicsExtractor graphics) {
        final int s = PANEL_SLICE;
        final int sourceWidth = PANEL_SOURCE_WIDTH;
        final int sourceHeight = PANEL_SOURCE_HEIGHT;
        final int middleWidth = sourceWidth - s * 2;
        final int middleHeight = sourceHeight - s * 2;
        final int x = this.left;
        final int y = this.top;
        final int width = this.panelWidth;
        final int height = this.panelHeight;

        // The body first: the frame is painted over it, so corners and shadow land exactly on the
        // pixels the vanilla background uses and the slot area is never drawn.
        graphics.fill(x + s, y + s, x + width - s, y + height - s, PANEL_BODY_COLOR);

        panelPiece(graphics, x, y, s, s, 0, 0, s, s);
        panelPiece(graphics, x + width - s, y, s, s, sourceWidth - s, 0, s, s);
        panelPiece(graphics, x, y + height - s, s, s, 0, sourceHeight - s, s, s);
        panelPiece(graphics, x + width - s, y + height - s, s, s, sourceWidth - s, sourceHeight - s, s, s);

        panelPiece(graphics, x + s, y, width - s * 2, s, s, 0, middleWidth, s);
        panelPiece(graphics, x + s, y + height - s, width - s * 2, s, s, sourceHeight - s, middleWidth, s);
        panelPiece(graphics, x, y + s, s, height - s * 2, 0, s, s, middleHeight);
        panelPiece(graphics, x + width - s, y + s, s, height - s * 2, sourceWidth - s, s, s, middleHeight);
    }

    /** One piece of the panel: the source rectangle is stretched onto the target rectangle. */
    private static void panelPiece(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                                   int u, int v, int uWidth, int vHeight) {
        // 26.x order is (x, y, u, v, width, height, uWidth, vHeight, texW, texH); the old 1.21
        // order still compiles (int widens to float) but draws nothing.
        graphics.blit(GUI_TEXTURED, PANEL_TEXTURE, x, y, (float) u, (float) v, width, height,
                uWidth, vHeight, PANEL_FILE_WIDTH, PANEL_FILE_HEIGHT);
    }

    /** {@code E} closes the editor, like the inventory; it reuses {@link #onClose()}. */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_E) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        // Nothing was editable for this player, so there is nothing to send - and the server
        // would reject it anyway.
        if (this.editable()) {
            Services.PLATFORM.sendTorcherinoValues(this.pos, this.xRange, this.zRange, this.yRange,
                    this.speedScaled, this.redstoneMode);
        }
        super.onClose();
    }

    /**
     * Slider whose handle position and reported value are kept apart: the handle may sit anywhere
     * inside a step while the value stays rounded. {@code AbstractSliderButton} cannot do this because
     * it derives the handle from the value.
     */
    public static class ValueSlider extends AbstractWidget {

        private final int steps;
        private final boolean continuous;
        private final IntConsumer onChange;
        private final IntFunction<Component> labeller;

        /** Raw handle position in {@code [0,1]}, only ever used for drawing. */
        private double position;
        /** The rounded value that is reported and shown in the label. */
        private int value;

        public ValueSlider(int x, int y, int width, int steps, boolean continuous, int initial,
                           IntConsumer onChange, IntFunction<Component> labeller) {
            super(x, y, width, SLIDER_HEIGHT, Component.empty());
            this.steps = steps;
            this.continuous = continuous;
            this.onChange = onChange;
            this.labeller = labeller;
            this.value = Mth.clamp(initial, 0, steps);
            this.position = this.steps == 0 ? 0.0 : (double) this.value / this.steps;
            this.updateLabel();
        }

        private void updateLabel() {
            this.setMessage(this.labeller.apply(this.value));
        }

        /** Moves the slider from outside, e.g. when the editor is reset. */
        private void setValue(int newValue) {
            this.value = Mth.clamp(newValue, 0, this.steps);
            this.position = this.steps == 0 ? 0.0 : (double) this.value / this.steps;
            this.updateLabel();
        }

        /** Where the handle is drawn: freely in continuous mode, on the step otherwise. */
        private double handlePosition() {
            if (this.continuous || this.steps == 0) {
                return this.position;
            }
            return (double) this.value / this.steps;
        }

        /** Travel of the handle across the track, in pixels. */
        private int handleTravel() {
            return Math.max(1, this.getWidth() - 2 - HANDLE_WIDTH);
        }

        private void moveHandleTo(double mouseX) {
            // The centre of the handle follows the mouse, so grabbing it never makes it jump.
            final double offset = mouseX - (double) (this.getX() + 1) - HANDLE_WIDTH / 2.0;
            this.position = Mth.clamp(offset / this.handleTravel(), 0.0, 1.0);
            this.applyPosition();
        }

        private void applyPosition() {
            final int rounded = (int) Math.round(this.position * this.steps);
            if (rounded != this.value) {
                this.value = rounded;
                this.onChange.accept(rounded);
            }
            this.updateLabel();
        }

        private void step(int direction) {
            final int next = Mth.clamp(this.value + direction, 0, this.steps);
            if (next == this.value) {
                return;
            }
            this.value = next;
            this.position = this.steps == 0 ? 0.0 : (double) next / this.steps;
            this.onChange.accept(next);
            this.updateLabel();
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            this.moveHandleTo(event.x());
        }

        @Override
        public void onDrag(MouseButtonEvent event, double dragX, double dragY) {
            this.moveHandleTo(event.x());
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput narration) {
            this.defaultButtonNarrationText(narration);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (event.key() == InputConstants.KEY_LEFT || event.key() == InputConstants.KEY_RIGHT) {
                this.step(event.key() == InputConstants.KEY_LEFT ? -1 : 1);
                return true;
            }
            return super.keyPressed(event);
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            final int x = this.getX();
            final int y = this.getY();
            final int width = this.getWidth();
            final int height = this.getHeight();
            final boolean dimmed = !this.active;

            if (dimmed) {
                // Same texture, just darker - the cheap way every vanilla widget does it.
                this.setAlpha(0.6F);
            }

            // Track: 2 px caps with a stretched middle, the texture is 16 px tall and used 1:1.
            // Signature order is (x, y, u, v, width, height, uWidth, vHeight, texW, texH).
            graphics.blit(GUI_TEXTURED, TRACK_TEXTURE, x, y, 0.0F, 0.0F, TRACK_CAP, height, TRACK_CAP,
                    TRACK_TEXTURE_HEIGHT, TRACK_TEXTURE_WIDTH, TRACK_TEXTURE_HEIGHT);
            graphics.blit(GUI_TEXTURED, TRACK_TEXTURE, x + TRACK_CAP, y, (float) TRACK_CAP, 0.0F,
                    width - TRACK_CAP * 2, height, TRACK_TEXTURE_WIDTH - TRACK_CAP * 2, TRACK_TEXTURE_HEIGHT,
                    TRACK_TEXTURE_WIDTH, TRACK_TEXTURE_HEIGHT);
            graphics.blit(GUI_TEXTURED, TRACK_TEXTURE, x + width - TRACK_CAP, y,
                    (float) (TRACK_TEXTURE_WIDTH - TRACK_CAP), 0.0F, TRACK_CAP, height, TRACK_CAP,
                    TRACK_TEXTURE_HEIGHT, TRACK_TEXTURE_WIDTH, TRACK_TEXTURE_HEIGHT);

            // Handle: 1:1, centred on the current position.
            final int handleX = x + 1 + (int) Math.round(this.handlePosition() * this.handleTravel());
            graphics.blit(GUI_TEXTURED, HANDLE_TEXTURE, handleX, y, 0.0F, 0.0F, HANDLE_WIDTH, height,
                    HANDLE_WIDTH, height, HANDLE_TEXTURE_WIDTH, HANDLE_TEXTURE_HEIGHT);

            if (dimmed) {
                this.setAlpha(1.0F);
            } else if (this.isHovered()) {
                // A faint veil over the track; only the hover state lights it up, so the slider
                // does not stay lit after a drag.
                graphics.blit(GUI_TEXTURED, HOVER_TEXTURE, x + 1, y + 1, 0.0F, 0.0F, width - 2, height - 2,
                        width - 2, height - 2, HOVER_TEXTURE_WIDTH, HOVER_TEXTURE_HEIGHT);
            }

            final var font = Minecraft.getInstance().font;
            final Component message = this.getMessage();
            graphics.text(font, message, x + (width - font.width(message)) / 2,
                    y + (height - 8) / 2, COLOR_TRACK_TEXT, false);
        }
    }
}
