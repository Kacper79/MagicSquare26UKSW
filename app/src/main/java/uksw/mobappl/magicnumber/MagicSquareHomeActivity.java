package uksw.mobappl.magicnumber;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MagicSquareHomeActivity extends AppCompatActivity {

    public static final String EXTRA_LEVEL = "uksw.mobappl.magicnumber.EXTRA_LEVEL";
    public static final String EXTRA_RESULT = "uksw.mobappl.magicnumber.EXTRA_RESULT";
    public static final int REQUEST_GAME = 1001;

    private EditText etLevel;
    private TextView tvLastResult;
    private Button btnStartMagicSquare;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_magic_square_home);

        etLevel = findViewById(R.id.etLevel);
        tvLastResult = findViewById(R.id.tvLastResult);
        btnStartMagicSquare = findViewById(R.id.btnStartMagicSquare);

        if (savedInstanceState != null) {
            String levelText = savedInstanceState.getString("level_text", "");
            String lastResult = savedInstanceState.getString("last_result", ""); //getString(R.string.last_result_default)
            etLevel.setText(levelText);
            tvLastResult.setText(lastResult);
        }

        btnStartMagicSquare.setOnClickListener(v -> startGame());
    }

    private void startGame() {
        String levelText = etLevel.getText().toString().trim();

        if (levelText.isEmpty()) {
            Toast.makeText(this, R.string.input_level_number_text, Toast.LENGTH_SHORT).show();
            return;
        }

        int level;
        try {
            level = Integer.parseInt(levelText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.input_level_nan, Toast.LENGTH_SHORT).show();
            return;
        }

        if (level < 1 || level > 9) {
            Toast.makeText(this, R.string.input_level_outside_range, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MagicSquareHomeActivity.this, MagicSquareActivity.class);
        intent.putExtra(EXTRA_LEVEL, level);
        startActivityForResult(intent, REQUEST_GAME);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_GAME && resultCode == RESULT_OK && data != null) {
            boolean success = data.getBooleanExtra(EXTRA_RESULT, false);
            if (success) {
                tvLastResult.setText(R.string.game_result_success);
            } else {
                tvLastResult.setText(R.string.game_result_failure);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("level_text", etLevel.getText().toString());
        outState.putString("last_result", tvLastResult.getText().toString());
    }
}