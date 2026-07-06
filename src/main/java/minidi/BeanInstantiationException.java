package minidi;

/**
 * Thrown by {@link BeanRegistry#resolve} when reflection-based
 * construction of a registered bean fails.
 *
 * <p>Common causes (all wrapped in a {@link ReflectiveOperationException}
 * exposed via {@link #getCause()}):
 * <ul>
 *   <li>The class is abstract or an interface — {@code InstantiationException}.</li>
 *   <li>The class has no public no-arg constructor — {@code NoSuchMethodException}.</li>
 *   <li>The no-arg constructor itself threw — {@code InvocationTargetException}.</li>
 *   <li>The constructor is not accessible to reflection — {@code IllegalAccessException}.</li>
 * </ul>
 *
 * <p>Distinct from {@link BeanNotRegisteredException}: this exception
 * signals that the bean was declared but cannot be built, whereas the
 * other signals that the bean was never declared in the first place.
 */
public class BeanInstantiationException extends RuntimeException {

    public BeanInstantiationException(String message, Throwable cause) {
        super(message, cause);
    }
}
