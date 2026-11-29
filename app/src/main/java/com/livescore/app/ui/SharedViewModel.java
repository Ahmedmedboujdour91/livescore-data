package com.livescore.app.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    private final MutableLiveData<Integer> selectedLeagueId = new MutableLiveData<>(0);

    public void setSelectedLeagueId(int leagueId) {
        selectedLeagueId.setValue(leagueId);
    }

    public LiveData<Integer> getSelectedLeagueId() {
        return selectedLeagueId;
    }
}
