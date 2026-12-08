package org.example.commands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import org.example.functions.TimestampGenerator;

import java.awt.*;
import java.time.format.DateTimeFormatter;

public class createMeetingCommand implements Command {
    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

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
        OptionMapping date = event.getOption("date");
        OptionMapping time = event.getOption("time");
        String dateString = date.getAsString();
        String timeString = time.getAsString();
        TimestampGenerator generator = new TimestampGenerator();
        String timestamp = generator.timeStampGenerator(dateString, timeString);

        OptionMapping activity = event.getOption("activity");
        OptionMapping message = event.getOption("message");
        OptionMapping description = event.getOption("description");
        String activityString = activity.getAsString();
        String messageString = message.getAsString();
        String descriptionString = description.getAsString();
        User user = event.getUser();
        String userName = user.getGlobalName();

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setTitle(activityString);
        embedBuilder.setDescription(messageString);
        embedBuilder.setColor(new Color(135, 0, 180));
        embedBuilder.addField("Author", userName, false);
        embedBuilder.addField("Date and Time", timestamp, true);
        embedBuilder.setFooter("Description: " + descriptionString, null);

        MessageEmbed embed = embedBuilder.build();
        event.replyEmbeds(embed).queue(interactionHook ->
                interactionHook.retrieveOriginal().queue(message1 -> {
                    message1.addReaction(Emoji.fromUnicode("\uD83D\uDC4D")).queue();
                    message1.addReaction(Emoji.fromUnicode("\uD83D\uDC4E")).queue();
                }));
    }
}
