package org.example.commands;

import net.dv8tion.jda.api.interactions.components.text.TextInput;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.interactions.components.text.TextInputStyle;
import net.dv8tion.jda.api.interactions.modals.Modal;


public class createMeetingCommand extends ListenerAdapter implements Command {

    @Override
    public String getName() {
        return "create-meeting";
    }

    @Override
    public String getDescription() {
        return "Command to create a new meeting.";
    }

    @Override
    public void executeSlash(SlashCommandInteractionEvent event) {

        StringSelectMenu menu = StringSelectMenu.create("meeting_category")
                .setPlaceholder("Select category")
                .addOption("Gaming", "gaming")
                .addOption("Movie", "movie")
                .addOption("TV-Series", "tv-series")
                .addOption("Ted-Talk", "ted-talk")
                .addOption("Story-Time", "story-time")
                .setRequiredRange(1, 1)
                .build();

        event.reply("Select a meeting category:")
                .addActionRow(menu)
                .setEphemeral(true)
                .queue();
    }

    @Override
    public void onStringSelectInteraction(StringSelectInteractionEvent event) {

        if (!event.getComponentId().equals("meeting_category")) {
            return;
        }

        String category = event.getValues().get(0);

        TextInput title = TextInput.create("title", "Meeting title", TextInputStyle.SHORT)
                .setPlaceholder("Meeting title")
                .setRequired(true)
                .build();
        TextInput date = TextInput.create("date", "Meeting date", TextInputStyle.SHORT)
                .setPlaceholder("dd.MM.yyyy")
                .setRequired(true)
                .build();

        TextInput time = TextInput.create("time", "Meeting time", TextInputStyle.SHORT)
                .setPlaceholder("HH:mm")
                .setRequired(true)
                .build();

        TextInput description = TextInput.create("description", "Meeting description", TextInputStyle.PARAGRAPH)
                .setPlaceholder("Description")
                .setRequired(false)
                .build();

        Modal modal = Modal.create("meeting_modal:" + category, "Create Meeting")
                .addActionRow(title)
                .addActionRow(date)
                .addActionRow(time)
                .addActionRow(description)
                .build();
        
        event.replyModal(modal).queue();
    }
}
