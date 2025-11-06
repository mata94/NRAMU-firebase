package ba.sum.fsre.firebase;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {
    private final FirebaseAuthService authService = new FirebaseAuthService();

    public MutableLiveData<Boolean> loginSuccess = new MutableLiveData<>();
    public MutableLiveData<String> errorMessage = new MutableLiveData<>();
    public MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Email i lozinka su obavezni.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errorMessage.setValue("Neispravan format e-mail adrese.");
            return;
        }

        loading.setValue(true);
        authService.signIn(email, password)
                .addOnSuccessListener(aVoid -> {
                    loading.setValue(false);
                    loginSuccess.setValue(true);
                })
                .addOnFailureListener(e -> {
                    loading.setValue(false);
                    errorMessage.setValue(e.getMessage());
                });
    }

    public void resetPassword(String email) {
        if (email.isEmpty()) {
            errorMessage.setValue("Unesite e-mail za reset lozinke.");
            return;
        }
        authService.resetPassword(email)
                .addOnSuccessListener(aVoid -> errorMessage.setValue("Poslan e-mail za reset lozinke."))
                .addOnFailureListener(e -> errorMessage.setValue(e.getMessage()));
    }

    public FirebaseUser getCurrentUser() {
        return authService.getCurrentUser();
    }

    public void signOut() {
        authService.signOut();
    }

    public boolean isUserLoggedIn() {
        return authService.isUserLoggedIn();
    }
}
