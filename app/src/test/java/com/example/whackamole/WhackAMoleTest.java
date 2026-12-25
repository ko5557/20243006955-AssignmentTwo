package com.example.whackamole;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class WhackAMoleTest {

    @Before
    public void resetLeaderboard() throws Exception {
        Field field = Leaderboard.class.getDeclaredField("leaderboardInstance");
        field.setAccessible(true);
        field.set(null, null);
    }

    @Test
    public void mainActivityOpensGame() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        activity.onClickPlay(new View(activity));
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertNotNull(next);
        assertEquals(GameActivity.class.getName(), next.getComponent().getClassName());
    }

    @Test
    public void mainActivityOpensLeaderboard() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        activity.onClickLeaderboard(new View(activity));
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertNotNull(next);
        assertEquals(LeaderboardActivity.class.getName(), next.getComponent().getClassName());
    }

    @Test
    public void gameScoresAndOpensPlayerWhenTimerFinishes() {
        GameActivity activity = Robolectric.buildActivity(GameActivity.class).setup().get();
        TextView scoreView = activity.findViewById(R.id.tv_score_text);
        TextView timerView = activity.findViewById(R.id.tv_timer_text);
        assertEquals("Score: 0", scoreView.getText().toString());

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1200));
        int secondsLeft = Integer.parseInt(timerView.getText().toString().replace("Time: ", ""));
        assertTrue(secondsLeft >= 27 && secondsLeft <= 29);

        int[] ids = {
                R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
                R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
                R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
        };
        for (int id : ids) {
            activity.findViewById(id).performClick();
        }
        assertEquals("Score: 1", scoreView.getText().toString());

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(31));
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertNotNull(next);
        assertEquals(PlayerActivity.class.getName(), next.getComponent().getClassName());
        assertEquals(1, next.getIntExtra(PlayerActivity.EXTRA_FINAL_SCORE, -1));
    }

    @Test
    public void playerSubmitAddsEntryAndOpensLeaderboard() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, 7);
        PlayerActivity activity = Robolectric.buildActivity(PlayerActivity.class, intent).setup().get();

        TextView scoreView = activity.findViewById(R.id.tv_playerscore);
        assertEquals("Score: 7", scoreView.getText().toString());

        EditText nameInput = activity.findViewById(R.id.et_playername);
        nameInput.setText("Deng ZiChen");
        RadioGroup avatarGroup = activity.findViewById(R.id.rg_avatar);
        avatarGroup.check(R.id.rb_green);

        activity.onclickSubmit(new View(activity));

        Intent next = shadowOf(activity).getNextStartedActivity();
        assertNotNull(next);
        assertEquals(LeaderboardActivity.class.getName(), next.getComponent().getClassName());

        ArrayList<Player> board = Leaderboard.getInstance().getLeaderboard();
        assertEquals(1, board.size());
        assertEquals("Deng ZiChen", board.get(0).getPlayerName());
        assertEquals(7, board.get(0).getPlayerScore());
        assertNotNull(board.get(0).getPlayerAvatar());
    }

    @Test
    public void leaderboardKeepsTopFiveSortedDescending() {
        Leaderboard leaderboard = Leaderboard.getInstance();
        for (int i = 1; i <= 7; i++) {
            leaderboard.updateLeaderboard(new Player("Player" + i, null, i));
        }

        ArrayList<Player> board = leaderboard.getLeaderboard();
        assertEquals(5, board.size());
        assertEquals("Player7", board.get(0).getPlayerName());
        assertEquals("Player3", board.get(4).getPlayerName());
        for (int i = 1; i < board.size(); i++) {
            assertTrue(board.get(i - 1).getPlayerScore() >= board.get(i).getPlayerScore());
        }
    }

    @Test
    public void leaderboardActivityDisplaysTopPlayers() {
        Leaderboard.getInstance().updateLeaderboard(new Player("Alice", null, 5));
        Leaderboard.getInstance().updateLeaderboard(new Player("Bob", null, 9));

        LeaderboardActivity activity = Robolectric.buildActivity(LeaderboardActivity.class).setup().get();

        TextView firstName = activity.findViewById(R.id.tv_leaderboard_name1);
        TextView firstScore = activity.findViewById(R.id.tv_leaderboard_score1);
        TextView secondName = activity.findViewById(R.id.tv_leaderboard_name2);
        TextView secondScore = activity.findViewById(R.id.tv_leaderboard_score2);

        assertEquals("Bob scored:", firstName.getText().toString());
        assertEquals("9", firstScore.getText().toString());
        assertEquals("Alice scored:", secondName.getText().toString());
        assertEquals("5", secondScore.getText().toString());
    }
}
