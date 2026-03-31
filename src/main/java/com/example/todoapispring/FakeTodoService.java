package com.example.todoapispring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// ============================================================================
// PURPOSE: The PRIMARY concrete implementation of TodoService.
//          Demonstrates: @Service, @Qualifier, @TimeMonitor AOP annotation,
//          SLF4J logging, and the Dependency Inversion Principle.
//
// WHY "Fake"?
// ────────────
// Real services connect to databases, external APIs, etc.
// "Fake" means it's a placeholder that simulates a service for
// learning and development purposes. This pattern is common in testing
// (called "stubbing" or "mocking").
//
// COMPOSITION IN OOPS:
// ─────────────────────
// TodoController HAS-A TodoService (composition = a class contains an instance
// of another class as a field). Instead of inheriting from a service class,
// we "compose" — we hold a reference to it. This gives flexibility to swap
// implementations without changing the controller.
// ============================================================================
@Service("fakeTodoService")
// @Service("fakeTodoService") — same as AnotherTodoService explanation above.
// Spring creates and manages a bean named "fakeTodoService".
// TodoController uses @Qualifier("fakeTodoService") to request THIS bean.
public class FakeTodoService implements TodoService {

    // SLF4J Logger — tied to FakeTodoService class.
    // Each class gets its OWN logger. This way log lines from FakeTodoService
    // show "FakeTodoService" as the source, separate from TimeMonitorAspect logs.
    private static final Logger logger = LoggerFactory.getLogger(FakeTodoService.class);

    // @TimeMonitor — our CUSTOM AOP annotation
    // ──────────────────────────────────────────
    // When placed on this method, AspectJ intercepts the call and routes it
    // through TimeMonitorAspect.logTime() before/after the actual method runs.
    //
    // This method IS the JOIN POINT — the specific location in the code
    // where the aspect behaviour is attached.
    //
    // The FLOW when todoService.doSomething() is called from TodoController:
    //   1. Spring intercepts — sees @TimeMonitor is present
    //   2. TimeMonitorAspect.logTime() starts → logs "[AROUND - BEFORE]"
    //   3. joinPoint.proceed() → doSomething() body runs (the code below)
    //   4. logTime() logs "[AROUND - SUCCESS]" and "[AROUND - AFTER]"
    //   5. "Something..." is returned all the way back to TodoController
    //
    // @Override — Retention = SOURCE → disappears after compilation.
    //   Verifies this method correctly implements the TodoService interface method.
    @TimeMonitor
    @Override
    public String doSomething() {
        // logger.debug() — visible only when log level is set to DEBUG.
        // Use DEBUG for detailed execution information that helps during development.
        // Hidden in production (when level = INFO or higher) — zero performance cost.
        // Set in application.properties:
        //   logging.level.com.example.todoapispring=DEBUG
        logger.debug("doSomething() is executing...");

        // Empty loop to simulate a slow operation (~10-20ms).
        // Without this, doSomething() runs in 0ms — too fast for @TimeMonitor to show.
        // In a real service this would be: database query, external API call, etc.
        for (int i = 0; i < 1000000000; i++) {}

        logger.debug("doSomething() finished loop.");

        // This String "Something..." is the return value.
        // It flows back through TimeMonitorAspect.logTime() (via return result;)
        // and eventually reaches TodoController where it's printed in the log:
        // "Incoming query params: true Something..."
        return "Something...";
    }
}