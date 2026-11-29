package com.livescore.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.livescore.app.R;
import com.livescore.app.databinding.ItemFixtureBinding;
import com.livescore.app.db.FixtureEntity;
import com.livescore.app.favorites.FavoritesManager;
import com.livescore.app.mapping.StatusMapper;
import com.livescore.app.util.Dates;

public class FixtureListAdapter extends ListAdapter<Row, FixtureListAdapter.MatchHolder> {

    private static final DiffUtil.ItemCallback<Row> DIFF = new DiffUtil.ItemCallback<Row>() {
        @Override
        public boolean areItemsTheSame(@NonNull Row a, @NonNull Row b) {
            return a.fixture.fixtureId == b.fixture.fixtureId;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Row a, @NonNull Row b) {
            return a.contentKey().equals(b.contentKey());
        }
    };

    public FixtureListAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public MatchHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new MatchHolder(ItemFixtureBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MatchHolder holder, int position) {
        holder.bind(getItem(position).fixture);
    }

    private static void loadLogo(ImageView view, String url) {
        if (url == null || url.isEmpty()) {
            Glide.with(view).clear(view);
            view.setImageResource(R.drawable.ic_team_placeholder);
        } else {
            Glide.with(view).load(url)
                    .placeholder(R.drawable.ic_team_placeholder)
                    .error(R.drawable.ic_team_placeholder)
                    .into(view);
        }
    }

    static final class MatchHolder extends RecyclerView.ViewHolder {
        private final ItemFixtureBinding b;

        MatchHolder(ItemFixtureBinding b) {
            super(b.getRoot());
            b.getRoot().setFocusable(true);
            b.getRoot().setClickable(true);
            this.b = b;
        }

        void bind(FixtureEntity f) {
            Context ctx = b.getRoot().getContext();
            b.getRoot().setOnClickListener(v -> MatchDetailActivity.start(ctx, f.fixtureId));

            // Compétition header info inside card
            b.tvMatchLeagueName.setText(f.leagueName);
            loadLogo(b.ivMatchLeagueLogo, f.leagueLogo);

            StatusMapper.Category cat = StatusMapper.category(f.statusShort);

            b.tvHome.setText(f.homeTeamName);
            b.tvAway.setText(f.awayTeamName);
            loadLogo(b.ivHome, f.homeTeamLogo);
            loadLogo(b.ivAway, f.awayTeamLogo);

            b.tvTime.setText(Dates.formatTime(f.kickoffEpoch));
            String status = StatusMapper.label(ctx, f.statusShort, f.elapsed, f.penHome, f.penAway);
            int liveColor = ContextCompat.getColor(ctx, R.color.ls_live);
            int normalColor = ContextCompat.getColor(ctx, R.color.tv_text_primary);
            int variantColor = ContextCompat.getColor(ctx, R.color.tv_text_secondary);

            if (cat == StatusMapper.Category.LIVE) {
                b.tvTime.setVisibility(View.GONE);
                b.tvStatus.setText(status);
                b.tvStatus.setTextColor(liveColor);
                b.tvStatus.setTextSize(13f);
            } else {
                b.tvTime.setVisibility(View.VISIBLE);
                b.tvStatus.setText(status);
                b.tvStatus.setTextColor(variantColor);
                b.tvStatus.setTextSize(12f);
            }

            boolean hasScore = cat != StatusMapper.Category.UPCOMING
                    && cat != StatusMapper.Category.POSTPONED && cat != StatusMapper.Category.CANCELLED;
            if (hasScore) {
                b.tvHomeScore.setText(goal(f.homeGoals));
                b.tvAwayScore.setText(goal(f.awayGoals));
            } else {
                b.tvHomeScore.setText("-");
                b.tvAwayScore.setText("-");
            }
            int scoreColor = cat == StatusMapper.Category.LIVE ? liveColor : normalColor;
            b.tvHomeScore.setTextColor(scoreColor);
            b.tvAwayScore.setTextColor(scoreColor);

            if (hasScore && f.htHome != null && f.htAway != null) {
                b.tvHalfTime.setVisibility(View.VISIBLE);
                b.tvHalfTime.setText(ctx.getString(R.string.half_time_score, f.htHome, f.htAway));
            } else {
                b.tvHalfTime.setVisibility(View.GONE);
            }

            // Favorite star
            FavoritesManager favs = FavoritesManager.get(ctx);
            boolean isFavorite = favs.isMatchFavorite(f.fixtureId);
            updateFavoriteStar(isFavorite);

            b.ivFavorite.setOnClickListener(v -> {
                boolean newState = favs.toggleMatchFavorite(f.fixtureId);
                updateFavoriteStar(newState);
            });
        }

        private void updateFavoriteStar(boolean isFavorite) {
            if (isFavorite) {
                b.ivFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                b.ivFavorite.setImageResource(android.R.drawable.btn_star_big_off);
            }
        }

        private static String goal(Integer g) {
            return g == null ? "-" : String.valueOf(g);
        }
    }
}
