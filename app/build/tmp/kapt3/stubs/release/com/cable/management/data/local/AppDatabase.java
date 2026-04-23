package com.cable.management.data.local;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\'\u0018\u0000 \u00112\u00020\u0001:\u0001\u0011B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&J\b\u0010\u0007\u001a\u00020\bH&J\b\u0010\t\u001a\u00020\nH&J\b\u0010\u000b\u001a\u00020\fH&J\b\u0010\r\u001a\u00020\u000eH&J\b\u0010\u000f\u001a\u00020\u0010H&\u00a8\u0006\u0012"}, d2 = {"Lcom/cable/management/data/local/AppDatabase;", "Landroidx/room/RoomDatabase;", "()V", "areaDao", "Lcom/cable/management/data/local/AreaDao;", "blockDao", "Lcom/cable/management/data/local/BlockDao;", "companyDao", "Lcom/cable/management/data/local/CompanyDao;", "customerDao", "Lcom/cable/management/data/local/CustomerDao;", "doorDao", "Lcom/cable/management/data/local/DoorDao;", "paymentDao", "Lcom/cable/management/data/local/PaymentDao;", "planDao", "Lcom/cable/management/data/local/PlanDao;", "Companion", "app_release"})
@androidx.room.Database(entities = {com.cable.management.data.local.LocalArea.class, com.cable.management.data.local.LocalBlock.class, com.cable.management.data.local.LocalDoor.class, com.cable.management.data.local.LocalCustomer.class, com.cable.management.data.local.LocalPayment.class, com.cable.management.data.local.LocalPlan.class, com.cable.management.data.local.LocalCompany.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends androidx.room.RoomDatabase {
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.cable.management.data.local.AppDatabase INSTANCE;
    @org.jetbrains.annotations.NotNull()
    public static final com.cable.management.data.local.AppDatabase.Companion Companion = null;
    
    public AppDatabase() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.AreaDao areaDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.BlockDao blockDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.DoorDao doorDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.CustomerDao customerDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.PaymentDao paymentDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.PlanDao planDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.cable.management.data.local.CompanyDao companyDao();
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0007R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\b"}, d2 = {"Lcom/cable/management/data/local/AppDatabase$Companion;", "", "()V", "INSTANCE", "Lcom/cable/management/data/local/AppDatabase;", "getDatabase", "context", "Landroid/content/Context;", "app_release"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.cable.management.data.local.AppDatabase getDatabase(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}