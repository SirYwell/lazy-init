package de.sirywell.lazy;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import java.lang.invoke.CallSite;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

@JCStressTest
@Outcome(id = "true", expect = ACCEPTABLE, desc = "Both threads see the same value")
@Outcome(id = "false", expect = FORBIDDEN, desc = "Threads see different instances")
@State
public class LazierStressTest {
    private final CallSite lazier = Lazier.lazyInit(String.class, () -> new String("Hello, World!"));

    volatile String a1;
    volatile String a2;

    @Actor
    public void actor1() {
        try {
            a1 = (String) lazier.getTarget().invokeExact();
        } catch (Throwable _) {
            // ignore
        }
    }

    @Actor
    public void actor2() {
        try {
            a2 = (String) lazier.getTarget().invokeExact();
        } catch (Throwable _) {
            // ignore
        }
    }

    @Arbiter
    public void arbiter(Z_Result r) {
        r.r1 = a1 == a2;
    }
}
