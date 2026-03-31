package com.example.todoapispring;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// ============================================================================
// PURPOSE: A custom annotation that, when placed on any method, automatically
//          measures and logs how long that method takes to execute.
//          The actual timing logic lives in TimeMonitorAspect.java.
//
// HOW A CUSTOM ANNOTATION WORKS — TWO PARTS:
// ─────────────────────────────────────────────
// Part 1 → ANNOTATION DECLARATION (this file)
//   Defines what the annotation looks like, where it can be used,
//   and how long it lives. Contains NO logic.
//
// Part 2 → ASPECT CLASS (TimeMonitorAspect.java)
//   Contains the actual logic that executes when @TimeMonitor is detected.
//   Uses @Around("@annotation(TimeMonitor)") to bind itself to annotated methods.
//
// THINK OF IT AS:
//   @TimeMonitor = the LABEL you stick on a method
//   TimeMonitorAspect = the BEHAVIOUR that the label triggers
//
// WHY AOP FOR THIS?
// ──────────────────
// Performance timing is a CROSS-CUTTING CONCERN — it doesn't belong to
// any one class, but might be needed across many. With AOP:
//   - You add @TimeMonitor to any method you want to measure
//   - Zero changes to the class itself
//   - The aspect handles everything automatically
//
// Without AOP, you'd have to manually add timing code inside every method.
//
// @interface KEYWORD:
// ────────────────────
// Annotations are declared with @interface (NOT a regular interface).
// @interface tells Java: "Define a new annotation type."
// The @ before 'interface' is what distinguishes it.
// ============================================================================

// @Target(ElementType.METHOD)
// ─────────────────────────────
// Specifies WHERE this annotation is ALLOWED to be placed.
// ElementType is an ENUM in java.lang.annotation package.
//
// ElementType.METHOD → can only be placed on METHODS (functions).
//
// If you try @TimeMonitor on a class or a field, IntelliJ immediately
// shows a compile-time error: "Annotation @TimeMonitor not applicable to type"
//
// Other ElementType values:
//   TYPE        → classes, interfaces, enums
//   FIELD       → instance fields / variables
//   PARAMETER   → method parameters
//   CONSTRUCTOR → constructors
@Target(ElementType.METHOD)

// @Retention(RetentionPolicy.RUNTIME)
// ─────────────────────────────────────
// Specifies HOW LONG the annotation is available during the program lifecycle.
// RetentionPolicy is an ENUM with 3 values:
//
//   SOURCE  → Discarded after compilation. NOT in the .class file.
//             Example: @Override — used only at compile time for safety checks.
//             The JVM never sees it at runtime.
//
//   CLASS   → Written into .class file by compiler but NOT loaded by JVM at runtime.
//             The default if you don't write @Retention at all. Rarely used directly.
//
//   RUNTIME → Written into .class file AND kept in JVM memory while the app runs.
//             Spring and AspectJ can READ this annotation using Java Reflection
//             while the app is running — and trigger behaviour based on it.
//
// We MUST use RUNTIME because:
//   AspectJ reads @TimeMonitor WHILE the app is running to decide when to
//   fire logTime() in TimeMonitorAspect. Without RUNTIME, AspectJ cannot
//   see @TimeMonitor at all → the aspect never triggers → no timing.
@Retention(RetentionPolicy.RUNTIME)
public @interface TimeMonitor {

    // No properties needed — this is a MARKER ANNOTATION.
    // Its mere presence on a method is enough to trigger the aspect.
    // The body is intentionally empty.
    //
    // An annotation WITH properties would look like:
    //   String description() default "timing";
    // Used as: @TimeMonitor(description = "database query")
    // Our version is simpler — just place it on any method and done.
}