package com.kumar.quiz_app;

import android.os.Bundle;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    LinearLayout layout;

    TextView question, answer, counter;
    Button showBtn;

    ArrayList<String[]> cards = new ArrayList<>();

    int index = 0;
    boolean answerVisible = false;

    SharedPreferences prefs;

    // MCQ QUESTIONS
    String[][] mcqQuestions = {
        {"What is Java?",
         "Programming Language", "Database",
         "Browser", "Operating System", "A"},

        {"What is HTML?",
         "Programming Language", "Markup Language",
         "Database", "Compiler", "B"},

        {"What is CPU?",
         "Central Processing Unit", "Computer Power Unit",
         "Control Program Unit", "Central Process Utility", "A"},

        {"What is RAM?",
         "Read Access Memory", "Random Access Memory",
         "Run Access Memory", "Real Application Memory", "B"},

        {"Which language runs in browsers?",
         "C", "Java", "JavaScript", "Python", "C"}
    };

    int quizIndex = 0;
    int score = 0;
    boolean answered = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("QuizData", MODE_PRIVATE);

        loadCards();
        createHome();
    }


    // MAIN HOME SCREEN

    void createHome() {

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER);

        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("FLASHCARD QUIZ APP");
        title.setTextSize(27);
        title.setTextColor(Color.BLUE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        addSpace(30);

        Button flashcardBtn = makeButton("Flashcard Mode");
        layout.addView(flashcardBtn);

        flashcardBtn.setOnClickListener(v -> {
            index = 0;
            createFlashcard();
        });

        addSpace(15);

        Button quizBtn = makeButton("MCQ Quiz Mode");
        layout.addView(quizBtn);

        quizBtn.setOnClickListener(v -> startQuiz());

        addSpace(15);

        Button addBtn = makeButton("Add Flashcard");
        layout.addView(addBtn);

        addBtn.setOnClickListener(v -> showAddEditDialog(false));

        setContentView(layout);
    }


    // FLASHCARD SCREEN

    void createFlashcard() {

        if (cards.size() == 0) {
            Toast.makeText(this,
                    "No Flashcards Available",
                    Toast.LENGTH_SHORT).show();

            createHome();
            return;
        }

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 30, 25, 25);
        layout.setGravity(Gravity.CENTER);

        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("FLASHCARD MODE");
        title.setTextSize(25);
        title.setTextColor(Color.BLUE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        addSpace(20);

        counter = new TextView(this);
        counter.setTextSize(18);
        counter.setTextColor(Color.BLACK);
        counter.setGravity(Gravity.CENTER);

        layout.addView(counter);

        addSpace(25);

        question = new TextView(this);
        question.setTextSize(23);
        question.setTextColor(Color.BLACK);
        question.setGravity(Gravity.CENTER);
        question.setTypeface(null, Typeface.BOLD);

        layout.addView(question);

        addSpace(20);

        answer = new TextView(this);
        answer.setTextSize(20);
        answer.setTextColor(Color.rgb(0, 130, 0));
        answer.setGravity(Gravity.CENTER);

        layout.addView(answer);

        addSpace(25);

        showBtn = makeButton("Show Answer");
        layout.addView(showBtn);

        showBtn.setOnClickListener(v -> {

            answerVisible = !answerVisible;

            updateCard();
        });

        addSpace(15);

        Button previousBtn = makeButton("Previous");
        layout.addView(previousBtn);

        previousBtn.setOnClickListener(v -> {

            if (index > 0) {
                index--;
                answerVisible = false;
                updateCard();
            }
        });

        addSpace(10);

        Button nextBtn = makeButton("Next");
        layout.addView(nextBtn);

        nextBtn.setOnClickListener(v -> {

            if (index < cards.size() - 1) {
                index++;
                answerVisible = false;
                updateCard();
            }
        });

        addSpace(15);

        Button editBtn = makeButton("Edit Flashcard");
        layout.addView(editBtn);

        editBtn.setOnClickListener(v ->
                showAddEditDialog(true));

        addSpace(10);

        Button deleteBtn = makeButton("Delete Flashcard");
        layout.addView(deleteBtn);

        deleteBtn.setOnClickListener(v -> deleteCard());

        addSpace(10);

        Button addBtn = makeButton("Add Flashcard");
        layout.addView(addBtn);

        addBtn.setOnClickListener(v ->
                showAddEditDialog(false));

        addSpace(10);

        Button homeBtn = makeButton("Home");
        layout.addView(homeBtn);

        homeBtn.setOnClickListener(v -> createHome());

        updateCard();

        setContentView(layout);
    }


    // UPDATE FLASHCARD

    void updateCard() {

        if (cards.size() == 0) {
            createHome();
            return;
        }

        if (index >= cards.size()) {
            index = cards.size() - 1;
        }

        counter.setText(
                "Card " + (index + 1) + " / " + cards.size()
        );

        question.setText(cards.get(index)[0]);

        if (answerVisible) {

            answer.setText(cards.get(index)[1]);
            showBtn.setText("Hide Answer");

        } else {

            answer.setText("");
            showBtn.setText("Show Answer");
        }
    }


    // ADD OR EDIT FLASHCARD

    void showAddEditDialog(boolean isEdit) {

        if (isEdit && cards.size() == 0) {
            return;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(30, 15, 30, 10);

        EditText questionInput = new EditText(this);
        questionInput.setHint("Enter Question");

        EditText answerInput = new EditText(this);
        answerInput.setHint("Enter Answer");

        box.addView(questionInput);
        box.addView(answerInput);

        if (isEdit) {

            questionInput.setText(cards.get(index)[0]);
            answerInput.setText(cards.get(index)[1]);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Flashcard" : "Add Flashcard")
                .setView(box)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                String q = questionInput.getText().toString().trim();
                String a = answerInput.getText().toString().trim();

                if (q.isEmpty() || a.isEmpty()) {

                    Toast.makeText(this,
                            "Please enter Question and Answer",
                            Toast.LENGTH_SHORT).show();

                    return;
                }

                if (isEdit) {

                    cards.set(index, new String[]{q, a});

                } else {

                    cards.add(new String[]{q, a});
                    index = cards.size() - 1;
                }

                saveCards();

                dialog.dismiss();

                Toast.makeText(this,
                        "Flashcard Saved Successfully!",
                        Toast.LENGTH_SHORT).show();

                if (isEdit || !isEdit) {
                    createFlashcard();
                }
            });
        });

        dialog.show();
    }


    // DELETE FLASHCARD

    void deleteCard() {

        if (cards.size() == 0) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Flashcard")
                .setMessage("Are you sure you want to delete this card?")

                .setPositiveButton("Yes", (dialog, which) -> {

                    cards.remove(index);

                    if (index >= cards.size()) {
                        index = cards.size() - 1;
                    }

                    saveCards();

                    if (cards.size() == 0) {
                        createHome();
                    } else {
                        answerVisible = false;
                        createFlashcard();
                    }

                    Toast.makeText(this,
                            "Flashcard Deleted",
                            Toast.LENGTH_SHORT).show();
                })

                .setNegativeButton("No", null)
                .show();
    }


    // SAVE FLASHCARDS

    void saveCards() {

        JSONArray array = new JSONArray();

        for (String[] card : cards) {

            JSONArray item = new JSONArray();

            item.put(card[0]);
            item.put(card[1]);

            array.put(item);
        }

        prefs.edit()
                .putString("cards", array.toString())
                .apply();
    }


    // LOAD FLASHCARDS

    void loadCards() {

        String saved = prefs.getString("cards", null);

        if (saved != null) {

            try {

                JSONArray array = new JSONArray(saved);

                for (int i = 0; i < array.length(); i++) {

                    JSONArray item = array.getJSONArray(i);

                    cards.add(new String[]{
                            item.getString(0),
                            item.getString(1)
                    });
                }

            } catch (JSONException e) {

                cards.clear();
            }
        }

        if (cards.size() == 0) {

            cards.add(new String[]{
                    "What is Java?",
                    "Java is a Programming Language."
            });

            cards.add(new String[]{
                    "What is HTML?",
                    "HTML stands for HyperText Markup Language."
            });

            cards.add(new String[]{
                    "What is CPU?",
                    "CPU stands for Central Processing Unit."
            });

            cards.add(new String[]{
                    "What is RAM?",
                    "RAM stands for Random Access Memory."
            });

            saveCards();
        }
    }


    // START MCQ QUIZ

    void startQuiz() {

        quizIndex = 0;
        score = 0;
        answered = false;

        showMCQ();
    }


    // MCQ SCREEN

    void showMCQ() {

        if (quizIndex >= mcqQuestions.length) {
            showResult();
            return;
        }

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER);

        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("MCQ QUIZ");
        title.setTextSize(27);
        title.setTextColor(Color.BLUE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        addSpace(25);

        TextView count = new TextView(this);
        count.setText(
                "Question " + (quizIndex + 1)
                        + " / " + mcqQuestions.length
        );

        count.setTextSize(18);
        count.setTextColor(Color.BLACK);

        layout.addView(count);

        addSpace(25);

        TextView q = new TextView(this);
        q.setText(mcqQuestions[quizIndex][0]);
        q.setTextSize(22);
        q.setTextColor(Color.BLACK);
        q.setTypeface(null, Typeface.BOLD);
        q.setGravity(Gravity.CENTER);

        layout.addView(q);

        addSpace(25);

        String[] options = {
                mcqQuestions[quizIndex][1],
                mcqQuestions[quizIndex][2],
                mcqQuestions[quizIndex][3],
                mcqQuestions[quizIndex][4]
        };

        String[] letters = {"A", "B", "C", "D"};

        for (int i = 0; i < 4; i++) {

            final String selected = letters[i];

            Button optionBtn = makeButton(
                    letters[i] + ". " + options[i]
            );

            layout.addView(optionBtn);

            addSpace(10);

            optionBtn.setOnClickListener(v -> {

                if (answered) {
                    return;
                }

                answered = true;

                String correct = mcqQuestions[quizIndex][5];

                if (selected.equals(correct)) {

                    score++;

                    Toast.makeText(this,
                            "Correct Answer!",
                            Toast.LENGTH_SHORT).show();

                } else {

                    int correctNumber =
                            correct.charAt(0) - 'A';

                    Toast.makeText(this,
                            "Wrong! Correct Answer: "
                                    + options[correctNumber],
                            Toast.LENGTH_LONG).show();
                }

                addNextButton();
            });
        }

        addSpace(15);

        Button homeBtn = makeButton("Home");
        layout.addView(homeBtn);

        homeBtn.setOnClickListener(v -> createHome());

        setContentView(layout);
    }


    // NEXT QUESTION BUTTON

    void addNextButton() {

        Button nextBtn = makeButton("Next Question");

        layout.addView(nextBtn);

        nextBtn.setOnClickListener(v -> {

            quizIndex++;
            answered = false;

            showMCQ();
        });
    }


    // QUIZ RESULT

    void showResult() {

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER);

        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("QUIZ COMPLETED!");
        title.setTextSize(27);
        title.setTextColor(Color.BLUE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        addSpace(30);

        TextView result = new TextView(this);

        result.setText(
                "Your Score: " + score
                        + " / " + mcqQuestions.length
                        + "\n\nPercentage: "
                        + (score * 100 / mcqQuestions.length)
                        + "%"
        );

        result.setTextSize(25);
        result.setTextColor(Color.BLACK);
        result.setGravity(Gravity.CENTER);

        layout.addView(result);

        addSpace(30);

        Button restartBtn = makeButton("Restart Quiz");
        layout.addView(restartBtn);

        restartBtn.setOnClickListener(v -> startQuiz());

        addSpace(15);

        Button homeBtn = makeButton("Home");
        layout.addView(homeBtn);

        homeBtn.setOnClickListener(v -> createHome());

        setContentView(layout);
    }


    // BUTTON DESIGN

    Button makeButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(Color.WHITE);

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(40, 100, 200)
                )
        );

        return button;
    }


    // SPACE BETWEEN BUTTONS

    void addSpace(int height) {

        View space = new View(this);

        layout.addView(space,
                new LinearLayout.LayoutParams(
                        1, height
                ));
    }

}