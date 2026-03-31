package com.example.todoapispring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

// ============================================================================
// PURPOSE: The REST CONTROLLER — the ENTRY POINT for all HTTP requests.
//          Receives incoming requests, delegates to the service layer,
//          and returns HTTP responses.
//
// WHAT IS A CONTROLLER?
// ──────────────────────
// A Controller has exactly TWO jobs:
//   1. Collect the incoming HTTP request
//   2. Return the HTTP response
//
// It does NOT contain business logic — that belongs in the service layer.
// Think of it as a RECEPTIONIST: receives requests, sends responses,
// does not do the actual work.
//
// @RestController
// ────────────────
// A combination of TWO annotations:
//   @Controller    → Marks this class as the request entry point
//   @ResponseBody  → Whatever a method RETURNS is automatically serialised
//                    to JSON and written into the HTTP response body
//
// So when we return a List<Todo>, Spring + Jackson converts it to:
//   [ { "id": 1, "title": "...", ... }, { ... } ]
// This automatic Java Object → JSON conversion = SERIALISATION.
//
// @RequestMapping("/api/v1/todos")
// ──────────────────────────────────
// Sets a BASE PATH (prefix) for ALL routes in this controller.
// Every method's full URL = base path + method's own path.
//   @GetMapping()        → GET    /api/v1/todos
//   @PostMapping()       → POST   /api/v1/todos
//   @GetMapping("/{id}") → GET    /api/v1/todos/{id}
//   etc.
//
// WHY "/api/v1/"? — API VERSIONING
// If we ever release breaking changes, we create a new controller with
// @RequestMapping("/api/v2/todos"). Old v1 clients are completely unaffected.
// ============================================================================
@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {

    // SLF4J Logger for this controller class.
    // All log lines from this class will show "TodoController" as source.
    // Replaces System.out.println — gives consistent ordering, timestamps,
    // log levels, and integrates with Spring Boot's logging pipeline.
    private static final Logger logger = LoggerFactory.getLogger(TodoController.class);

    // COMPOSITION — TodoController HAS-A TodoService
    // ───────────────────────────────────────────────
    // Composition = one class holds an instance of another as a field.
    // Represents a HAS-A relationship: "TodoController HAS-A TodoService"
    //
    // DEPENDENCY INVERSION PRINCIPLE:
    // The type is TodoService (the INTERFACE), NOT FakeTodoService (the concrete class).
    //   BAD:  private FakeTodoService fakeTodoService;  ← depends on concrete class
    //   GOOD: private TodoService todoService;          ← depends on abstraction
    //
    // This means we can swap FakeTodoService for AnotherTodoService just by
    // changing the @Qualifier value below. Zero changes to controller logic.
    //
    // @Autowired (commented out):
    // ──────────────────────────────
    // @Autowired enables FIELD INJECTION — Spring injects directly into the field.
    // We do NOT use it because:
    //   1. Cannot use 'final' with field injection (makes field mutable/unsafe)
    //   2. Hides dependencies — you can't see what the class needs at a glance
    //   3. Makes unit testing hard — need full Spring context to inject mocks
    //   4. Spring itself recommends CONSTRUCTOR INJECTION instead
    // @Autowired
    private TodoService todoService;

    // In-memory data store — acts as a temporary database.
    // 'static' = ONE list shared across ALL instances of TodoController.
    // 'private' = only this class can access it directly.
    //
    // WARNING: NOT persistent. Every server restart resets this list back
    // to the 2 hardcoded todos. For real persistence, use a database
    // (MySQL, PostgreSQL) with Spring Data JPA.
    private static List<Todo> todoList;


    // CONSTRUCTOR — CONSTRUCTOR-BASED DEPENDENCY INJECTION
    // ──────────────────────────────────────────────────────
    // This is the RECOMMENDED way to inject dependencies in Spring Boot.
    // Spring calls this constructor when creating the TodoController bean.
    //
    // @Qualifier("fakeTodoService")
    // ───────────────────────────────
    // Since TWO classes implement TodoService (FakeTodoService AND AnotherTodoService),
    // Spring cannot decide which to inject → throws NoUniqueBeanDefinitionException.
    // @Qualifier explicitly names the bean we want: "fakeTodoService".
    //
    // Spring's injection process:
    //   1. Spring sees TodoController needs a TodoService in its constructor
    //   2. @Qualifier says: specifically give me the "fakeTodoService" bean
    //   3. Spring finds FakeTodoService (registered as "fakeTodoService" via @Service)
    //   4. Creates a FakeTodoService instance and passes it here as `todoService`
    //   5. We assign it to this.todoService — no 'new FakeTodoService()' needed!
    //
    // WHY constructor injection over @Autowired field injection?
    //   - Can declare todoService as 'final' (immutable, thread-safe)
    //   - Dependencies are visible in the constructor signature (explicit)
    //   - Easy to test: just pass a mock object in the constructor
    //   - Works without Spring running (useful in unit tests)
    //
    // Commented-out line: this.faketodoService = new FakeTodoService();
    //   This is what we used to do BEFORE learning IoC and DI.
    //   We manually created the object ourselves.
    //   Problem in large projects: dozens of classes, each depending on others —
    //   managing all the 'new' calls becomes unmanageable.
    //   Spring's IoC takes this responsibility away from us.
    public TodoController(@Qualifier("fakeTodoService") TodoService todoService) {
        this.todoService = todoService;
        todoList = new ArrayList<>();
        todoList.add(new Todo(1, false, "delectus aut autem", 1));
        todoList.add(new Todo(2, false, "quis ut nam facilis et officia qui", 1));
        // this.faketodoService = new FakeTodoService(); ← old manual approach (don't do this)
    }


    // ══════════════════════════════════════════════════════════════════════════
    // ENDPOINT 1: GET ALL TODOS
    // Route:   GET /api/v1/todos
    // Purpose: Return ALL todos in the list (optionally filtered by isCompleted)
    //
    // POSTMAN TEST:
    //   Method: GET
    //   URL:    http://localhost:8080/api/v1/todos
    //   Params: isCompleted = true (optional)
    //   Expected: 200 OK + JSON array of todos
    // ══════════════════════════════════════════════════════════════════════════

    // @GetMapping() — maps HTTP GET requests to this method.
    // GET = READ operation. Never modifies data. Safe to repeat (idempotent).
    @GetMapping()

    // @RequestParam(required = false, defaultValue = "true") Boolean isCompleted
    // ─────────────────────────────────────────────────────────────────────────
    // @RequestParam extracts a query parameter from the URL.
    // Example URL: /api/v1/todos?isCompleted=true
    //
    // required = false  → param is OPTIONAL. No 400 error if not sent.
    //   (By default @RequestParam is required=true — causes 400 if missing)
    //
    // defaultValue = "true" → if isCompleted is NOT sent in the request,
    //   use "true" as fallback. Spring auto-converts "true" → Boolean true.
    //   Note: defaultValue is ALWAYS a String — Spring converts to the declared type.
    //
    // Boolean (wrapper) NOT boolean (primitive):
    //   Boolean CAN be null → lets us detect if param was actually sent or omitted.
    //   boolean cannot be null → defaults to false if omitted → can't distinguish
    //   "client sent false" vs "client omitted the param entirely".
    //   With defaultValue set, the distinction doesn't matter here, but it's
    //   good practice to use Boolean (wrapper) for all optional params.
    //
    // ResponseEntity<List<Todo>> — the return type:
    //   ResponseEntity = wrapper around the ENTIRE HTTP response.
    //   Gives control over: status code, headers, response body.
    //   <List<Todo>> = type of the response body we're sending back.
    public ResponseEntity<List<Todo>> getTodos(@RequestParam(required = false, defaultValue = "true") Boolean isCompleted) {

        // Replace System.out.println with logger.info for consistent log ordering.
        // {} placeholders: SLF4J fills them at runtime only if INFO level is active.
        // this.todoService.doSomething() → Spring routes through TimeMonitorAspect
        // first (because @TimeMonitor is on doSomething) → times it → returns "Something..."
        logger.info("GET /todos called — isCompleted: {}, service says: {}", isCompleted, this.todoService.doSomething());

        // ResponseEntity.status(HttpStatus.OK).body(todoList)
        //   → Status code: 200 OK
        //   → Body: todoList (Jackson serialises List<Todo> → JSON array)
        //
        // Short form: ResponseEntity.ok(todoList) — does the same thing.
        return ResponseEntity.status(HttpStatus.OK).body(todoList);
    }


    // ══════════════════════════════════════════════════════════════════════════
    // ENDPOINT 2: CREATE A NEW TODO
    // Route:   POST /api/v1/todos
    // Purpose: Add a new todo to the list using data from the request body
    //
    // POSTMAN TEST:
    //   Method: POST
    //   URL:    http://localhost:8080/api/v1/todos
    //   Body:   raw → JSON:
    //           { "userId": 1, "id": 3, "title": "New task", "completed": false }
    //   Expected: 201 Created + the created todo in the body
    //   Verify:  run GET /todos again — should now show 3 todos
    // ══════════════════════════════════════════════════════════════════════════

    // @PostMapping() — maps HTTP POST requests.
    // POST = CREATE operation.
    @PostMapping()

    // @RequestBody Todo newTodo
    // ───────────────────────────
    // @RequestBody tells Spring: "Extract the JSON from the HTTP request body
    // and automatically convert it into a Todo Java object."
    // This JSON → Java conversion is called DESERIALISATION.
    // Jackson does it automatically using the no-arg constructor + setters.
    //
    // If the JSON is malformed (invalid syntax):
    //   Spring automatically returns 400 Bad Request.
    // If a field is missing in the JSON (e.g., "completed" absent):
    //   Jackson sets the field to null (safe because we use Boolean, not boolean).
    public ResponseEntity<Todo> createTodo(@RequestBody Todo newTodo) {
        todoList.add(newTodo);
        logger.info("Created new todo: {}", newTodo);

        // 201 CREATED is the correct HTTP status for creating a new resource.
        // 200 OK = general success; 201 = specifically "new resource was created".
        // Using correct status codes is REST API best practice.
        return ResponseEntity.status(HttpStatus.CREATED).body(newTodo);
    }


    // ══════════════════════════════════════════════════════════════════════════
    // ENDPOINT 3: GET ONE TODO BY ID
    // Route:   GET /api/v1/todos/{todoId}
    // Purpose: Return a single specific todo matched by its ID
    //
    // POSTMAN TEST — FOUND:
    //   Method: GET, URL: http://localhost:8080/api/v1/todos/1
    //   Expected: 200 OK + todo with id=1
    //
    // POSTMAN TEST — NOT FOUND:
    //   Method: GET, URL: http://localhost:8080/api/v1/todos/999
    //   Expected: 404 Not Found + { "message": "Todo not found" }
    // ══════════════════════════════════════════════════════════════════════════

    // @GetMapping("/{todoId}") — maps GET requests with a path variable.
    // {todoId} is a placeholder in the URL — replaced by the actual value.
    // Example: GET /api/v1/todos/1 → todoId = 1
    @GetMapping("/{todoId}")

    // ResponseEntity<?> — wildcard return type
    // ─────────────────────────────────────────
    // The ? wildcard means the body type can VARY — unknown at compile time.
    // This method can return TWO different body types:
    //   - Todo       (success case: 200 OK)
    //   - ErrorResponse (error case: 404 Not Found)
    // Without <?>, Java would require a single consistent return type.
    //
    // @PathVariable Long todoId
    // ──────────────────────────
    // Extracts the {todoId} value from the URL path and injects it here.
    // Long (wrapper class) is used instead of long or int:
    //   - Supports a much larger range of numbers (safe for large IDs)
    //   - Using int would cause 400 Bad Request for very large ID values (overflow)
    public ResponseEntity<?> getTodoById(@PathVariable Long todoId) {

        // Loop through all todos to find the matching one.
        for (Todo todo : todoList) {
            // todo.getId() returns Integer; todoId is Long.
            // We CANNOT compare them directly with ==:
            //   Integer == Long would compare object REFERENCES, not values.
            // We use .equals(todoId.intValue()):
            //   .intValue() converts Long → int (primitive)
            //   .equals() compares the actual integer VALUES
            if (todo.getId().equals(todoId.intValue())) {
                logger.info("Found todo with id={}", todoId);
                return ResponseEntity.ok(todo);  // 200 OK + the found todo
            }
        }

        // Not found — return 404 with a meaningful error message.
        // ErrorResponse("Todo not found") → Jackson serialises to:
        //   { "message": "Todo not found" }
        logger.warn("Todo with id={} not found", todoId);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Todo not found"));
    }


    // ══════════════════════════════════════════════════════════════════════════
    // ENDPOINT 4: DELETE A TODO BY ID
    // Route:   DELETE /api/v1/todos/{todoId}
    // Purpose: Permanently remove a specific todo from the list
    //
    // POSTMAN TEST — SUCCESS:
    //   Method: DELETE, URL: http://localhost:8080/api/v1/todos/1
    //   No body needed — the ID in the URL is sufficient
    //   Expected: 204 No Content (empty body — correct for DELETE)
    //   Verify: run GET /todos — todo with id=1 should be gone
    //
    // POSTMAN TEST — NOT FOUND:
    //   Method: DELETE, URL: http://localhost:8080/api/v1/todos/999
    //   Expected: 404 Not Found + { "message": "Todo not found. Cannot delete." }
    // ══════════════════════════════════════════════════════════════════════════

    // @DeleteMapping("/{todoId}") — maps HTTP DELETE requests.
    // DELETE = REMOVE operation.
    @DeleteMapping("/{todoId}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long todoId) {

        // WHY index-based for loop (NOT for-each)?
        // ─────────────────────────────────────────
        // We need to call todoList.remove(i) — which requires the INDEX position.
        // A for-each loop gives us only the OBJECT, not its position.
        // An index-based loop (for int i = 0; i < size; i++) gives us i — the position.
        for (int i = 0; i < todoList.size(); i++) {
            if (todoList.get(i).getId().equals(todoId.intValue())) {
                todoList.remove(i);  // Remove at index i
                logger.info("Deleted todo with id={}", todoId);

                // 204 No Content — the correct HTTP status for a successful DELETE.
                // 204 = "success but there is nothing to return in the body".
                // .build() creates a ResponseEntity with NO body (correct for DELETE).
                return ResponseEntity.noContent().build();
            }
        }

        logger.warn("Cannot delete — todo with id={} not found", todoId);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Todo not found. Cannot delete."));
    }


    // ══════════════════════════════════════════════════════════════════════════
    // ENDPOINT 5: PARTIAL UPDATE A TODO (PATCH)
    // Route:   PATCH /api/v1/todos/{todoId}
    // Purpose: Update ONLY the fields sent in the request body. Untouched
    //          fields remain unchanged.
    //
    // PATCH vs PUT:
    //   PUT   → Replace the ENTIRE resource. Must send ALL fields.
    //           Omitted fields get wiped (set to null/0). ← destructive
    //
    //   PATCH → Partial update. Send ONLY the fields you want to change.
    //           Other fields remain exactly as they were. ← safe
    //
    // Example:
    //   Current todo: { id:1, title:"Buy milk", completed:false, userId:1 }
    //   PATCH body:   { "completed": true }
    //   Result:       { id:1, title:"Buy milk", completed:true, userId:1 }
    //   ← Only `completed` changed. Everything else untouched. ✅
    //
    // POSTMAN TEST — UPDATE completed:
    //   Method: PATCH, URL: http://localhost:8080/api/v1/todos/1
    //   Body: raw → JSON: { "completed": true }
    //   Expected: 200 OK + todo with completed=true (title/userId unchanged)
    //
    // POSTMAN TEST — UPDATE title AND completed:
    //   Body: { "title": "New title", "completed": true }
    //   Expected: 200 OK + both fields updated
    //
    // POSTMAN TEST — NOT FOUND:
    //   URL: http://localhost:8080/api/v1/todos/999
    //   Expected: 404 Not Found + { "message": "Todo not found. Cannot update." }
    // ══════════════════════════════════════════════════════════════════════════

    // @PatchMapping("/{todoId}") — maps HTTP PATCH requests.
    @PatchMapping("/{todoId}")
    public ResponseEntity<?> updateTodo(
            @PathVariable Long todoId,
            @RequestBody Todo updatedFields) {
        // updatedFields = a Todo object built from the partial JSON request body.
        // Fields NOT in the JSON = null (safe because we use wrapper types).
        // We only update the non-null ones — that's what makes it "partial".

        for (Todo existingTodo : todoList) {
            if (existingTodo.getId().equals(todoId.intValue())) {

                // Update title ONLY if the client actually sent it.
                // If title is null → client omitted it → keep the existing value.
                if (updatedFields.getTitle() != null) {
                    existingTodo.setTitle(updatedFields.getTitle());
                }

                // Update completed ONLY if the client sent it.
                // WHY Boolean (wrapper) is critical here:
                //   Before fix (boolean primitive): Jackson couldn't receive null
                //     → caused 400 Bad Request when "completed" was omitted.
                //   After fix (Boolean wrapper): null is valid → we can null-check.
                //   The fix: changed field types to Integer/Boolean in Todo.java
                //   and added the no-arg constructor for Jackson deserialisation.
                if (updatedFields.isCompleted() != null) {
                    existingTodo.setCompleted(updatedFields.isCompleted());
                }

                // Update userId ONLY if the client sent it (non-null).
                if (updatedFields.getUserId() != null) {
                    existingTodo.setUserId(updatedFields.getUserId());
                }

                logger.info("Updated todo id={}: {}", todoId, existingTodo);
                // Return the fully updated todo with 200 OK.
                return ResponseEntity.ok(existingTodo);
            }
        }

        logger.warn("Cannot update — todo with id={} not found", todoId);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Todo not found. Cannot update."));
    }
}