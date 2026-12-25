package com.grahambartley.lootlock.text;

import java.util.Arrays;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Language;

public final class LootLockLang {
  private LootLockLang() {}

  public static final String KEY_CATEGORY = "key.categories.loot-lock";
  public static final String KEY_TOGGLE_ENABLED = "key.loot-lock.toggle_enabled";
  public static final String KEY_CYCLE_PROFILE = "key.loot-lock.cycle_profile";
  public static final String KEY_ADD_HOVERED = "key.loot-lock.add_hovered";

  public static final String BRAND = "loot-lock.brand.name";

  public static final String MODE_ALLOWLIST = "loot-lock.enum.mode.allowlist";
  public static final String MODE_DENYLIST = "loot-lock.enum.mode.denylist";
  public static final String ACTION_LEAVE = "loot-lock.enum.action.leave";
  public static final String ACTION_DELETE = "loot-lock.enum.action.delete";

  public static final String SWITCH_ON = "loot-lock.switch.on";
  public static final String SWITCH_OFF = "loot-lock.switch.off";

  public static final String PANEL_HEADER_PLAYER = "loot-lock.panel.header.player";
  public static final String PANEL_HEADER_SERVER = "loot-lock.panel.header.server";
  public static final String PANEL_LABEL_MODE = "loot-lock.panel.label.mode";
  public static final String PANEL_LABEL_ACTION = "loot-lock.panel.label.action";

  public static final String TAB_RULES = "loot-lock.panel.tab.rules";
  public static final String TAB_RULES_COUNT = "loot-lock.panel.tab.rules.count";
  public static final String TAB_SETTINGS = "loot-lock.panel.tab.settings";

  public static final String PROFILE_PLACEHOLDER = "loot-lock.profile.placeholder";
  public static final String PROFILE_RENAME_FIELD = "loot-lock.profile.rename.field";
  public static final String PROFILE_META_DENY_ONE = "loot-lock.profile.meta.deny.one";
  public static final String PROFILE_META_DENY_MANY = "loot-lock.profile.meta.deny.many";
  public static final String PROFILE_META_ALLOW_ONE = "loot-lock.profile.meta.allow.one";
  public static final String PROFILE_META_ALLOW_MANY = "loot-lock.profile.meta.allow.many";

  public static final String DROPDOWN_SWITCH_PROFILE = "loot-lock.dropdown.switch_profile";
  public static final String DROPDOWN_CHANGE_COLOR = "loot-lock.dropdown.change_color";
  public static final String DROPDOWN_NEW_PROFILE = "loot-lock.dropdown.new_profile";
  public static final String DROPDOWN_IMPORT_PROFILE = "loot-lock.dropdown.import_profile";
  public static final String DROPDOWN_AT_CAPACITY = "loot-lock.dropdown.at_capacity";

  public static final String BUTTON_MINI_RENAME = "loot-lock.button.mini.rename";
  public static final String BUTTON_MINI_DUPLICATE = "loot-lock.button.mini.duplicate";
  public static final String BUTTON_MINI_DELETE = "loot-lock.button.mini.delete";
  public static final String BUTTON_MINI_EXPORT = "loot-lock.button.mini.export";
  public static final String BUTTON_MINI_EXPORT_TOOLTIP = "loot-lock.button.mini.export.tooltip";

  public static final String IMPORT_MODAL_TITLE = "loot-lock.import_modal.title";
  public static final String IMPORT_MODAL_DESCRIPTION = "loot-lock.import_modal.description";
  public static final String IMPORT_MODAL_PLACEHOLDER = "loot-lock.import_modal.placeholder";
  public static final String IMPORT_MODAL_CONFIRM = "loot-lock.import_modal.confirm";
  public static final String IMPORT_MODAL_CANCEL = "loot-lock.import_modal.cancel";

  public static final String TOAST_EXPORT_COPIED = "loot-lock.toast.export_copied";
  public static final String TOAST_IMPORT_SUCCESS = "loot-lock.toast.import_success";
  public static final String TOAST_IMPORT_AT_CAPACITY = "loot-lock.toast.import_at_capacity";

