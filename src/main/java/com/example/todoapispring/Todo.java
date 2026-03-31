package com.example.todoapispring;

// ============================================================================
// PURPOSE: POJO (Plain Old Java Object) — the DATA MODEL for a single Todo item.
//          Defines the shape of data coming IN (JSON request body)
//          and going OUT (JSON response body).
//
// HOW SPRING BOOT USES THIS CLASS:
// ──────────────────────────────────
// Spring Boot uses Jackson (a built-in JSON library) to convert
// between JSON and Java objects automatically in TWO directions:
//
//   DESERIALISATION (JSON → Todo object, incoming request):
//     Client sends:   { "id": 1, "title": "Buy milk", "completed": false, "userId": 1 }
//     Jackson calls:  new Todo()  then  setId(1), setTitle("Buy milk"), ...
//     Result:         A populated Todo Java object
//
//   SERIALISATION (Todo object → JSON, outgoing response):
//     Jackson calls:  getId(), getTitle(), isCompleted(), getUserId()
//     Result:         { "id": 1, "completed": false, "title": "Buy milk", "userId": 1 }
//
// You write zero JSON conversion code — it's completely automatic.
//
// WHY Integer/Boolean (WRAPPER CLASSES) instead of int/boolean (PRIMITIVES)?
// ─────────────────────────────────────────────────────────────────────────────
// Primitive types (int, boolean) CANNOT hold null.
// Wrapper classes (Integer, Boolean) CAN hold null.
//
// This is CRITICAL for the PATCH endpoint (partial update).
// When a client sends only: { "completed": true }
// Jackson tries to build a full Todo from this partial JSON.
// Fields NOT sent (id, title, userId) → Jackson sets them to null.
//
//   Primitives:  int id = null  → CRASH → 400 Bad Request
//   Wrappers:    Integer id = null → OK  → we null-check before updating
//
// The no-arg constructor below is also required for this reason.
// ============================================================================
public class Todo {

    // ── Fields ────────────────────────────────────────────────────────────────
    // 'private' = encapsulation. Direct access from outside is blocked.
    //   todo.id = 5;       ← BLOCKED (compile error)
    //   todo.setId(5);     ← ALLOWED (via setter)
    //   todo.getId();      ← ALLOWED (via getter)
    //
    // Integer/Boolean — wrapper classes (CAN be null):
    private Integer id;        // Unique ID of this todo item
    private Boolean completed; // true = task done, false = not done, null = not sent in PATCH
    private String title;      // Task description (String is already a class — always nullable)
    private Integer userId;    // ID of the user who owns this todo


    // ── Constructors ──────────────────────────────────────────────────────────

    // CONSTRUCTOR 1 — No-arg constructor (REQUIRED BY JACKSON)
    // ────────────────────────────────────────────────────────────
    // Jackson deserialises JSON in TWO steps:
    //   Step 1: Create an EMPTY object → new Todo()  ← uses this constructor
    //   Step 2: Fill fields via setters → setId(1), setTitle("..."), etc.
    //
    // WITHOUT this constructor:
    //   Jackson only sees the all-args constructor (which requires all 4 values).
    //   For partial JSON like { "completed": true }, it can't create the object.
    //   Result → 400 Bad Request with error: "Cannot map null into type int"
    //   (This was the bug we debugged and fixed in our project!)
    //
    // WITH this constructor:
    //   Jackson creates new Todo() with all fields = null.
    //   Then calls only the setters for fields that WERE sent in the JSON.
    //   Fields not in the JSON remain null — safe to null-check in PATCH.
    public Todo() {}  // Intentionally empty — Jackson fills fields via setters

    // CONSTRUCTOR 2 — All-args constructor
    // ──────────────────────────────────────
    // Used when WE manually create Todo objects with all values known upfront.
    // Example: in TodoController's constructor, seeding the initial todo list.
    //
    // `this.id` → refers to the FIELD declared above
    // `id`      → refers to the PARAMETER being passed in
    // `this.` distinguishes them when names are identical.
    public Todo(Integer id, Boolean completed, String title, Integer userId) {
        this.id = id;
        this.completed = completed;
        this.title = title;
        this.userId = userId;
    }


    // ── Getters ───────────────────────────────────────────────────────────────
    // Allow READING the private fields from outside this class.
    //
    // CRITICAL FOR JACKSON (serialisation — Todo → JSON):
    // Jackson reads these getters to build the JSON response.
    // If a getter is missing for a field, that field WON'T appear in the JSON.
    //
    // Naming convention: get + FieldName (capitalised first letter)
    // Exception for boolean: 'is' prefix instead of 'get' is Java convention.
    //   isCompleted() is correct for Boolean fields (Jackson recognises both).
    public Integer getId()       { return id; }
    public Boolean isCompleted() { return completed; }  // 'is' prefix for Boolean
    public String getTitle()     { return title; }
    public Integer getUserId()   { return userId; }


    // ── Setters ───────────────────────────────────────────────────────────────
    // Allow MODIFYING the private fields from outside this class.
    //
    // Used by Jackson during DESERIALISATION (JSON → Todo object).
    // Jackson calls these after creating new Todo() to populate each field.
    //
    // Also used in the PATCH endpoint to update only specific fields:
    //   if (updatedFields.getTitle() != null) {
    //       existingTodo.setTitle(updatedFields.getTitle());
    //   }
    public void setId(Integer id)           { this.id = id; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    public void setTitle(String title)      { this.title = title; }
    public void setUserId(Integer userId)   { this.userId = userId; }


    // ── toString() ────────────────────────────────────────────────────────────
    // @Override replaces Java's default toString() from the Object class.
    //
    // Default: com.example.todoapispring.Todo@1b6d3586  ← useless for debugging
    // Ours:    Todo{id=1, completed=false, title='Buy milk', userId=1}  ← readable
    //
    // Used when: System.out.println(todo) or logger.debug("{}", todo)
    // @Override: Retention = SOURCE → disappears after compilation.
    @Override
    public String toString() {
        return "Todo{" +
               "id=" + id +
               ", completed=" + completed +
               ", title='" + title + '\'' +
               ", userId=" + userId +
               '}';
    }
}