package org.example.utility;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


public class SelfDeletingMessage extends ListenerAdapter {

    //Anerkennungs-Reaktion
    private static final String HEART = "❤️";

    //Alle Msgs welche durch diese Klasse verwaltet werden
    private final Set<String> managedMessages = ConcurrentHashMap.newKeySet();

    //Sendet Anerkennbare Nachrichten
    public void sendMessage(MessageChannel channel, String content) {
        channel.sendMessage(content).queue(message -> {
            registerMessage(message);
        });
    }
    //Sendet Anerkennbare Embeds
    public void sendEmbed(MessageChannel channel, MessageEmbed embed) {
        channel.sendMessageEmbeds(embed).queue(message -> {
            registerMessage(message);
        });
    }

    private void registerMessage(Message message) {
        managedMessages.add(message.getId());

        message.addReaction(Emoji.fromUnicode(HEART)).queue(
                success -> {},
                error -> {managedMessages.remove(message.getId());}
        );
    }
//Todo
    @Override
    public void onMessageReactionAdd(MessageReactionAddEvent event) {

        // Eigene Reaktion des Bots ignorieren
        if (event.getUserIdLong() == event.getJDA().getSelfUser().getIdLong()) {
            return;
        }

        // Nur Nachrichten behandeln, die über diese Klasse gesendet wurden
        if (!managedMessages.contains(event.getMessageId())) {
            return;
        }

        // Nur auf das Herz reagieren
        if (!event.getReaction().getEmoji().getName().equals(HEART)) {
            return;
        }

        managedMessages.remove(event.getMessageId());
        event.getChannel()
                .deleteMessageById(event.getMessageId())
                .queue(
                        success -> {},
                        error -> {managedMessages.remove(event.getMessageId());}
                );

    }


}
