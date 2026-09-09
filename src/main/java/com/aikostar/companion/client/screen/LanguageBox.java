package com.aikostar.companion.client.screen;

import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * One of a pair of language checkboxes: a {@link Checkbox} that reports the press instead of
 * settling its own state, since the pair's state is one choice and not two.
 *
 * <p>Two checkboxes are used rather than one, or a cycling button, because the player has to be
 * able to <em>see</em> which language is on without reading a label that changed. {@link Checkbox}
 * has no radio group, so exclusivity lives in whoever owns the pair: it hears the press and then
 * sets both boxes from its own field, which also means clicking the one already ticked leaves it
 * ticked instead of turning the language off — there is no "no language".
 *
 * <p>Shared by the config screen and the welcome screen, which ask the same question in the same
 * shape.
 */
public final class LanguageBox extends Checkbox {
    private final String code;
    private final Consumer<String> onChoose;

    public LanguageBox(String code, int x, int y, int width, int height, Component label,
                       Consumer<String> onChoose) {
        super(x, y, width, height, label, false);
        this.code = code;
        this.onChoose = onChoose;
    }

    @Override
    public void onPress() {
        // Deliberately not calling super: the screen decides what both boxes show.
        this.onChoose.accept(this.code);
    }

    /** Ticks or unticks the box, going through the toggle the parent class only exposes there. */
    public void setSelected(boolean on) {
        if (this.selected() != on) {
            super.onPress();
        }
    }
}
