package onsiteeventregistration;

import java.util.ArrayList;
import java.util.List;

/**
 * AttendeeValidationService
 *
 * Single source of truth for all attendee-capacity and integrity rules.
 * Every mutation that adds or re-activates an attendee MUST pass through one
 * of the {@code validate*()} methods before the change is committed.
 *
 * <h3>Design rationale</h3>
 * Previously, capacity checks were scattered as private helpers inside
 * {@code EventDashboardFrame}. That arrangement had two critical flaws:
 *
 * <ol>
 *   <li><b>Inconsistent application</b> – {@code undoCancellation()} never
 *       called {@code isCapacityFull()}, so restoring a cancelled attendee
 *       could silently push the event over its limit.</li>
 *   <li><b>Zero-max bypass</b> – when {@code Event.getMaxAttendees()} returned
 *       0 (unset), {@code isCapacityFull()} always returned {@code false},
 *       meaning the 10-attendee system ceiling was never enforced.</li>
 * </ol>
 *
 * This service fixes both problems:
 * <ul>
 *   <li>{@link #SYSTEM_MAX_ATTENDEES} is the hard ceiling applied whenever an
 *       event has no explicit limit (i.e. {@code maxAttendees == 0}).</li>
 *   <li>All mutation paths in {@code EventDashboardFrame} – walk-in
 *       registration, undo-cancellation, and restore-from-backup – delegate
 *       here, guaranteeing uniform enforcement.</li>
 * </ul>
 *
 * <h3>Approach: Reject-with-report (not silent truncation)</h3>
 * When backup data contains more attendees than a target event can hold, this
 * service rejects the excess and returns a detailed {@link RestoreResult} that
 * lists every blocked attendee.  The caller shows the user a clear warning
 * before committing anything to disk.  Silent truncation is explicitly avoided
 * because it constitutes data loss without consent.
 */
public final class Attendeevalidationservice {

    // ── System ceiling ──────────────────────────────────────────────────────────

    /**
     * Hard upper bound applied to every event that has no explicit capacity set.
     * Change this constant to update the system-wide limit in one place.
     */
    public static final int SYSTEM_MAX_ATTENDEES = 10;

    // Private constructor – static utility class, not instantiable.
    private Attendeevalidationservice() {}

    // ═══════════════════════════════════════════════════════════════════════════
    //  RESULT TYPES
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Immutable result of a single-attendee validation check.
     */
    public static final class ValidationResult {
        private final boolean valid;
        private final String  errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid        = valid;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult ok()           { return new ValidationResult(true,  null); }
        public static ValidationResult fail(String m) { return new ValidationResult(false, m);    }

        public boolean isValid()          { return valid;        }
        public String  getErrorMessage()  { return errorMessage; }
    }

    /**
     * Immutable result of a batch restore operation.
     *
     * <p>Contains:
     * <ul>
     *   <li>The accepted attendee list (ready to persist).</li>
     *   <li>The list of attendees blocked by capacity.</li>
     *   <li>The list of attendee names skipped as duplicates.</li>
     * </ul>
     */
    public static final class RestoreResult {
        private final List<Attendee> accepted;
        private final List<Attendee> capacityBlocked;
        private final List<String>   duplicateNames;

        RestoreResult(List<Attendee> accepted,
                      List<Attendee> capacityBlocked,
                      List<String>   duplicateNames) {
            this.accepted        = accepted;
            this.capacityBlocked = capacityBlocked;
            this.duplicateNames  = duplicateNames;
        }

        /** Attendees that were accepted and should be persisted. */
        public List<Attendee> getAccepted()        { return accepted;        }
        /** Attendees that could not be added due to capacity being full. */
        public List<Attendee> getCapacityBlocked() { return capacityBlocked; }
        /** Names that were skipped because they already exist in the target list. */
        public List<String>   getDuplicateNames()  { return duplicateNames;  }

