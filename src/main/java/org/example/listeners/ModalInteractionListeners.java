
package org.example.listeners;

import org.example.functions.TimestampGenerator;
import org.example.utility.SelfDeletingMessage;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.emoji.Emoji;

import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.EntitySelectInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.components.selections.EntitySelectMenu;
import net.dv8tion.jda.api.interactions.components.buttons.Button;

import java.awt.Color;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.example.functions.TimestampGenerator.timeStampGenerator;

public class ModalInteractionListeners extends ListenerAdapter {

    private final SelfDeletingMessage selfDeletingMessage;

    public ModalInteractionListeners(SelfDeletingMessage selfDeletingMessage) {
        this.selfDeletingMessage = selfDeletingMessage;
    }

    // Zwischenspeicher für noch nicht veröffentlichte Meetings
    private final Map<String, MeetingDraft> drafts = new ConcurrentHashMap<>();

    // Daten eines Meetings
    private static class MeetingDraft {
        String category;
        String title;
        String timestamp;
        String description;

        List<User> users = new ArrayList<>();
        List<Role> roles = new ArrayList<>();
    }

    // Modal verarbeiten
    @Override
    public void onModalInteraction(ModalInteractionEvent event) {

        if (!event.getModalId().startsWith("meeting_modal:")) {
            return;
        }

        // Kategorie aus Modal-ID auslesen
        String category = event.getModalId()
                .substring("meeting_modal:".length());

        // Formulardaten auslesen
        String title = Objects.requireNonNull(event.getValue("title")).getAsString();
        String date = Objects.requireNonNull(event.getValue("date")).getAsString();
        String time = Objects.requireNonNull(event.getValue("time")).getAsString();

        String description = event.getValue("description") != null
                ? Objects.requireNonNull(event.getValue("description")).getAsString()
                : "No description provided";

        // Timestamp generieren
        String timestamp = new TimestampGenerator()
                .timeStampGenerator(date, time);

        // Meeting zwischenspeichern
        MeetingDraft draft = new MeetingDraft();

        draft.category = category;
        draft.title = title;
        draft.timestamp = timestamp;
        draft.description = description;

        drafts.put(event.getUser().getId(), draft);

        // User-Auswahl erstellen
        EntitySelectMenu userMenu = EntitySelectMenu.create(
                        "meeting_users", EntitySelectMenu.SelectTarget.USER)
                .setPlaceholder("Select users to notify")
                .setRequiredRange(0, 25)
                .build();

        // Rollen-Auswahl erstellen
        EntitySelectMenu roleMenu = EntitySelectMenu.create(
                        "meeting_roles", EntitySelectMenu.SelectTarget.ROLE)
                .setPlaceholder("Select roles to notify")
                .setRequiredRange(0, 25)
                .build();

        // Bestätigungsbutton erstellen
        Button publishButton = Button.success(
                "meeting_publish",
                "Publish Meeting"
        );

        // Auswahl anzeigen
        event.reply("Select users and roles to notify:")
                .addActionRow(userMenu)
                .addActionRow(roleMenu)
                .addActionRow(publishButton)
                .setEphemeral(true)
                .queue();
    }

    @Override
    public void onEntitySelectInteraction(EntitySelectInteractionEvent event) {

        MeetingDraft draft = drafts.get(event.getUser().getId());

        if (draft == null) {
            event.reply("Meeting data expired! aka ausgelaufen hahaha ausgelaufen")
                    .setEphemeral(true)
                    .queue();
            return;
        }

        // Benutzer speichern
        if (event.getComponentId().equals("meeting_users")) {

            draft.users.clear();

            event.getMentions().getUsers()
                    .forEach(draft.users::add);
        }

        // Rollen speichern
        else if (event.getComponentId().equals("meeting_roles")) {

            draft.roles.clear();

            event.getMentions().getRoles()
                    .forEach(draft.roles::add);
        }

        event.deferEdit().queue();
    }

    // Meeting veröffentlichen
    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {

        if (!event.getComponentId().equals("meeting_publish")) {
            return;
        }

        String userId = event.getUser().getId();
        MeetingDraft draft = drafts.get(userId);

        if (draft == null) {
            event.reply("Meeting data expired! aka ausgelaufen hahaha ausgelaufen")
                    .setEphemeral(true)
                    .queue();
            return;
        }

        // Embed erstellen
        EmbedBuilder embed = new EmbedBuilder()
                .setTitle(draft.title)
                .setDescription(draft.description)
                .setColor(new Color(135, 0, 180))
                .addField("Category", draft.category, true)
                .addField("Date and Time", draft.timestamp, true)
                .addField("Author", event.getUser().getEffectiveName(), false);

        // Erwähnungen zusammensetzen
        StringBuilder mentions = new StringBuilder();

        for (User user : draft.users) {
            mentions.append(user.getAsMention()).append(" ");
        }

        for (Role role : draft.roles) {
            mentions.append(role.getAsMention()).append(" ");
        }

        // Interaktion bestätigen und Meeting veröffentlichen
        event.deferReply(true).queue(hook -> {

            event.getGuildChannel()
                    .sendMessage(mentions.toString().trim())
                    .setEmbeds(embed.build())
                    .setAllowedMentions(EnumSet.of(
                            Message.MentionType.USER,
                            Message.MentionType.ROLE
                    ))
                    .queue(message -> {

                        // Daumen-Reaktionen hinzufügen
                        message.addReaction(Emoji.fromUnicode("👍")).queue();
                        message.addReaction(Emoji.fromUnicode("👎")).queue();

                        // Zwischengespeicherte Daten entfernen
                        drafts.remove(userId);

                        hook.deleteOriginal().queue();

                        selfDeletingMessage.sendMessage(
                                event.getChannel(),
                                "Meeowting successfully published!"
                        );

                    }, error -> hook.editOriginal(
                            "Failed to publish meeting!"
                    ).queue());
        });
    }
}