  public static final String RULES_SEARCH_FIELD = "loot-lock.rules.search.field";
  public static final String RULES_SEARCH_PLACEHOLDER = "loot-lock.rules.search.placeholder";
  public static final String RULES_ADD_SELECTED = "loot-lock.rules.add_selected";
  public static final String RULES_ADD_SELECTED_COUNT = "loot-lock.rules.add_selected.count";
  public static final String RULES_CLEAR_ALL = "loot-lock.rules.clear_all";
  public static final String RULES_CLEAR_SEARCH = "loot-lock.rules.clear_search";
  public static final String RULES_BULK_RESULTS_ONE = "loot-lock.rules.bulk.results.one";
  public static final String RULES_BULK_RESULTS_MANY = "loot-lock.rules.bulk.results.many";
  public static final String RULES_BULK_RULES_ONE = "loot-lock.rules.bulk.rules.one";
  public static final String RULES_BULK_RULES_MANY = "loot-lock.rules.bulk.rules.many";
  public static final String RULES_HINT_SHIFT = "loot-lock.rules.hint.shift";
  public static final String RULES_HINT_RANGE = "loot-lock.rules.hint.range";
  public static final String RULES_HINT_CTRL = "loot-lock.rules.hint.ctrl";
  public static final String RULES_HINT_PICK = "loot-lock.rules.hint.pick";
  public static final String RULES_EMPTY_SEARCH_TITLE = "loot-lock.rules.empty.search.title";
  public static final String RULES_EMPTY_SEARCH_SUBTITLE = "loot-lock.rules.empty.search.subtitle";
  public static final String RULES_EMPTY_PROFILE_TITLE = "loot-lock.rules.empty.profile.title";
  public static final String RULES_EMPTY_PROFILE_SUBTITLE_1 =
      "loot-lock.rules.empty.profile.subtitle.1";
  public static final String RULES_EMPTY_PROFILE_SUBTITLE_2 =
      "loot-lock.rules.empty.profile.subtitle.2";
  public static final String RULES_ROW_IN_LIST = "loot-lock.rules.row.in_list";
  public static final String RULES_CLEAR_CONFIRM_TITLE = "loot-lock.rules.clear_confirm.title";
  public static final String RULES_CLEAR_CONFIRM_BODY = "loot-lock.rules.clear_confirm.body";

  public static final String CONFIRM_ENABLE_DELETE_TITLE = "loot-lock.confirm.enable_delete.title";
  public static final String CONFIRM_ENABLE_DELETE_BODY = "loot-lock.confirm.enable_delete.body";

  public static final String SUMMARY_OFF_PREFIX = "loot-lock.summary.off.prefix";
  public static final String SUMMARY_OFF_WORD = "loot-lock.summary.off.word";
  public static final String SUMMARY_OFF_SUFFIX = "loot-lock.summary.off.suffix";
  public static final String SUMMARY_NO_ACTIVE = "loot-lock.summary.no_active";
  public static final String SUMMARY_SEPARATOR = "loot-lock.summary.separator";
  public static final String SUMMARY_DENYLIST_EMPTY = "loot-lock.summary.denylist.empty";
  public static final String SUMMARY_DENYLIST_BODY_ONE = "loot-lock.summary.denylist.body.one";
  public static final String SUMMARY_DENYLIST_BODY_MANY = "loot-lock.summary.denylist.body.many";
  public static final String SUMMARY_ALLOWLIST_EMPTY = "loot-lock.summary.allowlist.empty";
  public static final String SUMMARY_ALLOWLIST_INTRO = "loot-lock.summary.allowlist.intro";
  public static final String SUMMARY_ALLOWLIST_BODY_ONE = "loot-lock.summary.allowlist.body.one";
  public static final String SUMMARY_ALLOWLIST_BODY_MANY = "loot-lock.summary.allowlist.body.many";
  public static final String SUMMARY_TAIL_LEAVE_SHORT = "loot-lock.summary.tail.leave_short";
  public static final String SUMMARY_TAIL_LEAVE_LONG = "loot-lock.summary.tail.leave_long";
  public static final String SUMMARY_TAIL_DELETE_PREFIX_SHORT =
      "loot-lock.summary.tail.delete.prefix_short";
  public static final String SUMMARY_TAIL_DELETE_PREFIX_LONG =
      "loot-lock.summary.tail.delete.prefix_long";
  public static final String SUMMARY_TAIL_DELETE_SUFFIX = "loot-lock.summary.tail.delete.suffix";
  public static final String SUMMARY_DELETE_WORD = "loot-lock.summary.delete.word";

