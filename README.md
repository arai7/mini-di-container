# mini-di-container — a Spring-style dependency injection container

> A working DI container built from scratch. Small, deep, finished.

## The Stage Manager

A theatre stage manager doesn't act, doesn't write the play, doesn't
direct. They **assemble**: which actor plays which role, which prop
goes on which mark, which cue triggers which lighting change. When a
scene opens, the right actor is on stage holding the right prop —
because the stage manager wired it in advance.

A class that needs an `EmailSender` and a `Logger` is an actor with
two prop requirements. The `BeanRegistry` is the Stage Manager. It
doesn't *make* the actor — the actor's class did that. It *hands them
the right props, in the right order, when the curtain goes up.*

## The story

Java enterprise in 2002 ran on **EJB 2** — three interfaces per bean,
XML descriptors per component, 30-second redeploys per class change,
unit tests that needed a full app server running. Ceremony,
everywhere.

In 2002, **Rod Johnson** wrote *Expert One-on-One J2EE Design and
Development*. Buried in that book was a lightweight container that did
one thing well: it took your plain Java classes and wired their
dependencies for you. He called it **Spring** — *"a fresh start after
the long winter of J2EE."*

By Spring 1.0 in 2004, the lightweight container with **dependency
injection** at its heart had eaten the Java enterprise world. Two
decades later, every backend running Java is built on the same idea:
*the framework wires the dependencies; your code just declares what
it needs.*

Bloch's EJ Item 5 ("Prefer dependency injection to hardwiring
resources") is the why. **mini-di is the how.**

## Current state — v1

A working DI container:

- `BeanRegistry.register(Class<T>)` — convenience registration for a
  no-arg bean (builds a default singleton `BeanDefinition`).
- `BeanRegistry.register(BeanDefinition)` — full registration: declare
  the bean's constructor argument types and scope.
- `BeanRegistry.resolve(Class<T>)` — produce a fully-wired instance,
  **recursively resolving and injecting declared constructor
  dependencies**, and honouring **singleton scope** via a cache.
- `BeanDefinition` — the recipe card: bean class + constructor arg types
  + `Scope`.
- `BeanNotRegisteredException` / `BeanInstantiationException` — refuse
  loudly on an unregistered type / a failed reflective construction.

Four JUnit tests, all green:

1. register-then-resolve produces a non-null instance of the requested type.
2. resolving an unregistered type throws `BeanNotRegisteredException`
   naming the missing type.
3. **singleton scope** — resolving the same type twice returns the *same*
   instance.
4. **constructor injection** — a bean's declared dependency is built and
   wired in, and it *is* the shared singleton (the recursion resolves
   through the cache).

## What v1 does NOT do (yet)

| capability | status |
|---|---|
| constructor injection (beans with dependencies) | ✅ done (v1) |
| singleton scope | ✅ done (v1) |
| `PROTOTYPE` scope (fresh instance per resolve) | declared in the enum; not yet acted on |
| auto-detect constructor deps (read the constructor reflectively) | not yet — the caller declares them on `BeanDefinition`; real Spring auto-detects |
| interface → implementation mapping | future (`register(Foo.class, FooImpl.class)`) |
| `@Inject` / `@Component`-style annotations | future |
| lifecycle callbacks (`@PostConstruct` / `@PreDestroy`) | future |
| simple AOP via JDK proxies | future stretch |

v1 delivers the load-bearing core — **register → recursive constructor
injection → singleton scope** — proven by the acceptance test (singleton
identity + dependency wiring).

## How to run

Requires Java 17+ and Maven 3.9+.

```bash
mvn test
```

Expected on a clean checkout:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Layout

```
mini-di-container/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/java/minidi/
    │   ├── BeanRegistry.java
    │   ├── BeanDefinition.java
    │   ├── Scope.java
    │   ├── BeanNotRegisteredException.java
    │   └── BeanInstantiationException.java
    └── test/java/minidi/
        ├── BeanRegistryTest.java
        └── samples/
            ├── GreeterService.java
            └── Announcer.java
```

## Honest limitations

This is a learning artifact, not a Spring replacement. Spring's actual
container handles lifecycle phases, lazy initialization,
`FactoryBean`s, the BeanDefinition graph, environment-aware property
sources, profiles, conditional beans, AOT compilation, native-image
support — none of which are in scope here. The point of mini-di is
not to compete; it's to make the load-bearing 10% of Spring's idea
*concrete in your hands*, so that when the rest of Spring is being
discussed in an interview, you know exactly which layer of the cake
each feature sits on.
