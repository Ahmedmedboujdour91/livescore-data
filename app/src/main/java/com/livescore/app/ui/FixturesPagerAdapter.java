package com.livescore.app.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.livescore.app.model.FixtureMode;

public class FixturesPagerAdapter extends FragmentStateAdapter {

    public FixturesPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return FixturesFragment.newInstance(FixtureMode.values()[position]);
    }

    @Override
    public int getItemCount() {
        return FixtureMode.values().length;
    }
}
