package rip.ysm.gui.molang;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import rip.ysm.gui.Option;

import java.util.function.Consumer;
import java.util.function.Supplier;

final class LiveOption<T> extends Option<T> {
    private final Supplier<T> liveGetter;
    private final String titleText;
    private final String descText;

    LiveOption(String titleText, String descText, Supplier<T> getter, Consumer<T> setter) {
        super("", getter, setter);
        this.liveGetter = getter;
        this.titleText = titleText;
        this.descText = descText == null ? "" : descText;
    }

    @Override
    public T get() {
        return liveGetter.get();
    }

    @Override
    public ITextComponent getLabel() {
        return new TextComponentString(titleText);
    }

    @Override
    public ITextComponent getDescription() {
        return new TextComponentString(descText);
    }

    @Override
    public void setPending(T value) {
        super.setPending(value);
        apply();
    }
}