  public static final String TOAST_PROFILE_SWITCHED = "loot-lock.toast.profile_switched";
  public static final String TOAST_ENABLED = "loot-lock.toast.enabled";
  public static final String TOAST_DISABLED = "loot-lock.toast.disabled";
  public static final String TOAST_ADDED_TO = "loot-lock.toast.added_to";
  public static final String TOAST_ALREADY_IN = "loot-lock.toast.already_in";
  public static final String TOAST_CANNOT_ADD = "loot-lock.toast.cannot_add";

  public static final String ONBOARDING_TITLE = "loot-lock.onboarding.title";
  public static final String ONBOARDING_BODY = "loot-lock.onboarding.body";

  public static final String BLOCKED_BLOCKED = "loot-lock.blocked.blocked";
  public static final String BLOCKED_DELETED = "loot-lock.blocked.deleted";
  public static final String BLOCKED_UNKNOWN_ITEM = "loot-lock.blocked.unknown_item";
  public static final String BLOCKED_CHAT = "loot-lock.blocked.chat";

  public static final String SETTINGS_SECTION_NOTIFICATIONS =
      "loot-lock.settings.section.notifications";
  public static final String SETTINGS_SECTION_SAFETY = "loot-lock.settings.section.safety";
  public static final String SETTINGS_SECTION_SERVER_POLICY =
      "loot-lock.settings.section.server_policy";
  public static final String SETTINGS_SECTION_CONTROLS = "loot-lock.settings.section.controls";
  public static final String SETTINGS_SECTION_ABOUT = "loot-lock.settings.section.about";
  public static final String SETTINGS_BLOCKED_TOAST_NAME =
      "loot-lock.settings.toggle.blocked_toast.name";
  public static final String SETTINGS_BLOCKED_TOAST_DESC =
      "loot-lock.settings.toggle.blocked_toast.desc";
  public static final String SETTINGS_PROFILE_SWITCH_TOAST_NAME =
      "loot-lock.settings.toggle.profile_switch_toast.name";
  public static final String SETTINGS_PROFILE_SWITCH_TOAST_DESC =
      "loot-lock.settings.toggle.profile_switch_toast.desc";
  public static final String SETTINGS_TOGGLE_TOAST_NAME =
      "loot-lock.settings.toggle.toggle_toast.name";
  public static final String SETTINGS_TOGGLE_TOAST_DESC =
      "loot-lock.settings.toggle.toggle_toast.desc";
  public static final String SETTINGS_CONFIRM_DELETE_NAME =
      "loot-lock.settings.toggle.confirm_delete.name";
  public static final String SETTINGS_CONFIRM_DELETE_DESC =
      "loot-lock.settings.toggle.confirm_delete.desc";
  public static final String SETTINGS_ALLOW_DELETE_NAME =
      "loot-lock.settings.toggle.allow_delete.name";
  public static final String SETTINGS_ALLOW_DELETE_DESC =
      "loot-lock.settings.toggle.allow_delete.desc";
  public static final String SETTINGS_CONTROLS_TOGGLE_ENABLED =
      "loot-lock.settings.controls.toggle_enabled";
  public static final String SETTINGS_CONTROLS_CYCLE_PROFILE =
      "loot-lock.settings.controls.cycle_profile";
  public static final String SETTINGS_CONTROLS_ADD_HOVERED =
      "loot-lock.settings.controls.add_hovered";
  public static final String SETTINGS_CONTROLS_UNBOUND = "loot-lock.settings.controls.unbound";
  public static final String SETTINGS_ABOUT_IN_WORLD = "loot-lock.settings.about.in_world";
  public static final String SETTINGS_ABOUT_CLIENT_PREFS = "loot-lock.settings.about.client_prefs";

