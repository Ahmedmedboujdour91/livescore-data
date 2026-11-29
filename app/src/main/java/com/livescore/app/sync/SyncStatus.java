package com.livescore.app.sync;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/** Message d'état de synchronisation affiché en bandeau (null = tout va bien). */
public class SyncStatus {

    private final MutableLiveData<String> message = new MutableLiveData<>();

    public LiveData<String> getMessage() {
        return message;
    }

    public void post(@Nullable String text) {
        message.postValue(text);
    }
}
