package onsiteeventregistration;

/**
 * Event.java — Model class representing a created event.
 * UPDATED: added maxAttendees field.
 */
public class Event {

    private String eventName;
    private String eventPurpose;
    private String dateCreated;
    private int    maxAttendees; // 0 = unlimited

    public Event() {}

    public Event(String eventName, String eventPurpose, String dateCreated) {
        this.eventName    = eventName;
        this.eventPurpose = eventPurpose;
        this.dateCreated  = dateCreated;
        this.maxAttendees = 0;
    }

    public Event(String eventName, String eventPurpose, String dateCreated, int maxAttendees) {
        this.eventName    = eventName;
        this.eventPurpose = eventPurpose;
        this.dateCreated  = dateCreated;
        this.maxAttendees = maxAttendees;
    }

    public String getEventName()            { return eventName; }
    public String getEventPurpose()         { return eventPurpose; }
    public String getDateCreated()          { return dateCreated; }
    public int    getMaxAttendees()         { return maxAttendees; }

    public void setEventName(String s)      { this.eventName = s; }
    public void setEventPurpose(String s)   { this.eventPurpose = s; }
    public void setDateCreated(String s)    { this.dateCreated = s; }
    public void setMaxAttendees(int n)      { this.maxAttendees = n; }

    public String getAttendeesFileName() {
        return eventName.replaceAll("[^a-zA-Z0-9_]", "_") + "_attendees.json";
    }

    public String getSummary() {
        return eventName + " (Created: " + dateCreated + ")";
    }

    public String getSummary(boolean includePurpose) {
        if (includePurpose) {
            return eventName + " — " + eventPurpose + " (Created: " + dateCreated + ")";
        }
        return getSummary();
    }
}
