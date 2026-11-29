package com.livescore.app.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayoutMediator;
import com.livescore.app.ServiceLocator;
import com.livescore.app.databinding.ActivityMainBinding;
import com.livescore.app.model.FixtureMode;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements CompetitionAdapter.OnCompetitionSelectedListener {

    private ActivityMainBinding binding;
    private int selectedLeagueId = 0;
    private SharedViewModel sharedViewModel;

    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH);
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.FRENCH);
    private final SimpleDateFormat syncTimeFormat = new SimpleDateFormat("HH:mm", Locale.FRENCH);

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            clockHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedViewModel = new ViewModelProvider(this).get(SharedViewModel.class);

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        // Initialisation de la barre verticale des compétitions à gauche
        CompetitionAdapter competitionAdapter = new CompetitionAdapter(this);
        binding.rvCompetitions.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        binding.rvCompetitions.setAdapter(competitionAdapter);

        // Navigation principale par onglets (En direct, Aujourd'hui, Demain, Résultats)
        binding.pager.setAdapter(new FixturesPagerAdapter(this));
        new TabLayoutMediator(binding.tabs, binding.pager,
                (tab, position) -> tab.setText(FixtureMode.values()[position].titleRes)).attach();

        ServiceLocator.get(this).status.getMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                binding.banner.setText(message);
                binding.banner.setVisibility(View.VISIBLE);
                binding.tvHeaderSync.setText("Error");
            } else {
                binding.banner.setVisibility(View.GONE);
                binding.tvHeaderSync.setText("Last sync: " + syncTimeFormat.format(new Date()));
            }
        });

        updateClock();
    }

    @Override
    public void onCompetitionSelected(int leagueId) {
        this.selectedLeagueId = leagueId;
        sharedViewModel.setSelectedLeagueId(leagueId);
    }

    public int getSelectedLeagueId() {
        return selectedLeagueId;
    }

    private void updateClock() {
        Date now = new Date();
        String dateStr = dateFormat.format(now);
        if (!dateStr.isEmpty()) {
            dateStr = Character.toUpperCase(dateStr.charAt(0)) + dateStr.substring(1);
        }
        binding.tvHeaderDate.setText(dateStr);
        binding.tvHeaderClock.setText(timeFormat.format(now));
    }

    @Override
    protected void onStart() {
        super.onStart();
        clockHandler.post(clockRunnable);
        ServiceLocator.get(this).refresher.start();
    }

    @Override
    protected void onStop() {
        clockHandler.removeCallbacks(clockRunnable);
        ServiceLocator.get(this).refresher.stop();
        super.onStop();
    }
}
