package onsiteeventregistration;

/**
 * Attendee.java
 * Model class representing a registered attendee.
 */
public class Attendee {

    // ── Fields ────────────────────────────────────────────────────────────────
    private int    ticketNumber;
    private String fullName;
    private String collegeCourse;
    private String registrationDate;
    private String registrationTime;
    private String status;

    // ── Constructors ──────────────────────────────────────────────────────────
    public Attendee() {}


    public Attendee(int ticketNumber, String fullName, String collegeCourse,
                    String registrationDate, String registrationTime, String status) {
        this.ticketNumber     = ticketNumber;
        this.fullName         = fullName;
        this.collegeCourse    = collegeCourse;
        this.registrationDate = registrationDate;
        this.registrationTime = registrationTime;
        this.status           = status;
    }

    // ── Getters — LESSON: Methods with return values ──────────────────────────

    /** Returns the ticket number. Return type: int */
    public int    getTicketNumber()             { return ticketNumber; }

    /** Returns the full name. Return type: String */
    public String getFullName()                 { return fullName; }

    /** Returns the college course code. Return type: String */
    public String getCollegeCourse()            { return collegeCourse; }

    /** Returns the registration date. Return type: String */
    public String getRegistrationDate()         { return registrationDate; }

    /** Returns the registration time. Return type: String */
    public String getRegistrationTime()         { return registrationTime; }

    /** Returns the status. Return type: String */
    public String getStatus()                   { return status; }

    // ── Setters — LESSON: Methods with parameters, void return type ───────────

    /** Sets ticket number. Parameter: int n */
    public void setTicketNumber(int n)          { this.ticketNumber = n; }

    /** Sets full name. Parameter: String s */
    public void setFullName(String s)           { this.fullName = s; }

    /** Sets college course. Parameter: String s */
    public void setCollegeCourse(String s)      { this.collegeCourse = s; }

    /** Sets registration date. Parameter: String s */
    public void setRegistrationDate(String s)   { this.registrationDate = s; }

    /** Sets registration time. Parameter: String s */
    public void setRegistrationTime(String s)   { this.registrationTime = s; }

    /** Sets status. Parameter: String s */
    public void setStatus(String s)             { this.status = s; }

    // ── Business Methods — LESSON: Method Overloading ─────────────────────────

    /**
     * OVERLOAD 1: getStatusLabel() — no parameters.
     * Returns a display label for the current status.
     */
    public String getStatusLabel() {
        return "[" + status + "] Ticket #" + ticketNumber;
    }

    /**
     * OVERLOAD 2: getStatusLabel(boolean showCourse) — one boolean parameter.
     * Returns a longer label that optionally includes the college course.
     * Same method name, different parameter = Method Overloading.
     */
    public String getStatusLabel(boolean showCourse) {
        if (showCourse) {
            return "[" + status + "] " + fullName + " (" + collegeCourse + ")";
        }
        return "[" + status + "] " + fullName;
    }

    /**
     * OVERLOAD 3: getStatusLabel(String prefix, boolean showCourse) — two parameters.
     * Adds a custom prefix string. Same method name, different params.
     */
    public String getStatusLabel(String prefix, boolean showCourse) {
        if (showCourse) {
            return prefix + "[" + status + "] " + fullName + " | " + collegeCourse;
        }
        return prefix + "[" + status + "] " + fullName;
    }

    /**
     * Returns true if this attendee is active (not cancelled).
     */
    public boolean isActive() {
        return !status.equals("Cancelled");
    }

    void setTicketNumber(String t001) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
