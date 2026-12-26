// SPDX-License-Identifier: GPL-3.0-only
// QVR – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.co.qvr.offline;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.hardware.camera2.*;
import android.hardware.camera2.params.*;
import android.media.*;
import android.os.*;
import android.util.*;
import android.view.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.util.*;

/** Serial camera ownership. User-tapped widgets may start the typed foreground service directly. */
public final class RecordingService extends Service {
  public static final String START = "uk.co.qvr.offline.START",
      STOP = "uk.co.qvr.offline.STOP",
      PAUSE = "uk.co.qvr.offline.PAUSE",
      TOGGLE = "uk.co.qvr.offline.TOGGLE",
      TORCH = "uk.co.qvr.offline.TORCH";
  public static volatile boolean busy = false, recording = false, paused = false;
  /** True while a Camera1 recording owns the camera; its torch cannot change until it stops. */
  public static volatile boolean legacyActive = false;
  public static volatile String status = Str.t(R.string.ready);
  public static volatile long startRequestsHandled = 0;
  public static volatile long startTime = 0, pausedAt = 0, pauseTotal = 0;
  private static volatile RecordingService instance;
  private static volatile SurfaceTexture availablePreview;
  private final ArrayList<SurfaceTexture> retiredTextures = new ArrayList<>();
  private final ArrayList<Surface> previewSurfaces = new ArrayList<>();
  private final LinkedHashSet<String> notes = new LinkedHashSet<>();
  private HandlerThread thread;
  private Handler work;
  private CameraDevice camera;
  private CameraCaptureSession session;
  private android.hardware.Camera legacy;
  private SurfaceTexture dummyTexture, legacyPreview, photoTexture;
  private Surface photoSurface;
  private boolean warmupRejected = false;
  private MediaRecorder recorder;
  private ImageReader reader;
  private Surface recordingSurface;
  private CameraCharacteristics characteristics;
  private Surface outputTarget;
  private Size videoSize;
  private MediaFiles media;
  private PowerManager.WakeLock wake;
  private NotificationManager notifications;
  private MediaActionSound sound;
  private Intent config;
  private Bundle cfg;
  private String mode, api, cameraId, physical, cameraSelectionNote = "";
  private boolean withAudio,
      started = false,
      ending = false,
      finishing = false,
      fallback = false,
      torch = false,
      dndApplied = false;
  private volatile boolean stopRequested = false;
  private int previousDnd = NotificationManager.INTERRUPTION_FILTER_ALL, clips = 0;
  private long generation = 0, clipStartedAt = 0, clipPauseBase = 0, clipTarget = 0;
  private int unfinishedInRow = 0;
  private String unfinished = "";

  public static long elapsedMs() {
    long end = paused && pausedAt > 0 ? pausedAt : SystemClock.elapsedRealtime();
    return Math.max(0, end - startTime - pauseTotal);
  }

  public static void attachPreview(SurfaceTexture t) {
    availablePreview = t;
    RecordingService s = instance;
    if (s != null && s.work != null) s.work.post(() -> s.rebuildPreview());
  }

  public static void detachPreview(SurfaceTexture t) {
    if (availablePreview == t) availablePreview = null;
    RecordingService s = instance;
    if (s != null && busy && s.work != null)
      s.work.post(
          () -> {
            if (!s.retiredTextures.contains(t)) s.retiredTextures.add(t);
            s.rebuildPreview();
          });
    else t.release();
  }

  private String str(String k, String d) {
    return cfg.getString(k, d);
  }

  private boolean opt(String k, boolean d) {
    return cfg.getBoolean(k, d);
  }

  private int num(String k, int d) {
    return cfg.getInt(k, d);
  }

  private float dec(String k, float d) {
    return cfg.getFloat(k, d);
  }

  private void note(String text) {
    notes.add(text);
  }

  @Override
  public void onCreate() {
    super.onCreate();
    instance = this;
    thread = new HandlerThread("QVR-Capture");
    thread.start();
    work = new Handler(thread.getLooper());
    notifications = getSystemService(NotificationManager.class);
    notifications.createNotificationChannel(
        new NotificationChannel(
            "recording", Str.t(R.string.active_recording), NotificationManager.IMPORTANCE_LOW));
    notifications.createNotificationChannel(
        new NotificationChannel(
            "complete", Str.t(R.string.recording_results), NotificationManager.IMPORTANCE_DEFAULT));
    sound = new MediaActionSound();
    sound.load(MediaActionSound.START_VIDEO_RECORDING);
    sound.load(MediaActionSound.STOP_VIDEO_RECORDING);
  }

  @Override
  public IBinder onBind(Intent i) {
    return null;
  }

  @Override
  public int onStartCommand(Intent i, int flags, int id) {
    if (i == null) {
      if (!busy) stopSelf();
      return START_NOT_STICKY;
    }
    String action = i.getAction();
    if (STOP.equals(action) || (TOGGLE.equals(action) && busy)) {
      if (!busy) {
        stopSelf();
        return START_NOT_STICKY;
      }
      stopRequested = true;
      work.post(() -> finishClip(Str.t(R.string.stopped), true, false));
      return START_NOT_STICKY;
    }
    if (PAUSE.equals(action)) {
      if (!busy) {
        stopSelf();
        return START_NOT_STICKY;
      }
      work.post(this::togglePause);
      return START_NOT_STICKY;
    }
    if (TORCH.equals(action)) {
      if (!busy) {
        stopSelf();
        return START_NOT_STICKY;
      }
      work.post(this::toggleTorch);
      return START_NOT_STICKY;
    }
    if ((!START.equals(action) && !TOGGLE.equals(action)) || busy) return START_NOT_STICKY;
    if (TOGGLE.equals(action))
      try {
        i = AppSettings.capture(this, i.getStringExtra("preset"));
      } catch (Exception e) {
        failure(Str.f(R.string.cannot_start, e.getMessage()));
        return START_NOT_STICKY;
      }
    mode = i.getStringExtra("mode");
    if (!"video".equals(mode) && !"audio".equals(mode) && !"photo".equals(mode)) {
      failure(Str.t(R.string.choose_a_capture_mode_first));
      return START_NOT_STICKY;
    }
    cfg = i.getBundleExtra("settings");
    if (cfg == null) cfg = new Bundle();
    api = str("camera_api", "camera2");
    cameraId = CameraCatalog.logical(i.getStringExtra("camera"));
    physical = i.getStringExtra("physical");
    if (physical == null) physical = "";
    withAudio = mode.equals("audio") || (mode.equals("video") && i.getBooleanExtra("audio", true));
    if ((!mode.equals("audio")
            && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
        || (withAudio
            && checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED)) {
      failure(
          Str.t(R.string.open_qvr_and_allow_the_camera));
      return START_NOT_STICKY;
    }
    if (!MediaFiles.fileOperation.compareAndSet(false, true)) {
      failure(Str.t(R.string.wait_for_recovery_or_saving_to));
      return START_NOT_STICKY;
    }
    config = new Intent(i);
    busy = true;
    recording = false;
    paused = false;
    stopRequested = false;
    ending = false;
    finishing = false;
    fallback = false;
    clips = 0;
    unfinishedInRow = 0;
    unfinished = "";
    notes.clear();
    cameraSelectionNote = i.getStringExtra("camera_selection_note");
    if (cameraSelectionNote == null) cameraSelectionNote = "";
    if (!cameraSelectionNote.isEmpty()) note(cameraSelectionNote);
    startTime = 0;
    pauseTotal = 0;
    pausedAt = 0;
    torch = opt("flash", false);
    try {
      int type =
          (mode.equals("audio") ? 0 : ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA)
              | (withAudio ? ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE : 0);
      if (Build.VERSION.SDK_INT >= 30)
        startForeground(41, notification(Str.preparing(mode)), type);
      else startForeground(41, notification(Str.preparing(mode)));
    } catch (RuntimeException e) {
      busy = false;
      MediaFiles.fileOperation.set(false);
      failure(Str.f(R.string.android_refused_recording, e.getMessage()));
      return START_NOT_STICKY;
    }
    startRequestsHandled++;
    RecorderWidget.refresh(this);
    work.post(
        () -> {
          PowerManager pm = getSystemService(PowerManager.class);
          wake = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "qvr:recording");
          wake.setReferenceCounted(false);
          wake.acquire(120000);
          openClip();
          work.postDelayed(pulse, 1000);
        });
    return START_NOT_STICKY;
  }

