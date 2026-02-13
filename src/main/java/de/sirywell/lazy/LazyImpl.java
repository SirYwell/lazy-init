package de.sirywell.lazy;

import java.lang.invoke.CallSite;

record LazyImpl<T>(CallSite callSite) implements Lazy<T> {
    @SuppressWarnings("unchecked")
    @Override
    public T get() {
        try {
            return (T) callSite().getTarget().invoke();
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
