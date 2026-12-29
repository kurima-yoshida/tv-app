package com.example.tvapp;

import com.google.gson.annotations.SerializedName;

public class Schedule {
    @SerializedName("channel")
    private ScheduleChannel channel;

    @SerializedName("programs")
    private java.util.List<ScheduleProgram> programs;

    public ScheduleChannel getChannel() {
        return channel;
    }

    public java.util.List<ScheduleProgram> getPrograms() {
        return programs;
    }
}