        public boolean hasCapacityViolations() { return !capacityBlocked.isEmpty(); }
        public boolean hasDuplicates()         { return !duplicateNames.isEmpty();  }
        public int     acceptedCount()         { return accepted.size();            }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CORE HELPERS  (package-visible so tests can reach them directly)
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Returns the effective maximum for an event.
     * If the event carries its own positive limit, that value wins.
     * Otherwise the system ceiling {@link #SYSTEM_MAX_ATTENDEES} is used.
     *
     * <p>This eliminates the old "max == 0 means unlimited" loophole.
     *
     * @param event the target event
     * @return a positive integer representing the hard capacity ceiling
     */
    public static int effectiveMax(Event event) {
        int declared = event.getMaxAttendees();
        return (declared > 0) ? declared : SYSTEM_MAX_ATTENDEES;
    }

    /**
     * Counts attendees whose status is NOT {@code "Cancelled"}.
     * Cancelled attendees do not occupy a capacity slot.
     *
     * @param list the list to measure
     * @return number of active (non-cancelled) attendees
     */
    public static int activeCount(List<Attendee> list) {
        int n = 0;
        for (Attendee a : list)
            if (!"Cancelled".equals(a.getStatus())) n++;
        return n;
    }

    /**
     * Returns {@code true} when the list has reached or exceeded {@code max}.
     *
     * @param list the current attendee list
     * @param max  the effective capacity ceiling (must be &gt; 0)
     */
    public static boolean isCapacityFull(List<Attendee> list, int max) {
        return max > 0 && activeCount(list) >= max;
    }

    /**
     * Returns the number of additional active attendees that may still be added.
     *
     * @param list the current attendee list
     * @param max  the effective capacity ceiling (must be &gt; 0)
     * @return remaining slots, or {@link Integer#MAX_VALUE} when {@code max ≤ 0}
     */
    public static int getRemainingSlots(List<Attendee> list, int max) {
        if (max <= 0) return Integer.MAX_VALUE;
        return Math.max(0, max - activeCount(list));
    }

    /**
     * Case-insensitive duplicate check against an existing attendee list.
     *
     * @param name the candidate name
     * @param list the list to search
     * @return {@code true} if a matching name is found
     */
    public static boolean isDuplicate(String name, List<Attendee> list) {
        if (name == null || name.trim().isEmpty()) return false;
        String normalised = name.trim().toLowerCase();
        for (Attendee a : list)
            if (a.getFullName() != null
                    && a.getFullName().trim().toLowerCase().equals(normalised))
                return true;
        return false;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SINGLE-ATTENDEE VALIDATORS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Validates a walk-in registration attempt.
     *
     * <p>Checks, in order:
     * <ol>
     *   <li>Name is non-blank.</li>
     *   <li>Event is not at capacity (using {@link #effectiveMax}).</li>
     *   <li>Name is not already registered.</li>
     * </ol>
     *
     * @param name        the proposed attendee name
     * @param currentList the live attendee list
     * @param event       the target event (used to resolve effective max)
     * @return {@link ValidationResult#ok()} or a {@link ValidationResult#fail} with message
     */
    public static ValidationResult validateRegistration(
            String name, List<Attendee> currentList, Event event) {

        int max = effectiveMax(event);

        if (name == null || name.trim().isEmpty())
            return ValidationResult.fail("Attendee name cannot be empty.");

        if (isCapacityFull(currentList, max))
            return ValidationResult.fail(
                    "Cannot register. Event is already at full capacity (" + max + " attendees).");

        if (isDuplicate(name, currentList))
            return ValidationResult.fail(
                    "<html>Duplicate attendee detected.<br>"
                    + "<b>" + name.trim() + "</b> is already registered for this event.</html>");

        return ValidationResult.ok();
    }

    /**
     * Validates restoring a single cancelled attendee back to Registered status.
     *
     * <p>This is the guard that was entirely missing before, allowing
     * {@code undoCancellation()} to silently exceed capacity.
     *
     * <p>Checks, in order:
     * <ol>
     *   <li>Attendee is actually Cancelled (not already active).</li>
     *   <li>Event has a free slot available after re-activation (capacity check
     *       uses the <em>current</em> list which still contains the attendee with
     *       "Cancelled" status, so its slot is free and restoring will consume it).</li>
     * </ol>
     *
     * @param attendee    the attendee to reactivate
     * @param currentList the live attendee list (must include {@code attendee})
     * @param event       the target event
     * @return {@link ValidationResult#ok()} or a descriptive {@link ValidationResult#fail}
     */
    public static ValidationResult validateUndoCancellation(
            Attendee attendee, List<Attendee> currentList, Event event) {

        if (!"Cancelled".equals(attendee.getStatus()))
            return ValidationResult.fail(
                    "<html><b>" + attendee.getFullName() + "</b> is not currently Cancelled.</html>");

        int max = effectiveMax(event);

        // NOTE: the attendee is already in currentList with status "Cancelled", so
        // activeCount(currentList) does NOT include them yet.  Restoring will add 1
        // to activeCount, so we check >= max (same as isCapacityFull).
        if (isCapacityFull(currentList, max))
            return ValidationResult.fail(
                    "<html>Cannot restore <b>" + attendee.getFullName()
                    + "</b>.<br>The event is already at full capacity ("
                    + max + " attendees).</html>");

        return ValidationResult.ok();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BATCH RESTORE VALIDATOR
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Validates and partitions a list of attendee candidates for a REPLACE restore.
     *
     * <p>The target list starts empty. Candidates are evaluated in the order they
     * arrive. For each candidate:
     * <ol>
     *   <li>Blank/null names are silently skipped.</li>
     *   <li>If the list-being-built is full, the candidate goes into
     *       {@code capacityBlocked}.</li>
     *   <li>If the name duplicates an already-accepted attendee, it goes into
     *       {@code duplicateNames}.</li>
     *   <li>Otherwise it is accepted and appended to the result list.</li>
     * </ol>
     *
     * @param candidates list of attendees from the backup snapshot
     * @param event      the target event (resolves effective max)
     * @return a {@link RestoreResult} with accepted, blocked, and duplicate partitions
     */
    public static RestoreResult validateReplace(
            List<Attendee> candidates, Event event) {

        int             max             = effectiveMax(event);
        List<Attendee>  accepted        = new ArrayList<>();
        List<Attendee>  capacityBlocked = new ArrayList<>();
        List<String>    duplicateNames  = new ArrayList<>();

        for (Attendee orig : candidates) {
            String name = orig.getFullName();
            if (name == null || name.trim().isEmpty()) continue;

            if (isCapacityFull(accepted, max)) {
                capacityBlocked.add(orig);
                continue;
            }
            if (isDuplicate(name, accepted)) {
                duplicateNames.add(name.trim());
                continue;
            }

            accepted.add(new Attendee(
                    orig.getTicketNumber(),
                    orig.getFullName(),
                    orig.getCollegeCourse(),
                    orig.getRegistrationDate(),
                    orig.getRegistrationTime(),
                    orig.getStatus()));
        }

        return new RestoreResult(accepted, capacityBlocked, duplicateNames);
    }

    /**
     * Validates and partitions a list of attendee candidates for a MERGE restore.
     *
     * <p>The base list is the current (live) target attendee list.
     * New candidates are appended in order; capacity is re-checked after each
     * successful insertion so the growing list is always measured against the limit.
     *
     * @param existingList     the live attendee list already saved on disk
     * @param candidates       attendees from the backup snapshot to merge in
     * @param event            the target event (resolves effective max)
     * @param startTicketAfter the highest existing ticket number; new tickets are
     *                         assigned sequentially from this value + 1
     * @return a {@link RestoreResult}; {@code getAccepted()} is the full merged list
     *         (existing + newly accepted), ready to persist as-is
     */
    public static RestoreResult validateMerge(
            List<Attendee> existingList,
            List<Attendee> candidates,
            Event          event,
            int            startTicketAfter) {

        int             max             = effectiveMax(event);
        List<Attendee>  merged          = new ArrayList<>(existingList);
        List<Attendee>  capacityBlocked = new ArrayList<>();
        List<String>    duplicateNames  = new ArrayList<>();
        int             nextTicket      = startTicketAfter;

        for (Attendee orig : candidates) {
            String name = orig.getFullName();
            if (name == null || name.trim().isEmpty()) continue;

            if (isCapacityFull(merged, max)) {
                capacityBlocked.add(orig);
                continue;
            }
            if (isDuplicate(name, merged)) {
                duplicateNames.add(name.trim());
                continue;
            }

            nextTicket++;
            merged.add(new Attendee(
                    nextTicket,
                    orig.getFullName(),
                    orig.getCollegeCourse(),
                    orig.getRegistrationDate(),
                    orig.getRegistrationTime(),
                    orig.getStatus()));
        }

        return new RestoreResult(merged, capacityBlocked, duplicateNames);
    }
}