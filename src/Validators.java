import java.util.regex.Pattern;

public final class Validators {
    private static final Pattern EMAIL = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", Pattern.CASE_INSENSITIVE);

    private Validators() {
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String s = email.trim();
        if (s.isEmpty()) {
            return false;
        }
        return EMAIL.matcher(s).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }
}
