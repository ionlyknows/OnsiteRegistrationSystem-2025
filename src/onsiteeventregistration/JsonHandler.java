package onsiteeventregistration;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 * JsonHandler — utility class for all JSON-based persistence in the application.
 *
 * Responsibilities:
 *   - Saving and loading Event objects to/from "data/events.json".
 *   - Saving and loading Attendee objects to/from per-event JSON files
 *     stored in the "data/" directory.
 *   - Creating and deleting attendee files when events are added or removed.
 *   - Loading attendees from arbitrary file paths (used by the backup/restore feature).
 *
 * All file I/O is done through the org.json.simple library (JSONArray / JSONObject).
 * The "data/" directory is auto-created on first write via ensureDataDir().
 */
public class JsonHandler {

    /** Root directory where all application data files are stored. */
    private static final String DATA_DIR    = "data/";

    /** File name of the global events registry inside DATA_DIR. */
    private static final String EVENTS_FILE = "events.json";

    // ═══════════════════════════════════════════════════════════════════════════
    //  EVENT PERSISTENCE
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Serializes the given list of Event objects and writes them to
     * "data/events.json", overwriting any previously saved data.
     *
     * Each event is stored as a JSON object with keys:
     *   "eventName", "eventPurpose", "dateCreated", "maxAttendees"
     *
     * @param events the full list of events to persist
     */
    @SuppressWarnings("unchecked")
    public static void saveEvents(ArrayList<Event> events) {
        ensureDataDir();
        JSONArray eventArray = new JSONArray();
        for (Event e : events) {
            JSONObject obj = new JSONObject();
            obj.put("eventName",     e.getEventName());
            obj.put("eventPurpose",  e.getEventPurpose());
            obj.put("dateCreated",   e.getDateCreated());
            obj.put("maxAttendees",  (long) e.getMaxAttendees()); // stored as long for JSON compatibility
            eventArray.add(obj);
        }
        try (FileWriter myfile = new FileWriter(DATA_DIR + EVENTS_FILE)) {
            myfile.write(eventArray.toJSONString());
            myfile.flush();
        } catch (IOException e) { e.printStackTrace(); }
    }

    /**
     * Reads "data/events.json" and deserializes its contents into a list of
     * Event objects. Returns an empty list if the file does not exist.
     *
     * "maxAttendees" defaults to 0 (unlimited) if the key is absent, which
     * preserves backward compatibility with older event files that predate
     * the capacity feature.
     *
     * @return list of all saved events, or an empty list on missing/corrupt file
     */
    public static ArrayList<Event> loadEvents() {
        ArrayList<Event> list = new ArrayList<>();
        File file = new File(DATA_DIR + EVENTS_FILE);
        if (!file.exists()) return list; // nothing to load yet
        JSONParser jsonparser = new JSONParser();
        try (FileReader reader = new FileReader(file)) {
            JSONArray arr = (JSONArray) jsonparser.parse(reader);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                String name    = (String) obj.get("eventName");
                String purpose = (String) obj.get("eventPurpose");
                String date    = (String) obj.get("dateCreated");
                // Use 0 as fallback so old files without this key stay "unlimited"
                long   max     = obj.containsKey("maxAttendees") ? (long) obj.get("maxAttendees") : 0L;
                list.add(new Event(name, purpose, date, (int) max));
            }
        } catch (IOException | ParseException e) { e.printStackTrace(); }
        return list;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ATTENDEE PERSISTENCE
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Serializes the given list of Attendee objects and writes them to
     * "data/{fileName}", overwriting any previously saved data for that event.
     *
     * Each attendee is stored as a JSON object with keys:
     *   "ticketNumber", "fullName", "collegeCourse",
     *   "registrationDate", "registrationTime", "status"
     *
     * @param attendees the full attendee list for a specific event
     * @param fileName  the target file name (e.g. "attendees_TechSummit.json")
     */
    @SuppressWarnings("unchecked")
    public static void saveAttendees(ArrayList<Attendee> attendees, String fileName) {
        ensureDataDir();
        JSONArray arr = new JSONArray();
        for (Attendee a : attendees) {
            JSONObject obj = new JSONObject();
            obj.put("ticketNumber",      (long) a.getTicketNumber()); // cast to long for JSON compatibility
            obj.put("fullName",           a.getFullName());
            obj.put("collegeCourse",      a.getCollegeCourse());
            obj.put("registrationDate",   a.getRegistrationDate());
            obj.put("registrationTime",   a.getRegistrationTime());
            obj.put("status",             a.getStatus());
            arr.add(obj);
        }
        try (FileWriter myfile = new FileWriter(DATA_DIR + fileName)) {
            myfile.write(arr.toJSONString());
            myfile.flush();
        } catch (IOException e) { e.printStackTrace(); }
    }

