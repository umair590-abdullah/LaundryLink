package com.laundrylink.ui.customer;

import com.laundrylink.bl.model.Role;
import com.laundrylink.ui.common.AbstractDashboardProvider;
import com.laundrylink.ui.common.UseCaseScreen;
import java.util.List;

/** Builds the customer menu without coupling it to screen implementation details. */
public class CustomerDashboardProvider extends AbstractDashboardProvider {
    @Override public Role role() { return Role.CUSTOMER; }
    @Override protected String dashboardTitle() { return "Customer dashboard"; }
    @Override protected List<UseCaseScreen> screens() { return List.of(new PlaceOrderScreen(), new TrackOrderScreen(), new CancelOrderScreen(), new SubmitFeedbackScreen(), new MakePaymentScreen()); }
}
