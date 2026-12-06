package com.eventmgmt.dto;

import com.eventmgmt.model.Event;
import java.util.List;

/**
 * Aggregate statistics response DTO for GET /api/dashboard.
 */
public class DashboardResponse {

    private long totalEvents;
    private long totalStudents;
    private long totalRegistrations;
    private List<Event> recentEvents;

    public DashboardResponse(
            long totalEvents,
            long totalStudents,
            long totalRegistrations,
            List<Event> recentEvents) {
        this.totalEvents = totalEvents;
        this.totalStudents = totalStudents;
        this.totalRegistrations = totalRegistrations;
        this.recentEvents = recentEvents;
    }

    public long getTotalEvents() { return totalEvents; }
    public long getTotalStudents() { return totalStudents; }
    public long getTotalRegistrations() { return totalRegistrations; }
    public List<Event> getRecentEvents() { return recentEvents; }
}
