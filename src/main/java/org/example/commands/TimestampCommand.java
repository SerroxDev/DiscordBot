package org.example.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import org.example.functions.TimestampGenerator;


import java.time.format.DateTimeFormatter;

public class TimestampCommand implements Command {
    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Override
    public String getName() {
        return "timestamp";
    }

    @Override
    public String getDescription() {
        return "Creates a Timestamp";
    }

    @Override
    public void executeSlash(SlashCommandInteractionEvent event) {

        OptionMapping date = event.getOption("date");
        OptionMapping time = event.getOption("time");
        String dateString = date.getAsString();
        String timeString = time.getAsString();
        TimestampGenerator generator = new TimestampGenerator();
        String timestamp = generator.timeStampGenerator(dateString, timeString);

        event.reply(timestamp).setEphemeral(false).queue();
    }
}
