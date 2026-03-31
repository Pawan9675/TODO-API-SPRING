package com.example.todoapispring;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// ============================================================================
// PURPOSE: The ASPECT class — contains the logic that runs when @TimeMonitor
//          is placed on a method. Measures and logs execution time using AOP.
//
// THREE CORE AOP CONCEPTS DEMONSTRATED HERE:
// ────────────────────────────────────────────
//   JOIN POINT  → Where behaviour is attached.
//                 = doSomething() in FakeTodoService (the method with @TimeMonitor)
//
//   POINTCUT    → Which join points to target (the selector/filter).
//                 = "@annotation(TimeMonitor)"
//                   (any method annotated with @TimeMonitor — anywhere in the app)
//
//   ADVICE      → The actual logic that runs at the selected join point.
//                 = logTime() method below
//                 When: @Around (runs BEFORE and AFTER the method)
//
// AOP DEPENDENCY FLOW:
//   build.gradle includes:
//     aspectjrt    → provides runtime support so aspects execute
//     aspectjweaver → binds aspect logic to classes at class-load time (weaving)
// ============================================================================

// @Aspect
// ────────
// Declares this class as an AOP Aspect.
// Without @Aspect, Spring completely ignores @Around/@Before/@After methods
// inside this class — the timing logic never runs.
@Aspect

// @Component
// ───────────
// Registers this as a Spring-managed bean so Spring can call logTime()
// when needed. Without @Component, Spring doesn't even know this class
// exists — no bean = no execution of the aspect logic.
//
// We use @Component (not @Service) because this is infrastructure/utility code,
// not a service layer (business logic) class.
@Component
public class TimeMonitorAspect {

    // SLF4J Logger — tied to this specific class.
    // Every log line produced by this logger automatically shows
    // "TimeMonitorAspect" as the source class in the console.
    //
    // WHY SLF4J instead of System.out.println?
    //   System.out.println writes to a SEPARATE output stream from Spring Boot's
    //   logging pipeline. This causes log ORDER to be unpredictable in AOP —
    //   you may see "after" logs appear before "before" logs in the console.
    //   SLF4J routes everything through ONE unified pipeline → consistent order.
    //   SLF4J also adds timestamps, class names, log levels automatically.
    //
    // 'private static final' convention:
    //   static  → one logger shared across ALL instances of this class
    //   final   → reference never changes after assignment (safe, immutable)
    //   private → each class manages its own logger
    //
    // LoggerFactory.getLogger(TimeMonitorAspect.class) creates a logger
    // specifically for this class. Passing the class object ensures the
    // class name appears correctly in every log line.
    private static final Logger logger = LoggerFactory.getLogger(TimeMonitorAspect.class);


    // @Around("@annotation(TimeMonitor)")
    // ─────────────────────────────────────
    // @Around = the ADVICE TYPE.
    //   Tells Spring: "Run this method BEFORE and AFTER the target method.
    //   YOU control when the actual method executes."
    //
    // "@annotation(TimeMonitor)" = the POINTCUT EXPRESSION.
    //   Meaning: "Target any method in the entire application that has
    //   the @TimeMonitor annotation on it."
    //   When any such method is called, Spring intercepts it and runs logTime()
    //   instead — which then calls joinPoint.proceed() to run the real method.
    //
    // OTHER ADVICE TYPES (not used here, for reference):
    //   @Before          → runs BEFORE only. Uses JoinPoint (not ProceedingJoinPoint).
    //                      Cannot stop or modify the method. Method runs automatically after.
    //   @After           → runs AFTER always (like finally). Uses JoinPoint.
    //   @AfterReturning  → runs AFTER successful return. No exception case.
    //   @AfterThrowing   → runs AFTER an exception is thrown.
    //
    // @Around is the MOST POWERFUL — it wraps the entire call.
    // That's why we can measure time both before AND after, and even
    // prevent the method from running (by not calling joinPoint.proceed()).
    @Around("@annotation(TimeMonitor)")

