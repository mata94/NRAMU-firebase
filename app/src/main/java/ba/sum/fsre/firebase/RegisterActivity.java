package ba.sum.fsre.firebase;

import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button registerBtn;
    private ProgressBar loader;
    private TextView errorText;

    private FirebaseAuthService mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = new FirebaseAuthService();

        emailInput = findViewById(R.id.registerEmail);
        passwordInput = findViewById(R.id.registerPassword);
        registerBtn = findViewById(R.id.registerBtn);
        loader = findViewById(R.id.registerLoader);
        errorText = findViewById(R.id.register_errorText);

        registerBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Validacija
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
        if (password.length() < 6) {
            passwordInput.setError("Lozinka mora imati barem 6 znakova");
            return;
        }

        loader.setVisibility(View.VISIBLE);
        registerBtn.setEnabled(false);
        errorText.setText("");

        mAuth.register(email, password)
                .addOnCompleteListener(this, task -> {
                    loader.setVisibility(View.GONE);
                    registerBtn.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(RegisterActivity.this, "Registracija uspješna!", Toast.LENGTH_SHORT).show();
                        // Ovdje možeš napraviti redirect na login ili home ekran
                        finish(); // Zatvori aktivnost i vrati se
                    } else {
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : "Pogreška pri registraciji";
                        errorText.setText(errorMessage);
                    }
                });
    }
}
