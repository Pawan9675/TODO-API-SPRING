package com.example.todoapispring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ============================================================================
// PURPOSE: The MAIN ENTRY POINT of the entire Spring Boot application.
//          This is the first class Java executes when you click Run.
//          Its job: boot up the entire Spring Boot application.
//
// @SpringBootApplication
// ───────────────────────
// The most important annotation in this file.
// It is a combination of THREE annotations under the hood:
//
//   1. @SpringBootConfiguration (extends @Configuration)
//      → Marks this as a Spring configuration class (like a settings file).
//
//   2. @EnableAutoConfiguration
//      → Tells Spring Boot to automatically configure everything based on
//        the dependencies in your project.
//        Since we have 'spring-web' → Tomcat server starts on port 8080.
//        Since we have 'jackson' → JSON conversion is auto-configured.
//        You configure nothing manually — Spring handles it all.
//
//   3. @ComponentScan
//      → Tells Spring to scan THIS package and all sub-packages for classes
//        annotated with @RestController, @Service, @Component, @Aspect, etc.
//        Registers them all as beans in the IoC container automatically.
//        This is how Spring finds TodoController, FakeTodoService,
//        TimeMonitorAspect, etc. — without you listing them anywhere.
//
// RETENTION POLICY of @SpringBootApplication: RUNTIME
// ──────────────────────────────────────────────────────
// This annotation is NOT discarded after compilation.
// The JVM keeps it in memory while the app runs so Spring can read it
// and trigger all the auto-configuration and component scanning at startup.
//
// Compare to @Override which uses SOURCE retention — it disappears after
// compilation and the JVM never sees it. @SpringBootApplication is the opposite.
// ============================================================================
@SpringBootApplication
public class TodoApiSpringApplication {

    // main() — THE JAVA ENTRY POINT
    // ──────────────────────────────
    // Java starts every application from a public static void main() method.
    // When you click Run in IntelliJ, the JVM finds this method and starts here.
    public static void main(String[] args) {

        // SpringApplication.run() — does EVERYTHING in one line:
        // ──────────────────────────────────────────────────────────
        // 1. Creates the Spring Application Context (the IoC container that
        //    manages all beans — your objects — throughout the app's lifetime)
        //
        // 2. Triggers @ComponentScan → scans the package, finds all annotated
        //    classes (TodoController, FakeTodoService, AnotherTodoService,
        //    TimeMonitorAspect, etc.) and creates beans for each one
        //
        // 3. Performs DEPENDENCY INJECTION → TodoController needs a TodoService;
        //    Spring finds FakeTodoService (via @Qualifier("fakeTodoService")),
        //    creates it, and passes it into TodoController's constructor
        //
        // 4. Triggers @EnableAutoConfiguration → sets up embedded Tomcat server,
        //    configures Jackson for JSON conversion, sets up request routing, etc.
        //
        // 5. Starts the Tomcat web server listening on port 8080
        //
        // After this line: server is LIVE at http://localhost:8080
        // Console shows: "Started TodoApiSpringApplication in 2.5 seconds"
        //
        // `args` — command-line arguments (e.g. --server.port=9090)
        // Passed through to allow runtime configuration overrides.
        SpringApplication.run(TodoApiSpringApplication.class, args);
    }
}