  private void failure(String text) {
    leaveForegroundCleanly();
    startRequestsHandled++;
    ending = true;
    message(text);
    try {
      notifications.notify(
          42,
          new Notification.Builder(this, "complete")
              .setSmallIcon(R.drawable.ic_camera)
              .setContentTitle(Str.t(R.string.qvr_could_not_start))
              .setContentText(text)
              .setStyle(new Notification.BigTextStyle().bigText(text))
              .setContentIntent(openApp())
              .setAutoCancel(true)
              .build());
    } catch (SecurityException ignored) {
    }
    android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show();
    RecorderWidget.refresh(this);
    stopSelf();
  }

  /**
   * Starts were requested as foreground services (widget, icon, main screen). Android ends the app
   * if such a service stops before entering the foreground, so a start that cannot record enters
   * it briefly with a permission-free short service, then leaves straight away.
   */
  private void leaveForegroundCleanly() {
    try {
      Notification n =
          new Notification.Builder(this, "complete")
              .setSmallIcon(R.drawable.ic_camera)
              .setContentTitle(Str.t(R.string.qvr_could_not_start))
              .build();
      if (Build.VERSION.SDK_INT >= 34)
        startForeground(43, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE);
      else startForeground(43, n, 0);
    } catch (Exception ignored) {
    }
    try {
      stopForeground(STOP_FOREGROUND_REMOVE);
    } catch (Exception ignored) {
    }
  }

