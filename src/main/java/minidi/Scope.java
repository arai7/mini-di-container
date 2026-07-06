package minidi;

/**
 * Bean lifecycle scope.
 *
 * <ul>
 *   <li><b>SINGLETON</b> — one shared instance across the whole container.
 *       The default; mirrors Spring's default scope.</li>
 *   <li><b>PROTOTYPE</b> — a fresh instance on every {@code resolve()} call.</li>
 * </ul>
 *
 * <p>V1 of mini-di only acts on {@link #SINGLETON}; {@link #PROTOTYPE}
 * is reserved for a future version. The enum value exists in V1 so the
 * {@code BeanDefinition} contract is honest about what scopes the world
 * contains, even though our resolver only implements one of them yet.
 */
public enum Scope {
    SINGLETON,
    PROTOTYPE
}
