// SPDX-License-Identifier: GPL-3.0-only
// QVR – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.co.qvr.offline;

public final class FlashlightActivity extends android.app.Activity {
  @Override
  public void onCreate(android.os.Bundle b) {
    super.onCreate(b);
    getWindow().setWindowAnimations(0);
    if (android.os.Build.VERSION.SDK_INT >= 34) {
      overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0);
      overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
    } else overridePendingTransition(0, 0);
    // Only QVR's own icons carry the launch key; ignore launches from any other app.
    if (!IconStore.trusted(this, getIntent())) {
      finish();
      return;
    }
    Flashlight.toggle(this, this::finish);
  }

  @Override
  public void finish() {
    super.finish();
    if (android.os.Build.VERSION.SDK_INT >= 34)
      overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
    else overridePendingTransition(0, 0);
  }
}
