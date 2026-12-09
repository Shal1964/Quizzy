package id.ac.binus.quizzy.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import id.ac.binus.quizzy.models.QuizHistory;
import id.ac.binus.quizzy.models.User;
import id.ac.binus.quizzy.models.WrongAnswer;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "quizzy.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_QUIZ_HISTORY = "quiz_history";
    public static final String TABLE_WRONG_ANSWERS = "wrong_answers";

    public static final String COL_ID = "id";

    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_PHONE = "phone";

    public static final String COL_USER_ID = "user_id";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DIFFICULTY = "difficulty";
    public static final String COL_SCORE = "score";
    public static final String COL_TOTAL = "total";
    public static final String COL_PLAYED_AT = "played_at";

    public static final String COL_HISTORY_ID = "history_id";
    public static final String COL_QUESTION = "question";
    public static final String COL_USER_ANSWER = "user_answer";
    public static final String COL_CORRECT_ANSWER = "correct_answer";

    // =========================
    // CREATE TABLE
    // =========================

    private static final String CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_EMAIL + " TEXT UNIQUE NOT NULL, "
                    + COL_PASSWORD + " TEXT NOT NULL, "
                    + COL_PHONE + " TEXT)";

    private static final String CREATE_QUIZ_HISTORY =
            "CREATE TABLE " + TABLE_QUIZ_HISTORY + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_USER_ID + " INTEGER, "
                    + COL_CATEGORY + " TEXT, "
                    + COL_DIFFICULTY + " TEXT, "
                    + COL_SCORE + " INTEGER, "
                    + COL_TOTAL + " INTEGER, "
                    + COL_PLAYED_AT + " TEXT, "
                    + "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES "
                    + TABLE_USERS + "(" + COL_ID + "))";

    private static final String CREATE_WRONG_ANSWERS =
            "CREATE TABLE " + TABLE_WRONG_ANSWERS + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_HISTORY_ID + " INTEGER, "
                    + COL_QUESTION + " TEXT, "
                    + COL_USER_ANSWER + " TEXT, "
                    + COL_CORRECT_ANSWER + " TEXT, "
                    + "FOREIGN KEY(" + COL_HISTORY_ID + ") REFERENCES "
                    + TABLE_QUIZ_HISTORY + "(" + COL_ID + "))";

    public DatabaseHelper(Context context) {
        super(
                context.getApplicationContext(),
                DATABASE_NAME,
                null,
                DATABASE_VERSION
        );
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_QUIZ_HISTORY);
        db.execSQL(CREATE_WRONG_ANSWERS);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // Child tables first, because of the foreign keys
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WRONG_ANSWERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZ_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        onCreate(db);
    }

    // =========================
    // USER MANAGEMENT
    // =========================

    public boolean registerUser(
            String email,
            String password,
            String phone
    ) {
        ContentValues values = new ContentValues();

        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        values.put(COL_PHONE, phone);

        try (SQLiteDatabase db = getWritableDatabase()) {
            return db.insert(TABLE_USERS, null, values) != -1;
        }
    }

    public boolean isEmailExists(String email) {

        try (
                SQLiteDatabase db = getReadableDatabase();
                Cursor cursor = db.query(
                        TABLE_USERS,
                        new String[]{COL_ID},
                        COL_EMAIL + " = ?",
                        new String[]{email},
                        null,
                        null,
                        null
                )
        ) {
            return cursor.moveToFirst();
        }
    }

    public User checkLogin(String email, String password) {

        return findUser(
                COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{email, password}
        );
    }

    public User getUserById(int id) {

        return findUser(
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    private User findUser(String selection, String[] selectionArgs) {

        try (
                SQLiteDatabase db = getReadableDatabase();
                Cursor cursor = db.query(
                        TABLE_USERS,
                        null,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        null
                )
        ) {

            if (!cursor.moveToFirst()) {
                return null;
            }

            return new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE))
            );
        }
    }

    // =========================
    // INSERT QUIZ HISTORY
    // =========================

    public long insertQuizHistory(
            int userId,
            String category,
            String difficulty,
            int score,
            int total
    ) {

        String now = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.US
        ).format(new Date());

        ContentValues values = new ContentValues();

        values.put(COL_USER_ID, userId);
        values.put(COL_CATEGORY, category);
        values.put(COL_DIFFICULTY, difficulty);
        values.put(COL_SCORE, score);
        values.put(COL_TOTAL, total);
        values.put(COL_PLAYED_AT, now);

        try (SQLiteDatabase db = getWritableDatabase()) {
            return db.insert(TABLE_QUIZ_HISTORY, null, values);
        }
    }

    // =========================
    // INSERT WRONG ANSWER
    // =========================

    public void insertWrongAnswer(
            long historyId,
            String question,
            String userAnswer,
            String correctAnswer
    ) {

        ContentValues values = new ContentValues();

        values.put(COL_HISTORY_ID, historyId);
        values.put(COL_QUESTION, question);
        values.put(COL_USER_ANSWER, userAnswer);
        values.put(COL_CORRECT_ANSWER, correctAnswer);

        try (SQLiteDatabase db = getWritableDatabase()) {
            db.insert(TABLE_WRONG_ANSWERS, null, values);
        }
    }

    // =========================
    // COUNT WRONG ANSWERS
    // =========================

    private int getWrongAnswerCount(
            SQLiteDatabase db,
            int historyId
    ) {

        String query =
                "SELECT COUNT(*) FROM " + TABLE_WRONG_ANSWERS
                        + " WHERE " + COL_HISTORY_ID + " = ?";

        try (
                Cursor cursor = db.rawQuery(
                        query,
                        new String[]{String.valueOf(historyId)}
                )
        ) {

            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }

    // =========================
    // GET HISTORY BY USER
    // =========================

    public List<QuizHistory> getHistoryByUser(int userId) {

        return queryHistory(
                COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                COL_PLAYED_AT + " DESC, " + COL_ID + " DESC",
                null
        );
    }

    // =========================
    // GET HISTORY BY ID
    // =========================

    public QuizHistory getHistoryById(
            int historyId,
            int userId
    ) {

        String selection =
                COL_ID + " = ? AND " + COL_USER_ID + " = ?";

        String[] selectionArgs = {
                String.valueOf(historyId),
                String.valueOf(userId)
        };

        try (
                SQLiteDatabase db = getReadableDatabase();
                Cursor cursor = db.query(
                        TABLE_QUIZ_HISTORY,
                        null,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        null
                )
        ) {

            if (!cursor.moveToFirst()) {
                return null;
            }

            QuizHistory history = new QuizHistory(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DIFFICULTY)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_SCORE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAYED_AT))
            );

            // Hitung jawaban benar
            int wrongCount = getWrongAnswerCount(db, historyId);

            int correctCount = Math.max(
                    0,
                    history.getTotal() - wrongCount
            );

            history.setCorrectCount(correctCount);

            return history;
        }
    }

    // =========================
    // LEADERBOARD
    // =========================

    public List<QuizHistory> getLeaderboard(String category) {

        String selection = category == null
                ? null
                : COL_CATEGORY + " = ?";

        String[] selectionArgs = category == null
                ? null
                : new String[]{category};

        // Equal scores: whoever got there first ranks higher
        return queryHistory(
                selection,
                selectionArgs,
                COL_SCORE + " DESC, " + COL_PLAYED_AT + " ASC",
                "10"
        );
    }

    // =========================
    // QUERY HISTORY
    // =========================

    private List<QuizHistory> queryHistory(
            String selection,
            String[] selectionArgs,
            String orderBy,
            String limit
    ) {

        List<QuizHistory> list = new ArrayList<>();

        try (
                SQLiteDatabase db = getReadableDatabase();
                Cursor cursor = db.query(
                        TABLE_QUIZ_HISTORY,
                        null,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        orderBy,
                        limit
                )
        ) {

            while (cursor.moveToNext()) {

                QuizHistory history = new QuizHistory(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DIFFICULTY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_SCORE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAYED_AT))
                );

                // Hitung jawaban benar untuk setiap riwayat
                int wrongCount = getWrongAnswerCount(
                        db,
                        history.getId()
                );

                int correctCount = Math.max(
                        0,
                        history.getTotal() - wrongCount
                );

                history.setCorrectCount(correctCount);

                list.add(history);
            }
        }

        return list;
    }

    // =========================
    // GET WRONG ANSWERS BY HISTORY
    // =========================

    public List<WrongAnswer> getWrongAnswersByHistory(int historyId) {

        List<WrongAnswer> list = new ArrayList<>();

        try (
                SQLiteDatabase db = getReadableDatabase();
                Cursor cursor = db.query(
                        TABLE_WRONG_ANSWERS,
                        null,
                        COL_HISTORY_ID + " = ?",
                        new String[]{String.valueOf(historyId)},
                        null,
                        null,
                        COL_ID + " ASC"
                )
        ) {

            while (cursor.moveToNext()) {

                list.add(new WrongAnswer(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_HISTORY_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_QUESTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ANSWER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CORRECT_ANSWER))
                ));
            }
        }

        return list;
    }
}
