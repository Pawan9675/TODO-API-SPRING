package com.example.todoapispring;

// ============================================================================
// WHAT IS AN INTERFACE?
// ─────────────────────
// An interface is a CONTRACT — it declares WHAT methods a class must provide,
// but NOT how they work. Any class that "implements" this interface MUST
// provide a body for every method listed here.
//
// WHY use an interface here instead of directly using FakeTodoService?
// ─────────────────────────────────────────────────────────────────────
// This follows the DEPENDENCY INVERSION PRINCIPLE (the 'D' in SOLID):
//
//   BAD  → TodoController depends on FakeTodoService (concrete class)
//            private FakeTodoService fakeTodoService;
//            Problem: If you ever want to swap to RealTodoService, you must
//            change TodoController AND every place FakeTodoService is used.
//
//   GOOD → TodoController depends on TodoService (interface / abstraction)
//            private TodoService todoService;
//            Benefit: You can swap FakeTodoService for AnotherTodoService
//            just by changing the @Qualifier value in TodoController.
//            Zero changes to controller logic. Clean and testable.
//
// ANALOGY: A TV remote is an interface — you press "volume up" without
// knowing if it's a Samsung or LG TV behind the scenes. The implementation
// can change, but your interaction (the interface) stays the same.
// ============================================================================
public interface TodoService {

    // This method signature is the "contract".
    // Any class implementing TodoService MUST provide a body for doSomething().
    // The interface itself does NOT contain any logic — just the declaration.
    public String doSomething();
}