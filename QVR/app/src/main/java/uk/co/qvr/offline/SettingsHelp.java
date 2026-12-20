// SPDX-License-Identifier: GPL-3.0-only
// QVR – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.co.qvr.offline;

/** Offline settings reference: what each control does and when to use it. */
public final class SettingsHelp {
  private SettingsHelp() {}
  public static final int[] GROUPS = { R.string.general_settings, R.string.view_settings, R.string.video_settings, R.string.repeat_recording_2, R.string.shortcut_settings, R.string.widget_settings_and_icon_editor, R.string.security_settings, R.string.theme_settings, R.string.recordings_and_compatibility };
  public static final int[][][] ENTRIES = {
    {
      { R.string.notifications, R.string.opens_android_notification_settings_for_qvr },
      { R.string.recording_complete, R.string.shows_an_alert_after_recording_stops },
      { R.string.vibrate_when_start_record_video, R.string.gives_a_short_vibration_when_capture },
      { R.string.vibrate_when_stop_record_video, R.string.gives_vibration_feedback_when_capture_stops },
      { R.string.enable_do_not_disturb_while_recording, R.string.requests_android_do_not_disturb_access },
      { R.string.shutter_sound, R.string.plays_start_stop_sounds_as_audible },
      { R.string.pause_and_resume, R.string.adds_pause_resume_to_the_recording },
      { R.string.flashlight_notification_button, R.string.adds_a_torch_control_to_the },
      { R.string.dcim_qvr_offline_selected_output_folder, R.string.chooses_where_new_shared_recordings_are },
      { R.string.ignoring_battery_optimizations, R.string.opens_android_battery_settings_allowing_unrestri },
    },
    {
      { R.string.camera_api, R.string.camera2_is_recommended_and_supports_more },
      { R.string.camera_2, R.string.selects_the_exposed_camera_lens_for },
      { R.string.fix_wide_angle_lens_not_working, R.string.with_camera2_includes_physical_lenses_accessed },
      { R.string.flashlight_recording_light, R.string.requests_the_rear_torch_during_recording },
      { R.string.autofocus_mode, R.string.continuous_video_adapts_focus_during_capture },
      { R.string.noise_reduction_algorithm, R.string.controls_camera_processing_of_image_noise },
      { R.string.video_stabilization, R.string.requests_supported_electronic_video_stabilisatio },
      { R.string.preview_mode, R.string.shows_a_live_camera_view_on },
      { R.string.show_timer, R.string.shows_elapsed_recording_time_in_the },
      { R.string.custom_notification_bar, R.string.sets_the_title_of_qvr_s },
    },
    {
      { R.string.file_name_format, R.string.chooses_the_date_time_part_of },
      { R.string.save_videos_prefix, R.string.adds_optional_text_before_the_date },
      { R.string.file_extension, R.string.sets_the_filename_ending_for_videos },
      { R.string.video_orientation, R.string.sets_playback_rotation_auto_uses_phone },
      { R.string.video_resolution, R.string.requests_the_saved_video_dimensions_higher },
      { R.string.video_aspect_ratio_fix, R.string.when_the_exact_resolution_is_unavailable },
      { R.string.frame_rate, R.string.requests_frames_per_second_default_follows },
      { R.string.bitrate, R.string.sets_video_data_per_second_automatic },
      { R.string.video_encoder, R.string.h_264_is_the_default_for },
      { R.string.audio_source, R.string.chooses_android_s_microphone_processing_preset },
      { R.string.audio_bitrate, R.string.requests_compressed_audio_quality_from_64 },
      { R.string.audio_sample_rate, R.string.requests_audio_samples_per_second_from },
      { R.string.no_sound, R.string.when_enabled_video_is_recorded_without },
      { R.string.zoom_value, R.string.requests_digital_zoom_from_1_20 },
      { R.string.white_balance, R.string.off_uses_automatic_white_balance_enable },
      { R.string.color_effect, R.string.requests_a_camera_colour_effect_none },
      { R.string.night_vision, R.string.requests_supported_low_light_scene_processing },
      { R.string.exposure, R.string.adjusts_requested_brightness_in_exposure_value },
    },
    {
      { R.string.limit_time_2, R.string.sets_a_clip_duration_from_1 },
      { R.string.maximum_file_size_of_video, R.string.sets_an_approximate_per_clip_limit },
      { R.string.repeat_recording_2, R.string.starts_a_new_file_when_a },
      { R.string.fix_repeat_recording_not_working, R.string.adds_an_early_file_size_watchdog },
      { R.string.dash_cam_mode, R.string.loops_recordings_and_automatically_deletes_the },
    },
    {
      { R.string.quick_video_recorder, R.string.opens_the_editor_for_an_icon },
      { R.string.video_recorder, R.string.edits_an_icon_that_starts_stops },
      { R.string.back_camera_recorder, R.string.edits_a_rear_camera_recording_icon },
      { R.string.front_camera_recorder, R.string.edits_a_front_camera_recording_icon },
      { R.string.make_a_new_shortcut, R.string.creates_another_saved_icon_with_its },
      { R.string.dynamic_shortcut_manager, R.string.controls_which_saved_shortcuts_appear_when },
    },
    {
      { R.string.back_camera_widget, R.string.opens_the_rear_camera_icon_editor },
      { R.string.front_camera_widget, R.string.opens_the_front_camera_icon_editor },
      { R.string.flashlight_widget, R.string.edits_adds_a_torch_control_for },
      { R.string.icon_name, R.string.the_text_box_at_the_top },
      { R.string.recording_action, R.string.choose_rear_recording_front_recording_selected },
      { R.string.camera_lens, R.string.choose_the_exact_android_exposed_camera },
      { R.string.home_screen_icon_size_2, R.string.adjusts_the_picture_scale_inside_a },
      { R.string.select_icon_from_gallery, R.string.chooses_an_image_from_your_phone },
      { R.string.select_icon_from_icon_pack, R.string.chooses_one_of_ten_built_in },
      { R.string.use_icon_default, R.string.restores_the_standard_recorder_flashlight_pictur },
      { R.string.make_a_new_shortcut_editor, R.string.requests_an_icon_sized_home_screen },
      { R.string.add_launcher_shortcut, R.string.requests_a_pinned_launcher_icon_recording },
    },
    {
      { R.string.hide_video_in_gallery, R.string.hides_the_recordings_list_inside_qvr },
      { R.string.hide_video_from_system, R.string.saves_new_recordings_in_private_app },
      { R.string.verify_user, R.string.requires_your_qvr_pin_for_settings },
      { R.string.enter_password, R.string.sets_or_changes_the_numeric_qvr },
    },
    {
      { R.string.night_mode, R.string.follow_system_matches_android_s_light },
    },
    {
      { R.string.thumbnails_and_duration, R.string.video_rows_show_a_frame_from },
      { R.string.select_select_all, R.string.tap_select_or_hold_a_recording },
      { R.string.export_2, R.string.choose_one_android_approved_folder_for },
      { R.string.delete, R.string.deletes_selected_original_files_after_confirmati },
      { R.string.play_open_and_share, R.string.tap_a_recording_outside_selection_mode },
      { R.string.compatibility_and_recording_details, R.string.available_lenses_controls_audio_options_and },
    },
  };
}
