package com.hospital.view.pages;

/** A screen shown in the main window's content area. */
public interface Page {
    String title();
    String subtitle();
    /** Reloads the page's data; called every time the page is shown. */
    void refresh();
}
