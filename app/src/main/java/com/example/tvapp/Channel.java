package com.example.tvapp;

import com.google.gson.annotations.SerializedName;

public class Channel {
    @SerializedName("id")
    private long id;

    @SerializedName("serviceId")
    private int serviceId;

    @SerializedName("networkId")
    private int networkId;

    @SerializedName("name")
    private String name;

    @SerializedName("halfWidthName")
    private String halfWidthName;

    @SerializedName("remoteControlKeyId")
    private Integer remoteControlKeyId;

    @SerializedName("hasLogoData")
    private boolean hasLogoData;

    @SerializedName("channelType")
    private String channelType;

    @SerializedName("channel")
    private String channel;

    @SerializedName("type")
    private Integer type;

    public long getId() {
        return id;
    }

    public String getName() {
        return name != null ? name : halfWidthName;
    }

    public String getChannelType() {
        return channelType;
    }
}
