public interface ScreenRouter {
    void showLogin();

    void showSignup();

    void showDashboard(String userDisplay);

    void showDashboard(String userDisplay, String role);
}
