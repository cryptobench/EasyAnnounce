package com.easyannounce.gui;

import com.easyannounce.EasyAnnounce;
import com.easyannounce.config.ScheduledAnnouncement;
import com.easyannounce.util.ColorParser;
import com.easyannounce.util.Messages;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class AnnouncementEditorGui extends InteractiveCustomUIPage<AnnouncementEditorGui.EditorData> {

    private final EasyAnnounce plugin;
    private final ScheduledAnnouncement existingAnnouncement;
    private final boolean isCreateMode;

    private String idInput = "";
    private String prefixInput = "";
    private String messageInput = "";
    private String intervalInput = "60";
    private String permissionInput = "";
    private boolean enabledInput = true;
    private String statusMessage = "";
    private boolean statusIsError = false;

    public AnnouncementEditorGui(@Nonnull PlayerRef playerRef, EasyAnnounce plugin, ScheduledAnnouncement existing) {
        super(playerRef, CustomPageLifetime.CanDismiss, EditorData.CODEC);
        this.plugin = plugin;
        this.existingAnnouncement = existing;
        this.isCreateMode = (existing == null);

        if (!isCreateMode) {
            this.idInput = existing.id;
            this.prefixInput = existing.prefix;
            this.messageInput = existing.message;
            this.intervalInput = String.valueOf(existing.intervalSeconds);
            this.permissionInput = existing.permission;
            this.enabledInput = existing.enabled;
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull EditorData data) {
        super.handleDataEvent(ref, store, data);

        var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
        if (playerRef == null) {
            this.sendUpdate();
            return;
        }

        // Handle field changes
        if (data.idValue != null) {
            this.idInput = data.idValue;
            this.statusMessage = "";
        }
        if (data.prefixValue != null) {
            this.prefixInput = data.prefixValue;
            this.statusMessage = "";
        }
        if (data.messageValue != null) {
            this.messageInput = data.messageValue;
            this.statusMessage = "";
        }
        if (data.intervalValue != null) {
            this.intervalInput = data.intervalValue;
            this.statusMessage = "";
        }
        if (data.permissionValue != null) {
            this.permissionInput = data.permissionValue;
            this.statusMessage = "";
        }
        if (data.enabledValue != null) {
            this.enabledInput = "true".equals(data.enabledValue);
        }

        // Handle Cancel button
        if (data.cancel != null) {
            this.close();
            return;
        }

        // Handle Preview button
        if (data.preview != null) {
            String previewMsg = prefixInput.isEmpty() ? messageInput : prefixInput + messageInput;
            if (previewMsg.isEmpty()) {
                statusMessage = "Enter a message to preview";
                statusIsError = true;
            } else {
                // Replace placeholders with the player's name and parse colors/formatting
                String processed = ColorParser.replacePlaceholders(previewMsg, playerRef.getUsername());
                for (com.hypixel.hytale.server.core.Message msg : ColorParser.parseMultiLine(processed)) {
                    playerRef.sendMessage(msg);
                }
                statusMessage = "Preview sent to chat!";
                statusIsError = false;
            }
            refreshUI(ref, store);
            return;
        }

        // Handle Save button
        if (data.save != null) {
            if (validateAndSave(playerRef)) {
                this.close();
                return;
            }
            refreshUI(ref, store);
            return;
        }

        this.sendUpdate();
    }

    private boolean validateAndSave(PlayerRef playerRef) {
        // Validate ID
        if (idInput.isEmpty()) {
            statusMessage = "ID is required";
            statusIsError = true;
            return false;
        }

        // In create mode, check if ID already exists
        if (isCreateMode && plugin.getConfig().announcementExists(idInput)) {
            statusMessage = "ID '" + idInput + "' already exists";
            statusIsError = true;
            return false;
        }

        // Validate message
        if (messageInput.isEmpty()) {
            statusMessage = "Message is required";
            statusIsError = true;
            return false;
        }

        // Validate interval
        int interval;
        try {
            interval = Integer.parseInt(intervalInput);
            if (interval <= 0) {
                statusMessage = "Interval must be positive";
                statusIsError = true;
                return false;
            }
        } catch (NumberFormatException e) {
            statusMessage = "Invalid interval number";
            statusIsError = true;
            return false;
        }

        // Save the announcement
        if (isCreateMode) {
            ScheduledAnnouncement newAnnouncement = new ScheduledAnnouncement();
            newAnnouncement.id = idInput;
            newAnnouncement.prefix = prefixInput;
            newAnnouncement.message = messageInput;
            newAnnouncement.intervalSeconds = interval;
            newAnnouncement.permission = permissionInput;
            newAnnouncement.enabled = enabledInput;
            plugin.getConfig().addAnnouncement(newAnnouncement);
            playerRef.sendMessage(Messages.announcementCreated(idInput));
        } else {
            existingAnnouncement.prefix = prefixInput;
            existingAnnouncement.message = messageInput;
            existingAnnouncement.intervalSeconds = interval;
            existingAnnouncement.permission = permissionInput;
            existingAnnouncement.enabled = enabledInput;
            plugin.getConfig().save();
            playerRef.sendMessage(Messages.announcementUpdated(idInput));
        }

        // Restart announcements to apply changes
        plugin.getAnnouncementManager().restart();
        return true;
    }

    private void refreshUI(Ref<EntityStore> ref, Store<EntityStore> store) {
        UICommandBuilder commandBuilder = new UICommandBuilder();
        UIEventBuilder eventBuilder = new UIEventBuilder();
        this.build(ref, commandBuilder, eventBuilder, store);
        this.sendUpdate(commandBuilder, eventBuilder, true);
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder uiCommandBuilder,
                      @Nonnull UIEventBuilder uiEventBuilder, @Nonnull Store<EntityStore> store) {
        uiCommandBuilder.append("Pages/cryptobench_EasyAnnounce_Editor.ui");

        // Set title based on mode
        String title = isCreateMode ? "Create Announcement" : "Edit: " + existingAnnouncement.id;
        uiCommandBuilder.set("#TitleLabel.Text", title);

        // ID Field - only editable in create mode
        uiCommandBuilder.set("#IdField.Value", idInput);
        if (isCreateMode) {
            uiEventBuilder.addEventBinding(CustomUIEventBindingType.ValueChanged, "#IdField",
                    EventData.of("@IdValue", "#IdField.Value"), false);
        }
        // In edit mode, we don't bind the event so ID can't be changed

        // Prefix Field
        uiCommandBuilder.set("#PrefixField.Value", prefixInput);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.ValueChanged, "#PrefixField",
                EventData.of("@PrefixValue", "#PrefixField.Value"), false);

        // Message Field
        uiCommandBuilder.set("#MessageField.Value", messageInput);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.ValueChanged, "#MessageField",
                EventData.of("@MessageValue", "#MessageField.Value"), false);

        // Interval Field
        uiCommandBuilder.set("#IntervalField.Value", intervalInput);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.ValueChanged, "#IntervalField",
                EventData.of("@IntervalValue", "#IntervalField.Value"), false);

        // Permission Field
        uiCommandBuilder.set("#PermissionField.Value", permissionInput);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.ValueChanged, "#PermissionField",
                EventData.of("@PermissionValue", "#PermissionField.Value"), false);

        // Enabled Checkbox
        uiCommandBuilder.set("#EnabledSetting #CheckBox.Value", enabledInput);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.ValueChanged, "#EnabledSetting #CheckBox",
                EventData.of("@EnabledValue", enabledInput ? "false" : "true"), false);

        // Status Message
        if (!statusMessage.isEmpty()) {
            uiCommandBuilder.set("#StatusMessage.Text", statusMessage);
            String color = statusIsError ? "#ff5555" : "#55ff55";
            uiCommandBuilder.set("#StatusMessage.Style.TextColor", color);
        } else {
            uiCommandBuilder.set("#StatusMessage.Text", isCreateMode ? "Fill in the fields to create a new announcement" : "Edit the fields and click Save");
            uiCommandBuilder.set("#StatusMessage.Style.TextColor", "#aaaaaa");
        }

        // Button bindings
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.Activating, "#PreviewButton",
                EventData.of("Preview", "true"), false);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.Activating, "#SaveButton",
                EventData.of("Save", "true"), false);
        uiEventBuilder.addEventBinding(CustomUIEventBindingType.Activating, "#CancelButton",
                EventData.of("Cancel", "true"), false);
    }

    public static class EditorData {
        static final String KEY_ID_VALUE = "@IdValue";
        static final String KEY_PREFIX_VALUE = "@PrefixValue";
        static final String KEY_MESSAGE_VALUE = "@MessageValue";
        static final String KEY_INTERVAL_VALUE = "@IntervalValue";
        static final String KEY_PERMISSION_VALUE = "@PermissionValue";
        static final String KEY_ENABLED_VALUE = "@EnabledValue";
        static final String KEY_CANCEL = "Cancel";
        static final String KEY_PREVIEW = "Preview";
        static final String KEY_SAVE = "Save";

        public static final BuilderCodec<EditorData> CODEC = BuilderCodec.<EditorData>builder(EditorData.class, EditorData::new)
                .addField(new KeyedCodec<>(KEY_ID_VALUE, Codec.STRING),
                        (data, s) -> data.idValue = s,
                        data -> data.idValue)
                .addField(new KeyedCodec<>(KEY_PREFIX_VALUE, Codec.STRING),
                        (data, s) -> data.prefixValue = s,
                        data -> data.prefixValue)
                .addField(new KeyedCodec<>(KEY_MESSAGE_VALUE, Codec.STRING),
                        (data, s) -> data.messageValue = s,
                        data -> data.messageValue)
                .addField(new KeyedCodec<>(KEY_INTERVAL_VALUE, Codec.STRING),
                        (data, s) -> data.intervalValue = s,
                        data -> data.intervalValue)
                .addField(new KeyedCodec<>(KEY_PERMISSION_VALUE, Codec.STRING),
                        (data, s) -> data.permissionValue = s,
                        data -> data.permissionValue)
                .addField(new KeyedCodec<>(KEY_ENABLED_VALUE, Codec.STRING),
                        (data, s) -> data.enabledValue = s,
                        data -> data.enabledValue)
                .addField(new KeyedCodec<>(KEY_CANCEL, Codec.STRING),
                        (data, s) -> data.cancel = s,
                        data -> data.cancel)
                .addField(new KeyedCodec<>(KEY_PREVIEW, Codec.STRING),
                        (data, s) -> data.preview = s,
                        data -> data.preview)
                .addField(new KeyedCodec<>(KEY_SAVE, Codec.STRING),
                        (data, s) -> data.save = s,
                        data -> data.save)
                .build();

        private String idValue;
        private String prefixValue;
        private String messageValue;
        private String intervalValue;
        private String permissionValue;
        private String enabledValue;
        private String cancel;
        private String preview;
        private String save;
    }
}
