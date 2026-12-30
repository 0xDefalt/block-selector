package io.github.defalt.blockselector.client.integration;

import io.github.defalt.blockselector.application.ManageSettings;
import io.github.defalt.blockselector.client.BlockSelectorClient;
import io.github.defalt.blockselector.domain.BlockSelectorColorMode;
import io.github.defalt.blockselector.domain.OutlineSettings;

import net.ethrocky.pane.core.Component;
import net.ethrocky.pane.core.layout.Flex;
import net.ethrocky.pane.core.State;
import net.ethrocky.pane.core.style.Style;
import net.ethrocky.pane.core.style.Theme;
import net.ethrocky.pane.render.PaneRenderer;
import net.ethrocky.pane.runtime.PaneOverlay;
import net.ethrocky.pane.runtime.PaneScreen;
import net.ethrocky.pane.widget.Button;
import net.ethrocky.pane.widget.Dropdown;
import net.ethrocky.pane.widget.Label;
import net.ethrocky.pane.widget.NumberField;
import net.ethrocky.pane.widget.Panel;
import net.ethrocky.pane.widget.ScrollContainer;
import net.ethrocky.pane.widget.TextInput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE;

final class BlockSelectorConfigScreen extends PaneScreen {
    private static final Logger LOGGER = LoggerFactory.getLogger("blockselector");
    private static final int LAVENDER = 0xFFB4BEFE;
    private static final int MAX_WIDTH = 344;
    private static final int MAX_FORM_HEIGHT = 164;

    private final Screen parent;
    private final ManageSettings settings = BlockSelectorClient.SETTINGS;
    private final List<BlockSelectorColorMode> modes = List.of(BlockSelectorColorMode.values());
    private final List<String> labels = modes.stream().map(mode -> text("blockselector.mode." + mode.id())).toList();
    private final State<String> mode;
    private final State<String> primary;
    private final State<String> secondary;
    private final State<Float> speed;
    private final State<Float> thickness;
    private final State<Integer> glow;
    private final State<String> feedback = State.of("");
    private final ScrollContainer form = ScrollContainer.of(MAX_FORM_HEIGHT);

    BlockSelectorConfigScreen(Screen parent) {
        super(text("blockselector.title"), new SettingsPanel());
        this.parent = parent;
        var current = settings.current();
        mode = State.of(labels.get(current.mode().ordinal()));
        primary = State.of(hex(current.primary()));
        secondary = State.of(hex(current.secondary()));
        speed = State.of(current.speed());
        thickness = State.of(current.thickness());
        glow = State.of(current.glow());

        Component appearance = section("blockselector.appearance");
        appearance.add(row("primary", TextInput.of(primary).maxLength(9)));
        appearance.add(row("secondary", TextInput.of(secondary).maxLength(9)));
        appearance.add(row("thickness", NumberField.of(thickness, 0.5F, 16F)));
        appearance.add(row("glow", NumberField.integer(glow, 0, 10)));
        Component animation = section("blockselector.animation");
        animation.add(row("mode", Dropdown.of(mode, labels)));
        animation.add(row("speed", NumberField.of(speed, 0.01F, 10F)));
        form.align(Flex.Align.STRETCH);
        form.add(Panel.column().align(Flex.Align.STRETCH).style(Style.empty().padding(0).gap(8))
                .add(appearance).add(animation));

        Component actions = Panel.row().align(Flex.Align.CENTER)
                .justify(Flex.Justify.SPACE_BETWEEN).style(Style.empty().padding(0).gap(4));
        actions.add(Button.of(text("blockselector.config.restore")).onClick(this::restoreDefaults));
        actions.add(Panel.row().style(Style.empty().padding(0).gap(4))
                .add(Button.of(text("gui.cancel")).onClick(this::onClose))
                .add(Button.of(text("blockselector.config.save")).onClick(this::saveDraft)));

        root().align(Flex.Align.STRETCH)
                .add(Label.of(getTitle().getString()))
                .add(form)
                .add(actions)
                .add(Label.of(feedback).dim(true));
    }

    @Override
    protected void init() {
        var theme = PaneOverlay.theme();
        root().style(Style.empty().width(Math.min(MAX_WIDTH, Math.max(1, width - 16)))
                .padding(10).gap(6).bg(theme.surface()).borderColor(theme.border()).borderWidth(1));
        form.style(Style.empty().padding(0).height(Math.min(MAX_FORM_HEIGHT, Math.max(1, height - 82))));
        super.init();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private void restoreDefaults() {
        var defaults = OutlineSettings.DEFAULTS;
        mode.set(labels.get(defaults.mode().ordinal()));
        primary.set(hex(defaults.primary()));
        secondary.set(hex(defaults.secondary()));
        speed.set(defaults.speed());
        thickness.set(defaults.thickness());
        glow.set(defaults.glow());
        feedback.set("");
    }

    private void saveDraft() {
        try {
            settings.save(new OutlineSettings(parseColor(primary.get()), parseColor(secondary.get()),
                    modes.get(labels.indexOf(mode.get())), speed.get(), thickness.get(), glow.get()));
            onClose();
        } catch (NumberFormatException exception) {
            feedback.set(text("blockselector.config.invalid_color"));
        } catch (IOException exception) {
            LOGGER.warn("Could not save Block Selector settings", exception);
            feedback.set(text("blockselector.config.save_failed"));
        }
    }

    private static Component section(String key) {
        return Panel.column().align(Flex.Align.STRETCH).style(Style.empty().gap(4).padding(0))
                .add(Label.of(text(key)).dim(true));
    }

    private static Component row(String key, Component field) {
        field.style(Style.empty().width(96));
        return Panel.row().align(Flex.Align.CENTER).justify(Flex.Justify.SPACE_BETWEEN)
                .style(Style.empty().padding(0).gap(4))
                .add(Label.of(text("blockselector.config." + key)).target(field)).add(field);
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%08X", color);
    }

    private static int parseColor(String value) {
        if (!value.matches("#?[0-9a-fA-F]{8}")) {
            throw new NumberFormatException(value);
        }
        return Integer.parseUnsignedInt(value.replace("#", ""), 16);
    }

    private static String text(String key) {
        return net.minecraft.network.chat.Component.translatable(key).getString();
    }

    private static final class SettingsPanel extends Component {
        private SettingsPanel() {
            direction(Flex.Direction.COLUMN);
        }

        @Override
        public void paint(PaneRenderer renderer, Theme theme) {
            super.paint(renderer, new Theme(
                    theme.surface(), theme.surfaceRaised(), theme.text(), theme.textDim(),
                    LAVENDER, theme.border(), theme.padding(), theme.gap()
            ));
        }
    }
}
