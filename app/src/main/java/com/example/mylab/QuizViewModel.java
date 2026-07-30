package com.example.mylab;

import android.os.CountDownTimer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class QuizViewModel extends ViewModel {

    private final MutableLiveData<Screen> currentScreen = new MutableLiveData<>(Screen.WELCOME);
    private final MutableLiveData<Integer> currentQuestionIndex = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> score = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> timerSeconds = new MutableLiveData<>(15);
    private final MutableLiveData<Integer> selectedOption = new MutableLiveData<>(-1);
    private final MutableLiveData<Integer> correctOption = new MutableLiveData<>(-1);
    private final MutableLiveData<Boolean> answered = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> timerWarning = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> timerProgress = new MutableLiveData<>(100);

    private CountDownTimer countDownTimer;
    private final List<Question> questions;
    private static final int TOTAL_TIME = 15;

    public QuizViewModel() {
        questions = new ArrayList<>();
        questions.add(new Question("What is the capital of France?",
                new String[]{"Berlin", "Madrid", "Paris", "Rome"}, 2));
        questions.add(new Question("What is the capital of Japan?",
                new String[]{"Seoul", "Beijing", "Bangkok", "Tokyo"}, 3));
        questions.add(new Question("What is the capital of Australia?",
                new String[]{"Sydney", "Melbourne", "Canberra", "Perth"}, 2));
        questions.add(new Question("What is the capital of Egypt?",
                new String[]{"Cairo", "Lagos", "Nairobi", "Casablanca"}, 0));
        questions.add(new Question("What is the capital of Brazil?",
                new String[]{"Rio de Janeiro", "São Paulo", "Brasília", "Salvador"}, 2));
        questions.add(new Question("What is the capital of Canada?",
                new String[]{"Toronto", "Vancouver", "Montreal", "Ottawa"}, 3));
        questions.add(new Question("What is the capital of India?",
                new String[]{"Mumbai", "New Delhi", "Kolkata", "Chennai"}, 1));
        questions.add(new Question("What is the capital of Germany?",
                new String[]{"Munich", "Hamburg", "Berlin", "Frankfurt"}, 2));
        questions.add(new Question("What is the capital of South Korea?",
                new String[]{"Busan", "Incheon", "Daegu", "Seoul"}, 3));
        questions.add(new Question("What is the capital of Argentina?",
                new String[]{"Buenos Aires", "Santiago", "Lima", "Bogotá"}, 0));
    }

    public LiveData<Screen> getCurrentScreen() { return currentScreen; }
    public LiveData<Integer> getCurrentQuestionIndex() { return currentQuestionIndex; }
    public LiveData<Integer> getScore() { return score; }
    public LiveData<Integer> getTimerSeconds() { return timerSeconds; }
    public LiveData<Integer> getSelectedOption() { return selectedOption; }
    public LiveData<Integer> getCorrectOption() { return correctOption; }
    public LiveData<Boolean> getAnswered() { return answered; }
    public LiveData<Boolean> getTimerWarning() { return timerWarning; }
    public LiveData<Integer> getTimerProgress() { return timerProgress; }
    public Question getCurrentQuestion() { return questions.get(currentQuestionIndex.getValue()); }
    public int getTotalQuestions() { return questions.size(); }

    public void startQuiz() {
        currentQuestionIndex.setValue(0);
        score.setValue(0);
        currentScreen.setValue(Screen.QUIZ);
        startTimer();
    }

    public void selectOption(int optionIndex) {
        if (Boolean.TRUE.equals(answered.getValue())) return;

        selectedOption.setValue(optionIndex);
        Question q = getCurrentQuestion();
        correctOption.setValue(q.getCorrectIndex());
        answered.setValue(true);

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        if (optionIndex == q.getCorrectIndex()) {
            score.setValue(score.getValue() + 1);
        }

        currentScreen.setValue(Screen.ANSWER_RESULT);
    }

    public void nextQuestion() {
        int next = currentQuestionIndex.getValue() + 1;
        if (next >= questions.size()) {
            currentScreen.setValue(Screen.RESULT);
        } else {
            currentQuestionIndex.setValue(next);
            resetQuestion();
            currentScreen.setValue(Screen.QUIZ);
            startTimer();
        }
    }

    public void restartQuiz() {
        currentQuestionIndex.setValue(0);
        score.setValue(0);
        resetQuestion();
        currentScreen.setValue(Screen.QUIZ);
        startTimer();
    }

    public void goToWelcome() {
        if (countDownTimer != null) countDownTimer.cancel();
        currentScreen.setValue(Screen.WELCOME);
    }

    private void resetQuestion() {
        selectedOption.setValue(-1);
        correctOption.setValue(-1);
        answered.setValue(false);
        timerWarning.setValue(false);
        timerSeconds.setValue(TOTAL_TIME);
        timerProgress.setValue(100);
    }

    private void startTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        timerWarning.setValue(false);

        countDownTimer = new CountDownTimer(TOTAL_TIME * 1000L, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) Math.ceil(millisUntilFinished / 1000.0);
                timerSeconds.setValue(seconds);
                timerProgress.setValue((int) (millisUntilFinished * 100 / (TOTAL_TIME * 1000L)));
                if (seconds <= 5 && !Boolean.TRUE.equals(timerWarning.getValue())) {
                    timerWarning.setValue(true);
                }
            }

            @Override
            public void onFinish() {
                timerSeconds.setValue(0);
                timerProgress.setValue(0);
                if (!Boolean.TRUE.equals(answered.getValue())) {
                    selectedOption.setValue(-1);
                    correctOption.setValue(getCurrentQuestion().getCorrectIndex());
                    answered.setValue(true);
                    currentScreen.setValue(Screen.ANSWER_RESULT);
                }
            }
        }.start();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    public static class Question {
        private final String text;
        private final String[] options;
        private final int correctIndex;

        public Question(String text, String[] options, int correctIndex) {
            this.text = text;
            this.options = options;
            this.correctIndex = correctIndex;
        }

        public String getText() { return text; }
        public String[] getOptions() { return options; }
        public int getCorrectIndex() { return correctIndex; }
    }

    public enum Screen {
        WELCOME, QUIZ, ANSWER_RESULT, RESULT
    }
}
