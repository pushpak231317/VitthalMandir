VITTHAL MANDIR - OFFLINE DEMO
=============================

Open this folder in Android Studio (Windows 10).
Wait for Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s).

This is an OFFLINE DEMO. It does not use Firebase or live sync.
Data is saved only on this phone using SharedPreferences.

Included:
- Election list with 42 sample Marathi members
- Search by ID/name
- First-name and surname sort (simple surname-last-word sorting)
- YES / NO / Clear
- Marked By uses the name entered in Account
- My Progress
- Add and delete member demo controls
- PDF export and CSV export/import (CSV opens in Excel)

Important limitations:
- "Excel" export/import is CSV format, not native .xlsx.
- Android default PDF font may not render Marathi correctly on every phone.
- Offline demo has no real admin security, access approval workflow, multi-user accounts,
  audit history, edit-member screen, or shared multi-phone data.
- Marking and clearing are unrestricted in this demo.
- Not yet APK-tested. Firebase/live sync is intentionally not included.

To make an APK:
1. Extract ZIP.
2. Android Studio > Open > select extracted VitthalMandir_Offline_Demo folder.
3. Wait for Gradle sync.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).
