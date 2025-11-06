package ba.sum.fsre.firebase;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginBtn, resetBtn;
    private ProgressBar loader;
    private TextView errorText, goToRegisterBtn;

    private FirebaseAuthService mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = new FirebaseAuthService();

        emailInput = findViewById(R.id.loginEmail);
        passwordInput = findViewById(R.id.loginPassword);
        loginBtn = findViewById(R.id.loginBtn);
        resetBtn = findViewById(R.id.resetBtn);
        loader = findViewById(R.id.loginLoader);
        errorText = findViewById(R.id.loginErrorText);
        goToRegisterBtn = findViewById(R.id.goToRegisterBtn);

        loginBtn.setOnClickListener(v -> loginUser());
        resetBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ResetPasswordActivity.class));
        });
        goToRegisterBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        // Provjera da li je korisnik već prijavljen
        if (mAuth.isUserLoggedIn()) {
            // Otvori home ekran direktno
            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
            finish();
        }
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Unesite e-mail");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Neispravan format e-maila");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Unesite lozinku");
            return;
        }

        loader.setVisibility(View.VISIBLE);
        loginBtn.setEnabled(false);
        errorText.setText("");

        mAuth.signIn(email, password)
                .addOnCompleteListener(this, task -> {
                    loader.setVisibility(View.GONE);
                    loginBtn.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Prijava uspješna!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        finish();
                    } else {
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : "Pogreška pri prijavi";
                        errorText.setText(errorMessage);
                    }
                });
    }
}
