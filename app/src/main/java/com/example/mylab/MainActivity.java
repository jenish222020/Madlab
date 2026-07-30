package com.example.mylab;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private QuizViewModel viewModel;
    private LinearLayout layoutWelcome, layoutQuiz, layoutResult, layoutAnswerResult;
    private TextView tvQuestionNumber, tvTimer, tvScore, tvQuestion, tvFeedback;
    private TextView tvResultTitle, tvResultMessage, tvResultScore;
    private TextView tvResultQuestionNumber, tvResultQuestion, tvYourAnswer, tvCorrectAnswer, tvResultFeedback;
    private ProgressBar timerBar;
    private LinearLayout layoutOptions;
    private Button btnStart, btnNext, btnHome, btnPlayAgain, btnContinue;
    private MaterialCardView[] optionCards;
    private TextView[] optionTexts;
    private View[] optionViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        initViews();
        setupObservers();
        setupClickListeners();

        if (viewModel.getCurrentScreen().getValue() == QuizViewModel.Screen.QUIZ) {
            renderQuestion();
        }
    }

    private void initViews() {
        layoutWelcome = findViewById(R.id.layoutWelcome);
        layoutQuiz = findViewById(R.id.layoutQuiz);
        layoutAnswerResult = findViewById(R.id.layoutAnswerResult);
        layoutResult = findViewById(R.id.layoutResult);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvTimer = findViewById(R.id.tvTimer);
        tvScore = findViewById(R.id.tvScore);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultMessage = findViewById(R.id.tvResultMessage);
        tvResultScore = findViewById(R.id.tvResultScore);
        tvResultQuestionNumber = findViewById(R.id.tvResultQuestionNumber);
        tvResultQuestion = findViewById(R.id.tvResultQuestion);
        tvYourAnswer = findViewById(R.id.tvYourAnswer);
        tvCorrectAnswer = findViewById(R.id.tvCorrectAnswer);
        tvResultFeedback = findViewById(R.id.tvResultFeedback);
        timerBar = findViewById(R.id.timerBar);
        layoutOptions = findViewById(R.id.layoutOptions);
        btnStart = findViewById(R.id.btnStart);
        btnNext = findViewById(R.id.btnNext);
        btnContinue = findViewById(R.id.btnContinue);
        btnHome = findViewById(R.id.btnHome);
        btnPlayAgain = findViewById(R.id.btnPlayAgain);
    }

    private void setupClickListeners() {
        btnStart.setOnClickListener(v -> viewModel.startQuiz());
        btnNext.setOnClickListener(v -> {
            viewModel.nextQuestion();
            renderQuestion();
        });
        btnContinue.setOnClickListener(v -> {
            viewModel.nextQuestion();
            renderQuestion();
        });
        btnHome.setOnClickListener(v -> viewModel.goToWelcome());
        btnPlayAgain.setOnClickListener(v -> viewModel.restartQuiz());
    }

    private void setupObservers() {
        viewModel.getCurrentScreen().observe(this, screen -> {
            layoutWelcome.setVisibility(screen == QuizViewModel.Screen.WELCOME ? View.VISIBLE : View.GONE);
            layoutQuiz.setVisibility(screen == QuizViewModel.Screen.QUIZ ? View.VISIBLE : View.GONE);
            layoutAnswerResult.setVisibility(screen == QuizViewModel.Screen.ANSWER_RESULT ? View.VISIBLE : View.GONE);
            layoutResult.setVisibility(screen == QuizViewModel.Screen.RESULT ? View.VISIBLE : View.GONE);

            if (screen == QuizViewModel.Screen.QUIZ) {
                renderQuestion();
            } else if (screen == QuizViewModel.Screen.ANSWER_RESULT) {
                showAnswerResult();
            } else if (screen == QuizViewModel.Screen.RESULT) {
                showResults();
            } else if (screen == QuizViewModel.Screen.WELCOME) {
                Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
                layoutWelcome.startAnimation(fadeIn);
            }
        });

        viewModel.getTimerSeconds().observe(this, seconds -> {
            if (seconds != null) {
                tvTimer.setText(getString(R.string.timer_format, seconds));
            }
        });

        viewModel.getTimerWarning().observe(this, warning -> {
            if (Boolean.TRUE.equals(warning)) {
                tvTimer.setTextColor(ContextCompat.getColor(this, R.color.timer_warning));
                timerBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_timer_warning));
                tvTimer.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pulse));
            } else {
                tvTimer.setTextColor(ContextCompat.getColor(this, R.color.timer_normal));
                timerBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_timer));
                tvTimer.clearAnimation();
            }
        });

        viewModel.getTimerProgress().observe(this, progress -> {
            if (progress != null) {
                timerBar.setProgress(progress);
            }
        });

        viewModel.getScore().observe(this, score -> {
            if (score != null && tvScore != null) {
                tvScore.setText(getString(R.string.score_format, score));
            }
        });
    }

    private void renderQuestion() {
        QuizViewModel.Question q = viewModel.getCurrentQuestion();
        int index = viewModel.getCurrentQuestionIndex().getValue();
        int total = viewModel.getTotalQuestions();

        tvQuestionNumber.setText(getString(R.string.question_format, index + 1, total));
        tvQuestion.setText(q.getText());
        tvFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        timerBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_timer));

        layoutOptions.removeAllViews();
        String[] options = q.getOptions();
        optionCards = new MaterialCardView[options.length];
        optionTexts = new TextView[options.length];
        optionViews = new View[options.length];

        for (int i = 0; i < options.length; i++) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    getResources().getDimensionPixelSize(R.dimen.option_min_height));
            params.topMargin = getResources().getDimensionPixelSize(R.dimen.spacing_small);
            card.setLayoutParams(params);
            card.setCardElevation(getResources().getDimension(R.dimen.elevation_low));
            card.setRadius(getResources().getDimension(R.dimen.corner_medium));
            card.setContentPadding(
                    getResources().getDimensionPixelSize(R.dimen.spacing_medium),
                    getResources().getDimensionPixelSize(R.dimen.spacing_small),
                    getResources().getDimensionPixelSize(R.dimen.spacing_medium),
                    getResources().getDimensionPixelSize(R.dimen.spacing_small));
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface));
            card.setStrokeWidth(2);
            card.setStrokeColor(ContextCompat.getColor(this, R.color.option_border));
            card.setClickable(true);
            card.setFocusable(true);
            card.setId(View.generateViewId());

            TextView tv = new TextView(this);
            tv.setText(options[i]);
            tv.setTextSize(16);
            tv.setTextColor(ContextCompat.getColor(this, R.color.on_surface));
            tv.setGravity(View.TEXT_ALIGNMENT_CENTER);

            card.addView(tv);

            final int optionIndex = i;
            card.setOnClickListener(v -> viewModel.selectOption(optionIndex));

            layoutOptions.addView(card);
            optionCards[i] = card;
            optionTexts[i] = tv;
            optionViews[i] = card;

            card.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_in));
        }

        Integer selected = viewModel.getSelectedOption().getValue();
        Integer correct = viewModel.getCorrectOption().getValue();
        Boolean answered = viewModel.getAnswered().getValue();

        if (Boolean.TRUE.equals(answered)) {
            showAnswerFeedback(selected, correct);
        }
    }

    private void showAnswerFeedback(Integer selected, Integer correct) {
        if (selected == null || correct == null || optionCards == null) return;

        for (int i = 0; i < optionCards.length; i++) {
            optionCards[i].setClickable(false);
            optionCards[i].setFocusable(false);
        }

        boolean isCorrect = selected == correct;

        if (isCorrect && selected >= 0) {
            highlightOption(selected, R.color.correct_light, R.color.correct);
            tvFeedback.setText(R.string.correct_feedback);
            tvFeedback.setTextColor(ContextCompat.getColor(this, R.color.correct));
            tvFeedback.setVisibility(View.VISIBLE);
            optionCards[selected].animate().scaleX(1.05f).scaleY(1.05f)
                    .setDuration(150).withEndAction(() ->
                            optionCards[selected].animate().scaleX(1f).scaleY(1f)
                                    .setDuration(100).start()).start();
        } else {
            if (selected >= 0) {
                highlightOption(selected, R.color.wrong_light, R.color.wrong);
                optionCards[selected].startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake));
            }
            if (correct >= 0) {
                highlightOption(correct, R.color.correct_light, R.color.correct);
            }
            if (selected == -1) {
                tvFeedback.setText(R.string.time_up);
                highlightOption(correct, R.color.correct_light, R.color.correct);
            } else {
                tvFeedback.setText(R.string.wrong_feedback);
            }
            tvFeedback.setTextColor(ContextCompat.getColor(this, R.color.wrong));
            tvFeedback.setVisibility(View.VISIBLE);
        }

        btnNext.setText(
                viewModel.getCurrentQuestionIndex().getValue() + 1 >= viewModel.getTotalQuestions()
                        ? R.string.btn_finish : R.string.btn_next);
        btnNext.setVisibility(View.VISIBLE);
        btnNext.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_in));
    }

    private void highlightOption(int index, int bgColorRes, int strokeColorRes) {
        if (index < 0 || index >= optionCards.length) return;
        optionCards[index].setCardBackgroundColor(ContextCompat.getColor(this, bgColorRes));
        optionCards[index].setStrokeColor(ContextCompat.getColor(this, strokeColorRes));
        optionCards[index].setStrokeWidth(3);

        int targetColor = ContextCompat.getColor(this, strokeColorRes);
        int startColor = ContextCompat.getColor(this, R.color.option_border);
        ValueAnimator colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), startColor, targetColor);
        colorAnim.setDuration(300);
        colorAnim.addUpdateListener(animator ->
                optionCards[index].setStrokeColor((int) animator.getAnimatedValue()));
        colorAnim.start();
    }

    private void showAnswerResult() {
        QuizViewModel.Question q = viewModel.getCurrentQuestion();
        int index = viewModel.getCurrentQuestionIndex().getValue();
        int total = viewModel.getTotalQuestions();
        int selected = viewModel.getSelectedOption().getValue();
        int correct = viewModel.getCorrectOption().getValue();

        tvResultQuestionNumber.setText(getString(R.string.question_format, index + 1, total));
        tvResultQuestion.setText(q.getText());
        tvCorrectAnswer.setText(q.getOptions()[correct]);

        boolean isCorrect = selected == correct;
        boolean timedOut = selected == -1;

        if (timedOut) {
            tvYourAnswer.setText(R.string.time_up);
            tvYourAnswer.setBackgroundResource(R.drawable.bg_option_wrong);
            tvResultFeedback.setText(R.string.time_up);
            tvResultFeedback.setTextColor(ContextCompat.getColor(this, R.color.wrong));
        } else {
            tvYourAnswer.setText(q.getOptions()[selected]);
            if (isCorrect) {
                tvYourAnswer.setBackgroundResource(R.drawable.bg_option_correct);
                tvResultFeedback.setText(R.string.correct_feedback);
                tvResultFeedback.setTextColor(ContextCompat.getColor(this, R.color.correct));
            } else {
                tvYourAnswer.setBackgroundResource(R.drawable.bg_option_wrong);
                tvResultFeedback.setText(R.string.wrong_feedback);
                tvResultFeedback.setTextColor(ContextCompat.getColor(this, R.color.wrong));
            }
        }

        tvCorrectAnswer.setBackgroundResource(R.drawable.bg_option_correct);

        btnContinue.setText(
                index + 1 >= total
                        ? R.string.btn_finish : R.string.btn_next);

        layoutAnswerResult.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_in));
    }

    private void showResults() {
        int score = viewModel.getScore().getValue();
        int total = viewModel.getTotalQuestions();

        tvResultScore.setText(getString(R.string.result_score_format, score, total));

        float pct = (float) score / total;
        String msg;
        if (pct == 1f) msg = getString(R.string.result_perfect);
        else if (pct >= 0.8f) msg = getString(R.string.result_great);
        else if (pct >= 0.6f) msg = getString(R.string.result_good);
        else msg = getString(R.string.result_try_again);
        tvResultMessage.setText(msg);

        layoutResult.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_in));
    }
}
