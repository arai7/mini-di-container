package minidi;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import minidi.samples.Announcer;
import minidi.samples.GreeterService;

class BeanRegistryTest {

    @Test
    @DisplayName("register and resolve produces a non-null, fully-functional instance of the requested type")
    void registerAndResolveReturnsInstance() {
        BeanRegistry registry = new BeanRegistry();
        registry.register(GreeterService.class);

        GreeterService instance = registry.resolve(GreeterService.class);

        assertNotNull(instance, "resolved instance should not be null");
        assertInstanceOf(GreeterService.class, instance,
            "resolved instance should be of the registered type");
        assertEquals("hello, stage manager", instance.greet(),
            "resolved instance should be a fully-functional GreeterService");
    }

    @Test
    @DisplayName("resolving an unregistered type throws BeanNotRegisteredException with a message that names the missing type")
    void resolveUnregisteredThrows() {
        BeanRegistry registry = new BeanRegistry();

        BeanNotRegisteredException ex = assertThrows(
            BeanNotRegisteredException.class,
            () -> registry.resolve(GreeterService.class),
            "resolving an unregistered type should throw BeanNotRegisteredException"
        );

        assertTrue(ex.getMessage().contains("GreeterService"),
            "exception message should name the missing type, was: " + ex.getMessage());
    }

    @Test
    @DisplayName("singleton scope: resolving the same type twice returns the SAME instance")
    void singletonResolveReturnsSameInstance() {
        BeanRegistry registry = new BeanRegistry();
        registry.register(GreeterService.class);


        // TODO S1: resolve GreeterService twice, into two separate variables.
        GreeterService greeter1 = registry.resolve(GreeterService.class);
        GreeterService greeter2 = registry.resolve(GreeterService.class);

        // TODO S2: assert the two references point to the SAME object (assertSame).
        //          Message: singleton scope must hand back one shared instance,
        //          not a fresh build each call. (This is exactly what V0 could
        //          NOT do — V0 built a new instance on every resolve().)
        assertSame(greeter1, greeter2, "Singleton scope must hand back one shared instance, not a fresh build each call");
    }

    @Test
    @DisplayName("constructor injection: a declared dependency is built and wired in, and is the shared singleton")
    void constructorInjectionWiresTheSingletonDependency() {
        BeanRegistry registry = new BeanRegistry();
        registry.register(GreeterService.class);

        // TODO C1: register Announcer WITH its dependency declared. Build a
        //          BeanDefinition and register it:
        //            new BeanDefinition(Announcer.class,
        //                               List.of(GreeterService.class),
        //                               Scope.SINGLETON)
        //          then registry.register(thatDefinition).
        //          (BeanDefinition + Scope live in the same package — no import.)
        
        BeanDefinition def = new BeanDefinition(Announcer.class,
                                       List.of(GreeterService.class),
                                       Scope.SINGLETON);          
        registry.register(def);

        // TODO C2: resolve Announcer into a variable.
        Announcer announcer = registry.resolve(Announcer.class);

        // TODO C3: assert announcer.getGreeter() is NOT null — the dependency
        //          actually got built and injected (the recursion ran).
        assertNotNull(announcer.getGreeter());

        // TODO C4: the undeniable one. Assert announcer.getGreeter() is the SAME
        //          object (assertSame) as registry.resolve(GreeterService.class).
        //          This proves the recursion resolved THROUGH the singleton cache:
        //          the GreeterService wired into Announcer is literally the one
        //          shared singleton — not a second copy.
        assertSame(announcer.getGreeter(), registry.resolve(GreeterService.class));
    }
}