  private PendingIntent openApp() {
    return PendingIntent.getActivity(
        this,
        0,
        new Intent(this, MainActivity.class),
        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
  }

  private Notification notification(String text) {
    Notification.Builder b =
        new Notification.Builder(this, "recording")
            .setSmallIcon(R.drawable.ic_camera)
            .setContentTitle(
                (cfg == null ? "QVR Offline" : str("notification_title", "QVR Offline"))
                    + " · "
                    + (paused ? Str.t(R.string.paused_2) : Str.t(R.string.recording_2)))
            .setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setContentIntent(openApp())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(
                new Notification.Action.Builder(null, Str.t(R.string.stop_save), control(STOP, 1)).build());
    if (cfg != null && !"photo".equals(mode) && opt("notification_pause", false))
      b.addAction(
          new Notification.Action.Builder(null, paused ? Str.t(R.string.resume) : Str.t(R.string.pause), control(PAUSE, 2))
              .build());
    if (cfg != null && !"audio".equals(mode) && legacy == null && opt("notification_torch", false))
      b.addAction(
          new Notification.Action.Builder(null, torch ? Str.t(R.string.torch_off) : Str.t(R.string.torch_on), control(TORCH, 3))
              .build());
    if (recording && startTime > 0)
      b.setWhen(System.currentTimeMillis() - elapsedMs()).setUsesChronometer(!paused);
    return b.build();
  }

  private PendingIntent control(String a, int id) {
    return PendingIntent.getService(
        this,
        id,
        new Intent(this, RecordingService.class).setAction(a),
        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
  }

  private void setStatus(String text) {
    status = text;
    // Permission changes affect notification visibility, never the capture lifecycle.
    if (!notifications.areNotificationsEnabled()) return;
    if (Build.VERSION.SDK_INT >= 33
        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return;
    try {
      notifications.notify(41, notification(text));
    } catch (SecurityException ignored) {
    }
  }

  private void message(String text) {
    status = text;
    AppSettings.prefs(this).edit().putString("last_status", text).apply();
  }

  private final Runnable pulse =
      new Runnable() {
        public void run() {
          if (!busy || ending) return;
          try {
            if (media != null
                && new StatFs(media.file.getParent()).getAvailableBytes() < MediaFiles.RESERVE) {
              stopRequested = true;
              finishClip(Str.t(R.string.stopped_storage_is_nearly_full), true, false);
              return;
            }
            if (wake != null) wake.acquire(120000);
          } catch (Exception e) {
            stopRequested = true;
            finishClip(Str.f(R.string.storage_check_failed, describe(e)), true, false);
            return;
          }
          if (busy && !ending) work.postDelayed(this, 1000);
        }
      };

  /**
   * Ends each clip at its time or size limit. The recorder is never left to stop itself: on some
   * Android 10 phones that crashes the media service and the clip cannot be played.
   */
  private final Runnable limits =
      new Runnable() {
        public void run() {
          work.removeCallbacks(this);
          if (!started || paused || ending || finishing || media == null) return;
          long left =
              CapturePolicy.clipTimeLeft(
                  config.getIntExtra("seconds", 0),
                  SystemClock.elapsedRealtime() - clipStartedAt,
                  pauseTotal - clipPauseBase);
          if (left <= 0) {
            finishClip(Str.t(R.string.recording_limit_reached), true, true);
            return;
          }
          if (media.file.length() >= clipTarget) {
            finishClip(
                Str.t(
                    opt("repeat_fix", false) && opt("size_on", false)
                        ? R.string.file_size_watchdog_limit
                        : R.string.recording_limit_reached),
                true,
                true);
            return;
          }
          work.postDelayed(this, Math.min(left, opt("size_on", false) ? 250 : 1000));
        }
      };

  private void openClip() {
    if (ending || stopRequested) {
      finishClip(Str.t(R.string.stopped), true, false);
      return;
    }
    try {
      finishing = false;
      started = false;
      paused = false;
      warmupRejected = false;
      clipStartedAt = 0;
      media = MediaFiles.create(this, mode, cfg);
      long token = ++generation;
      setStatus(clips == 0 ? Str.preparing(mode) : Str.f(R.string.preparing_clip, (clips + 1)));
      if (mode.equals("audio")) {
        prepareRecorder(null, null, 0, false);
        recorder.start();
        didStart(Str.t(R.string.audio_recording));
      } else if (api.equals("camera1")) openLegacy(token);
      else openCamera(token);
      work.postDelayed(
          () -> {
            if (busy && !started && !ending && !finishing && generation == token)
              startupFailure(Str.t(R.string.camera_did_not_start_within_20));
          },
          20000);
    } catch (Exception e) {
      startupFailure(Str.f(R.string.could_not_start, describe(e)));
    }
  }

  private int orientation(int sensor, boolean front) {
    return CapturePolicy.orientation(
        sensor,
        CaptureOptions.rotation(str("orientation", "auto"), config.getIntExtra("rotation", 0)),
        front);
  }

  private Size chooseSize(Size[] sizes) {
    if (sizes == null || sizes.length == 0)
      throw new IllegalStateException(Str.t(R.string.camera_has_no_recording_sizes));
    String requested = fallback ? "1280x720" : str("resolution", "1920x1080");
    int w = 1920, h = 1080;
    try {
      String[] v = requested.split("x");
      w = Integer.parseInt(v[0]);
      h = Integer.parseInt(v[1]);
    } catch (Exception ignored) {
    }
    int[][] dims = new int[sizes.length][2];
    for (int n = 0; n < sizes.length; n++) {
      dims[n][0] = sizes[n].getWidth();
      dims[n][1] = sizes[n].getHeight();
    }
    Size best =
        sizes[
            CapturePolicy.negotiateSize(
                dims, w, h, opt("aspect_fix", false), requested.equals("highest"))];
    if (!requested.equals("highest") && (best.getWidth() != w || best.getHeight() != h))
      note(Str.f(R.string.resolution_x, requested, best.getWidth(), best.getHeight()));
    return best;
  }

  private void openCamera(final long token) throws Exception {
    CameraManager manager = getSystemService(CameraManager.class);
    CameraCharacteristics logical = manager.getCameraCharacteristics(cameraId);
    characteristics = physical.isEmpty() ? logical : manager.getCameraCharacteristics(physical);
    StreamConfigurationMap map =
        characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
    if (map == null) throw new IOException(Str.t(R.string.camera_has_no_output_configuration));
    Integer sensor = characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION),
        facing = characteristics.get(CameraCharacteristics.LENS_FACING);
    int rotation =
        orientation(
            sensor == null ? 0 : sensor,
            Integer.valueOf(CameraCharacteristics.LENS_FACING_FRONT).equals(facing));
    if (mode.equals("photo")) {
      Size z = chooseSize(map.getOutputSizes(ImageFormat.JPEG));
      reader = ImageReader.newInstance(z.getWidth(), z.getHeight(), ImageFormat.JPEG, 2);
      reader.setOnImageAvailableListener(
          r -> {
            if (ending || finishing || generation != token) return;
            try (Image image = r.acquireNextImage()) {
              if (image == null) return;
              ByteBuffer b = image.getPlanes()[0].getBuffer();
              try (FileOutputStream out = new FileOutputStream(media.file)) {
                byte[] bytes = new byte[b.remaining()];
                b.get(bytes);
                out.write(bytes);
                out.getFD().sync();
              }
              started = true;
              clips++;
              if (opt("vibrate_start", true)) vibrate();
              finishClip(Str.t(R.string.photo_saved), true, false);
            } catch (Exception e) {
              finishClip(Str.f(R.string.photo_failed, describe(e)), false, false);
            }
          },
          work);
      outputTarget = reader.getSurface();
      // A small hidden preview lets focus and exposure settle for about a second before the shot.
      try {
        Size warm = warmupSize(map.getOutputSizes(SurfaceTexture.class), z);
        if (warm != null) {
          photoTexture = new SurfaceTexture(false);
          photoTexture.setDefaultBufferSize(warm.getWidth(), warm.getHeight());
          photoSurface = new Surface(photoTexture);
        }
      } catch (Exception e) {
        photoSurface = null;
        note(Str.t(R.string.photo_warm_up_unavailable_taking_the));
      }
    } else {
      videoSize = chooseSize(map.getOutputSizes(MediaRecorder.class));
      prepareRecorder(characteristics, videoSize, rotation, false);
      recordingSurface = recorder.getSurface();
      outputTarget = recordingSurface;
    }
    if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
      throw new SecurityException(Str.t(R.string.camera_permission_was_revoked));
    manager.openCamera(
        cameraId,
        new CameraDevice.StateCallback() {
          public void onOpened(CameraDevice device) {
            if (ending || finishing || generation != token) {
              device.close();
              return;
            }
            camera = device;
            createCameraSession(token, rotation);
          }

          public void onDisconnected(CameraDevice d) {
            d.close();
            if (!ending && !finishing && generation == token)
              finishClip(Str.t(R.string.camera_disconnected), true, false);
          }

          public void onError(CameraDevice d, int error) {
            d.close();
            if (!ending && !finishing && generation == token) {
              if (!started) startupFailure(Str.f(R.string.camera_error, error));
              else finishClip(Str.f(R.string.camera_error, error), true, false);
            }
          }
        },
        work);
  }

  private static Size warmupSize(Size[] sizes, Size photo) {
    if (sizes == null || sizes.length == 0) return null;
    double aspect = (double) photo.getWidth() / photo.getHeight();
    Size best = null;
    double score = Double.MAX_VALUE;
    for (Size s : sizes) {
      if (s.getWidth() > 1920 || s.getHeight() > 1080) continue;
      double d =
          Math.abs((double) s.getWidth() / s.getHeight() - aspect) * 10
              + Math.abs(s.getWidth() - 1280) / 1000d;
      if (d < score) {
        score = d;
        best = s;
      }
    }
    return best;
  }

  private Surface makePreview() {
    if (!opt("preview", false)
        || availablePreview == null
        || videoSize == null
        || mode.equals("photo")) return null;
    try {
      availablePreview.setDefaultBufferSize(videoSize.getWidth(), videoSize.getHeight());
      Surface s = new Surface(availablePreview);
      previewSurfaces.add(s);
      return s;
    } catch (Exception e) {
      note(Str.f(R.string.preview_unavailable_2, e.getMessage()));
      return null;
    }
  }

  private void createCameraSession(final long token, final int rotation) {
    if (camera == null || ending || finishing) return;
    final Surface preview = makePreview();
    final Surface warmup = mode.equals("photo") && !warmupRejected ? photoSurface : null;
    ArrayList<Surface> targets = new ArrayList<>();
    targets.add(outputTarget);
    if (preview != null) targets.add(preview);
    if (warmup != null) targets.add(warmup);
    ArrayList<OutputConfiguration> outputs = new ArrayList<>();
    for (Surface target : targets) {
      OutputConfiguration out = new OutputConfiguration(target);
      if (!physical.isEmpty()) out.setPhysicalCameraId(physical);
      outputs.add(out);
    }
    try {
      camera.createCaptureSession(
          new SessionConfiguration(
              SessionConfiguration.SESSION_REGULAR,
              outputs,
              command -> work.post(command),
              new CameraCaptureSession.StateCallback() {
                public void onConfigured(CameraCaptureSession s) {
                  if (ending || finishing || generation != token) {
                    s.close();
                    return;
                  }
                  session = s;
                  activePreview = preview;
                  try {
                    CaptureRequest.Builder b =
                        camera.createCaptureRequest(
                            mode.equals("photo")
                                ? CameraDevice.TEMPLATE_STILL_CAPTURE
                                : CameraDevice.TEMPLATE_RECORD);
                    b.addTarget(outputTarget);
                    if (preview != null) b.addTarget(preview);
                    configureRequest(b, characteristics);
                    if (mode.equals("photo")) {
                      b.set(CaptureRequest.JPEG_ORIENTATION, rotation);
                      final CaptureRequest still = b.build();
                      final CameraCaptureSession.CaptureCallback stillDone =
                          new CameraCaptureSession.CaptureCallback() {
                            public void onCaptureFailed(
                                CameraCaptureSession cs,
                                CaptureRequest request,
                                CaptureFailure failure) {
                              finishClip(Str.t(R.string.photo_capture_failed_2), false, false);
                            }
                          };
                      if (warmup == null) s.capture(still, stillDone, work);
                      else {
                        CaptureRequest.Builder w =
                            camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
                        w.addTarget(warmup);
                        configureRequest(w, characteristics);
                        s.setRepeatingRequest(w.build(), null, work);
                        work.postDelayed(
                            () -> {
                              if (ending || finishing || generation != token || session != s)
                                return;
                              try {
                                s.capture(still, stillDone, work);
                              } catch (Exception e) {
                                finishClip(Str.f(R.string.photo_capture_failed, describe(e)), false, false);
                              }
                            },
                            1000);
                      }
                    } else {
                      s.setRepeatingRequest(b.build(), null, work);
                      if (!started) {
                        recorder.start();
                        didStart(
                            Str.f(R.string.recording_fps, config.getStringExtra("actual_size"), config.getIntExtra("actual_fps", 30), (withAudio ? Str.t(R.string.microphone_on) : Str.t(R.string.no_audio))));
                      }
                      if (str("focus", "continuous").equals("auto")) {
                        b.set(
                            CaptureRequest.CONTROL_AF_TRIGGER,
                            CaptureRequest.CONTROL_AF_TRIGGER_START);
                        s.capture(b.build(), null, work);
                      }
                    }
                  } catch (Exception e) {
                    if (!started) startupFailure(Str.f(R.string.capture_failed, describe(e)));
                    else {
                      note(Str.f(R.string.preview_torch_update_failed, describe(e)));
                      setStatus(Str.t(R.string.recording_camera_control_update_unavailable));
                    }
                  }
                }

                public void onConfigureFailed(CameraCaptureSession s) {
                  if (generation != token || ending || finishing) return;
                  if (warmup != null) {
                    warmupRejected = true;
                    note(Str.t(R.string.photo_warm_up_rejected_by_this));
                    createCameraSession(token, rotation);
                  } else if (preview != null) {
                    cfg.putBoolean("preview", false);
                    note(Str.t(R.string.live_preview_rejected_by_this_camera));
                    createCameraSession(token, rotation);
                  } else startupFailure(Str.t(R.string.camera_rejected_the_requested_stream_configurati));
                }
              }));
    } catch (Exception e) {
      startupFailure(Str.f(R.string.cannot_configure_camera, describe(e)));
    }
  }

  private void rebuildPreview() {
    if (busy
        && started
        && legacy != null
        && availablePreview != null
        && availablePreview != legacyPreview) {
      note(
          Str.t(R.string.legacy_preview_must_be_started_from_2));
      setStatus(Str.t(R.string.recording_continues_camera1_preview_requires_a));
      AppSettings.prefs(this)
          .edit()
          .putString(
              "last_capture_report",
              Str.f(R.string.legacy_preview_must_be_started_from, AppSettings.prefs(this).getString("last_capture_report", "")))
          .apply();
      return;
    }
    if (!busy || ending || finishing || !started || camera == null || mode.equals("photo")) return;
    if (session != null) {
      try {
        session.stopRepeating();
        session.close();
      } catch (Exception ignored) {
      }
      session = null;
    }
    createCameraSession(generation, 0);
  }

  private Range<Integer> fpsRange(CameraCharacteristics cc, int requested) {
    Range<Integer>[] ranges = cc.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);
    if (ranges == null || ranges.length == 0)
      return new Range<>(Math.min(requested, 30), Math.min(requested, 30));
    int[][] pairs = new int[ranges.length][2];
    for (int n = 0; n < ranges.length; n++) {
      pairs[n][0] = ranges[n].getLower();
      pairs[n][1] = ranges[n].getUpper();
    }
    return ranges[CapturePolicy.chooseFps(pairs, requested)];
  }

  private void prepareRecorder(CameraCharacteristics cc, Size size, int rotation, boolean old)
      throws Exception {
    recorder = Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(this) : new MediaRecorder();
    if (old) recorder.setCamera(legacy);
    if (withAudio) {
      String source =
          fallback
              ? (mode.equals("audio") ? "mic" : "camcorder")
              : str("audio_source", mode.equals("audio") ? "mic" : "camcorder");
      if (source.equals("unprocessed")
          && !"true"
              .equals(
                  getSystemService(AudioManager.class)
                      .getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED))) {
        source = "mic";
        note(Str.t(R.string.unprocessed_audio_unavailable_microphone));
      }
      recorder.setAudioSource(CaptureOptions.audioSource(source));
    }
    if (!mode.equals("audio"))
      recorder.setVideoSource(
          old ? MediaRecorder.VideoSource.CAMERA : MediaRecorder.VideoSource.SURFACE);
    recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
    recorder.setOutputFile(media.file.getAbsolutePath());
    if (withAudio) {
      recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
      recorder.setAudioEncodingBitRate((fallback ? 128 : num("audio_kbps", 128)) * 1000);
      recorder.setAudioSamplingRate(fallback ? 48000 : num("audio_hz", 48000));
      recorder.setAudioChannels(1);
    }
    if (!mode.equals("audio")) {
      int requested = num("fps", 30);
      if (requested <= 0) requested = 30;
      if (fallback) requested = 30;
      int fps = requested;
      if (cc != null) {
        long duration =
            cc.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                .getOutputMinFrameDuration(MediaRecorder.class, size);
        if (duration > 0) fps = Math.min(fps, (int) Math.max(1, 1000000000L / duration));
        Range<Integer> range = fpsRange(cc, fps);
        fps = Math.max(range.getLower(), Math.min(range.getUpper(), fps));
        config.putExtra("range_lo", range.getLower()).putExtra("range_hi", range.getUpper());
      } else fps = config.getIntExtra("legacy_fps", Math.min(fps, 30));
      if (fps != num("fps", 30) && num("fps", 30) != 0)
        note(Str.f(R.string.frame_rate_fps, num("fps", 30), fps));
      String encoder = fallback ? "h264" : str("encoder", "h264");
      int bits = num("mbps", 0) * 1000000;
      if (bits <= 0)
        bits =
            (int)
                Math.min(
                    80000000,
                    Math.max(
                        2000000,
                        (long) size.getWidth()
                            * size.getHeight()
                            * fps
                            * (encoder.equals("hevc") ? .075 : .12)));
      MediaCodecInfo.VideoCapabilities caps = videoCapabilities(encoder);
      if (caps == null || !caps.isSizeSupported(size.getWidth(), size.getHeight())) {
        if (!encoder.equals("h264")) {
          note(Str.f(R.string.unavailable_at_this_size_h_264, encoder));
          encoder = "h264";
          caps = videoCapabilities(encoder);
        }
      }
      if (caps != null) {
        int before = bits;
        bits = caps.getBitrateRange().clamp(bits);
        if (before != bits) note(Str.f(R.string.video_bitrate_limited_to_mbps, bits / 1000000f));
        Range<Double> rates = caps.getSupportedFrameRatesFor(size.getWidth(), size.getHeight());
        int adjusted = (int) Math.min(fps, rates.getUpper());
        if (adjusted < fps) {
          note(Str.f(R.string.encoder_limited_frame_rate_to_fps, adjusted));
          fps = Math.max(1, adjusted);
        }
      }
      config
          .putExtra("actual_fps", fps)
          .putExtra("actual_size", size.getWidth() + "×" + size.getHeight())
          .putExtra("actual_encoder", encoder)
          .putExtra("actual_bitrate", bits);
      recorder.setVideoEncoder(CaptureOptions.encoder(encoder));
      recorder.setVideoSize(size.getWidth(), size.getHeight());
      recorder.setVideoFrameRate(fps);
      recorder.setVideoEncodingBitRate(bits);
      recorder.setOrientationHint(rotation);
      if (old && opt("preview", false) && availablePreview != null) {
        try {
          Surface s = new Surface(availablePreview);
          previewSurfaces.add(s);
          recorder.setPreviewDisplay(s);
        } catch (Exception e) {
          note(Str.t(R.string.legacy_preview_unavailable));
        }
      }
    }
    // The service ends clips itself (see limits), so there is no recorder time limit.
    long limit = CapturePolicy.clipLimit(config.getIntExtra("max_mb", 0));
    long rate =
        (mode.equals("audio") ? 0 : config.getIntExtra("actual_bitrate", 0))
            + (withAudio ? (fallback ? 128 : num("audio_kbps", 128)) * 1000L : 0);
    clipTarget = CapturePolicy.clipTarget(limit, rate, opt("repeat_fix", false) && opt("size_on", false));
    recorder.setMaxFileSize(CapturePolicy.recorderLimit(limit, rate));
    recorder.setOnInfoListener(
        (r, what, extra) -> {
          if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED
              || what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED)
            work.post(
                () -> {
                  if (r == recorder && !finishing && !ending)
                    finishClip(Str.t(R.string.recording_limit_reached), true, true);
                });
        });
    recorder.setOnErrorListener(
        (r, what, extra) ->
            work.post(
                () -> {
                  if (r == recorder && !ending && !finishing)
                    finishClip(Str.f(R.string.encoder_error, what, extra), true, false);
                }));
    recorder.prepare();
  }

  private MediaCodecInfo.VideoCapabilities videoCapabilities(String encoder) {
    String mime = CaptureOptions.mime(encoder);
    for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos())
      if (info.isEncoder())
        for (String type : info.getSupportedTypes())
          if (type.equalsIgnoreCase(mime))
            try {
              return info.getCapabilitiesForType(type).getVideoCapabilities();
            } catch (Exception ignored) {
            }
    return null;
  }

  private void configureRequest(CaptureRequest.Builder b, CameraCharacteristics cc) {
    b.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
    int af =
        str("focus", "continuous").equals("off") || str("focus", "continuous").equals("infinity")
            ? 0
            : str("focus", "continuous").equals("auto")
                ? 1
                : str("focus", "continuous").equals("macro") ? 2 : 3;
    int[] modes = cc.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);
    if (!CaptureOptions.contains(modes, af)) {
      note(Str.t(R.string.focus_mode_unavailable_camera_default));
      af = CaptureOptions.contains(modes, 3) ? 3 : CaptureOptions.contains(modes, 1) ? 1 : 0;
    }
    if (CaptureOptions.contains(modes, af)) {
      b.set(CaptureRequest.CONTROL_AF_MODE, af);
      if (af == 0 && str("focus", "continuous").equals("infinity"))
        b.set(CaptureRequest.LENS_FOCUS_DISTANCE, 0f);
    }
    if (!mode.equals("photo"))
      b.set(
          CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
          new Range<>(config.getIntExtra("range_lo", 15), config.getIntExtra("range_hi", 30)));
    if (Boolean.TRUE.equals(cc.get(CameraCharacteristics.FLASH_INFO_AVAILABLE)))
      b.set(
          CaptureRequest.FLASH_MODE,
          torch ? CaptureRequest.FLASH_MODE_TORCH : CaptureRequest.FLASH_MODE_OFF);
    else if (torch) {
      note(Str.t(R.string.this_camera_has_no_torch));
      torch = false;
    }
    if (opt("stabilize", false)) {
      if (CaptureOptions.contains(
          cc.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES), 1))
        b.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE, 1);
      else if (CaptureOptions.contains(
          cc.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION), 1)) {
        b.set(CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE, 1);
        note(Str.t(R.string.using_optical_stabilisation_instead_of_video));
      } else note(Str.t(R.string.stabilisation_unavailable_on_this_camera));
    }
    int noise = CaptureOptions.noise(str("noise", "default"));
    if (noise >= 0) {
      if (CaptureOptions.contains(
          cc.get(CameraCharacteristics.NOISE_REDUCTION_AVAILABLE_NOISE_REDUCTION_MODES), noise))
        b.set(CaptureRequest.NOISE_REDUCTION_MODE, noise);
      else note(Str.t(R.string.noise_reduction_mode_unavailable_camera_default));
    }
    int wb = opt("wb_on", false) ? CaptureOptions.wb(str("wb_mode", "daylight")) : 1;
    if (CaptureOptions.contains(cc.get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES), wb))
      b.set(CaptureRequest.CONTROL_AWB_MODE, wb);
    else note(Str.t(R.string.white_balance_unavailable_auto));
    int effect = CaptureOptions.effect(str("effect", "none"));
    if (CaptureOptions.contains(cc.get(CameraCharacteristics.CONTROL_AVAILABLE_EFFECTS), effect))
      b.set(CaptureRequest.CONTROL_EFFECT_MODE, effect);
    else if (effect != 0) note(Str.t(R.string.colour_effect_unavailable_none));
    float ev = dec("exposure", 0);
    if (opt("night_vision", false)) {
      if (CaptureOptions.contains(
          cc.get(CameraCharacteristics.CONTROL_AVAILABLE_SCENE_MODES),
          CaptureRequest.CONTROL_SCENE_MODE_NIGHT)) {
        b.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_USE_SCENE_MODE);
        b.set(CaptureRequest.CONTROL_SCENE_MODE, CaptureRequest.CONTROL_SCENE_MODE_NIGHT);
      } else {
        ev += 1;
        note(Str.t(R.string.night_scene_unavailable_1_ev_low));
      }
    }
    Range<Integer> range = cc.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE);
    Rational step = cc.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP);
    if (range != null && step != null && step.floatValue() > 0) {
      int request = Math.round(ev / step.floatValue()), actual = range.clamp(request);
      b.set(CaptureRequest.CONTROL_AE_EXPOSURE_COMPENSATION, actual);
      if (request != actual) note(Str.f(R.string.exposure_limited_to_ev, (actual * step.floatValue())));
    } else if (ev != 0) note(Str.t(R.string.exposure_compensation_unavailable));
    float requested = Math.max(1, dec("zoom", 1));
    if (android.os.Build.VERSION.SDK_INT >= 30) {
      Range<Float> zoomRange = cc.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE);
      if (zoomRange != null) {
        float z = zoomRange.clamp(requested);
        b.set(CaptureRequest.CONTROL_ZOOM_RATIO, z);
        if (z != requested) note(Str.f(R.string.zoom_limited_to, z));
        return;
      }
    }
    Float max = cc.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM);
    float z = Math.max(1, Math.min(max == null ? 1 : max, requested));
    if (z != requested) note(Str.f(R.string.zoom_limited_to, z));
    Rect sensor = cc.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
    if (z > 1 && sensor != null) {
      int w = (int) (sensor.width() / z), h = (int) (sensor.height() / z);
      b.set(
          CaptureRequest.SCALER_CROP_REGION,
          new Rect(
              sensor.centerX() - w / 2,
              sensor.centerY() - h / 2,
              sensor.centerX() + w / 2,
              sensor.centerY() + h / 2));
    }
  }

  private void openLegacy(long token) throws Exception {
    int id = Integer.parseInt(cameraId);
    legacy = android.hardware.Camera.open(id);
    android.hardware.Camera.CameraInfo info = new android.hardware.Camera.CameraInfo();
    android.hardware.Camera.getCameraInfo(id, info);
    android.hardware.Camera.Parameters p = legacy.getParameters();
    List<android.hardware.Camera.Size> sizes =
        mode.equals("photo") ? p.getSupportedPictureSizes() : p.getSupportedVideoSizes();
    if (sizes == null) sizes = p.getSupportedPreviewSizes();
    Size[] translated = new Size[sizes.size()];
    for (int n = 0; n < sizes.size(); n++)
      translated[n] = new Size(sizes.get(n).width, sizes.get(n).height);
    videoSize = chooseSize(translated);
    Size preview = videoSize;
    double error = Double.MAX_VALUE;
    for (android.hardware.Camera.Size z : p.getSupportedPreviewSizes()) {
      double score =
          Math.abs(
                      (double) z.width / z.height
                          - (double) videoSize.getWidth() / videoSize.getHeight())
                  * 10
              + Math.abs(z.width - videoSize.getWidth()) / 1000d;
      if (score < error) {
        error = score;
        preview = new Size(z.width, z.height);
      }
    }
    p.setPreviewSize(preview.getWidth(), preview.getHeight());
    if (mode.equals("photo")) {
      p.setPictureSize(videoSize.getWidth(), videoSize.getHeight());
      p.setRotation(
          orientation(
              info.orientation,
              info.facing == android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT));
    }
    String focus =
        str("focus", "continuous").equals("continuous")
            ? "continuous-video"
            : str("focus", "continuous").equals("off") ? "fixed" : str("focus", "continuous");
    if (p.getSupportedFocusModes() != null && p.getSupportedFocusModes().contains(focus))
      p.setFocusMode(focus);
    else note(Str.t(R.string.legacy_focus_mode_unavailable_camera_default));
    String wb = opt("wb_on", false) ? CaptureOptions.legacyWb(str("wb_mode", "daylight")) : "auto";
    if (p.getSupportedWhiteBalance() != null && p.getSupportedWhiteBalance().contains(wb))
      p.setWhiteBalance(wb);
    else if (!wb.equals("auto")) note(Str.t(R.string.legacy_white_balance_unavailable_auto));
    String effect = str("effect", "none");
    if (p.getSupportedColorEffects() != null && p.getSupportedColorEffects().contains(effect))
      p.setColorEffect(effect);
    else if (!effect.equals("none")) note(Str.t(R.string.legacy_colour_effect_unavailable_none));
    if (torch && p.getSupportedFlashModes() != null && p.getSupportedFlashModes().contains("torch"))
      p.setFlashMode("torch");
    else if (torch) {
      torch = false;
      note(Str.t(R.string.legacy_torch_unavailable));
    }
    if (opt("stabilize", false)) {
      if (p.isVideoStabilizationSupported()) p.setVideoStabilization(true);
      else note(Str.t(R.string.legacy_video_stabilisation_unavailable));
    }
    float ev = dec("exposure", 0);
    if (opt("night_vision", false)) {
      if (p.getSupportedSceneModes() != null && p.getSupportedSceneModes().contains("night"))
        p.setSceneMode("night");
      else {
        ev += 1;
        note(Str.t(R.string.legacy_night_scene_unavailable_exposure_compensa));
      }
    }
    if (p.getExposureCompensationStep() > 0) {
      int request = Math.round(ev / p.getExposureCompensationStep()),
          value =
              Math.max(
                  p.getMinExposureCompensation(),
                  Math.min(p.getMaxExposureCompensation(), request));
      p.setExposureCompensation(value);
      if (value != request) note(Str.t(R.string.legacy_exposure_limited_by_camera));
    }
    if (p.isZoomSupported()) {
      List<Integer> ratios = p.getZoomRatios();
      int best = 0;
      float diff = Float.MAX_VALUE;
      for (int n = 0; n < ratios.size(); n++) {
        float d = Math.abs(ratios.get(n) / 100f - dec("zoom", 1));
        if (d < diff) {
          best = n;
          diff = d;
        }
      }
      p.setZoom(best);
      if (diff > .06f) note(Str.f(R.string.legacy_zoom_adjusted_to, ratios.get(best) / 100f));
    } else if (dec("zoom", 1) > 1) note(Str.t(R.string.legacy_zoom_unavailable));
    if (!str("noise", "default").equals("default"))
      note(Str.t(R.string.legacy_camera1_has_no_standard_noise));
    if (!physical.isEmpty()) note(Str.t(R.string.physical_lens_selection_is_available_only));
    int requested = fallback ? 30 : num("fps", 30);
    if (requested <= 0) requested = 30;
    List<int[]> rates = p.getSupportedPreviewFpsRange();
    int[] best = null;
    long bestScore = Long.MAX_VALUE;
    for (int[] rate : rates) {
      long score =
          Math.abs(rate[1] - requested * 1000L) + Math.abs(rate[0] - requested * 1000L) / 4;
      if (score < bestScore) {
        bestScore = score;
        best = rate;
      }
    }
    int fps = Math.min(requested, 30);
    if (best != null) {
      p.setPreviewFpsRange(best[0], best[1]);
      fps = Math.max(1, Math.min(requested, best[1] / 1000));
    }
    config.putExtra("legacy_fps", fps);
    legacy.setParameters(p);
    legacy.setDisplayOrientation(
        orientation(
            info.orientation,
            info.facing == android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT));
    if (opt("preview", false) && availablePreview != null) {
      legacyPreview = availablePreview;
      legacy.setPreviewTexture(legacyPreview);
    } else {
      dummyTexture = new SurfaceTexture(0);
      dummyTexture.setDefaultBufferSize(preview.getWidth(), preview.getHeight());
      legacy.setPreviewTexture(dummyTexture);
    }
    try {
      legacy.enableShutterSound(opt("shutter", false));
    } catch (Exception ignored) {
    }
    legacy.startPreview();
    if (mode.equals("photo")) {
      final android.hardware.Camera owner = legacy;
      // Let focus and exposure settle for about a second before the shot.
      work.postDelayed(
          () -> {
            if (ending || finishing || generation != token || legacy != owner) return;
            try {
              owner.takePicture(
                  null,
                  null,
                  (bytes, c) ->
                      work.post(
                          () -> {
                            if (ending || finishing || generation != token) return;
                            try (FileOutputStream out = new FileOutputStream(media.file)) {
                              out.write(bytes);
                              out.getFD().sync();
                              started = true;
                              clips++;
                              finishClip(Str.t(R.string.photo_saved), true, false);
                            } catch (Exception e) {
                              finishClip(Str.f(R.string.photo_failed, describe(e)), false, false);
                            }
                          }));
            } catch (Exception e) {
              finishClip(Str.f(R.string.photo_failed, describe(e)), false, false);
            }
          },
          1000);
    } else {
      legacyActive = true;
      legacy.unlock();
      prepareRecorder(
          null,
          videoSize,
          orientation(
              info.orientation,
              info.facing == android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT),
          true);
      recorder.start();
      didStart(
          Str.f(R.string.recording_fps_camera1, config.getStringExtra("actual_size"), config.getIntExtra("actual_fps", 30), (withAudio ? Str.t(R.string.microphone_on) : Str.t(R.string.no_audio))));
    }
  }

  private void startupFailure(String reason) {
    if (ending || finishing) return;
    if (!started && !fallback && !stopRequested) {
      fallback = true;
      generation++;
      closeCapture();
      if (media != null) media.discardUnstarted();
      note(
          Str.f(R.string.compatibility_retry_using_720p_30_fps, reason));
      cfg.putString("resolution", "1280x720");
      cfg.putInt("fps", 30);
      cfg.putInt("mbps", 0);
      cfg.putString("encoder", "h264");
      cfg.putString("focus", "continuous");
      cfg.putString("noise", "default");
      cfg.putString("effect", "none");
      cfg.putBoolean("wb_on", false);
      cfg.putFloat("exposure", 0);
      cfg.putBoolean("night_vision", false);
      cfg.putBoolean("stabilize", false);
      cfg.putBoolean("preview", false);
      cfg.putFloat("zoom", 1);
      physical = "";
      openClip();
    } else finishClip(reason, false, false);
  }

  private void didStart(String text) {
    started = true;
    recording = true;
    paused = false;
    clips++;
    clipStartedAt = SystemClock.elapsedRealtime();
    clipPauseBase = pauseTotal;
    if (startTime == 0) {
      startTime = clipStartedAt;
      if (opt("vibrate_start", true)) vibrate();
      if (opt("shutter", false)) sound.play(MediaActionSound.START_VIDEO_RECORDING);
      applyDnd();
    }
    String details =
        text
            + "\n"
            + (mode.equals("audio")
                ? Str.t(R.string.aac_audio)
                : config.getStringExtra("actual_encoder")
                    + " · "
                    + config.getIntExtra("actual_bitrate", 0) / 1000000f
                    + " Mbps")
            + "\n"
            + (notes.isEmpty()
                ? Str.t(R.string.requested_settings_accepted)
                : android.text.TextUtils.join("\n", notes));
    AppSettings.prefs(this).edit().putString("last_capture_report", details).apply();
    setStatus(text + (notes.isEmpty() ? "" : Str.t(R.string.settings_adjusted_see_recording_details_2)));
    RecorderWidget.refresh(this);
    work.post(limits);
  }

  private void applyDnd() {
    if (!opt("dnd", false)) return;
    try {
      if (notifications.isNotificationPolicyAccessGranted()) {
        previousDnd = notifications.getCurrentInterruptionFilter();
        AppSettings.prefs(this)
            .edit()
            .putBoolean("dnd_owned", true)
            .putInt("dnd_previous", previousDnd)
            .apply();
        notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
        dndApplied = true;
      } else note(Str.t(R.string.do_not_disturb_access_missing_setting));
    } catch (Exception e) {
      note(Str.t(R.string.do_not_disturb_could_not_be));
    }
  }

  private void releaseDnd() {
    if (!dndApplied) return;
    try {
      notifications.setInterruptionFilter(
          Build.VERSION.SDK_INT >= 35 ? NotificationManager.INTERRUPTION_FILTER_ALL : previousDnd);
      AppSettings.prefs(this).edit().putBoolean("dnd_owned", false).apply();
    } catch (Exception ignored) {
    }
    dndApplied = false;
  }

  private void vibrate() {
    try {
      Vibrator v = getSystemService(Vibrator.class);
      if (v != null && v.hasVibrator())
        v.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
    } catch (Exception ignored) {
    }
  }

  private void togglePause() {
    if (!started || ending || finishing || recorder == null) return;
    try {
      if (paused) {
        recorder.resume();
        pauseTotal += SystemClock.elapsedRealtime() - pausedAt;
        pausedAt = 0;
      } else {
        recorder.pause();
        pausedAt = SystemClock.elapsedRealtime();
      }
      paused = !paused;
      setStatus(paused ? Str.t(R.string.paused_camera_remains_active) : Str.t(R.string.recording_resumed));
      RecorderWidget.refresh(this);
      work.post(limits);
    } catch (Exception e) {
      finishClip(Str.f(R.string.pause_resume_failed, describe(e)), true, false);
    }
  }

  private void toggleTorch() {
    if (!started || ending || finishing || mode.equals("audio")) return;
    if (legacy != null) {
      // Android's older Camera1 route cannot change the torch while it is recording, on any phone.
      setStatus(Str.t(R.string.recording_the_torch_can_t_change));
      new Handler(Looper.getMainLooper())
          .post(
              () ->
                  android.widget.Toast.makeText(
                          this,
                          Str.t(R.string.the_torch_can_t_change_during),
                          android.widget.Toast.LENGTH_LONG)
                      .show());
      return;
    }
    torch = !torch;
    try {
      if (session != null && camera != null) {
        CaptureRequest.Builder b = camera.createCaptureRequest(CameraDevice.TEMPLATE_RECORD);
        b.addTarget(outputTarget);
        for (Surface s : currentPreviewTargets()) b.addTarget(s);
        configureRequest(b, characteristics);
        session.setRepeatingRequest(b.build(), null, work);
      }
      setStatus(torch ? Str.t(R.string.recording_torch_on) : Str.t(R.string.recording_torch_off));
    } catch (Exception e) {
      torch = false;
      note(Str.f(R.string.torch_update_failed, e.getMessage()));
      setStatus(Str.t(R.string.recording_torch_unavailable));
    }
  }

  private java.util.List<Surface> currentPreviewTargets() {
    return activePreview == null
        ? Collections.emptyList()
        : Collections.singletonList(activePreview);
  }

  private Surface activePreview;

  private void closeCapture() {
    if (session != null) {
      try {
        session.stopRepeating();
        session.abortCaptures();
      } catch (Exception ignored) {
      }
      try {
        session.close();
      } catch (Exception ignored) {
      }
      session = null;
    }
    if (recorder != null) {
      try {
        recorder.reset();
      } catch (Exception ignored) {
      }
      try {
        recorder.release();
      } catch (Exception ignored) {
      }
      recorder = null;
    }
    if (camera != null) {
      try {
        camera.close();
      } catch (Exception ignored) {
      }
      camera = null;
    }
    if (legacy != null) {
      try {
        legacy.lock();
        legacy.stopPreview();
        legacy.release();
      } catch (Exception ignored) {
      }
      legacy = null;
    }
    legacyActive = false;
    if (photoSurface != null) {
      try {
        photoSurface.release();
      } catch (Exception ignored) {
      }
      photoSurface = null;
    }
    if (photoTexture != null) {
      try {
        photoTexture.release();
      } catch (Exception ignored) {
      }
      photoTexture = null;
    }
    if (reader != null) {
      reader.close();
      reader = null;
    }
    if (recordingSurface != null) {
      recordingSurface.release();
      recordingSurface = null;
    }
    for (Surface s : previewSurfaces)
      try {
        s.release();
      } catch (Exception ignored) {
      }
    previewSurfaces.clear();
    activePreview = null;
    if (dummyTexture != null) {
      dummyTexture.release();
      dummyTexture = null;
    }
    for (SurfaceTexture t : retiredTextures)
      try {
        t.release();
      } catch (Exception ignored) {
      }
    retiredTextures.clear();
    legacyPreview = null;
  }

  private void finishClip(String reason, boolean save, boolean limit) {
    if (ending || finishing) return;
    finishing = true;
    generation++;
    boolean encoded = started && save;
    if (recorder != null && started) {
      try {
        recorder.stop();
      } catch (Exception e) {
        encoded = false;
        if (!limit) reason += Str.t(R.string.encoder_reported_an_error_while_stopping);
      }
    }
    closeCapture();
    boolean cleanStop = encoded, broken = false;
    if (save && started && media != null) {
      encoded = media.valid();
      broken = !encoded;
    }
    recording = false;
    paused = false;
    boolean published = false;
    if (broken) {
      // Keep the file for recovery, and let a repeating session carry on with the next clip.
      unfinishedInRow++;
      media.discardIfEmpty();
      if (media.file.exists() && (cleanStop || limit))
        unfinished =
            Str.f(
                R.string.save_needs_recovery,
                Str.t(R.string.recording_is_incomplete_the_original_staging));
    } else if (media != null) {
      unfinishedInRow = 0;
      if (encoded)
        try {
          setStatus(Str.t(R.string.saving_recording));
          media.publish();
          published = true;
        } catch (Exception e) {
          reason += Str.f(R.string.save_needs_recovery, describe(e));
        }
      else media.discardIfEmpty();
    }
    boolean more =
        (published || (broken && unfinishedInRow < 3))
            && limit
            && !stopRequested
            && !mode.equals("photo")
            && (opt("dashcam", false)
                || (opt("repeat", false)
                    && (num("repeat_count", 0) == 0 || clips < num("repeat_count", 0))));
    if (published && opt("dashcam", false))
      try {
        MediaFiles.pruneDashcam(this, Math.max(1, num("dashcam_keep", 5)));
      } catch (Exception e) {
        more = false;
        reason += Str.f(R.string.dashcam_retention_stopped, e.getMessage());
      }
    if (more) {
      started = false;
      finishing = false;
      work.postDelayed(this::openClip, 150);
      return;
    }
    ending = true;
    if (startTime > 0) {
      if (opt("vibrate_stop", false)) vibrate();
      if (opt("shutter", false)) sound.play(MediaActionSound.STOP_VIDEO_RECORDING);
    }
    releaseDnd();
    if (wake != null && wake.isHeld()) wake.release();
    String result = reason + (published ? Str.f(R.string.saved, media.name) : "") + unfinished;
    if (!cameraSelectionNote.isEmpty()) result += ". " + cameraSelectionNote + ".";
    else if (!notes.isEmpty()) result += Str.t(R.string.settings_adjusted_see_recording_details);
    busy = false;
    MediaFiles.fileOperation.set(false);
    message(result);
    stopForeground(STOP_FOREGROUND_REMOVE);
    try {
      if (opt("complete_notice", true) && notifications.areNotificationsEnabled())
        notifications.notify(
            42,
            new Notification.Builder(this, "complete")
                .setSmallIcon(R.drawable.ic_camera)
                .setContentTitle(published ? Str.t(R.string.recording_complete) : Str.t(R.string.recording_stopped))
                .setContentText(result)
                .setStyle(new Notification.BigTextStyle().bigText(result))
                .setContentIntent(openApp())
                .setAutoCancel(true)
                .build());
    } catch (SecurityException ignored) {
    }
    RecorderWidget.refresh(this);
    stopSelf();
  }

  private static String describe(Exception e) {
    return e.getClass().getSimpleName() + ": " + e.getMessage();
  }

  @Override
  public void onDestroy() {
    instance = null;
    if (work != null)
      work.post(
          () -> {
            if (!ending && busy && cfg != null) finishClip(Str.t(R.string.service_closed), true, false);
            closeCapture();
            releaseDnd();
            if (sound != null) sound.release();
            thread.quitSafely();
          });
    super.onDestroy();
  }
}
