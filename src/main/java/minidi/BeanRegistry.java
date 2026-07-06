package minidi;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Stage Manager's rolodex.
 *
 * <p>A {@code BeanRegistry} holds the {@link BeanDefinition}s the
 * application knows about and produces fully-wired instances of them on
 * request via reflection.
 *
 * <p><b>This is v1 — a working DI container:</b>
 * <ul>
 *   <li>Register a class (or an explicit {@link BeanDefinition}).</li>
 *   <li>Resolve an instance, recursively building and injecting its
 *       declared constructor dependencies.</li>
 *   <li>Honour {@link Scope#SINGLETON} — the same instance is shared
 *       across {@code resolve} calls, via the {@link #singletonCache}.</li>
 *   <li>Refuse loudly when asked for an unregistered class.</li>
 * </ul>
 *
 * <p><b>What v1 deliberately does NOT do (yet):</b>
 * <ul>
 *   <li>{@link Scope#PROTOTYPE} — declared in the enum but not yet acted
 *       on; every bean is treated as a singleton.</li>
 *   <li>Auto-detect constructor dependencies — v1 makes the caller declare
 *       them on the {@link BeanDefinition}; real Spring reads the
 *       constructor's parameter types reflectively. (A v2 move.)</li>
 *   <li>Interface-to-implementation mapping — v3 will let callers say
 *       {@code register(Foo.class, FooImpl.class)}.</li>
 * </ul>
 *
 * <p>The registry is intended to be created once and shared. It is not
 * thread-safe for concurrent registration during runtime. Real DI
 * containers populate the registry at bootstrap and then only read from
 * it; mini-di follows the same posture.
 */
public class BeanRegistry {

    /**
     * The rolodex: bean class &rarr; its {@link BeanDefinition} (recipe card).
     *
     * <p>Populated by {@link #register}. The {@code resolve} path reads a
     * definition from here to learn the bean's constructor argument types
     * and scope before building it.
     */
    private final Map<Class<?>, BeanDefinition> registrations = new HashMap<>();

    /**
     * Singleton cache: bean class &rarr; the one shared instance, once built.
     *
     * <p>This is what makes {@link Scope#SINGLETON} actually share an
     * instance — a second {@code resolve} of the same type returns the
     * cached object instead of constructing a fresh one.
     */
    private final Map<Class<?>, Object> singletonCache = new HashMap<>();

    /**
     * Register a class with the container (V0-compatible convenience overload).
     *
     * <p>Builds a default {@link BeanDefinition} — empty constructor
     * argument list, {@link Scope#SINGLETON} scope — and delegates to
     * {@link #register(BeanDefinition)}. Use this for beans whose
     * constructor takes no arguments. For beans that need constructor
     * injection, build a {@code BeanDefinition} explicitly and call the
     * other overload.
     *
     * @param type the class to register (non-null)
     * @param <T>  the bean type
     * @throws IllegalArgumentException if {@code type} is null
     */
    public <T> void register(Class<T> type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        // Build a default recipe card (no constructor args, singleton scope)
        // and delegate to the BeanDefinition overload.
        BeanDefinition def = new BeanDefinition(type, List.of(), Scope.SINGLETON);
        register(def);
    }
    
    /**
     * Register a {@link BeanDefinition} with the container (V1 entry point —
     * full control over constructor argument types and scope).
     *
     * <p>The {@link BeanDefinition#getBeanClass() bean class} on the
     * definition is used as the rolodex key. Re-registering the same
     * bean class is permitted and silently overwrites the prior
     * definition.
     *
     * @param def the BeanDefinition to register (non-null)
     * @throws IllegalArgumentException if {@code def} is null
     */
    public void register(BeanDefinition def) {
        if(def == null){
            throw new IllegalArgumentException("beanDefinition cannot be null");
        }
        this.registrations.put(def.getBeanClass(), def); 
    }

    /**
     * Resolve an instance of a registered class (V1).
     *
     * <p>V1 behaviour:
     * <ul>
     *   <li><b>Singleton cache hit:</b> if an instance has already been
     *       built for this type and its scope is {@link Scope#SINGLETON},
     *       the cached instance is returned (this is what makes singleton
     *       scope actually share an instance across calls).</li>
     *   <li><b>Otherwise:</b> the {@link BeanDefinition} is read from the
     *       rolodex, its declared constructor argument types are
     *       recursively resolved into actual bean instances, the bean is
     *       built via reflection with those instances, and (if singleton)
     *       cached.</li>
     * </ul>
     *
     * @param type the class to resolve (non-null)
     * @param <T>  the bean type
     * @return the resolved instance — either freshly built or cached
     * @throws IllegalArgumentException     if {@code type} is null
     * @throws BeanNotRegisteredException   if {@code type} has not been registered
     * @throws BeanInstantiationException   if reflection-based construction fails
     */
    public <T> T resolve(Class<T> type) throws BeanNotRegisteredException{
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }

        // Singleton cache hit: a previously-built shared instance wins.
        Object cached = singletonCache.get(type);
        if(cached != null){
            return type.cast(cached);
        }

        // Look up the recipe card; refuse loudly if the type was never registered.
        BeanDefinition def = registrations.get(type);
        if(def == null){
            throw new BeanNotRegisteredException("No bean registered for type: "+type.getName());
        }


        // Recursively resolve each declared dependency — this is what wires
        // the constructor. A dependency with its own dependencies resolves
        // all the way down. Collect the built instances (args) and their
        // types (argTypesArray, for the reflective constructor lookup).
        List<Class<?>> argTypesList = def.getConstructorArgTypes();
        Object[] args = new Object[argTypesList.size()];
        for(int i = 0; i < args.length; i++){
            args[i] = resolve(argTypesList.get(i));
        }
        Class<?>[] argTypesArray = argTypesList.toArray(new Class<?>[0]);

        // Instantiate via reflection, passing the resolved dependencies.
        Object obj;
        try{
            obj = type.getDeclaredConstructor(argTypesArray).newInstance(args);
        }catch(ReflectiveOperationException ex){
            throw new BeanInstantiationException("failed to instantiate bean " + type.getName(), ex);
        }

        // Cache the built instance if it's a singleton, then hand it back.
        // type.cast(...) is the runtime-checked cast (no unchecked warning).
        if(def.getScope() == Scope.SINGLETON){
            singletonCache.put(type, obj);
        }

        return type.cast(obj);
    }
}
