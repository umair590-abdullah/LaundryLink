package com.laundrylink.bl.controller;

import com.laundrylink.bl.model.User;

/** GoF Singleton holding the one currently signed-in account. */
public final class AppSession {
    private User currentUser;
    private AppSession() { }
    private static class Holder { private static final AppSession INSTANCE = new AppSession(); }
    public static AppSession getInstance() { return Holder.INSTANCE; }
    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }
    public void clear() { if (currentUser != null) currentUser.logout(); currentUser = null; }
}
