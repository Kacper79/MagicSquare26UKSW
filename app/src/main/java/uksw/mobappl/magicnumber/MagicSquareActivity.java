package uksw.mobappl.magicnumber;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class MagicSquareActivity extends AppCompatActivity {

    private GridLayout gridBoard;
    private TextView tvMessage;
    private Button btnSubmit, btnRules, btnExit;

    private int[][] solution = new int[3][3];

    private final int[][][] ALL_MAGIC_SQUARES = {
            {
                    {8, 1, 6},
                    {3, 5, 7},
                    {4, 9, 2}
            },
            {
                    {6, 1, 8},
                    {7, 5, 3},
                    {2, 9, 4}
            },
            {
                    {4, 9, 2},
                    {3, 5, 7},
                    {8, 1, 6}
            },
            {
                    {2, 9, 4},
                    {7, 5, 3},
                    {6, 1, 8}
            },
            {
                    {8, 3, 4},
                    {1, 5, 9},
                    {6, 7, 2}
            },
            {
                    {4, 3, 8},
                    {9, 5, 1},
                    {2, 7, 6}
            },
            {
                    {6, 7, 2},
                    {1, 5, 9},
                    {8, 3, 4}
            },
            {
                    {2, 7, 6},
                    {9, 5, 1},
                    {4, 3, 8}
            }
    };

    private int[] rowSums = new int[3];
    private int[] colSums = new int[3];

    private boolean[][] emptyCells = new boolean[3][3];
    private String[][] currentValues = new String[3][3];

    private EditText[][] editTexts = new EditText[3][3];
    private TextView[][] fixedTexts = new TextView[3][3];

    private int level = 1;
    private boolean lastResultSuccess = false;
    private String lastMessage = " ";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_magic_square);

        gridBoard = findViewById(R.id.gridBoard);
        tvMessage = findViewById(R.id.tvMessage);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnRules = findViewById(R.id.btnRules);
        btnExit = findViewById(R.id.btnExit);

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            Intent intent = getIntent();
            level = intent.getIntExtra(MagicSquareHomeActivity.EXTRA_LEVEL, 1);

            generateRandomSolution();
            computeSums();
            generateEmptyCells(level);

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    currentValues[i][j] = "";
                }
            }
        }

        buildBoard();
        tvMessage.setText(lastMessage);

        btnSubmit.setOnClickListener(v -> verifySolution());

        btnRules.setOnClickListener(v -> {
            Intent webIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://en.wikipedia.org/wiki/Magic_square")
            );
            startActivity(webIntent);
        });

        btnExit.setOnClickListener(v -> {
            saveCurrentInputsToArray();

            Intent resultIntent = new Intent();
            resultIntent.putExtra(MagicSquareHomeActivity.EXTRA_RESULT, lastResultSuccess);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    private void generateRandomSolution() {
        Random random = new Random();
        int index = random.nextInt(ALL_MAGIC_SQUARES.length);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                solution[i][j] = ALL_MAGIC_SQUARES[index][i][j];
            }
        }
    }

    private void computeSums() {
        for (int i = 0; i < 3; i++) {
            rowSums[i] = 0;
            colSums[i] = 0;
            for (int j = 0; j < 3; j++) {
                rowSums[i] += solution[i][j];
                colSums[i] += solution[j][i];
            }
        }
    }

    private void generateEmptyCells(int level) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                emptyCells[i][j] = false;
            }
        }

        Random random = new Random();
        int count = 0;
        while (count < level) {
            int r = random.nextInt(3);
            int c = random.nextInt(3);
            if (!emptyCells[r][c]) {
                emptyCells[r][c] = true;
                count++;
            }
        }
    }

    private void buildBoard() {
        gridBoard.removeAllViews();

        int cellSize = dpToPx(42);
        int smallSize = dpToPx(28);

        editTexts = new EditText[3][3];
        fixedTexts = new TextView[3][3];

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (emptyCells[row][col]) {
                    EditText et = new EditText(this);
                    et.setGravity(Gravity.CENTER);
                    et.setText(currentValues[row][col] == null ? "" : currentValues[row][col]);
                    et.setTextSize(16);

                    et.setWidth(cellSize);
                    et.setHeight(cellSize);

                    editTexts[row][col] = et;
                    fixedTexts[row][col] = null;
                    gridBoard.addView(et);
                } else {
                    TextView tv = new TextView(this);
                    tv.setText(String.valueOf(solution[row][col]));
                    tv.setGravity(Gravity.CENTER);
                    tv.setTextSize(18);

                    tv.setWidth(cellSize);
                    tv.setWidth(cellSize);

                    fixedTexts[row][col] = tv;
                    editTexts[row][col] = null;
                    gridBoard.addView(tv);
                }

                if (col < 2) {
                    gridBoard.addView(createSmallText("+", smallSize));
                } else {
                    gridBoard.addView(createSmallText("=", smallSize));
                    gridBoard.addView(createSmallText(String.valueOf(rowSums[row]), cellSize));
                }
            }

            if (row < 2) {
                for (int x = 0; x < 3; x++) {
                    gridBoard.addView(createSmallText("+", smallSize));

                    if (x < 2) {
                        gridBoard.addView(createSmallText(" ", smallSize));
                    } else {
                        gridBoard.addView(createSmallText(" ", smallSize));
                        gridBoard.addView(createSmallText(" ", cellSize));
                    }
                }
            }
        }

        for (int col = 0; col < 3; col++) {
            gridBoard.addView(createSmallText("=", smallSize));
            if (col < 2) {
                gridBoard.addView(createSmallText(" ", smallSize));
            }
        }

        gridBoard.addView(createSmallText(" ", cellSize));
        gridBoard.addView(createSmallText(" ", cellSize));

        for (int col = 0; col < 3; col++) {
            gridBoard.addView(createSmallText(String.valueOf(colSums[col]), cellSize));
            if (col < 2) {
                gridBoard.addView(createSmallText(" ", smallSize));
            }
        }
    }

    private TextView createSmallText(String text, int sizePx) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);

        tv.setWidth(sizePx);
        tv.setHeight(sizePx);
        return tv;
    }

    private void verifySolution() {
        saveCurrentInputsToArray();

        int[][] board = new int[3][3];
        Set<Integer> used = new HashSet<>();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (emptyCells[i][j]) {
                    String value = currentValues[i][j] == null ? "" : currentValues[i][j].trim();

                    if (value.isEmpty()) {
                        setMessage(getString(R.string.game_status_empty));
                        lastResultSuccess = false;
                        return;
                    }

                    int number;
                    try {
                        number = Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        setMessage(getString(R.string.game_status_nan));
                        lastResultSuccess = false;
                        return;
                    }

                    if (number == 0) {
                        setMessage(getString(R.string.game_status_less1));
                        lastResultSuccess = false;
                        return;
                    }

                    if (number > 9) {
                        setMessage(getString(R.string.game_status_larger9));
                        lastResultSuccess = false;
                        return;
                    }

                    board[i][j] = number;
                } else {
                    board[i][j] = solution[i][j];
                }

                if (used.contains(board[i][j])) {
                    setMessage(getString(R.string.game_status_once));
                    lastResultSuccess = false;
                    return;
                }
                used.add(board[i][j]);
            }
        }

        if (used.size() != 9) {
            setMessage(getString(R.string.game_status_all));
            lastResultSuccess = false;
            return;
        }

        for (int i = 0; i < 3; i++) {
            int rowSum = board[i][0] + board[i][1] + board[i][2];
            if (rowSum != rowSums[i]) {
                setMessage(getString(R.string.game_status_incorrect_sum2));
                lastResultSuccess = false;
                return;
            }
        }

        for (int j = 0; j < 3; j++) {
            int colSum = board[0][j] + board[1][j] + board[2][j];
            if (colSum != colSums[j]) {
                setMessage(getString(R.string.game_status_incorrect_sum));
                lastResultSuccess = false;
                return;
            }
        }

        setMessage(getString(R.string.game_status_success));
        lastResultSuccess = true;
    }

    private void setMessage(String message) {
        lastMessage = message;
        tvMessage.setText(message);
    }

    private void saveCurrentInputsToArray() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (emptyCells[i][j] && editTexts[i][j] != null) {
                    currentValues[i][j] = editTexts[i][j].getText().toString();
                }
            }
        }
    }

    private void restoreState(Bundle savedInstanceState) {
        level = savedInstanceState.getInt("level", 1);
        lastResultSuccess = savedInstanceState.getBoolean("last_result_success", false);
        lastMessage = savedInstanceState.getString("last_message", " ");

        for (int i = 0; i < 3; i++) {
            rowSums[i] = savedInstanceState.getInt("rowSum_" + i, 0);
            colSums[i] = savedInstanceState.getInt("colSum_" + i, 0);
            for (int j = 0; j < 3; j++) {
                solution[i][j] = savedInstanceState.getInt("solution_" + i + "_" + j, 0);
                emptyCells[i][j] = savedInstanceState.getBoolean("empty_" + i + "_" + j, false);
                currentValues[i][j] = savedInstanceState.getString("value_" + i + "_" + j, "");
            }
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        saveCurrentInputsToArray();

        outState.putInt("level", level);
        outState.putBoolean("last_result_success", lastResultSuccess);
        outState.putString("last_message", lastMessage);

        for (int i = 0; i < 3; i++) {
            outState.putInt("rowSum_" + i, rowSums[i]);
            outState.putInt("colSum_" + i, colSums[i]);
            for (int j = 0; j < 3; j++) {
                outState.putInt("solution_" + i + "_" + j, solution[i][j]);
                outState.putBoolean("empty_" + i + "_" + j, emptyCells[i][j]);
                outState.putString("value_" + i + "_" + j, currentValues[i][j]);
            }
        }
    }
}