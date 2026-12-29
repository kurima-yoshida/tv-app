package com.example.tvapp;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface EPGStationApiService {

    @GET("api/channels")
    Call<List<Channel>> getChannels();

    @GET("api/schedules/broadcasting")
    Call<List<Schedule>> getBroadcastingSchedules(@Query("isHalfWidth") boolean isHalfWidth);
}
