package com.sakiba_dola.tictactoe;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

public class FeedbackActivity extends AppCompatActivity {

    private TextInputLayout nameInputLayout, emailInputLayout, feedbackMessageInputLayout;
    private EditText nameEditText, emailEditText, feedbackMessageEditText;
    private Button submitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        nameInputLayout = findViewById(R.id.nameInputLayout);
        emailInputLayout = findViewById(R.id.emailInputLayout);
        feedbackMessageInputLayout = findViewById(R.id.feedbackMessageInputLayout);
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        feedbackMessageEditText = findViewById(R.id.feedbackMessageEditText);
        submitButton = findViewById(R.id.submitButton);
        Button screenshotButton = findViewById(R.id.screenshotButton);

        // Animate form appearance
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        findViewById(R.id.form_container).startAnimation(fadeIn);

        // Setup dropdown
        AutoCompleteTextView feedbackTypeDropdown = findViewById(R.id.feedbackTypeDropdown);
        String[] feedbackTypes = {"Bug Report", "UI Suggestion", "Feature Request", "Gameplay Feedback", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, feedbackTypes);
        feedbackTypeDropdown.setAdapter(adapter);

        // Disable submit button initially
        submitButton.setEnabled(false);

        // Add text watchers for validation
        TextWatcher validationWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                validateForm();
            }
        };
        nameEditText.addTextChangedListener(validationWatcher);
        emailEditText.addTextChangedListener(validationWatcher);
        feedbackMessageEditText.addTextChangedListener(validationWatcher);

        // Screenshot picker
        ActivityResultLauncher<Intent> screenshotPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            Uri imageUri = data.getData();
                            // Handle the selected image URI (e.g., display a thumbnail)
                        }
                    }
                });

        screenshotButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            screenshotPickerLauncher.launch(intent);
        });

        submitButton.setOnClickListener(v -> {
            if (validateForm()) {
                showSuccessDialog();
            }
        });
    }

    private boolean validateForm() {
        boolean isNameValid = !nameEditText.getText().toString().isEmpty();
        boolean isEmailValid = Patterns.EMAIL_ADDRESS.matcher(emailEditText.getText().toString()).matches();
        boolean isMessageValid = !feedbackMessageEditText.getText().toString().isEmpty();

        if (!isNameValid) nameInputLayout.setError("Name is required");
        else nameInputLayout.setError(null);

        if (!isEmailValid) emailInputLayout.setError("Invalid email address");
        else emailInputLayout.setError(null);

        if (!isMessageValid) feedbackMessageInputLayout.setError("Feedback message is required");
        else feedbackMessageInputLayout.setError(null);

        boolean isFormValid = isNameValid && isEmailValid && isMessageValid;
        submitButton.setEnabled(isFormValid);
        return isFormValid;
    }

    private void showSuccessDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_feedback_success);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

        Button okButton = dialog.findViewById(R.id.okButton);
        okButton.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }
}
