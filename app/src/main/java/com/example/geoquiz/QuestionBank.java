package com.example.geoquiz;

public class QuestionBank {
    private Question[] mQuestions = new Question[] {
        new Question(R.string.question_asia, false),
        new Question(R.string.question_mideast, false),
        new Question(R.string.question_africa, false),
        new Question(R.string.question_americas, true),
        new Question(R.string.question_oceans, true),
    };

    public Question[] getQuestions() {
        return mQuestions;
    }

    public int getQuestionCount() {
        return mQuestions.length;
    }

    public Question getQuestion(int index) {
        if (index >= 0 && index < mQuestions.length) {
            return mQuestions[index];
        }
        return null;
    }
}
