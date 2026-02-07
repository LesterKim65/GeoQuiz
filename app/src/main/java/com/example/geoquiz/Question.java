package com.example.geoquiz;

public class Question {
    private int mTextResId;
    private boolean mAnswerIsTrue;
    private boolean mAnswered;

    public Question(int textResId, boolean answerIsTrue) {
        mTextResId = textResId;
        mAnswerIsTrue = answerIsTrue;
        mAnswered = false;
    }

    public int getTextResId() {
        return mTextResId;
    }

    public boolean getAnswerIsTrue() {
        return mAnswerIsTrue;
    }

    public boolean isAnswered() {
        return mAnswered;
    }

    public void setAnswered(boolean answered) {
        mAnswered = answered;
    }
}