  public static final String COMMAND_HELP_HEADER = "loot-lock.command.help.header";
  public static final String COMMAND_HELP_LINE_STATUS = "loot-lock.command.help.line.status";
  public static final String COMMAND_HELP_LINE_ENABLE = "loot-lock.command.help.line.enable";
  public static final String COMMAND_HELP_LINE_DISABLE = "loot-lock.command.help.line.disable";
  public static final String COMMAND_HELP_LINE_PROFILE_LIST =
      "loot-lock.command.help.line.profile_list";
  public static final String COMMAND_HELP_LINE_PROFILE_CREATE =
      "loot-lock.command.help.line.profile_create";
  public static final String COMMAND_HELP_LINE_PROFILE_DELETE =
      "loot-lock.command.help.line.profile_delete";
  public static final String COMMAND_HELP_LINE_PROFILE_ACTIVATE =
      "loot-lock.command.help.line.profile_activate";
  public static final String COMMAND_HELP_LINE_PROFILE_EXPORT =
      "loot-lock.command.help.line.profile_export";
  public static final String COMMAND_HELP_LINE_PROFILE_IMPORT =
      "loot-lock.command.help.line.profile_import";
  public static final String COMMAND_HELP_LINE_MODE = "loot-lock.command.help.line.mode";
  public static final String COMMAND_HELP_LINE_ACTION_LEAVE =
      "loot-lock.command.help.line.action_leave";
  public static final String COMMAND_HELP_LINE_ACTION_DELETE =
      "loot-lock.command.help.line.action_delete";
  public static final String COMMAND_HELP_LINE_RULE_ADD = "loot-lock.command.help.line.rule_add";
  public static final String COMMAND_HELP_LINE_RULE_REMOVE =
      "loot-lock.command.help.line.rule_remove";
  public static final String COMMAND_HELP_LINE_RULE_LIST = "loot-lock.command.help.line.rule_list";
  public static final String COMMAND_HELP_LINE_RULE_CLEAR =
      "loot-lock.command.help.line.rule_clear";
  public static final String COMMAND_HELP_LINE_PLAYER = "loot-lock.command.help.line.player";
  public static final String COMMAND_HELP_LINE_POLICY = "loot-lock.command.help.line.policy";

  public static final String COMMAND_POLICY_STATUS = "loot-lock.command.policy.status";
  public static final String COMMAND_POLICY_FEEDBACK_SET = "loot-lock.command.policy.feedback.set";
  public static final String COMMAND_POLICY_ERROR_PERSIST =
      "loot-lock.command.policy.error.persist";

  public static final String COMMAND_DELETE_CONFIRM_HELP = "loot-lock.command.delete_confirm.hint";
  public static final String COMMAND_RULE_CLEAR_HINT = "loot-lock.command.rule_clear.hint";

  public static final String COMMAND_STATUS_HEADER_SELF = "loot-lock.command.status.header.self";
  public static final String COMMAND_STATUS_HEADER_TARGET =
      "loot-lock.command.status.header.target";
  public static final String COMMAND_STATUS_LINE_ACTIVE = "loot-lock.command.status.line.active";
  public static final String COMMAND_STATUS_LINE_ENABLED = "loot-lock.command.status.line.enabled";
  public static final String COMMAND_STATUS_LINE_MODE = "loot-lock.command.status.line.mode";
  public static final String COMMAND_STATUS_LINE_ACTION = "loot-lock.command.status.line.action";
  public static final String COMMAND_STATUS_LINE_RULE_COUNT =
      "loot-lock.command.status.line.rule_count";

  public static final String COMMAND_PROFILE_LIST_HEADER_SELF =
      "loot-lock.command.profile_list.header.self";
  public static final String COMMAND_PROFILE_LIST_HEADER_TARGET =
      "loot-lock.command.profile_list.header.target";
  public static final String COMMAND_PROFILE_LIST_ROW_ACTIVE =
      "loot-lock.command.profile_list.row.active";
  public static final String COMMAND_PROFILE_LIST_ROW_INACTIVE =
      "loot-lock.command.profile_list.row.inactive";

