package me.seyit.fireworkhelper;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.MultilineTextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class FireworkConfigScreen extends Screen {
    private static final Text TITLE = Text.translatable("screen.fireworkhelper.config.title");
    private static final Text USE_ON_INVENTORY_LABEL = Text.translatable("config.fireworkhelper.use_on_inventory");
    private static final Text USE_ON_INVENTORY_TOOLTIP = Text.translatable("config.fireworkhelper.use_on_inventory.tooltip");
    private static final Text USE_ON_INVENTORY_WARNING = Text.translatable("config.fireworkhelper.use_on_inventory.warning")
            .formatted(Formatting.RED);

    private final Screen parent;
    private ThreePartsLayoutWidget layout;

    public FireworkConfigScreen(Screen parent) {
        super(TITLE);
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.layout = new ThreePartsLayoutWidget(this);
        this.layout.addHeader(this.title, this.textRenderer);

        DirectionalLayoutWidget content = DirectionalLayoutWidget.vertical().spacing(12);
        content.getMainPositioner().alignHorizontalCenter();

        FireworkConfig config = FireworkConfig.get();
        content.add(
                CyclingButtonWidget.onOffBuilder(config.useOnInventory)
                        .tooltip(value -> Tooltip.of(USE_ON_INVENTORY_TOOLTIP))
                        .build(0, 0, 220, 20, USE_ON_INVENTORY_LABEL, (button, value) -> {
                            config.useOnInventory = value;
                            FireworkConfig.save();
                        })
        );

        MultilineTextWidget warning = new MultilineTextWidget(USE_ON_INVENTORY_WARNING, this.textRenderer)
                .setMaxWidth(310)
                .setCentered(true);
        content.add(warning);

        this.layout.addBody(content);
        this.layout.addFooter(
                ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
                        .width(200)
                        .build()
        );

        this.layout.forEachChild(this::addDrawableChild);
        this.refreshWidgetPositions();
    }

    @Override
    protected void refreshWidgetPositions() {
        if (this.layout != null) {
            this.layout.refreshPositions();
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
