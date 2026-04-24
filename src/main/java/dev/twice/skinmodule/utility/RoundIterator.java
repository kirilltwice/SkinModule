package dev.twice.skinmodule.utility;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.List;

public class RoundIterator<T> implements Iterator<T> {

    private final ObjectArrayList<T> elements;
    private int cursor = 0;

    public RoundIterator(@NotNull List<T> elements) {
        this.elements = new ObjectArrayList<>(elements);
    }

    @Override
    public boolean hasNext() {
        return !elements.isEmpty();
    }

    @Override
    public @Nullable T next() {
        if (elements.isEmpty()) {
            return null;
        }
        if (cursor >= elements.size()) {
            cursor = 0;
        }
        return elements.get(cursor++);
    }
}
