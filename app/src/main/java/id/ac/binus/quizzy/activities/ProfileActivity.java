package id.ac.binus.quizzy.activities;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.database.DatabaseHelper;
import id.ac.binus.quizzy.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private int userId;

    // Profile views
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView btnEditName;
    private TextView btnEditEmail;

    private EditText etProfileName;
    private EditText etProfileEmail;
    private EditText etProfilePhone;

    // Progress views
    private TextView tvQuizPlayed;
    private TextView tvHighestScore;

    // Buttons
    private MaterialButton btnLogout;
    private MaterialButton btnDelete;

    // Bottom navigation
    private BottomNavigationView bottomNavigation;

    // SharedPreferences untuk menyimpan nama pengguna
    private SharedPreferences profilePreferences;

    private String currentEmail = "";
    private String currentPhone = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        profilePreferences = getSharedPreferences(
                "quizzy_profile_preferences",
                MODE_PRIVATE
        );

        userId = sessionManager.getUserId();

        // Pastikan pengguna sudah login
        if (!sessionManager.isLoggedIn() || userId == -1) {
            goToLogin();
            return;
        }

        initializeViews();
        setupListeners();
        setupBottomNavigation();
    }

    private void initializeViews() {

        // Profile information
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);

        etProfileName = findViewById(R.id.etProfileName);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfilePhone = findViewById(R.id.etProfilePhone);

        btnEditName = findViewById(R.id.btnEditName);
        btnEditEmail = findViewById(R.id.btnEditEmail);

        // Progress
        tvQuizPlayed = findViewById(R.id.tvQuizPlayed);
        tvHighestScore = findViewById(R.id.tvHighestScore);

        // Buttons
        btnLogout = findViewById(R.id.btnLogout);
        btnDelete = findViewById(R.id.btnDelete);

        // Bottom navigation
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sessionManager == null || databaseHelper == null) {
            return;
        }

        if (!sessionManager.isLoggedIn() || userId == -1) {
            goToLogin();
            return;
        }

        loadProfileData();
        loadProgressData();
    }

    private void loadProfileData() {

        String email = sessionManager.getEmail();
        String phone = "";

        String[] columns = {
                DatabaseHelper.COL_EMAIL,
                DatabaseHelper.COL_PHONE
        };

        String selection =
                DatabaseHelper.COL_ID + " = ?";

        String[] selectionArgs = {
                String.valueOf(userId)
        };

        try (SQLiteDatabase db = databaseHelper.getReadableDatabase();
             Cursor cursor = db.query(
                     DatabaseHelper.TABLE_USERS,
                     columns,
                     selection,
                     selectionArgs,
                     null,
                     null,
                     null
             )) {

            if (cursor.moveToFirst()) {

                int emailIndex = cursor.getColumnIndexOrThrow(
                        DatabaseHelper.COL_EMAIL
                );

                int phoneIndex = cursor.getColumnIndexOrThrow(
                        DatabaseHelper.COL_PHONE
                );

                email = cursor.getString(emailIndex);
                phone = cursor.getString(phoneIndex);
            }

        } catch (Exception e) {
            Log.e(TAG, "Failed to load profile data", e);
            Toast.makeText(
                    this,
                    "Failed to load profile information",
                    Toast.LENGTH_SHORT
            ).show();
        }

        currentEmail = email == null ? "" : email;
        currentPhone = phone == null ? "" : phone;

        String nameKey = "profile_name_" + userId;

        String savedName = profilePreferences.getString(
                nameKey,
                ""
        );

        if (savedName == null || savedName.trim().isEmpty()) {
            savedName = getNameFromEmail(currentEmail);
        }
        tvProfileName.setText(savedName);
        tvProfileEmail.setText(currentEmail);

        etProfileName.setText(savedName);
        etProfileEmail.setText(currentEmail);
        etProfilePhone.setText(currentPhone);
    }

    private String getNameFromEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return "Player";
        }

        String name = email.split("@")[0];

        name = name.replace(".", " ");
        name = name.replace("_", " ");

        if (name.isEmpty()) {
            return "Player";
        }

        String[] words = name.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) {
                continue;
            }

            result.append(
                    word.substring(0, 1).toUpperCase()
            );

            if (word.length() > 1) {
                result.append(
                        word.substring(1).toLowerCase()
                );
            }

            result.append(" ");
        }

        return result.toString().trim();
    }
    private void loadProgressData() {

        if (!sessionManager.isLoggedIn() || userId == -1) {
            return;
        }

        String query =
                "SELECT COUNT(*), COALESCE(MAX("
                        + DatabaseHelper.COL_SCORE
                        + "), 0) FROM "
                        + DatabaseHelper.TABLE_QUIZ_HISTORY
                        + " WHERE "
                        + DatabaseHelper.COL_USER_ID
                        + " = ?";

        try (SQLiteDatabase db = databaseHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery(
                     query,
                     new String[]{String.valueOf(userId)}
             )) {

            if (cursor.moveToFirst()) {

                int quizPlayed = cursor.getInt(0);
                int highestPoints = cursor.getInt(1);

                tvQuizPlayed.setText(
                        String.valueOf(quizPlayed)
                );

                tvHighestScore.setText(
                        String.valueOf(highestPoints)
                );
            }

        } catch (Exception e) {

            Log.e(TAG, "Failed to load progress data", e);

            tvQuizPlayed.setText("0");
            tvHighestScore.setText("0");
        }
    }

    private void setupListeners() {

        // Edit name
        btnEditName.setOnClickListener(v -> {
            showEditDialog(
                    "Edit Name",
                    etProfileName.getText().toString(),
                    InputType.TYPE_CLASS_TEXT,
                    this::updateName
            );
        });

        // Edit email
        btnEditEmail.setOnClickListener(v -> {
            showEditDialog(
                    "Edit Gmail",
                    currentEmail,
                    InputType.TYPE_CLASS_TEXT
                            | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                    this::updateEmail
            );
        });

        // Edit phone
        etProfilePhone.setOnClickListener(v -> {
            showEditDialog(
                    "Edit Phone Number",
                    currentPhone,
                    InputType.TYPE_CLASS_PHONE,
                    this::updatePhone
            );
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            showLogoutConfirmation();
        });

        // Delete account
        btnDelete.setOnClickListener(v -> {
            showDeleteConfirmation();
        });
    }

    private interface OnValueSaved {
        boolean save(String value);
    }

    private void showEditDialog(
            String title,
            String currentValue,
            int inputType,
            OnValueSaved onSave
    ) {

        EditText input = new EditText(this);

        input.setSingleLine(true);
        input.setInputType(inputType);
        input.setText(currentValue);
        input.setSelectAllOnFocus(true);

        int padding = (int) (
                20 * getResources().getDisplayMetrics().density
        );

        input.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener(v -> {

                String newValue = input.getText()
                        .toString()
                        .trim();

                if (onSave.save(newValue)) {
                    dialog.dismiss();
                }
            });
        });

        dialog.show();
    }

    private boolean updateName(String newName) {

        if (newName.isEmpty()) {

            Toast.makeText(
                    this,
                    "Name cannot be empty",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        String nameKey = "profile_name_" + userId;

        profilePreferences.edit()
                .putString(nameKey, newName)
                .apply();

        tvProfileName.setText(newName);
        etProfileName.setText(newName);

        Toast.makeText(
                this,
                "Name updated successfully",
                Toast.LENGTH_SHORT
        ).show();

        return true;
    }

    private boolean updateEmail(String newEmail) {

        if (newEmail.isEmpty()) {

            Toast.makeText(
                    this,
                    "Gmail cannot be empty",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {

            Toast.makeText(
                    this,
                    "Please enter a valid email address",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (newEmail.equalsIgnoreCase(currentEmail)) {
            return true;
        }

        String duplicateQuery =
                DatabaseHelper.COL_EMAIL + " = ? AND "
                        + DatabaseHelper.COL_ID + " != ?";

        String[] duplicateArgs = {
                newEmail,
                String.valueOf(userId)
        };

        try (SQLiteDatabase db = databaseHelper.getReadableDatabase();
             Cursor cursor = db.query(
                     DatabaseHelper.TABLE_USERS,
                     new String[]{DatabaseHelper.COL_ID},
                     duplicateQuery,
                     duplicateArgs,
                     null,
                     null,
                     null
             )) {

            if (cursor.moveToFirst()) {

                Toast.makeText(
                        this,
                        "Email is already registered",
                        Toast.LENGTH_SHORT
                ).show();

                return false;
            }

        } catch (Exception e) {

            Log.e(TAG, "Failed to check email", e);

            Toast.makeText(
                    this,
                    "Failed to check email",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        // Update email di SQLite.
        ContentValues values = new ContentValues();

        values.put(
                DatabaseHelper.COL_EMAIL,
                newEmail
        );

        try (SQLiteDatabase db = databaseHelper.getWritableDatabase()) {

            int updated = db.update(
                    DatabaseHelper.TABLE_USERS,
                    values,
                    DatabaseHelper.COL_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );

            if (updated <= 0) {

                Toast.makeText(
                        this,
                        "Failed to update email",
                        Toast.LENGTH_SHORT
                ).show();

                return false;
            }

        } catch (Exception e) {

            Log.e(TAG, "Failed to update email", e);

            Toast.makeText(
                    this,
                    "Failed to update email",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        sessionManager.saveLogin(userId, newEmail);

        currentEmail = newEmail;

        tvProfileEmail.setText(newEmail);
        etProfileEmail.setText(newEmail);

        String nameKey = "profile_name_" + userId;

        String savedName = profilePreferences.getString(
                nameKey,
                ""
        );

        if (savedName == null || savedName.trim().isEmpty()) {

            String defaultName = getNameFromEmail(newEmail);

            tvProfileName.setText(defaultName);
            etProfileName.setText(defaultName);
        }

        Toast.makeText(
                this,
                "Gmail updated successfully",
                Toast.LENGTH_SHORT
        ).show();

        return true;
    }
    private boolean updatePhone(String newPhone) {

        if (newPhone.isEmpty()) {

            Toast.makeText(
                    this,
                    "Phone number cannot be empty",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        ContentValues values = new ContentValues();

        values.put(
                DatabaseHelper.COL_PHONE,
                newPhone
        );

        try (SQLiteDatabase db = databaseHelper.getWritableDatabase()) {

            int updated = db.update(
                    DatabaseHelper.TABLE_USERS,
                    values,
                    DatabaseHelper.COL_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );

            if (updated <= 0) {

                Toast.makeText(
                        this,
                        "Failed to update phone number",
                        Toast.LENGTH_SHORT
                ).show();

                return false;
            }

        } catch (Exception e) {

            Log.e(TAG, "Failed to update phone number", e);

            Toast.makeText(
                    this,
                    "Failed to update phone number",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        currentPhone = newPhone;

        etProfilePhone.setText(newPhone);

        Toast.makeText(
                this,
                "Phone number updated successfully",
                Toast.LENGTH_SHORT
        ).show();

        return true;
    }

    private void showLogoutConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (dialog, which) -> {

                    sessionManager.logout();

                    Toast.makeText(
                            this,
                            "Logged out successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    goToLogin();
                })
                .show();
    }

    private void showDeleteConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage(
                        "Are you sure you want to delete your account? "
                                + "All your quiz history will also be deleted."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteAccount();
                })
                .show();
    }

    private void deleteAccount() {

        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        boolean deleted = false;

        try {

            db.beginTransaction();
            String deleteWrongAnswers =
                    DatabaseHelper.COL_HISTORY_ID
                            + " IN (SELECT "
                            + DatabaseHelper.COL_ID
                            + " FROM "
                            + DatabaseHelper.TABLE_QUIZ_HISTORY
                            + " WHERE "
                            + DatabaseHelper.COL_USER_ID
                            + " = ?)";

            db.delete(
                    DatabaseHelper.TABLE_WRONG_ANSWERS,
                    deleteWrongAnswers,
                    new String[]{String.valueOf(userId)}
            );
            db.delete(
                    DatabaseHelper.TABLE_QUIZ_HISTORY,
                    DatabaseHelper.COL_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );

            int deletedUsers = db.delete(
                    DatabaseHelper.TABLE_USERS,
                    DatabaseHelper.COL_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );

            if (deletedUsers > 0) {

                db.setTransactionSuccessful();
                deleted = true;
            }

        } catch (Exception e) {

            Log.e(TAG, "Failed to delete account", e);

        } finally {

            if (db.inTransaction()) {
                db.endTransaction();
            }
        }

        if (!deleted) {

            Toast.makeText(
                    this,
                    "Failed to delete account",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String nameKey = "profile_name_" + userId;

        profilePreferences.edit()
                .remove(nameKey)
                .apply();

        sessionManager.logout();

        Toast.makeText(
                this,
                "Account deleted successfully",
                Toast.LENGTH_SHORT
        ).show();

        goToLogin();
    }

    private void setupBottomNavigation() {

        bottomNavigation.setSelectedItemId(R.id.nav_account);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {

                Intent intent = new Intent(
                        ProfileActivity.this,
                        HomePage.class
                );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                finish();

                return true;

            } else if (itemId == R.id.nav_history) {

                Intent intent = new Intent(
                        ProfileActivity.this,
                        HistoryActivity.class
                );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                finish();

                return true;

            } else if (itemId == R.id.nav_account) {

                return true;
            }

            return false;
        });
    }
    private void goToLogin() {

        Intent intent = new Intent(
                ProfileActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}