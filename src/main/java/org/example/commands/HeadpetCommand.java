package org.example.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

import java.io.InputStream;

public class HeadpetCommand implements Command{
    @Override
    public String getName() {
        return "headpet";
    }

    @Override
    public String getDescription() {
        return "Gives Miia a headpet";
    }

    @Override
    public void executeSlash(SlashCommandInteractionEvent event) {

        InputStream image = getClass().getResourceAsStream("/Pictures/Miia/image.png");

        if (image == null) {
            event.reply("No image found").queue();
        }

        event.reply("Miia is happy ❤\uFE0F")
                .addFiles(net.dv8tion.jda.api.utils.FileUpload.fromData(image,"image.png")).queue();
    }
}
