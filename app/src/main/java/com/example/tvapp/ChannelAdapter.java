package com.example.tvapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.ViewHolder> {

    public interface OnChannelClickListener {
        void onChannelClick(Channel channel, int position);
    }

    private final List<Channel> channels = new ArrayList<>();
    private final Map<Long, String> programNames = new HashMap<>();
    private OnChannelClickListener listener;

    public void setOnChannelClickListener(OnChannelClickListener listener) {
        this.listener = listener;
    }

    public void setChannels(List<Channel> newChannels) {
        channels.clear();
        if (newChannels != null) {
            channels.addAll(newChannels);
        }
        notifyDataSetChanged();
    }

    public void setProgramNames(Map<Long, String> names) {
        programNames.clear();
        if (names != null) {
            programNames.putAll(names);
        }
        notifyDataSetChanged();
    }

    public Channel getChannel(int position) {
        if (position < 0 || position >= channels.size()) {
            return null;
        }
        return channels.get(position);
    }

    public int getPositionByChannelId(long channelId) {
        for (int i = 0; i < channels.size(); i++) {
            if (channels.get(i).getId() == channelId) {
                return i;
            }
        }
        return -1;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_channel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Channel channel = channels.get(position);
        holder.channelName.setText(channel.getName());
        holder.channelType.setText(channel.getChannelType());

        int typeColor;
        String type = channel.getChannelType();
        if ("GR".equals(type)) {
            typeColor = holder.itemView.getContext().getResources().getColor(R.color.channel_type_gr, null);
        } else if ("BS".equals(type)) {
            typeColor = holder.itemView.getContext().getResources().getColor(R.color.channel_type_bs, null);
        } else if ("CS".equals(type)) {
            typeColor = holder.itemView.getContext().getResources().getColor(R.color.channel_type_cs, null);
        } else {
            typeColor = holder.itemView.getContext().getResources().getColor(R.color.channel_type_other, null);
        }
        holder.channelType.setTextColor(typeColor);

        String program = programNames.get(channel.getId());
        holder.programName.setText(program != null ? program : "");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChannelClick(channel, holder.getBindingAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView channelType;
        final TextView channelName;
        final TextView programName;

        ViewHolder(View itemView) {
            super(itemView);
            channelType = itemView.findViewById(R.id.channel_type);
            channelName = itemView.findViewById(R.id.channel_name);
            programName = itemView.findViewById(R.id.program_name);
        }
    }
}
