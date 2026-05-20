package com.mysticdrew.mobhealthbars.config;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * In-game settings screen. Two columns, Mobs and Players, each with the four
 * display options. Edits apply live; the file is written when the screen closes.
 */
public class HealthbarConfigScreen extends Screen
{
    private static final int COL_WIDTH = 160;
    private static final int COL_GAP = 20;
    private static final int TOP_Y = 50;
    private static final int ROW_H = 24;

    private final Screen parent;

    public HealthbarConfigScreen(Screen parent)
    {
        super(Component.literal("Mob Healthbars"));
        this.parent = parent;
    }

    private int leftColumnX()
    {
        return this.width / 2 - COL_WIDTH - COL_GAP / 2;
    }

    private int rightColumnX()
    {
        return this.width / 2 + COL_GAP / 2;
    }

    @Override
    protected void init()
    {
        addGroupControls(leftColumnX(), HealthbarConfig.get().mobs);
        addGroupControls(rightColumnX(), HealthbarConfig.get().players);
        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
                .bounds(this.width / 2 - 100, TOP_Y + ROW_H * 4 + 16, 200, 20)
                .build());
    }

    private void addGroupControls(int x, EntityHealthbarConfig cfg)
    {
        this.addRenderableWidget(CycleButton.onOffBuilder(cfg.showName)
                .create(x, TOP_Y, COL_WIDTH, 20, Component.literal("Show Name"),
                        (button, value) -> cfg.showName = value));
        this.addRenderableWidget(CycleButton.onOffBuilder(cfg.showHealthBar)
                .create(x, TOP_Y + ROW_H, COL_WIDTH, 20, Component.literal("Show Health Bar"),
                        (button, value) -> cfg.showHealthBar = value));
        this.addRenderableWidget(CycleButton.onOffBuilder(cfg.showHealthNumbers)
                .create(x, TOP_Y + ROW_H * 2, COL_WIDTH, 20, Component.literal("Show Health Numbers"),
                        (button, value) -> cfg.showHealthNumbers = value));
        this.addRenderableWidget(CycleButton.<BarPosition>builder(
                        position -> Component.literal(position == BarPosition.ABOVE_NAME ? "Above Name" : "Below Name"),
                        cfg.barPosition)
                .withValues(BarPosition.values())
                .create(x, TOP_Y + ROW_H * 3, COL_WIDTH, 20, Component.literal("Bar Position"),
                        (button, value) -> cfg.barPosition = value));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("Mobs"),
                leftColumnX() + COL_WIDTH / 2, TOP_Y - 12, 0xFFA0A0A0);
        graphics.centeredText(this.font, Component.literal("Players"),
                rightColumnX() + COL_WIDTH / 2, TOP_Y - 12, 0xFFA0A0A0);
    }

    @Override
    public void onClose()
    {
        HealthbarConfig.save();
        this.minecraft.setScreen(this.parent);
    }
}
