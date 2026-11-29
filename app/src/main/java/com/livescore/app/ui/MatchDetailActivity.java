package com.livescore.app.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.tabs.TabLayout;
import com.livescore.app.R;
import com.livescore.app.ServiceLocator;
import com.livescore.app.databinding.ActivityMatchDetailBinding;
import com.livescore.app.databinding.ItemMatchEventBinding;
import com.livescore.app.db.EventEntity;
import com.livescore.app.db.FixtureEntity;
import com.livescore.app.favorites.FavoritesManager;
import com.livescore.app.mapping.StatusMapper;
import com.livescore.app.util.Dates;

import java.util.ArrayList;
import java.util.List;

public class MatchDetailActivity extends AppCompatActivity {

    public static final String EXTRA_FIXTURE_ID = "fixture_id";

    private ActivityMatchDetailBinding binding;
    private long fixtureId;
    private FixtureEntity fixture;
    private EventAdapter eventAdapter;
    private FavoritesManager favManager;

    public static void start(Context context, long fixtureId) {
        Intent intent = new Intent(context, MatchDetailActivity.class);
        intent.putExtra(EXTRA_FIXTURE_ID, fixtureId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatchDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fixtureId = getIntent().getLongExtra(EXTRA_FIXTURE_ID, -1L);
        favManager = FavoritesManager.get(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnFavMatch.setOnClickListener(v -> {
            if (fixtureId != -1L) {
                boolean isFav = favManager.toggleMatchFavorite(fixtureId);
                updateFavIcon(isFav);
            }
        });

        binding.rvDetailContent.setLayoutManager(new LinearLayoutManager(this));
        eventAdapter = new EventAdapter();
        binding.rvDetailContent.setAdapter(eventAdapter);

        setupTabs();
        loadData();
    }

    private void setupTabs() {
        binding.detailTabs.addTab(binding.detailTabs.newTab().setText("Infos"));
        binding.detailTabs.addTab(binding.detailTabs.newTab().setText("Événements"));
        binding.detailTabs.addTab(binding.detailTabs.newTab().setText("Statistiques"));
        binding.detailTabs.addTab(binding.detailTabs.newTab().setText("Compositions"));

        binding.detailTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                renderTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadData() {
        ServiceLocator loc = ServiceLocator.get(this);
        loc.repository.observeAll().observe(this, list -> {
            if (list != null) {
                for (FixtureEntity f : list) {
                    if (f.fixtureId == fixtureId) {
                        fixture = f;
                        renderHeader(f);
                        break;
                    }
                }
            }
        });

        loc.repository.observeEvents(fixtureId).observe(this, events -> {
            if (events != null) {
                eventAdapter.setEvents(events);
                if (binding.detailTabs.getSelectedTabPosition() == 1) {
                    renderTab(1);
                }
            }
        });
    }

    private void renderHeader(FixtureEntity f) {
        binding.tvHomeDetailName.setText(f.homeTeamName);
        binding.tvAwayDetailName.setText(f.awayTeamName);
        binding.tvDetailLeagueName.setText(f.leagueName);

        loadLogo(binding.ivHomeDetail, f.homeTeamLogo);
        loadLogo(binding.ivAwayDetail, f.awayTeamLogo);
        loadLogo(binding.ivDetailLeagueLogo, f.leagueLogo);

        StatusMapper.Category cat = StatusMapper.category(f.statusShort);
        boolean hasScore = cat != StatusMapper.Category.UPCOMING
                && cat != StatusMapper.Category.POSTPONED && cat != StatusMapper.Category.CANCELLED;

        if (hasScore) {
            String hG = f.homeGoals == null ? "0" : String.valueOf(f.homeGoals);
            String aG = f.awayGoals == null ? "0" : String.valueOf(f.awayGoals);
            binding.tvDetailScore.setText(hG + " - " + aG);
        } else {
            binding.tvDetailScore.setText(Dates.formatTime(f.kickoffEpoch));
        }

        String label = StatusMapper.label(this, f.statusShort, f.elapsed, f.penHome, f.penAway);
        binding.tvDetailStatus.setText(label);

        updateFavIcon(favManager.isMatchFavorite(fixtureId));
    }

    private void updateFavIcon(boolean isFav) {
        binding.btnFavMatch.setImageResource(isFav ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
    }

    private void renderTab(int position) {
        binding.rvDetailContent.setVisibility(View.GONE);
        binding.tvDetailEmpty.setVisibility(View.GONE);

        if (position == 0) {
            // Infos
            if (fixture != null) {
                binding.tvDetailEmpty.setVisibility(View.VISIBLE);
                String info = "Compétition : " + fixture.leagueName + " (" + fixture.leagueCountry + ")\n"
                        + "Tour : " + (fixture.leagueRound == null ? "Saison régulière" : fixture.leagueRound) + "\n"
                        + "Date : " + Dates.formatDay(fixture.kickoffEpoch) + " à " + Dates.formatTime(fixture.kickoffEpoch) + "\n"
                        + "Statut : " + StatusMapper.label(this, fixture.statusShort, fixture.elapsed, fixture.penHome, fixture.penAway);
                if (fixture.htHome != null && fixture.htAway != null) {
                    info += "\nScore à la mi-temps : " + fixture.htHome + " - " + fixture.htAway;
                }
                binding.tvDetailEmpty.setText(info);
            }
        } else if (position == 1) {
            // Événements
            if (eventAdapter.getItemCount() > 0) {
                binding.rvDetailContent.setVisibility(View.VISIBLE);
            } else {
                binding.tvDetailEmpty.setVisibility(View.VISIBLE);
                binding.tvDetailEmpty.setText("Aucun événement enregistré pour ce match.");
            }
        } else if (position == 2) {
            // Statistiques
            binding.tvDetailEmpty.setVisibility(View.VISIBLE);
            binding.tvDetailEmpty.setText("Statistiques détaillées non fournies par le flux API actuel.");
        } else {
            // Compositions
            binding.tvDetailEmpty.setVisibility(View.VISIBLE);
            binding.tvDetailEmpty.setText("Compositions des équipes non fournies par le flux API actuel.");
        }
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

    private static final class EventAdapter extends RecyclerView.Adapter<EventAdapter.Holder> {

        private final List<EventEntity> events = new ArrayList<>();

        void setEvents(List<EventEntity> list) {
            events.clear();
            if (list != null) {
                events.addAll(list);
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemMatchEventBinding b = ItemMatchEventBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new Holder(b);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            holder.bind(events.get(position));
        }

        @Override
        public int getItemCount() {
            return events.size();
        }

        static final class Holder extends RecyclerView.ViewHolder {
            private final ItemMatchEventBinding b;

            Holder(ItemMatchEventBinding b) {
                super(b.getRoot());
                this.b = b;
            }

            void bind(EventEntity e) {
                String time = (e.minute == null ? 0 : e.minute) + "'";
                if (e.extra != null && e.extra > 0) {
                    time = e.minute + "+" + e.extra + "'";
                }
                b.tvEventTime.setText(time);
                b.tvEventType.setText(e.type == null ? "Événement" : e.type);

                String playerStr = e.playerName == null ? "" : e.playerName;
                if (e.assistName != null && !e.assistName.isEmpty()) {
                    playerStr += " (Passe: " + e.assistName + ")";
                }
                b.tvEventPlayer.setText(playerStr);
                b.tvEventDetail.setText(e.detail == null ? "" : e.detail);
                b.tvEventTeam.setText(e.teamName == null ? "" : e.teamName);
            }
        }
    }
}
