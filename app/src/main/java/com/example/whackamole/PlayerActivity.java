package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_FINAL_SCORE = "com.example.whackamole.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText("Score: " + finalScore);

        leaderboardInstance = Leaderboard.getInstance();
    }

    public void onclickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            playerName = "Anonymous";
        }

        Player player = new Player(playerName, getSelectedAvatar(), finalScore);
        leaderboardInstance.updateLeaderboard(player);

        Intent intent = new Intent(this, LeaderboardActivity.class);
        startActivity(intent);
        finish();
    }

    private Drawable getSelectedAvatar() {
        int checkedId = rg_avatar.getCheckedRadioButtonId();
        if (checkedId == R.id.rb_blue) {
            return getDrawable(R.drawable.img_blue_mole);
        }
        if (checkedId == R.id.rb_orange) {
            return getDrawable(R.drawable.img_orange_mole);
        }
        if (checkedId == R.id.rb_green) {
            return getDrawable(R.drawable.img_green_mole);
        }
        if (checkedId == R.id.rb_purple) {
            return getDrawable(R.drawable.img_purple_mole);
        }
        if (checkedId == R.id.rb_pink) {
            return getDrawable(R.drawable.img_pink_mole);
        }
        return getDrawable(R.drawable.img_grey_mole);
    }
}
