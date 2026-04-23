package com.cable.management.ui.screens;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000P\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\u001a\u0084\u0001\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\u00052\u0006\u0010\b\u001a\u00020\u00052\b\b\u0002\u0010\t\u001a\u00020\n2:\b\u0002\u0010\u000b\u001a4\u0012\u0013\u0012\u00110\u0005\u00a2\u0006\f\b\r\u0012\b\b\u000e\u0012\u0004\b\b(\u0004\u0012\u0013\u0012\u00110\u0005\u00a2\u0006\f\b\r\u0012\b\b\u000e\u0012\u0004\b\b(\u0006\u0012\u0004\u0012\u00020\u0001\u0018\u00010\f2\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00010\u0010H\u0007\u001ab\u0010\u0011\u001a\u00020\u00012\u0006\u0010\u0012\u001a\u00020\u00052\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00052\u0006\u0010\b\u001a\u00020\u00052\u000e\b\u0002\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u00142\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00010\u00102\u0012\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u00020\u00010\u0018H\u0003\u001a\u001c\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00050\u001b2\u0006\u0010\u0006\u001a\u00020\u0005H\u0002\u00a8\u0006\u001d"}, d2 = {"CustomerDetailScreen", "", "repository", "Lcom/cable/management/data/firebase/FirestoreRepository;", "doorId", "", "doorNo", "blockNo", "areaName", "currentRole", "Lcom/cable/management/data/model/UserRole;", "onNavigateToDoor", "Lkotlin/Function2;", "Lkotlin/ParameterName;", "name", "onBackClick", "Lkotlin/Function0;", "CustomerInlineFormDialog", "title", "plans", "", "Lcom/cable/management/data/model/Plan;", "onDismiss", "onConfirm", "Lkotlin/Function1;", "Lcom/cable/management/data/model/Customer;", "doorSortKey", "Lkotlin/Pair;", "", "app_debug"})
public final class CustomerDetailScreenKt {
    
    private static final kotlin.Pair<java.lang.Integer, java.lang.String> doorSortKey(java.lang.String doorNo) {
        return null;
    }
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void CustomerDetailScreen(@org.jetbrains.annotations.NotNull()
    com.cable.management.data.firebase.FirestoreRepository repository, @org.jetbrains.annotations.NotNull()
    java.lang.String doorId, @org.jetbrains.annotations.NotNull()
    java.lang.String doorNo, @org.jetbrains.annotations.NotNull()
    java.lang.String blockNo, @org.jetbrains.annotations.NotNull()
    java.lang.String areaName, @org.jetbrains.annotations.NotNull()
    com.cable.management.data.model.UserRole currentRole, @org.jetbrains.annotations.Nullable()
    kotlin.jvm.functions.Function2<? super java.lang.String, ? super java.lang.String, kotlin.Unit> onNavigateToDoor, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBackClick) {
    }
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    private static final void CustomerInlineFormDialog(java.lang.String title, java.lang.String doorId, java.lang.String blockNo, java.lang.String doorNo, java.lang.String areaName, java.util.List<com.cable.management.data.model.Plan> plans, kotlin.jvm.functions.Function0<kotlin.Unit> onDismiss, kotlin.jvm.functions.Function1<? super com.cable.management.data.model.Customer, kotlin.Unit> onConfirm) {
    }
}