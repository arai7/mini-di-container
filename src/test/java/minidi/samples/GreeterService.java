package minidi.samples;

/**
 * A trivial sample bean used by the v0 test suite.
 *
 * <p>Public, has a public no-arg constructor, and exposes one method
 * with a deterministic return value — exactly enough for the v0
 * register/resolve flow to be verifiable.
 *
 * <p>Lives under {@code src/test/java/minidi/samples/} because it is
 * a fixture for tests, not part of the production API.
 */
public class GreeterService {

    public String greet() {
        return "hello, stage manager";
    }
}
