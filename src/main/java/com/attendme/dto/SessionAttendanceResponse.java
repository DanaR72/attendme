package com.attendme.dto;

import java.util.List;

public record SessionAttendanceResponse(SessionResponse session, int enrolled, long present, long late,
                                        long absent, List<AttendanceRow> students) {
}