  public static final String COMMAND_PROFILE_CREATE_SELF =
      "loot-lock.command.profile_create.feedback.self";
  public static final String COMMAND_PROFILE_CREATE_TARGET =
      "loot-lock.command.profile_create.feedback.target";
  public static final String COMMAND_PROFILE_DELETE_SELF =
      "loot-lock.command.profile_delete.feedback.self";
  public static final String COMMAND_PROFILE_DELETE_TARGET =
      "loot-lock.command.profile_delete.feedback.target";
  public static final String COMMAND_PROFILE_ACTIVATE_SELF =
      "loot-lock.command.profile_activate.feedback.self";
  public static final String COMMAND_PROFILE_ACTIVATE_TARGET =
      "loot-lock.command.profile_activate.feedback.target";

  public static final String COMMAND_PROFILE_EXPORT_HEADER_SELF =
      "loot-lock.command.profile_export.header.self";
  public static final String COMMAND_PROFILE_EXPORT_HEADER_TARGET =
      "loot-lock.command.profile_export.header.target";
  public static final String COMMAND_PROFILE_EXPORT_SUMMARY_ONE =
      "loot-lock.command.profile_export.summary.one";
  public static final String COMMAND_PROFILE_EXPORT_SUMMARY_MANY =
      "loot-lock.command.profile_export.summary.many";
  public static final String COMMAND_PROFILE_EXPORT_HOVER =
      "loot-lock.command.profile_export.hover";
  public static final String COMMAND_PROFILE_IMPORT_DELETE_CONFIRM =
      "loot-lock.command.profile_import.delete_confirm";
  public static final String COMMAND_PROFILE_IMPORT_FEEDBACK_SELF =
      "loot-lock.command.profile_import.feedback.self";
  public static final String COMMAND_PROFILE_IMPORT_FEEDBACK_TARGET =
      "loot-lock.command.profile_import.feedback.target";
  public static final String COMMAND_PROFILE_IMPORT_FEEDBACK_RENAMED =
      "loot-lock.command.profile_import.feedback.renamed";
  public static final String COMMAND_ERROR_SHARE_CODE_EMPTY =
      "loot-lock.command.error.share_code.empty";
  public static final String COMMAND_ERROR_SHARE_CODE_TOO_LONG =
      "loot-lock.command.error.share_code.too_long";
  public static final String COMMAND_ERROR_SHARE_CODE_BAD_PREFIX =
      "loot-lock.command.error.share_code.bad_prefix";
  public static final String COMMAND_ERROR_SHARE_CODE_BAD_PAYLOAD =
      "loot-lock.command.error.share_code.bad_payload";
  public static final String COMMAND_ERROR_SHARE_CODE_BAD_FIELD =
      "loot-lock.command.error.share_code.bad_field";

  public static final String COMMAND_RULE_ADD_SELF = "loot-lock.command.rule_add.feedback.self";
  public static final String COMMAND_RULE_ADD_TARGET = "loot-lock.command.rule_add.feedback.target";
  public static final String COMMAND_RULE_REMOVE_SELF =
      "loot-lock.command.rule_remove.feedback.self";
  public static final String COMMAND_RULE_REMOVE_TARGET =
      "loot-lock.command.rule_remove.feedback.target";
  public static final String COMMAND_RULE_LIST_EMPTY_SELF =
      "loot-lock.command.rule_list.empty.self";
  public static final String COMMAND_RULE_LIST_EMPTY_TARGET =
      "loot-lock.command.rule_list.empty.target";
  public static final String COMMAND_RULE_LIST_HEADER_SELF =
      "loot-lock.command.rule_list.header.self";
  public static final String COMMAND_RULE_LIST_HEADER_TARGET =
      "loot-lock.command.rule_list.header.target";
  public static final String COMMAND_RULE_LIST_ROW = "loot-lock.command.rule_list.row";
  public static final String COMMAND_RULE_LIST_INVALID = "loot-lock.command.rule_list.invalid";
  public static final String COMMAND_RULE_CLEAR_SELF = "loot-lock.command.rule_clear.feedback.self";
  public static final String COMMAND_RULE_CLEAR_TARGET =
      "loot-lock.command.rule_clear.feedback.target";

