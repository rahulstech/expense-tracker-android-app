# Refactor DateSelectionSection into Reusable DatePicker

Refactor the `DateSelectionSection` from `HistoryInputScreen.kt` into a standalone, reusable `DatePicker` component in the `component` package. The new component will support customizable titles, date ranges, and improved UI for dropdown menus.

## Proposed Changes

### [Resources]

#### [strings.xml](file:///mnt/hdd/AndroidStudioProjects/expense-tracker-android-app/app/src/main/res/values/strings.xml)
- Add `label_select_date` string resource.

```xml
<string name="label_select_date">SELECT DATE</string>
```

---

### [UI Components]

#### [NEW] [DatePicker.kt](file:///mnt/hdd/AndroidStudioProjects/expense-tracker-android-app/app/src/main/java/dreammaker/android/expensetracker/ui/component/DatePicker.kt)
- Create a new file for the `DatePicker` component.
- Implement `DatePicker` and `DateChip` (internal or private).
- Add parameters:
    - `title: String` (default: `SELECT DATE`)
    - `minDate: LocalDate` (default: 1st Jan 30 years ago)
    - `maxDate: LocalDate` (default: 31st Dec 20 years from now)
- Update dropdown menus to limit height to approximately 6 items using `Modifier.heightIn(max = 280.dp)`.
- Update year range logic to use `minDate` and `maxDate`.

#### [HistoryInputScreen.kt](file:///mnt/hdd/AndroidStudioProjects/expense-tracker-android-app/app/src/main/java/dreammaker/android/expensetracker/ui/history/historyinput/HistoryInputScreen.kt)
- Remove `DateSelectionSection` and `DateChip` composables.
- Replace `DateSelectionSection` usage with the new `DatePicker` component.

## Verification Plan

### Automated Tests
- I will check if there are existing UI tests for `HistoryInputScreen`.
- Since I'm refactoring, I'll use `render_compose_preview` to verify the UI of the new `DatePicker` and the updated `HistoryInputScreen`.

### Manual Verification
- Render `DatePicker` preview to check:
    - Title is displayed correctly.
    - Year range in dropdown matches `minDate` to `maxDate`.
    - Dropdown height is limited.
    - Horizontal date scrolling works.
- Render `HistoryInputScreen` preview to ensure it still looks correct.
