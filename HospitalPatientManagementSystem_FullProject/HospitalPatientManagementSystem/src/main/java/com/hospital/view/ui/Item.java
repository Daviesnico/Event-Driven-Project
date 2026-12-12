package com.hospital.view.ui;

/** An id/label pair for combo boxes. */
public record Item(long id, String label) {
    @Override public String toString() { return label; }
}
