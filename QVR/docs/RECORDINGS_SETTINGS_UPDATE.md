# Recordings and settings update — 2.4.0-beta1 / 422

- Recycled recordings list with asynchronously decoded video frames and file durations, including old indexed recordings.
- Bounded 12 MiB in-memory preview cache; previews are not written to disk. Unreadable files retain a fallback icon and duration-unavailable message.
- Select, long-press selection, individual checkboxes, Select all/Deselect all, Done and selected counts.
- Export selected copies to one Android-selected folder. Collision-safe names, bounded stream copying, originals preserved, progress, individual failures and attempted cleanup of partial exports.
- Confirmed bulk deletion removes selected originals only and reports individual failures. Shared-folder originals are included; exported copies are retained.
- Folder-picker selection/pending files survive Activity recreation. Retained application-context worker handles rotation; progress/results only reach unlocked foreground pages. Jobs do not survive Android process termination.
- Bottom-of-settings help with 73 explanations across nine groups, covering every settings row, icon editor controls, dynamic shortcuts, recordings and compatibility.
- Same original package/signing key, next versionCode 422. Recording-service/capture, lens selection and storage policy are unchanged.

Update installation: install over the current Modern app. Do not uninstall to update; uninstalling or clearing data deletes unexported private recordings.

All 459 host assertions and existing APK/interface/routing checks passed. Device instrumentation compiled/signed but was not executed. See TEST_REPORT.md for limitations and on-phone acceptance steps.
