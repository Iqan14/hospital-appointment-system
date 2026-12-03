package ui;

import model.User;

/** The login screen tells the main window about login and logout (the panel does not know MainFrame). */
public interface LoginListener {
    void userLoggedIn(User user);

    void userLoggedOut();
}
