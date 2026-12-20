// SPDX-License-Identifier: GPL-3.0-only
// QVR – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.co.qvr.offline;

import android.content.*;
import android.hardware.camera2.*;
import android.os.*;
import android.widget.Toast;
import java.util.concurrent.atomic.AtomicBoolean;

public final class Flashlight {
  public static void toggle(Context c) {
    toggle(c, () -> {});
  }

  public static void toggle(Context c, Runnable complete) {
    if (RecordingService.busy) {
      c.startService(new Intent(c, RecordingService.class).setAction(RecordingService.TORCH));
      complete.run();
      return;
    }
    try {
      CameraManager manager = c.getSystemService(CameraManager.class);
      String chosen = null;
      for (String id : manager.getCameraIdList()) {
        CameraCharacteristics cc = manager.getCameraCharacteristics(id);
        if (Boolean.TRUE.equals(cc.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))
            && Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK)
                .equals(cc.get(CameraCharacteristics.LENS_FACING))) {
          chosen = id;
          break;
        }
      }
      if (chosen == null) throw new IllegalStateException(Str.t(R.string.no_rear_flashlight_available));
      final String target = chosen;
      Handler handler = new Handler(Looper.getMainLooper());
      AtomicBoolean done = new AtomicBoolean();
      CameraManager.TorchCallback callback =
          new CameraManager.TorchCallback() {
            @Override
            public void onTorchModeChanged(String id, boolean enabled) {
              if (!target.equals(id) || !done.compareAndSet(false, true)) return;
              manager.unregisterTorchCallback(this);
              try {
                manager.setTorchMode(id, !enabled);
                AppSettings.prefs(c).edit().putBoolean("torch_widget_on", !enabled).apply();
                RecorderWidget.refresh(c);
              } catch (Exception e) {
                Toast.makeText(c, Str.f(R.string.flashlight_unavailable, e.getMessage()), Toast.LENGTH_LONG)
                    .show();
              } finally {
                complete.run();
              }
            }

            @Override
            public void onTorchModeUnavailable(String id) {
              if (target.equals(id) && done.compareAndSet(false, true)) {
                manager.unregisterTorchCallback(this);
                Toast.makeText(c, Str.t(R.string.flashlight_is_busy_or_unavailable), Toast.LENGTH_LONG).show();
                complete.run();
              }
            }
          };
      manager.registerTorchCallback(callback, handler);
      handler.postDelayed(
          () -> {
            if (done.compareAndSet(false, true)) {
              manager.unregisterTorchCallback(callback);
              Toast.makeText(c, Str.t(R.string.flashlight_did_not_respond), Toast.LENGTH_LONG).show();
              complete.run();
            }
          },
          3000);
    } catch (Exception e) {
      Toast.makeText(c, Str.f(R.string.flashlight_unavailable, e.getMessage()), Toast.LENGTH_LONG).show();
      complete.run();
    }
  }
}
