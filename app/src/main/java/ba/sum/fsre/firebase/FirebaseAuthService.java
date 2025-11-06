package ba.sum.fsre.firebase;

import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.gms.tasks.Task;

public class FirebaseAuthService {
    private final FirebaseAuth auth;

    public FirebaseAuthService() {
        this.auth = FirebaseAuth.getInstance();
    }

    public Task<AuthResult> signIn(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    public Task<FirebaseUser> register(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password)
                .continueWith(task -> {
                    if (!task.isSuccessful()) throw task.getException();
                    return auth.getCurrentUser();
                });
    }

    // RESET LOZINKE
    public Task<Void> resetPassword(String email) {
        return auth.sendPasswordResetEmail(email);
    }

    // ODJAVA
    public void signOut() {
        auth.signOut();
    }

    // DOBIVANJE TRENUTNOG KORISNIKA
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    // PROVJERA SESIJE
    public boolean isUserLoggedIn() {
        return getCurrentUser() != null;
    }
}
