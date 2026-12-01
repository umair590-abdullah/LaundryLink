package com.laundrylink.ui.staff;

import com.laundrylink.bl.model.Role;
import com.laundrylink.ui.common.AbstractDashboardProvider;
import com.laundrylink.ui.common.UseCaseScreen;
import java.util.List;

/** Builds the staff menu. */
public class StaffDashboardProvider extends AbstractDashboardProvider {
    @Override public Role role() { return Role.STAFF; }
    @Override protected String dashboardTitle() { return "Staff dashboard"; }
    @Override protected List<UseCaseScreen> screens() { return List.of(new ReceiveItemsScreen(), new AssignServicesScreen(), new DailyOrdersScreen()); }
}
