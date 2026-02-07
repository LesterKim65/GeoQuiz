package com.example.geoquiz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String KEY_INDEX = "index";
    private static final String KEY_SCORE = "score";
    private static final String KEY_ANSWERED = "answered";
    private static final int REQUEST_CODE_CHEAT = 0;

    private Button mTrueButton;
    private Button mFalseButton;
    private Button mNextButton;
    private Button mPreviousButton;
    private Button mCheatButton;
    private TextView mQuestionTextView;
    private TextView mScoreTextView;

    private QuestionBank mQuestionBank = new QuestionBank();
    private int mCurrentIndex = 0;
    private int mScore = 0;
    private boolean[] mAnswered;
    private boolean mCheated = false;

    private ActivityResultLauncher<Intent> mCheatLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            if (CheatActivity.wasAnswerShown(result.getData())) {
                                mCheated = true;
                                Toast.makeText(MainActivity.this, R.string.cheat_used_toast,
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate(Bundle) called");
        setContentView(R.layout.activity_main);

        // Initialize answered array
        mAnswered = new boolean[mQuestionBank.getQuestionCount()];

        mQuestionTextView = findViewById(R.id.question_text_view);
        mScoreTextView = findViewById(R.id.score_text_view);
        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        mNextButton = findViewById(R.id.next_button);
        mPreviousButton = findViewById(R.id.previous_button);
        mCheatButton = findViewById(R.id.cheat_button);

        // Restore saved state
        if (savedInstanceState != null) {
            mCurrentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            mScore = savedInstanceState.getInt(KEY_SCORE, 0);
            boolean[] savedAnswered = savedInstanceState.getBooleanArray(KEY_ANSWERED);
            if (savedAnswered != null) {
                mAnswered = savedAnswered;
            }
        }

        mTrueButton.setOnClickListener(v -> checkAnswer(true));
        mFalseButton.setOnClickListener(v -> checkAnswer(false));
        mNextButton.setOnClickListener(v -> {
            mCheated = false;
            mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.getQuestionCount();
            updateQuestion();
        });
        mPreviousButton.setOnClickListener(v -> {
            mCheated = false;
            mCurrentIndex = (mCurrentIndex - 1 + mQuestionBank.getQuestionCount())
                    % mQuestionBank.getQuestionCount();
            updateQuestion();
        });
        mCheatButton.setOnClickListener(v -> {
            boolean answerIsTrue = mQuestionBank.getQuestion(mCurrentIndex).getAnswerIsTrue();
            Intent intent = CheatActivity.newIntent(MainActivity.this, answerIsTrue);
            mCheatLauncher.launch(intent);
        });

        updateQuestion();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() called");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() called");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() called");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() called");
    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {
        super.onSaveInstanceState(savedInstanceState);
        Log.d(TAG, "onSaveInstanceState() called");
        savedInstanceState.putInt(KEY_INDEX, mCurrentIndex);
        savedInstanceState.putInt(KEY_SCORE, mScore);
        savedInstanceState.putBooleanArray(KEY_ANSWERED, mAnswered);
    }

    private void updateQuestion() {
        Log.d(TAG, "updateQuestion() called with index: " + mCurrentIndex);

        Question question = mQuestionBank.getQuestion(mCurrentIndex);
        mQuestionTextView.setText(question.getTextResId());
        updateScoreDisplay();

        // Update button states
        if (mAnswered[mCurrentIndex]) {
            mTrueButton.setEnabled(false);
            mFalseButton.setEnabled(false);
        } else {
            mTrueButton.setEnabled(true);
            mFalseButton.setEnabled(true);
        }
    }

    private void checkAnswer(boolean userAnswer) {
        Question question = mQuestionBank.getQuestion(mCurrentIndex);

        // Prevent answering if already answered
        if (mAnswered[mCurrentIndex]) {
            Toast.makeText(this, R.string.already_answered_toast,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Mark question as answered
        mAnswered[mCurrentIndex] = true;
        question.setAnswered(true);

        // Check answer
        boolean answerIsTrue = question.getAnswerIsTrue();
        int messageResId = 0;

        if (userAnswer == answerIsTrue) {
            messageResId = R.string.correct_toast;
            // Only increment score if not cheated
            if (!mCheated) {
                mScore++;
            }
        } else {
            messageResId = R.string.incorrect_toast;
        }

        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
        updateScoreDisplay();

        // Disable answer buttons
        mTrueButton.setEnabled(false);
        mFalseButton.setEnabled(false);

        Log.d(TAG, "checkAnswer() - User: " + userAnswer + ", Correct: " + answerIsTrue +
                ", Score: " + mScore);

        // Check if quiz is complete
        checkQuizComplete();
    }

    private void updateScoreDisplay() {
        int totalAnswered = 0;
        for (boolean answered : mAnswered) {
            if (answered) totalAnswered++;
        }
        String scoreText = "Score: " + mScore + "/" + totalAnswered;
        mScoreTextView.setText(scoreText);
    }

    private void checkQuizComplete() {
        int totalAnswered = 0;
        for (boolean answered : mAnswered) {
            if (answered) totalAnswered++;
        }

        if (totalAnswered == mQuestionBank.getQuestionCount()) {
            String message = getString(R.string.quiz_complete_toast) + mScore + "/" +
                    mQuestionBank.getQuestionCount();
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            Log.d(TAG, "Quiz completed with score: " + mScore);
        }
    }
}
