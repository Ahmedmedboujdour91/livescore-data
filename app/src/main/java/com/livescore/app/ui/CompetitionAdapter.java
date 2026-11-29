package com.livescore.app.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.livescore.app.R;
import com.livescore.app.config.AppConfig;
import com.livescore.app.config.AppConfig.CompetitionInfo;
import com.livescore.app.databinding.ItemSidebarCompetitionBinding;

import java.util.ArrayList;
import java.util.List;

public class CompetitionAdapter extends RecyclerView.Adapter<CompetitionAdapter.ChipViewHolder> {

    public interface OnCompetitionSelectedListener {
        void onCompetitionSelected(int leagueId);
    }

    public static class Item {
        public final int id;
        public final String name;
        public final String logoUrl;

        public Item(int id, String name, String logoUrl) {
            this.id = id;
            this.name = name;
            this.logoUrl = logoUrl;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private final OnCompetitionSelectedListener listener;
    private int selectedPosition = 0;

    public CompetitionAdapter(OnCompetitionSelectedListener listener) {
        this.listener = listener;

        // Option "All"
        items.add(new Item(0, "All", null));

        // Les compétitions autorisées
        for (CompetitionInfo info : AppConfig.ALLOWED_COMPETITIONS) {
            items.add(new Item(info.id, info.name, info.logoUrl));
        }
    }

    @NonNull
    @Override
    public ChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemSidebarCompetitionBinding binding = ItemSidebarCompetitionBinding.inflate(inflater, parent, false);
        return new ChipViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChipViewHolder holder, int position) {
        holder.bind(items.get(position), position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public int getSelectedLeagueId() {
        if (selectedPosition >= 0 && selectedPosition < items.size()) {
            return items.get(selectedPosition).id;
        }
        return 0;
    }

    public static final class ChipViewHolder extends RecyclerView.ViewHolder {
        private final ItemSidebarCompetitionBinding b;

        ChipViewHolder(ItemSidebarCompetitionBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Item item, boolean selected) {
            b.tvSidebarName.setText(item.name);
            b.getRoot().setSelected(selected);

            if (item.logoUrl == null) {
                b.ivSidebarLogo.setImageResource(R.drawable.ic_trophy);
            } else {
                Glide.with(b.ivSidebarLogo)
                        .load(item.logoUrl)
                        .placeholder(R.drawable.ic_trophy)
                        .error(R.drawable.ic_trophy)
                        .into(b.ivSidebarLogo);
            }

            b.getRoot().setOnClickListener(v -> {
                RecyclerView parent = (RecyclerView) itemView.getParent();
                if (parent != null && parent.getAdapter() instanceof CompetitionAdapter) {
                    CompetitionAdapter adapter = (CompetitionAdapter) parent.getAdapter();
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION && pos != adapter.selectedPosition) {
                        int prev = adapter.selectedPosition;
                        adapter.selectedPosition = pos;
                        adapter.notifyItemChanged(prev);
                        adapter.notifyItemChanged(adapter.selectedPosition);
                        if (adapter.listener != null) {
                            adapter.listener.onCompetitionSelected(adapter.items.get(pos).id);
                        }
                    }
                }
            });
        }
    }
}
