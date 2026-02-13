package de.sirywell.lazy;

import java.util.function.Supplier;

public sealed interface Lazy<T> permits LazyImpl {

    static <T> Lazy<T> lazy(Class<T> cls, Supplier<T> supplier) {
        return new LazyImpl<>(Lazier.lazyInit(cls, supplier));
    }

    T get();
}
