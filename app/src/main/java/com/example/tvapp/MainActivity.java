package com.example.tvapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_RETRY_COUNT = 3;
    private static final long RETRY_DELAY_MS = 1000;

    private RecyclerView channelList;
    private ProgressBar progressBar;
    private View errorView;
    private Button retryButton;
    private ChannelAdapter adapter;
    private List<Channel> channels = new ArrayList<>();
    private Map<Long, String> programNames = new HashMap<>();
    private int retryCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        channelList = findViewById(R.id.channel_list);
        progressBar = findViewById(R.id.progress_bar);
        errorView = findViewById(R.id.error_view);
        retryButton = findViewById(R.id.retry_button);

        adapter = new ChannelAdapter();
        adapter.setOnChannelClickListener((channel, position) -> openPlayer(position));

        channelList.setLayoutManager(new LinearLayoutManager(this));
        channelList.setAdapter(adapter);
        channelList.setHasFixedSize(true);

        retryButton.setOnClickListener(v -> {
            retryCount = 0;
            loadChannels();
        });

        loadChannels();
    }

    private void loadChannels() {
        loadChannels(0);
    }

    private void loadChannels(int attempt) {
        retryCount = attempt;
        showLoading();
        EPGStationApiService service = RetrofitClient.getService(this);
        service.getChannels().enqueue(new Callback<List<Channel>>() {
            @Override
            public void onResponse(@NonNull Call<List<Channel>> call, @NonNull Response<List<Channel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    retryCount = 0;
                    channels = response.body();
                    loadBroadcastingPrograms();
                } else {
                    onLoadFailed();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Channel>> call, @NonNull Throwable t) {
                onLoadFailed();
            }
        });
    }

    private void onLoadFailed() {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            channelList.postDelayed(() -> loadChannels(retryCount), RETRY_DELAY_MS);
        } else {
            retryCount = 0;
            showError();
        }
    }

    private void loadBroadcastingPrograms() {
        EPGStationApiService service = RetrofitClient.getService(this);
        service.getBroadcastingSchedules(true).enqueue(new Callback<List<Schedule>>() {
            @Override
            public void onResponse(@NonNull Call<List<Schedule>> call, @NonNull Response<List<Schedule>> response) {
                Map<Long, String> programNames = new HashMap<>();
                List<Channel> filteredChannels = new ArrayList<>();
                if (response.isSuccessful() && response.body() != null) {
                    for (Schedule schedule : response.body()) {
                        if (schedule.getChannel() != null && schedule.getPrograms() != null && !schedule.getPrograms().isEmpty()) {
                            long channelId = schedule.getChannel().getId();
                            String name = schedule.getPrograms().get(0).getName();
                            if (name != null) {
                                programNames.put(channelId, name);
                            }
                            for (Channel ch : channels) {
                                if (ch.getId() == channelId) {
                                    filteredChannels.add(ch);
                                    break;
                                }
                            }
                        }
                    }
                }
                channels = filteredChannels;
                MainActivity.this.programNames = programNames;
                adapter.setChannels(channels);
                adapter.setProgramNames(programNames);
                showList();
                if (!channels.isEmpty() && channelList.getLayoutManager() != null) {
                    channelList.post(() -> {
                        View first = channelList.getLayoutManager().findViewByPosition(0);
                        if (first != null) {
                            first.requestFocus();
                        }
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Schedule>> call, @NonNull Throwable t) {
                programNames = new HashMap<>();
                adapter.setChannels(channels);
                adapter.setProgramNames(programNames);
                showList();
            }
        });
    }

    private void openPlayer(int position) {
        if (position < 0 || position >= channels.size()) {
            return;
        }
        long[] channelIds = new long[channels.size()];
        String[] channelNames = new String[channels.size()];
        String[] programNameArray = new String[channels.size()];
        for (int i = 0; i < channels.size(); i++) {
            Channel ch = channels.get(i);
            channelIds[i] = ch.getId();
            channelNames[i] = ch.getName();
            String name = programNames.get(ch.getId());
            programNameArray[i] = name != null ? name : "";
        }
        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_CHANNEL_IDS, channelIds);
        intent.putExtra(PlayerActivity.EXTRA_CHANNEL_NAMES, channelNames);
        intent.putExtra(PlayerActivity.EXTRA_PROGRAM_NAMES, programNameArray);
        intent.putExtra(PlayerActivity.EXTRA_START_INDEX, position);
        startActivity(intent);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        errorView.setVisibility(View.GONE);
        channelList.setVisibility(View.GONE);
    }

    private void showError() {
        progressBar.setVisibility(View.GONE);
        errorView.setVisibility(View.VISIBLE);
        channelList.setVisibility(View.GONE);
    }

    private void showList() {
        progressBar.setVisibility(View.GONE);
        errorView.setVisibility(View.GONE);
        channelList.setVisibility(View.VISIBLE);
    }
}
