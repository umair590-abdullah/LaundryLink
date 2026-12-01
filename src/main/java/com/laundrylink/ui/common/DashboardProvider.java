package com.laundrylink.ui.common;

import com.laundrylink.bl.model.Role;
import com.laundrylink.bl.model.User;
import javafx.scene.Parent;

/** Supplies the menu and screens for one user role. */
public interface DashboardProvider {
    Role role();
    Parent build(User user, Runnable onLogout);
}
