package moodstat.viewmodel;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;

import java.util.function.Consumer;



/**
 * TextWatcher: onChangeListener for saving text
 * DebouncedTextWatcher: uses runnable and handler to debounce incoming text changes ->
 * wait some time before saving text, till user ended typing
 */
public class DebouncedTextWatcher implements TextWatcher {

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final long delay;
    private final Consumer<String> callback;

    private Runnable runnable;

    public DebouncedTextWatcher(long delay, Consumer<String> callback) {
        this.delay = delay;
        this.callback = callback;
    }

    @Override
    public void afterTextChanged(Editable s) {
        String text = s.toString();

        // remove outdated callbacks
        if (runnable != null) {
            handler.removeCallbacks(runnable);
        }

        // create new callback and post it to handler with a delay
        runnable = () -> callback.accept(text);
        handler.postDelayed(runnable, delay);
    }


    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }
}
