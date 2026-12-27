package me.seyit.fireworkhelper;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class FireworkConfigScreen extends Screen {
    private static final Text TITLE = Text.translatable("screen.fireworkhelper.config.title");
    private static final Text USE_ON_INVENTORY_LABEL = Text.translatable("config.fireworkhelper.use_on_inventory");
    private static final Text USE_ON_INVENTORY_TOOLTIP = Text.translatable("config.fireworkhelper.use_on_inventory.tooltip");
    private static final Text USE_ON_INVENTORY_WARNING = Text.translatable("config.fireworkhelper.use_on_inventory.warning")
            .formatted(Formatting.RED);

    private final Screen parent;

    public FireworkConfigScreen(Screen parent) {
        super(TITLE);
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        FireworkConfig config = FireworkConfig.get();
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.useOnInventory)
                        .tooltip(value -> Tooltip.of(USE_ON_INVENTORY_TOOLTIP))
                        .build(centerX - 110, centerY - 30, 220, 20, USE_ON_INVENTORY_LABEL, (button, value) -> {
                            config.useOnInventory = value;
                            FireworkConfig.save();
                        })
        );

        this.addDrawableChild(
                ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
                        .dimensions(centerX - 100, this.height - 27, 200, 20)
                        .build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);

        int y = this.height / 2 + 2;
        for (OrderedText line : this.textRenderer.wrapLines(USE_ON_INVENTORY_WARNING, 310)) {
            context.drawCenteredTextWithShadow(this.textRenderer, line, this.width / 2, y, 0xFFFF5555);
            y += this.textRenderer.fontHeight + 2;
        }
    }

    @Override
    public void close() {
        FireworkConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
