package com.livescore.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.livescore.app.ServiceLocator;
import com.livescore.app.databinding.FragmentFixturesBinding;
import com.livescore.app.db.FixtureEntity;
import com.livescore.app.favorites.FavoritesManager;
import com.livescore.app.model.FixtureMode;
import com.livescore.app.repository.FixtureRepository;

import java.util.ArrayList;
import java.util.List;

/** Liste des matchs d'un onglet (direct, aujourd'hui, demain, résultats), alimentée par le cache local. */
public class FixturesFragment extends Fragment {

    private static final String ARG_MODE = "mode";

    private FragmentFixturesBinding binding;
    private FixtureMode mode;
    private FixtureListAdapter adapter;
    private LiveData<List<FixtureEntity>> source;
    private List<FixtureEntity> rawFixtures;
    private int selectedLeagueId = 0;

    private final Observer<List<FixtureEntity>> observer = new Observer<List<FixtureEntity>>() {
        @Override
        public void onChanged(List<FixtureEntity> fixtures) {
            render(fixtures);
        }
    };

    public static FixturesFragment newInstance(FixtureMode mode) {
        FixturesFragment f = new FixturesFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MODE, mode.name());
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String name = getArguments() == null ? null : getArguments().getString(ARG_MODE);
        mode = name == null ? FixtureMode.TODAY : FixtureMode.valueOf(name);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFixturesBinding.inflate(inflater, container, false);
        adapter = new FixtureListAdapter();
        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        binding.recycler.setLayoutManager(lm);
        binding.recycler.setAdapter(adapter);
        binding.empty.setText(mode.emptyRes);

        // Optimisation du défilement au D-pad pour Android TV / Fire TV
        binding.swipe.setOnChildScrollUpCallback((parent, child) -> binding.recycler.canScrollVertically(-1));
        binding.swipe.setOnRefreshListener(() -> ServiceLocator.get(requireContext()).refresher.refresh(mode, () -> {
            if (binding != null) {
                binding.swipe.setRefreshing(false);
            }
        }));

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SharedViewModel sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        sharedViewModel.getSelectedLeagueId().observe(getViewLifecycleOwner(), leagueId -> {
            if (leagueId != null) {
                this.selectedLeagueId = leagueId;
                if (rawFixtures != null) {
                    render(rawFixtures);
                }
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        SharedViewModel sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        Integer currentLeagueId = sharedViewModel.getSelectedLeagueId().getValue();
        if (currentLeagueId != null) {
            this.selectedLeagueId = currentLeagueId;
        } else if (getActivity() instanceof MainActivity) {
            this.selectedLeagueId = ((MainActivity) getActivity()).getSelectedLeagueId();
        }
        subscribe();
    }

    @Override
    public void onStop() {
        unsubscribe();
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        binding = null;
        adapter = null;
        super.onDestroyView();
    }

    /** Réabonnement à chaque démarrage : les bornes du jour sont recalculées (passage de minuit). */
    private void subscribe() {
        unsubscribe();
        FixtureRepository repo = ServiceLocator.get(requireContext()).repository;

        switch (mode) {
            case LIVE:
                source = repo.observeLive();
                break;
            case TOMORROW:
                source = repo.observeDay(1);
                break;
            case TODAY:
            default:
                source = repo.observeDay(0);
                break;
        }
        source.observe(getViewLifecycleOwner(), observer);
    }

    private void unsubscribe() {
        if (source != null) {
            source.removeObserver(observer);
            source = null;
        }
    }

    private void render(List<FixtureEntity> fixtures) {
        this.rawFixtures = fixtures;
        if (binding == null || adapter == null) {
            return;
        }
        List<FixtureEntity> filtered = new ArrayList<>();
        if (fixtures != null) {
            for (FixtureEntity f : fixtures) {
                if (selectedLeagueId == 0 || f.leagueId == selectedLeagueId) {
                    filtered.add(f);
                }
            }
        }
        List<Row> rows = RowBuilder.build(mode, filtered);
        adapter.submitList(rows);
        binding.empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
