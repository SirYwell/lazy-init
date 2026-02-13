package de.sirywell.lazy;

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

final class Lazier {
    private static final MethodHandle INIT_NOW_HANDLE;

    static {
        try {
            INIT_NOW_HANDLE = MethodHandles.lookup()
                .findStatic(
                    Lazier.class,
                    "initNow",
                    MethodType.methodType(Object.class, MutableCallSite.class, Supplier.class, AtomicBoolean.class)
                );
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private Lazier() {
        throw new AssertionError("illegal init");
    }

    public static <T> CallSite lazyInit(Class<T> cls, Supplier<T> supplier) {
        MethodType type = MethodType.methodType(cls);
        MutableCallSite mutableCallSite = new MutableCallSite(type);
        MethodHandle handle = MethodHandles.insertArguments(
            INIT_NOW_HANDLE,
            0,
            mutableCallSite,
            supplier,
            new AtomicBoolean(false)
        );
        mutableCallSite.setTarget(handle.asType(type));
        VarHandle.fullFence();
        return mutableCallSite;
    }

    private static Object initNow(MutableCallSite callSite, Supplier<?> supplier, AtomicBoolean enteredState) {
        boolean enteredBefore = enteredState.getAndSet(true);
        synchronized (callSite) {
            if (!enteredBefore) {
                MethodHandle now = callSite.getTarget();
                Object value = supplier.get();
                callSite.setTarget(MethodHandles.constant(now.type().returnType(), value));
                MutableCallSite.syncAll(new MutableCallSite[]{callSite});
            }
        }
        try {
            return callSite.getTarget().invoke();
        } catch (Error | RuntimeException e) {
            throw e;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
