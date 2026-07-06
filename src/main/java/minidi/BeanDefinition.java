package minidi;

import java.util.List;

/**
 * The Stage Manager's V1 recipe card for a single bean.
 *
 * <p>Carries three pieces of information per bean:
 * <ul>
 *   <li><b>beanClass</b> — the class to instantiate.</li>
 *   <li><b>constructorArgTypes</b> — the types the constructor needs,
 *       in order. The Stage Manager will look each one up in the
 *       rolodex and build it before invoking the constructor.</li>
 *   <li><b>scope</b> — {@link Scope#SINGLETON} (default in real Spring,
 *       and the only scope V1's resolver acts on) or
 *       {@link Scope#PROTOTYPE} (declared but not yet implemented in V1).</li>
 * </ul>
 *
 * <p>Pure value object: all fields are final, set once in the
 * constructor, and read-only afterward. Carries no behaviour — it is
 * just the recipe card.
 */
public class BeanDefinition {

    // TODO 1: declare the three private final fields the recipe card carries.
    //         Suggested names + types:
    //           beanClass            : Class<?>
    //           constructorArgTypes  : List<Class<?>>
    //           scope                : Scope
    private final Class<?> beanClass;
    private final List<Class<?>> constructorArgTypes;
    private final Scope scope;


    /**
     * @param beanClass            class to instantiate (non-null)
     * @param constructorArgTypes  types the constructor needs, in order (non-null;
     *                             pass an empty list for a no-arg constructor)
     * @param scope                lifecycle scope (non-null)
     * @throws IllegalArgumentException if any parameter is null
     */
    public BeanDefinition(Class<?> beanClass,
                          List<Class<?>> constructorArgTypes,
                          Scope scope) {
        // TODO 2: null-check each parameter. If any is null, throw
        //         IllegalArgumentException with a descriptive message naming
        //         which parameter was null. Then assign each parameter to its
        //         corresponding field.
        //
        //         (Same null-check shape as V0's register() — see
        //          BeanRegistry.java around line 60 for the exact pattern.)
        if(beanClass == null){
            throw new IllegalArgumentException("class cannot be null");
        }
        if(constructorArgTypes == null){
            throw new IllegalArgumentException("parameter types cannot be null");
        }
        if(scope == null){
            throw new IllegalArgumentException("scope cannot be null");
        }

        this.beanClass = beanClass;
        this.constructorArgTypes = constructorArgTypes;
        this.scope = scope;
    }

    // TODO 3: write a public getter for each of the three fields.
    //         Use standard JavaBeans naming:
    //           getBeanClass()
    //           getConstructorArgTypes()
    //           getScope()
    //         Each getter is one line — return the field.
    public Class<?> getBeanClass(){
        return this.beanClass;
    }
    public List<Class<?>> getConstructorArgTypes(){
        return this.constructorArgTypes;
    }
    public Scope getScope(){
        return this.scope;
    }
}
