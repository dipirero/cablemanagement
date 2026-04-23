package com.cable.management.call;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\"\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\u0004H\u0002J \u0010\f\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\u0004H\u0002J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0007\u001a\u00020\bH\u0002J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0007\u001a\u00020\bH\u0002J \u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\nH\u0007J2\u0010\u0013\u001a\u00020\u00112\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u00042\b\b\u0002\u0010\u0016\u001a\u00020\u000fH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/cable/management/call/CallerInfoNotificationHelper;", "", "()V", "CHANNEL_ID", "", "buildManualEntryPendingIntent", "Landroid/app/PendingIntent;", "context", "Landroid/content/Context;", "customer", "Lcom/cable/management/data/model/Customer;", "incomingNumber", "buildReasonActionPendingIntent", "reason", "canPostNotifications", "", "ensureChannel", "", "showCustomerNotification", "showLookupStatusNotification", "title", "message", "showFollowUpAction", "app_release"})
public final class CallerInfoNotificationHelper {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String CHANNEL_ID = "incoming_caller_info";
    @org.jetbrains.annotations.NotNull()
    public static final com.cable.management.call.CallerInfoNotificationHelper INSTANCE = null;
    
    private CallerInfoNotificationHelper() {
        super();
    }
    
    @android.annotation.SuppressLint(value = {"MissingPermission"})
    public final void showCustomerNotification(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.lang.String incomingNumber, @org.jetbrains.annotations.NotNull()
    com.cable.management.data.model.Customer customer) {
    }
    
    @android.annotation.SuppressLint(value = {"MissingPermission"})
    public final void showLookupStatusNotification(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.lang.String incomingNumber, @org.jetbrains.annotations.NotNull()
    java.lang.String title, @org.jetbrains.annotations.NotNull()
    java.lang.String message, boolean showFollowUpAction) {
    }
    
    private final void ensureChannel(android.content.Context context) {
    }
    
    private final android.app.PendingIntent buildReasonActionPendingIntent(android.content.Context context, com.cable.management.data.model.Customer customer, java.lang.String reason) {
        return null;
    }
    
    private final android.app.PendingIntent buildManualEntryPendingIntent(android.content.Context context, com.cable.management.data.model.Customer customer, java.lang.String incomingNumber) {
        return null;
    }
    
    private final boolean canPostNotifications(android.content.Context context) {
        return false;
    }
}