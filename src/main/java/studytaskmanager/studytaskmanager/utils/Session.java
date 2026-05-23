package studytaskmanager.studytaskmanager.utils;

import studytaskmanager.studytaskmanager.models.User;

public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static int getCurrentUserId() {
        if (currentUser == null) {
            throw new IllegalStateException("No user is logged in");
        }
        return currentUser.getId();
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
