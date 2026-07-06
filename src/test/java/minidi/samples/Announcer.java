package minidi.samples;

/**
 * Sample fixture: a bean that DEPENDS on another bean.
 *
 * <p>Used by the V1 acceptance test to prove <b>constructor injection</b> —
 * mini-di must build a {@link GreeterService} first (recursively, via
 * {@code resolve()}'s V1-E loop) and hand it to this constructor (V1-F).
 */
public class Announcer {

    // TODO A1: declare one private final field of type GreeterService
    //          (the injected dependency).
    private final GreeterService greeter;

    // TODO A2: write a constructor that takes a GreeterService parameter and
    //          assigns it to the field. THIS is the constructor mini-di's
    //          reflection will call, passing in the GreeterService it resolved
    //          recursively. (Mirror the assignment style in BeanDefinition's
    //          constructor if you want a reference.)
    public Announcer(GreeterService obj){
        this.greeter = obj;
    }

    // TODO A3: write a getter — public GreeterService getGreeter() — returning
    //          the field, so the test can prove the dependency was wired in.
    public GreeterService getGreeter(){
        return this.greeter;
    }
}
