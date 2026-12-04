/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * Chronometer widget (elapsed-time counter), written for the fork the
 * way the other api-impl widgets are: same public API surface as
 * Android's android.widget.Chronometer, implemented on top of the
 * fork's TextView/Handler/DateUtils. AnkiDroid's review screen
 * (Reviewer.onCreate -> setContentView -> <Chronometer>) requires the
 * class to exist (ClassNotFoundException: android.webkit.Chronometer,
 * ACRA stacktrace 2026-12-04T07:47 on oneplus12) and its timer to
 * count.
 */

package android.widget;

import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.view.View;

public class Chronometer extends TextView {

    /** Receives a callback once per second while the chronometer counts. */
    public interface OnChronometerTickListener {
        void onChronometerTick(Chronometer chronometer);
    }

    private long mBase;
    private boolean mVisible;
    private boolean mStarted;
    private boolean mRunning;
    private OnChronometerTickListener mOnChronometerTickListener;

    /* AOSP reuses View.mHandler; the fork's View keeps its handler
     * private, so post through a main-looper Handler of our own (the
     * posting/delay semantics are identical). */
    private final Handler mHandler = new Handler();

    /* AOSP schedules TICK_WHAT messages on View.mHandler; the fork's
     * Message has no 'what' discriminator and its Handler has no
     * hasCallbacks(), so the ticker is a dedicated Runnable guarded by
     * mTicking. Cadence (next whole second) matches AOSP. */
    private boolean mTicking;
    private final Runnable mTicker = new Runnable() {
        @Override
        public void run() {
            mTicking = false;
            long now = SystemClock.elapsedRealtime();
            updateText(mBase);
            if (mOnChronometerTickListener != null) {
                mOnChronometerTickListener.onChronometerTick(Chronometer.this);
            }
            if (mRunning) {
                mHandler.postDelayed(this, 1000 - (now % 1000));
                mTicking = true;
            }
        }
    };

    public Chronometer(Context context) {
        this(context, null, 0);
    }

    public Chronometer(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public Chronometer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr, 0);
        mBase = SystemClock.elapsedRealtime();
        updateText(mBase);
    }

    /**
     * Sets the time the counter started counting from, in milliseconds
     * since boot ({@link SystemClock#elapsedRealtime} domain). Defaults
     * to construction time, so the display starts at 00:00.
     */
    public void setBase(long base) {
        mBase = base;
        dismissTicker();
        updateText(base);
    }

    /** @return the time the counter started counting from, ms since boot */
    public long getBase() {
        return mBase;
    }

    /** Registers a listener called once per second while counting. */
    public void setOnChronometerTickListener(OnChronometerTickListener listener) {
        mOnChronometerTickListener = listener;
    }

    /** @return the registered listener, or null */
    public OnChronometerTickListener getOnChronometerTickListener() {
        return mOnChronometerTickListener;
    }

    /** Starts counting. */
    public void start() {
        mStarted = true;
        updateRunning();
    }

    /** Stops counting. */
    public void stop() {
        mStarted = false;
        updateRunning();
    }

    /**
     * Sets whether the chronometer is counting regardless of
     * visibility; combined with visibility it decides whether ticks run.
     */
    public void setCounting(boolean counting) {
        mRunning = counting;
        updateRunning();
    }

    /** @return whether the chronometer is currently counting */
    public boolean isCounting() {
        return mRunning;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        /* The fork's View has no onWindowVisibilityChanged() hook that
         * AOSP uses to raise mVisible; attachment is the equivalent
         * moment for a window-managed view. */
        mVisible = true;
        updateRunning();
    }

    @Override
    protected void onDetachedFromWindow() {
        mVisible = false;
        updateRunning();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        mVisible = (visibility == VISIBLE);
        updateRunning();
    }

    /* Android also pushes Chronometer.class.getName() through
     * onInitializeAccessibility{Event,NodeInfo}Internal(); the fork's
     * View has no such hooks, so accessibility class-name reporting
     * stays with TextView. */

    private void updateRunning() {
        boolean running = mVisible && mStarted;
        if (running != mRunning) {
            if (running) {
                updateText(mBase);
                sendTicker();
            } else {
                dismissTicker();
            }
            mRunning = running;
        }
    }

    private void updateText(long now) {
        /* AOSP formats with DateUtils.formatTime(context, duration,
         * false); the fork's DateUtils has no formatTime, and its
         * formatElapsedTime(seconds) produces the same on-screen
         * mm:ss (or H:MM:SS) text. (mBase|now)-mBase keeps the
         * duration non-negative, as in AOSP. */
        long elapsed = (mBase | now) - mBase;
        setText(DateUtils.formatElapsedTime(elapsed / 1000));
    }

    private void sendTicker() {
        if (!mTicking) {
            mTicking = true;
            long now = SystemClock.elapsedRealtime();
            mHandler.postDelayed(mTicker, 1000 - (now % 1000));
        }
    }

    private void dismissTicker() {
        mTicking = false;
        mHandler.removeCallbacks(mTicker);
    }
}
