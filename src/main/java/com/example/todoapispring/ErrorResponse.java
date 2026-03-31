package com.example.todoapispring;

// ============================================================================
// PURPOSE: A wrapper class to send structured JSON error messages to the client
//          when something goes wrong (e.g. 404 Not Found).
//
// WHY do we need this class?
// ───────────────────────────
// When an error occurs, we could return an EMPTY body:
//   ResponseEntity.notFound().build()  →  HTTP 404, body: (empty)
// But that gives the client NO information about what went wrong.
//
// Instead we return a meaningful JSON:
//   { "message": "Todo not found" }
//
// To produce that JSON, we need a Java class. Spring Boot's Jackson library
// serialises this object → JSON by reading the getter (getMessage()).
//
// Usage in controllers:
//   return ResponseEntity
//            .status(HttpStatus.NOT_FOUND)
//            .body(new ErrorResponse("Todo not found"));
//   → HTTP Status: 404
//   → Body: { "message": "Todo not found" }
//
// WHY a dedicated class instead of Map<String, String>?
//   Map approach (also valid but less clean):
//     Map<String, String> error = new HashMap<>();
//     error.put("message", "Todo not found");
//
//   Dedicated class is preferred because:
//     - Self-documenting: class name tells you its purpose
//     - Easy to extend: add errorCode, timestamp, stackTrace fields later
//     - Standard professional practice in Spring Boot projects
// ============================================================================
public class ErrorResponse {

    // ── Field ────────────────────────────────────────────────────────────────
    // 'private' → cannot be accessed directly from outside this class.
    // External code must use getMessage() to read and setMessage() to write.
    private String message;  // The human-readable error description


    // ── Constructor ──────────────────────────────────────────────────────────
    // Called when creating an error response. We always know the message
    // at the point of creation, so we pass it in the constructor.
    public ErrorResponse(String message) {
        this.message = message;
    }


    // ── Getter ───────────────────────────────────────────────────────────────
    // CRITICAL FOR JACKSON (Spring Boot's JSON serialisation library):
    // Jackson reads this getter when converting ErrorResponse → JSON.
    // It calls getMessage(), gets the value, and maps it to the key "message".
    //
    // How Jackson derives the JSON key name from a getter:
    //   getMessage() → strips "get" → lowercases first letter → "message"
    //
    // Without this getter → Jackson can't read the private field → JSON is: {}
    // With this getter    → Jackson produces: { "message": "Todo not found" }
    public String getMessage() {
        return message;
    }


    // ── Setter ───────────────────────────────────────────────────────────────
    // Allows changing the message after construction.
    // Jackson also uses setters during DESERIALISATION (JSON → Java object)
    // to populate each field. Good practice to include for completeness.
    public void setMessage(String message) {
        this.message = message;
    }
}