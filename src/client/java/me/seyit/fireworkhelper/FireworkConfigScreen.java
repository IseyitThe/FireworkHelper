package me.seyit.fireworkhelper;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class FireworkConfigScreen extends Screen {
    private static final Component TITLE = Component.translatable("screen.fireworkhelper.config.title");
    private static final Component USE_ON_INVENTORY_LABEL = Component.translatable("config.fireworkhelper.use_on_inventory");
    private static final Component USE_ON_INVENTORY_TOOLTIP = Component.translatable("config.fireworkhelper.use_on_inventory.tooltip");
    private static final Component USE_ON_INVENTORY_WARNING = Component.translatable("config.fireworkhelper.use_on_inventory.warning")
            .withStyle(ChatFormatting.RED);

    private final Screen parent;
    private HeaderAndFooterLayout layout;

    public FireworkConfigScreen(Screen parent) {
        super(TITLE);
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.layout = new HeaderAndFooterLayout(this);
        this.layout.addTitleHeader(this.title, this.font);

        LinearLayout content = LinearLayout.vertical().spacing(12);
        content.defaultCellSetting().alignHorizontallyCenter();

        FireworkConfig config = FireworkConfig.get();
        content.addChild(
                CycleButton.onOffBuilder(config.useOnInventory)
                        .withTooltip(value -> Tooltip.create(USE_ON_INVENTORY_TOOLTIP))
                        .create(0, 0, 220, 20, USE_ON_INVENTORY_LABEL, (button, value) -> {
                            config.useOnInventory = value;
                            FireworkConfig.save();
                        })
        );

        MultiLineTextWidget warning = new MultiLineTextWidget(USE_ON_INVENTORY_WARNING, this.font)
                .setMaxWidth(310)
                .setCentered(true);
        content.addChild(warning);

        this.layout.addToContents(content);
        this.layout.addToFooter(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .width(200)
                        .build()
        );

        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    @Override
    protected void repositionElements() {
        if (this.layout != null) {
            this.layout.arrangeElements();
        }
    }

    @Override
    public void onClose() {
        FireworkConfig.save();
        this.minecraft.gui.setScreen(this.parent);
    }
}
