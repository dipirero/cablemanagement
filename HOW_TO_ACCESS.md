# How to Access Complaints Feature

## Location in App

```
Home Screen (Areas)
    ↓
Bottom Navigation
    ↓
⚙️ Settings
    ↓
Settings Screen (Hub)
    ├─ Reports
    ├─ Call Follow-ups
    ├─ 🆕 Complaints & Follow-ups ← NEW!
    ├─ Send Monthly Report
    ├─ Data Management
    ├─ Team Management
    ├─ ...
```

## Access Path

### Option 1: From Home Screen
```
1. Tap "Home" icon in bottom navigation (if showing home list)
2. Scroll down
3. Look for settings options
4. Find and tap "Complaints & Follow-ups"
```

### Option 2: From Settings Menu (Recommended)
```
1. Open the app
2. Tap ⚙️ "Settings" in bottom navigation bar
3. You see the Settings Hub screen
4. Scroll to find "Complaints & Follow-ups"
   (Located after "Call Follow-ups")
5. Tap it to open Complaint Management
```

### Option 3: Programmatically
```kotlin
navController.navigate(Screen.ComplaintManagement.route)
```

---

## What You'll See

### Complaint Management Screen

```
┌──────────────────────────────────┐
│ ← Complaints & Follow-ups        │
├──────────────────────────────────┤
│                                  │
│ [Search by Box Number...  X]     │
│                                  │
│ [Pending]  [All]                 │
│ ┌────────────────────────────────┤
│ │ Box A1              OPEN  [×]  │
│ │ Cable down issue               │
│ │ [Resolve] [View]               │
│ ├────────────────────────────────┤
│ │ Box B5              OPEN  [×]  │
│ │ No signal complaint            │
│ │ [Resolve] [View]               │
│ └─────��──────────────────────────┤
│                                  │
│ ┌──────────────────────────────┐ │
│ │ + (Add Complaint - Admin)    │ │
│ └──────────────────────────────┘ │
└──────────────────────────────────┘
```

---

## Main Features Accessible

### If You're an Admin/Sub-Admin
```
✓ Search box number
✓ Create new complaint [+]
✓ Edit complaint details
✓ Resolve complaint
✓ Delete complaint
✓ Filter by status (Pending/All)
✓ View all complaint details
```

### If You're an Employee
```
✓ Search box number
✓ View pending complaints
✓ Resolve complaint
✓ View all complaint details
✗ Cannot create (no + button)
✗ Cannot edit
✗ Cannot delete
```

---

## Menu Item Details

**Label:** "Complaints & Follow-ups"
**Icon:** ⚠️ Warning icon
**Subtitle:** "Create and track complaints for specific box numbers"
**Location:** After "Call Follow-ups" in Settings menu
**Requires:** Login (uses current user role)

---

## From Create Complaint Screen

When you tap [+] button, you'll see:

```
┌──────────────────────────────────┐
│ ← Create Complaint               │
├──────────────────────────────────┤
│                                  │
│ Box Number                       │
│ [Search box number...      X]   │
│ (Shows suggestions below)        │
│                                  │
│ ┌──────────────────────────────┐ │
│ │ Box A1 - John Doe            │ │
│ │ Area1 • B1 • D1              │ │
│ ├──────────────────────────────┤ │
│ │ Box A2 - Jane Smith          │ │
│ │ Area1 • B1 • D2              │ │
│ └──────────────────────────────┘ │
│                                  │
│ Issue / Problem                  │
│ [Multi-line text input...]      │
│                                  │
│ Remarks (Optional)               │
│ [Multi-line text input...]      │
│                                  │
│ [Create Complaint]               │
│ [Cancel]                         │
│                                  │
└──────────────────────────────────┘
```

---

## From Complaint Detail Screen

When you tap a complaint, you'll see:

```
┌──────────────────────────────────┐
│ ← Complaint Details              │
├──────────────────────────────────┤
│                                  │
│ Box A1                 OPEN ▪    │
│                                  │
│ Created:                         │
│ 15 Apr 2026, 10:30 AM           │
│ by SUB_ADMIN                     │
│                                  │
│ ─────────────────────────────    │
│                                  │
│ Issue                            │
│ Cable is not working properly    │
│                                  │
│ Remarks                          │
│ Customer reports: No signal      │
│                                  │
│ ─────────────────────────────    │
│                                  │
│ [Mark as Resolved]               │
│ [Edit]  (Admin only)             │
│ [Back]                           │
│                                  │
└──────────────────────────────────┘
```

---

## Status Icons

| Status | Color | Icon | Meaning |
|--------|-------|------|---------|
| OPEN | Red 🔴 | ⚠️ Error | Needs attention |
| RESOLVED | Green 🟢 | ✓ Check | Completed |

---

## Navigation Flow

```
Settings Screen
    ↓
Tap "Complaints & Follow-ups"
    ↓
Complaint Management Screen
    ├─ Tap [+] → Create Complaint Screen → Create new
    │
    ├─ Search by box number → Real-time filtering
    │
    ├─ Tap complaint card → Complaint Detail Screen
    │   ├─ View full details
    │   ├─ Edit (Admin only)
    │   ├─ Resolve
    │   └─ Back to list
    │
    ├─ Filter status → Pending or All
    │
    └─ Back to Settings
```

---

## Tips for Finding It

🔍 **Looking for the Complaints menu?**

1. Open the app
2. **Bottom Navigation:** Look for ⚙️ Settings icon
3. **Tap Settings** → Opens Settings Hub
4. **Scroll Down** → Find "Complaints & Follow-ups"
5. **It's right after** "Call Follow-ups" menu item
6. **Tap it** → Opens Complaint Management

**Shortcut:** If Settings is already open, search visible menu items - it's the one with ⚠️ warning icon!

---

## First Time Setup

### Before You Can Use
✓ Be logged in with your account
✓ Have Admin or Sub-Admin role (to create)
✓ Have Employee role (to view/resolve)
✓ Have internet connection

### First Action
1. Go to Settings → Complaints & Follow-ups
2. See empty message (if no complaints yet)
3. If Admin: Tap [+] to create first complaint
4. If Employee: Wait for admin to create complaints

---

## Keyboard Shortcuts (Mobile)

- **Search field:** Tap to focus and type box number
- **Cancel:** Tap X to clear search
- **Action buttons:** Tap directly (no long press needed)
- **Back:** Use system back button or tap Back button

---

## Common Actions Quick Reference

```
Quick Actions | Path
─────────────────────────────────────────
Create       | Settings → Complaints → [+]
View All     | Settings → Complaints → List
Search       | Settings → Complaints → Search field
Resolve      | Settings → Complaints → [Resolve] or Detail → [Mark as Resolved]
Edit         | Settings → Complaints → Detail → [Edit] (Admin)
Delete       | Settings → Complaints → [×] (Admin)
Filter       | Settings → Complaints → [Pending] or [All]
```

---

## That's It! 🎉

You now know exactly where to find and access the Complaints & Follow-ups feature!

**For more help:** See COMPLAINT_QUICK_START.md for detailed usage guide.

