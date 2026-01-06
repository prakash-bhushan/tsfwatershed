package com.tatasteel.tsfwatershed.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.R;

public class GridAdapter extends RecyclerView.Adapter<GridAdapter.ViewHolder> {

    private final Context context;
    private final int[] icons;
    private final String[] labels;

    private OnItemClickListener listener;


    public GridAdapter(Context context, int[] icons, String[] labels) {
        this.context = context;
        this.icons = icons;
        this.labels = labels;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView label;

        public ViewHolder(View view) {
            super(view);
            icon = view.findViewById(R.id.grid_icon);
            label = view.findViewById(R.id.grid_label);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.grid_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
       holder.icon.setImageResource(icons[position]);
        holder.label.setText(labels[position]);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });
    }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
    @Override
    public int getItemCount() {
        return labels.length;
    }


}
