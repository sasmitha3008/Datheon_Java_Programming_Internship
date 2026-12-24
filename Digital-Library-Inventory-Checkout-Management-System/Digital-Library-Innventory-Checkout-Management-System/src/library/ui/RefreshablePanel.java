package library.ui;

/**
 * Common contract implemented by all main workspace panels so LibraryFrame
 * can refresh views polymorphically whenever data changes.
 */
public interface RefreshablePanel {
    void refreshData();
}
