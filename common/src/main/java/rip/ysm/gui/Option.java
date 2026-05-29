package rip.ysm.gui;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Option<T> {
    private final String translationKey;
    private final Supplier<T> getter;
    private final Consumer<T> setter;
    private T pending;
    private boolean dirty;

    public Option(String translationKey, Supplier<T> getter, Consumer<T> setter) {
        this.translationKey = translationKey;
        this.getter = getter;
        this.setter = setter;
        this.pending = getter.get();
    }

    public static Option<Boolean> ofBoolean(String key, boolean initialValue) {
        boolean[] holder = new boolean[]{initialValue};
        return new Option<>(key, () -> holder[0], v -> holder[0] = v);
    }

    public static Option<Double> ofDouble(String key, double initialValue) {
        double[] holder = new double[]{initialValue};
        return new Option<>(key, () -> holder[0], v -> holder[0] = v);
    }

    @SuppressWarnings("unchecked")
    public static <E extends Enum<E>> Option<E> ofEnum(String key, E initialValue) {
        Class<E> enumClass = (Class<E>) initialValue.getDeclaringClass();
        E[] holder = (E[]) java.lang.reflect.Array.newInstance(enumClass, 1);
        holder[0] = initialValue;
        return new Option<>(key, () -> holder[0], v -> holder[0] = v);
    }

    public static <E extends Enum<E>> Option<E> ofEnum(String key, E initialValue, Class<E> enumClass) {
        E[] holder = (E[]) java.lang.reflect.Array.newInstance(enumClass, 1);
        holder[0] = initialValue;
        return new Option<>(key, () -> holder[0], v -> holder[0] = v);
    }

    public static Option<Boolean> ofBoolean(String key, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return new Option<>(key, getter, setter);
    }

    public static Option<Double> ofDouble(String key, Supplier<Double> getter, Consumer<Double> setter) {
        return new Option<>(key, getter, setter);
    }

    public static <E extends Enum<E>> Option<E> ofEnum(String key, Supplier<E> getter, Consumer<E> setter) {
        return new Option<>(key, getter, setter);
    }

    public ITextComponent getLabel() {
        return new TextComponentTranslation("gui.yes_steve_model.config." + translationKey);
    }

    public ITextComponent getDescription() {
        String descKey = "gui.yes_steve_model.config." + translationKey + ".desc";
        return new TextComponentTranslation(descKey);
    }

    public T get() {
        return pending;
    }

    public void setPending(T value) {
        this.pending = value;
        this.dirty = !Objects.equals(value, getter.get());
    }

    public boolean isDirty() {
        return dirty;
    }

    public void apply() {
        if (dirty) {
            setter.accept(pending);
            dirty = false;
        }
    }

    public void undo() {
        this.pending = getter.get();
        this.dirty = false;
    }
}
