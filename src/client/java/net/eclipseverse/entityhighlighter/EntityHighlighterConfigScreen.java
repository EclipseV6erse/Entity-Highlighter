package net.eclipseverse.entityhighlighter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class EntityHighlighterConfigScreen extends Screen {
    private final Screen parent;
    private float tempRed;
    private float tempGreen;
    private float tempBlue;
    private float tempAlpha;

    private boolean tempAllowMobs;
    private boolean tempAllowArmorStands;

    public EntityHighlighterConfigScreen(Screen parent) {
        super(Text.literal("Entity Highlighter Config"));
        this.parent = parent;
        this.tempRed = EntityHighlighterConfig.red;
        this.tempGreen = EntityHighlighterConfig.green;
        this.tempBlue = EntityHighlighterConfig.blue;
        this.tempAlpha = EntityHighlighterConfig.alpha;
        this.tempAllowMobs = EntityHighlighterConfig.allowMobs;
        this.tempAllowArmorStands = EntityHighlighterConfig.allowArmorStands;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = 60;

        // Red Slider
        this.addDrawableChild(new SliderWidget(
                centerX - 150, startY, 300, 20,
                Text.literal("Red: " + (int)(tempRed * 255)),
                tempRed
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Red: " + (int)(value * 255)));
            }

            @Override
            protected void applyValue() {
                tempRed = (float) value;
            }
        });

        // Green Slider
        this.addDrawableChild(new SliderWidget(
                centerX - 150, startY + 30, 300, 20,
                Text.literal("Green: " + (int)(tempGreen * 255)),
                tempGreen
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Green: " + (int)(value * 255)));
            }

            @Override
            protected void applyValue() {
                tempGreen = (float) value;
            }
        });

        // Blue Slider
        this.addDrawableChild(new SliderWidget(
                centerX - 150, startY + 60, 300, 20,
                Text.literal("Blue: " + (int)(tempBlue * 255)),
                tempBlue
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Blue: " + (int)(value * 255)));
            }

            @Override
            protected void applyValue() {
                tempBlue = (float) value;
            }
        });

        // Alpha Slider
        this.addDrawableChild(new SliderWidget(
                centerX - 150, startY + 90, 300, 20,
                Text.literal("Opacity: " + (int)(tempAlpha * 100) + "%"),
                tempAlpha
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Opacity: " + (int)(value * 100) + "%"));
            }

            @Override
            protected void applyValue() {
                tempAlpha = (float) value;
            }
        });

        // Color Presets
        int presetY = startY + 130;
        addPresetButton(centerX - 210, presetY, "Red", 1.0f, 0.0f, 0.0f);
        addPresetButton(centerX - 105, presetY, "Green", 0.0f, 1.0f, 0.0f);
        addPresetButton(centerX, presetY, "Blue", 0.0f, 0.0f, 1.0f);
        addPresetButton(centerX + 105, presetY, "Yellow", 1.0f, 1.0f, 0.0f);

        addPresetButton(centerX - 210, presetY + 25, "Cyan", 0.0f, 1.0f, 1.0f);
        addPresetButton(centerX - 105, presetY + 25, "Magenta", 1.0f, 0.0f, 1.0f);
        addPresetButton(centerX, presetY + 25, "White", 1.0f, 1.0f, 1.0f);
        addPresetButton(centerX + 105, presetY + 25, "Orange", 1.0f, 0.5f, 0.0f);

        // Checkboxes
        int checkboxY = presetY + 60;

        this.addDrawableChild(CheckboxWidget.builder(Text.literal("Highlight Mobs"), this.textRenderer)
                .pos(centerX - 150, checkboxY)
                .checked(tempAllowMobs)
                .callback((checkbox, checked) -> tempAllowMobs = checked)
                .build());

        this.addDrawableChild(CheckboxWidget.builder(Text.literal("Highlight Armor Stands"), this.textRenderer)
                .pos(centerX + 10, checkboxY)
                .checked(tempAllowArmorStands)
                .callback((checkbox, checked) -> tempAllowArmorStands = checked)
                .build());

        // Done Button
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> {
            EntityHighlighterConfig.red = tempRed;
            EntityHighlighterConfig.green = tempGreen;
            EntityHighlighterConfig.blue = tempBlue;
            EntityHighlighterConfig.alpha = tempAlpha;
            EntityHighlighterConfig.allowMobs = tempAllowMobs;
            EntityHighlighterConfig.allowArmorStands = tempAllowArmorStands;
            EntityHighlighterConfig.save();
            this.client.setScreen(parent);
        }).dimensions(centerX - 100, this.height - 30, 200, 20).build());
    }

    private void addPresetButton(int x, int y, String name, float r, float g, float b) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> {
            tempRed = r;
            tempGreen = g;
            tempBlue = b;
            this.clearAndInit();
        }).dimensions(x, y, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Draw solid background
        context.fill(0, 0, this.width, this.height, 0xE0101010);

        // Draw title
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);

        // Draw color preview box
        int previewX = this.width / 2 - 75;
        int previewY = this.height / 2 + 60;
        int previewWidth = 150;
        int previewHeight = 60;

        // Calculate color
        int color = ((int)(tempAlpha * 255) << 24) |
                ((int)(tempRed * 255) << 16) |
                ((int)(tempGreen * 255) << 8) |
                (int)(tempBlue * 255);

        // Draw checkerboard for transparency
        drawCheckerboard(context, previewX, previewY, previewWidth, previewHeight);

        // Draw color preview
        context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight, color);
        context.drawBorder(previewX, previewY, previewWidth, previewHeight, 0xFFFFFFFF);

        // Preview label
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Color Preview"),
                this.width / 2, previewY - 12, 0xFFFFFF);

        // Draw RGB/A values below preview
        String colorInfo = String.format("R:%d G:%d B:%d A:%d",
                (int)(tempRed * 255),
                (int)(tempGreen * 255),
                (int)(tempBlue * 255),
                (int)(tempAlpha * 255));
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(colorInfo),
                this.width / 2, previewY + previewHeight + 8, 0xAAAAAA);

        // Render widgets LAST (buttons, sliders, checkboxes on top)
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawCheckerboard(DrawContext context, int x, int y, int width, int height) {
        int checkSize = 10;
        for (int cy = 0; cy < height; cy += checkSize) {
            for (int cx = 0; cx < width; cx += checkSize) {
                boolean isEven = ((cx / checkSize) + (cy / checkSize)) % 2 == 0;
                int color = isEven ? 0xFFCCCCCC : 0xFF999999;
                context.fill(x + cx, y + cy,
                        x + Math.min(cx + checkSize, width),
                        y + Math.min(cy + checkSize, height),
                        color);
            }
        }
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}