package rip.ysm.gui;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OptionGroup {
    private final String translationKey;
    private final List<OptionRow<?>> rows = new ArrayList<>();

    public OptionGroup(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public ITextComponent getTitle() {
        return new TextComponentTranslation("gui.yes_steve_model.config.group." + translationKey);
    }

    public OptionGroup add(OptionRow<?> row) {
        rows.add(row);
        return this;
    }

    public List<OptionRow<?>> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public boolean isDirty() {
        for (OptionRow<?> row : rows) {
            if (row.getOption() != null && row.getOption().isDirty()) return true;
        }
        return false;
    }

    public void apply() {
        for (OptionRow<?> row : rows) {
            if (row.getOption() != null) row.getOption().apply();
        }
    }

    public void undo() {
        for (OptionRow<?> row : rows) {
            if (row.getOption() != null) row.getOption().undo();
            row.refresh();
        }
    }
}
