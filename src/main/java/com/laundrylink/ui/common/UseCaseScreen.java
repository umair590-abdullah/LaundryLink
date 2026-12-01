package com.laundrylink.ui.common;

import javafx.scene.Node;

/** Each use case owns one screen; later work can replace its content without changing menus. */
public abstract class UseCaseScreen {
    public abstract String title();
    public abstract Node build();
    /** Called before a dashboard navigates away from this screen. */
    public void onLeaving() { }
}
