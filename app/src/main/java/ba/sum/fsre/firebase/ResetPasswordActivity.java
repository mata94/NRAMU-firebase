package ba.sum.fsre.firebase;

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

import com.google.firebase.auth.FirebaseAuth;


public class ResetPasswordActivity extends AppCompatActivity {

    private EditText resetEmail;
    private Button sendResetBtn;
    private ProgressBar resetLoader;
    private TextView resetErrorText;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        mAuth = FirebaseAuth.getInstance();

        resetEmail = findViewById(R.id.resetEmail);
        sendResetBtn = findViewById(R.id.sendResetBtn);
        resetLoader = findViewById(R.id.resetLoader);
        resetErrorText = findViewById(R.id.resetErrorText);

        sendResetBtn.setOnClickListener(v -> sendResetEmail());
    }

    private void sendResetEmail() {
        String email = resetEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            resetEmail.setError("Unesite e-mail");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            resetEmail.setError("Neispravan format e-maila");
            return;
        }

        resetLoader.setVisibility(View.VISIBLE);
        sendResetBtn.setEnabled(false);
        resetErrorText.setText("");

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    resetLoader.setVisibility(View.GONE);
                    sendResetBtn.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(ResetPasswordActivity.this,
                                "Link za reset lozinke poslan na e-mail!",
                                Toast.LENGTH_LONG).show();
                        resetEmail.setText("");
                    } else {
                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Greška pri slanju linka";
                        resetErrorText.setText(errorMessage);
                    }
                });
    }
}
