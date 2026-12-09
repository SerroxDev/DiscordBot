package org.example;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.example.config.Config;
import org.example.listeners.CommandListener;
import org.example.listeners.CreateMeeting_ModalInteractionListeners;
import org.example.utility.PraiseTheGoodGirlReminder;
import org.example.utility.SelfDeletingMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;



public class DiscordBot {
    private static final Logger logger = LoggerFactory.getLogger(DiscordBot.class);
    private static JDA jda;

    public static void main(String[] args) {
        String token = Config.getToken();

        if (token == null || token.isEmpty()) {
            logger.error("Token not found in config.propertiies");
            return;
        }
        try {
            CommandListener commandListener = new CommandListener();
            SelfDeletingMessage selfDeletingMessage = new SelfDeletingMessage();
            PraiseTheGoodGirlReminder miauReminder = new PraiseTheGoodGirlReminder();
            CreateMeeting_ModalInteractionListeners modalListener =
                    new CreateMeeting_ModalInteractionListeners(selfDeletingMessage, miauReminder);
            jda = JDABuilder.createDefault(token)
                    .enableIntents(EnumSet.allOf(GatewayIntent.class))
                    .addEventListeners(
                            commandListener,
                            commandListener.getMeetingCommand(),
                            modalListener,
                            selfDeletingMessage,
                            miauReminder
                            )
                    .build();

            jda.awaitReady();
            //
            //
            logger.info("bot is online");

            registerSlashCommands();
        } catch (Exception e) {
            logger.error("error starting bot", e);
        }
    }

    private static void registerSlashCommands() {
        if (jda == null) {
            logger.error("jda instance not initialized");
            return;
        }
        final String[] GUILD_IDS ={
                "703650666178019420",
                "1356979677050175619"
        };
        for (String guildId : GUILD_IDS) {
            var guild = jda.getGuildById(guildId);
            if (guild == null) {
                logger.error("guild with id " + guildId + " not found");
                continue;
            }
            //guild commands
            logger.info("registering slash commands for Guild: {}", guildId);
            guild.updateCommands()
                    .addCommands(
                            Commands.slash("ping", "Checks ping"),

                            Commands.slash("info", "info about bot"),

                            Commands.slash("echo", "echo msg")
                                    .addOption(OptionType.STRING, "text", "echo text", true),

                            Commands.slash("timestamp", "creates a Timestamp")
                                    .addOption(OptionType.STRING, "date", "dd.MM.yyyy", true)
                                    .addOption(OptionType.STRING, "time", "HH:mm", true),

                            Commands.slash("headpet", "give Miia a Headpet"),

                            Commands.slash("create-meeting","This Command allows you to Amke a post with a Time and Date as well as a Activity and a description")


                    ).queue(success -> logger.info("Slash commands registert"),
                            failure -> logger.error("failed to register Slash commands", failure));
        }
    }
}