    /**
     * Reads "data/{fileName}" and deserializes its contents into a list of
     * Attendee objects. Returns an empty list if the file does not exist.
     *
     * @param fileName the source file name relative to DATA_DIR
     * @return list of attendees stored in that file, or an empty list if absent
     */
    public static ArrayList<Attendee> loadAttendees(String fileName) {
        ArrayList<Attendee> list = new ArrayList<>();
        File file = new File(DATA_DIR + fileName);
        if (!file.exists()) return list; // event may have no attendees yet
        JSONParser jsonparser = new JSONParser();
        try (FileReader reader = new FileReader(file)) {
            JSONArray arr = (JSONArray) jsonparser.parse(reader);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                long   ticket = (long)   obj.get("ticketNumber");
                String name   = (String) obj.get("fullName");
                String course = (String) obj.get("collegeCourse");
                String date   = (String) obj.get("registrationDate");
                String time   = (String) obj.get("registrationTime");
                String status = (String) obj.get("status");
                list.add(new Attendee((int) ticket, name, course, date, time, status));
            }
        } catch (IOException | ParseException e) { e.printStackTrace(); }
        return list;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FILE LIFECYCLE HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Creates an empty attendee JSON file at "data/{fileName}" if it does not
     * already exist. Called when a new Event is created so that subsequent
     * loadAttendees() calls always find a valid (empty) file.
     *
     * @param fileName the attendee file name to initialise
     */
    @SuppressWarnings("unchecked")
    public static void createAttendeeFile(String fileName) {
        ensureDataDir();
        File file = new File(DATA_DIR + fileName);
        if (!file.exists()) {
            try (FileWriter myfile = new FileWriter(file)) {
                myfile.write(new JSONArray().toJSONString()); // write "[]" as the initial content
                myfile.flush();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    /**
     * Deletes the attendee file at "data/{fileName}" from disk.
     * Called when an Event is permanently removed from the system.
     * Does nothing if the file does not exist.
     *
     * @param fileName the attendee file name to delete
     */
    public static void deleteAttendeeFile(String fileName) {
        File file = new File(DATA_DIR + fileName);
        if (file.exists()) file.delete();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BACKUP / RESTORE SUPPORT
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Loads attendees from an arbitrary absolute or relative file path.
     * Used by the backup/restore feature, which stores snapshot files outside
     * the normal "data/" directory (under "data/backups/...").
     *
     * Functionally identical to loadAttendees(), but accepts a full path
     * instead of a file name relative to DATA_DIR.
     *
     * @param filePath full path to the attendees JSON snapshot file
     * @return list of attendees in the snapshot, or an empty list if the file
     *         is absent or cannot be parsed
     */
    public static java.util.ArrayList<Attendee> loadAttendeesFromPath(String filePath) {
        java.util.ArrayList<Attendee> list = new java.util.ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return list;
        JSONParser jsonparser = new JSONParser();
        try (FileReader reader = new FileReader(file)) {
            JSONArray arr = (JSONArray) jsonparser.parse(reader);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                long   ticket = (long)   obj.get("ticketNumber");
                String name   = (String) obj.get("fullName");
                String course = (String) obj.get("collegeCourse");
                String date   = (String) obj.get("registrationDate");
                String time   = (String) obj.get("registrationTime");
                String status = (String) obj.get("status");
                list.add(new Attendee((int) ticket, name, course, date, time, status));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  INTERNAL UTILITIES
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Ensures the "data/" directory exists, creating it (and any missing
     * parent directories) if necessary. Called at the start of every write
     * operation so callers never need to worry about directory setup.
     */
        private static void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
    }
}