    // Return type Object (NOT void):
    // ────────────────────────────────
    // The original method (doSomething()) returns a String ("Something...").
    // Our logTime() wraps that method, so IT must also return that value.
    // If we used void → the return value is lost → caller gets null → WRONG.
    // Using Object allows us to capture and return any type.
    //
    // ProceedingJoinPoint joinPoint:
    // ────────────────────────────────
    // Represents the intercepted method call. ONLY available in @Around advice.
    // Key methods:
    //   joinPoint.proceed()           → executes the original method
    //   joinPoint.getSignature().getName() → gets the method name as a String
    //
    // No "throws Throwable" in signature:
    // ─────────────────────────────────────
    // joinPoint.proceed() can throw any Throwable. We catch it ourselves
    // inside the method body, so we don't need to declare throws here.
    public Object logTime(ProceedingJoinPoint joinPoint) {

        // getSignature().getName() returns the NAME of the intercepted method.
        // Example: when doSomething() is intercepted → "doSomething"
        // We use this in log messages so we know WHICH method is being timed,
        // making the aspect work correctly for ANY @TimeMonitor method.
        String methodName = joinPoint.getSignature().getName();

        // Record start time BEFORE the method runs.
        // System.currentTimeMillis() returns milliseconds since Unix epoch.
        // We use it purely for subtraction to get elapsed time.
        long start = System.currentTimeMillis();

        // Initialise result to null. Will be replaced by the actual return
        // value of the intercepted method when joinPoint.proceed() runs.
        Object result = null;

        // Log that we are about to execute the method.
        // logger.info() → visible in both development and production.
        // Use INFO for meaningful events that should always be logged.
        // {} is the SLF4J placeholder — replaced by methodName at runtime.
        // More efficient than concatenation: the string is only built if
        // INFO level is enabled, saving memory and CPU in production.
        logger.info("[AROUND - BEFORE] Starting execution of: {}", methodName);

        try {
            // ── EXECUTE THE ORIGINAL METHOD ──────────────────────────────────
            // This is the most critical line. joinPoint.proceed() calls
            // doSomething() (or whichever @TimeMonitor method was intercepted).
            //
            // Everything ABOVE this line = "before advice"
            // Everything BELOW this line = "after advice"
            //
            // We capture the return value in `result`.
            // For doSomething() → result = "Something..."
            // We MUST return this value at the end so TodoController
            // receives the correct String from todoService.doSomething().
            //
            // If we skipped capturing (just wrote joinPoint.proceed(); ) →
            // result stays null → controller gets null → logs show:
            // "Incoming query params: true null"
            result = joinPoint.proceed();

            // Log successful completion at DEBUG level.
            // logger.debug() → visible only during development (when level=DEBUG).
            // Hidden in production (when level=INFO or higher).
            // Use DEBUG for detailed info useful only while developing.
            logger.debug("[AROUND - SUCCESS] {} returned: {}", methodName, result);

        } catch (Throwable e) {
            // Catches ANY exception thrown by the intercepted method.
            // joinPoint.proceed() declares 'throws Throwable' because the
            // intercepted method could throw any exception type.
            //
            // We log at ERROR level — serious failures that need attention.
            // e.getMessage() gives the exception's description message.
            // We do NOT re-throw here, so the method "swallows" the exception.
            // In production code you'd typically re-throw: throw new RuntimeException(e)
            logger.error("[AROUND - ERROR] {} threw an exception: {}", methodName, e.getMessage());

        } finally {
            // finally block ALWAYS runs — whether try succeeded or catch triggered.
            // This guarantees we ALWAYS log the timing, even when exceptions occur.
            //
            // Calculate total execution time in milliseconds.
            long duration = System.currentTimeMillis() - start;

            // Log completion at INFO level — always visible.
            // Shows the method name AND how long it took.
            // Example output:
            //   "2024-01-15 10:23:45.111 INFO TimeMonitorAspect :
            //    [AROUND - AFTER] doSomething completed in 12ms"
            logger.info("[AROUND - AFTER] {} completed in {}ms", methodName, duration);
        }

        // Return the captured result back to the original caller (TodoController).
        // This passes "Something..." back to todoService.doSomething() in the controller.
        return result;
    }
}