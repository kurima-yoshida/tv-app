package com.example.tvapp;

import com.google.gson.annotations.SerializedName;

public class ScheduleProgram {
    @SerializedName("id")
    private long id;

    @SerializedName("channelId")
    private long channelId;

    @SerializedName("startAt")
    private long startAt;

    @SerializedName("endAt")
    private long endAt;

    @SerializedName("isFree")
    private boolean isFree;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("extended")
    private String extended;

    public long getId() {
        return id;
    }

    public long getChannelId() {
        return channelId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
