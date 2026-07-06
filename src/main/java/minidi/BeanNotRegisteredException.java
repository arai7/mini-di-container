package minidi;

/**
 * Thrown by {@link BeanRegistry#resolve} when the requested type has
 * never been registered with the container.
 *
 * <p>Distinct from {@link BeanInstantiationException}: this exception
 * signals a configuration problem (the bean was never declared),
 * whereas a construction failure signals that the bean was declared
 * but cannot be built.
 *
 * <p>This is a {@link RuntimeException} on purpose — registration
 * mistakes are programmer errors that should fail-fast at the call
 * site, not be silently caught and recovered from.
 */
public class BeanNotRegisteredException extends RuntimeException {

    public BeanNotRegisteredException(String message) {
        super(message);
    }
}
