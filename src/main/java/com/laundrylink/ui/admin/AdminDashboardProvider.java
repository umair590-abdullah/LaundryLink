package com.laundrylink.ui.admin;

import com.laundrylink.bl.model.Role;
import com.laundrylink.ui.common.AbstractDashboardProvider;
import com.laundrylink.ui.common.UseCaseScreen;
import java.util.List;

/** Builds the admin menu. */
public class AdminDashboardProvider extends AbstractDashboardProvider {
    @Override public Role role() { return Role.ADMIN; }
    @Override protected String dashboardTitle() { return "Admin dashboard"; }
    @Override protected List<UseCaseScreen> screens() { return List.of(new InventoryScreen(), new ReportScreen(), new CustomerRecordsScreen()); }
}
