package com.example.whackamole;

import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 1000;
    private static final long GAME_DURATION = 30000;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;
    private Handler moleHandler;
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private Random random;
    private ArrayList<Mole> moles;
    private TextView scoreTextView;
    private TextView timerTextView;
    private boolean isGameRunning;
    private Context context;

    public GameLogic(Context context, ArrayList<ImageView> moleViews, TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.moles = new ArrayList<>();
        this.currentMoleIndex = -1;
        this.currentScore = 0;
        this.timeRemaining = (int) (GAME_DURATION / 1000);
        this.isGameRunning = false;

        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);
            moleViews.get(i).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onMoleClicked(mole);
                }
            });
        }
    }

    public void startGame() {
        if (isGameRunning) {
            return;
        }
        isGameRunning = true;
        currentScore = 0;
        currentMoleIndex = -1;
        timeRemaining = (int) (GAME_DURATION / 1000);
        updateScoreText();
        timerTextView.setText("Time: " + timeRemaining);
        startTimer();
        startMoleLoop();
    }

    public void startTimer() {
        gameTimer = new CountDownTimer(GAME_DURATION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) (millisUntilFinished / 1000);
                timerTextView.setText("Time: " + timeRemaining);
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerTextView.setText("Time: 0");
                endGame();
            }
        };
        gameTimer.start();
    }

    private void startMoleLoop() {
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }
                showMole(random.nextInt(moles.size()));
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        if (moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
            moleRunnable = null;
        }
    }

    private void showMole(int index) {
        hideMole();
        Mole mole = moles.get(index);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        mole.setVisible(true);
        currentMoleIndex = index;
    }

    private void hideMole() {
        if (currentMoleIndex != -1) {
            Mole mole = moles.get(currentMoleIndex);
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
            mole.setVisible(false);
            currentMoleIndex = -1;
        }
    }

    private void updateScoreText() {
        scoreTextView.setText("Score: " + currentScore);
    }

    private void onMoleClicked(Mole mole) {
        if (!isGameRunning || !mole.isVisible()) {
            return;
        }
        currentScore++;
        updateScoreText();
        hideMole();
    }

    private void endGame() {
        isGameRunning = false;
        stopMoleLoop();
        hideMole();
        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
        context.startActivity(intent);
    }

    public void stopGame() {
        isGameRunning = false;
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
        stopMoleLoop();
        hideMole();
    }
}