  public static final String COMMAND_ENABLE_SELF = "loot-lock.command.enable.feedback.self";
  public static final String COMMAND_ENABLE_TARGET = "loot-lock.command.enable.feedback.target";
  public static final String COMMAND_DISABLE_SELF = "loot-lock.command.disable.feedback.self";
  public static final String COMMAND_DISABLE_TARGET = "loot-lock.command.disable.feedback.target";

  public static final String COMMAND_MODE_SELF = "loot-lock.command.mode.feedback.self";
  public static final String COMMAND_MODE_TARGET = "loot-lock.command.mode.feedback.target";

  public static final String COMMAND_ACTION_SELF = "loot-lock.command.action.feedback.self";
  public static final String COMMAND_ACTION_TARGET = "loot-lock.command.action.feedback.target";
  public static final String COMMAND_ACTION_DELETE_WARNING =
      "loot-lock.command.action.delete_warning";

  public static final String COMMAND_ERROR_PLAYER_ONLY = "loot-lock.command.error.player_only";
  public static final String COMMAND_ERROR_NOT_READY = "loot-lock.command.error.not_ready";
  public static final String COMMAND_ERROR_NO_ACTIVE_PROFILE =
      "loot-lock.command.error.no_active_profile";
  public static final String COMMAND_ERROR_SERVER_NOT_READY =
      "loot-lock.command.error.server_not_ready";
  public static final String COMMAND_ERROR_UNKNOWN_PLAYER =
      "loot-lock.command.error.unknown_player";
  public static final String COMMAND_ERROR_PROFILE_NAME_LENGTH =
      "loot-lock.command.error.profile_name_length";
  public static final String COMMAND_ERROR_PROFILE_MAX_SELF =
      "loot-lock.command.error.profile_max.self";
  public static final String COMMAND_ERROR_PROFILE_MAX_TARGET =
      "loot-lock.command.error.profile_max.target";
  public static final String COMMAND_ERROR_PROFILE_DUPLICATE =
      "loot-lock.command.error.profile_duplicate";
  public static final String COMMAND_ERROR_PROFILE_LAST_SELF =
      "loot-lock.command.error.profile_last.self";
  public static final String COMMAND_ERROR_PROFILE_LAST_TARGET =
      "loot-lock.command.error.profile_last.target";
  public static final String COMMAND_ERROR_PROFILE_NOT_FOUND =
      "loot-lock.command.error.profile_not_found";
  public static final String COMMAND_ERROR_UNKNOWN_ITEM = "loot-lock.command.error.unknown_item";
  public static final String COMMAND_ERROR_RULE_EXISTS = "loot-lock.command.error.rule_exists";
  public static final String COMMAND_ERROR_RULE_NOT_FOUND =
      "loot-lock.command.error.rule_not_found";
  public static final String COMMAND_ERROR_DELETE_POLICY_BLOCKED =
      "loot-lock.command.error.delete_policy_blocked";

  public static final String COMMAND_HELP_LINE_RULE_ADD_TAG =
      "loot-lock.command.help.line.rule_add_tag";
  public static final String COMMAND_HELP_LINE_RULE_REMOVE_TAG =
      "loot-lock.command.help.line.rule_remove_tag";
  public static final String COMMAND_RULE_TAG_UNKNOWN_WARNING =
      "loot-lock.command.rule_add_tag.unknown_warning";

  public static final String RULES_TAG_TOOLTIP_ONE = "loot-lock.rules.tag_tooltip.one";
  public static final String RULES_TAG_TOOLTIP_MANY = "loot-lock.rules.tag_tooltip.many";
  public static final String RULES_TAG_TOOLTIP_UNKNOWN = "loot-lock.rules.tag_tooltip.unknown";

  public static MutableText serverText(String key, Object... args) {
    Object[] sendable =
        Arrays.stream(args).map(arg -> arg instanceof Text ? arg : String.valueOf(arg)).toArray();
    return Text.translatableWithFallback(key, Language.getInstance().get(key), sendable);
  }
}
