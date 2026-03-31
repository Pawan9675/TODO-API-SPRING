package com.example.todoapispring;

import org.springframework.stereotype.Service;

// ============================================================================
// PURPOSE: A second concrete implementation of the TodoService interface.
//
// WHY does this class exist?
// ───────────────────────────
// When TWO classes implement the same interface and both are Spring beans,
// Spring cannot decide which one to inject. It throws:
//   "NoUniqueBeanDefinitionException: expected single matching bean but found 2"
//
// SOLUTION: Use @Qualifier — give each implementation a unique name, then
// explicitly request the one you need in the constructor.
//
// FLOW:
//   FakeTodoService    → @Service("fakeTodoService")
//   AnotherTodoService → @Service("anotherTodoService")
//
//   In TodoController:
//     @Qualifier("fakeTodoService")    → Spring injects FakeTodoService
//     @Qualifier("anotherTodoService") → Spring injects AnotherTodoService
//
// This lets multiple controllers exist, each using a different implementation,
// without any conflict or code change beyond the @Qualifier value.
// ============================================================================

// @Service("anotherTodoService")
// ────────────────────────────────
// @Service is a SPECIALISED STEREOTYPE ANNOTATION for the service layer.
// Under the hood it contains @Component, so Spring will:
//   1. Find this class during component scanning at startup
//   2. Create a bean (managed object) and register it in the IoC container
//   3. Make it available for injection wherever @Qualifier("anotherTodoService") is used
//
// WHY @Service instead of @Component?
//   Both work identically at runtime. @Service is preferred because it
//   communicates intent — "this is a service layer class (business logic)".
//   @Component is the generic base; @Service, @Repository, @RestController
//   are all specialisations of it.
//
// "anotherTodoService" = the BEAN NAME. Used with @Qualifier to select this
// specific implementation when multiple beans match the same type.
@Service("anotherTodoService")
public class AnotherTodoService implements TodoService {

    // implements TodoService
    // ───────────────────────
    // This class PROMISES to provide a real body for every method in TodoService.
    // Currently TodoService declares one method: doSomething().
    // AnotherTodoService must implement it — and it does, below.

    // @Override
    // ──────────
    // Tells the compiler: "I am providing the implementation for a method
    // declared in the interface (or parent class)."
    // Retention Policy = SOURCE → this annotation disappears after compilation.
    // It's purely a compile-time safety check. If the method signature doesn't
    // match any interface method exactly, the compiler throws an error immediately.
    @Override
    public String doSomething() {
        // Returns a different message than FakeTodoService so we can clearly
        // see WHICH implementation Spring injected, based on terminal output.
        //
        // When this class is active (@Qualifier("anotherTodoService")):
        //   Terminal shows: "Incoming query params: true Something from AnotherTodoService..."
        //
        // When FakeTodoService is active (@Qualifier("fakeTodoService")):
        //   Terminal shows: "Incoming query params: true Something..."
        return "Something from AnotherTodoService...";
    }
}