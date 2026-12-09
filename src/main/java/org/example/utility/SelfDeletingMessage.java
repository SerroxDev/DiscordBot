package org.example.utility;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.util.Map;
import java.util.function.Consumer;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


public class SelfDeletingMessage extends ListenerAdapter {

    //Anerkennungs-Reaktion
    private static final String HEART = "❤️";

    //Alle Msgs welche durch diese Klasse verwaltet werden
    private final Map<String, String> managedMessages = new ConcurrentHashMap<>();

    //Sendet Anerkennbare Nachrichten
    public void sendMessage(
            MessageChannel channel,
            String content,
            String ownerId,
            Consumer<Message> onSent
    ) {
        channel.sendMessage(content).queue(message -> {
            registerMessage(message, ownerId);
            onSent.accept(message);
        });
    }
    //Sendet Anerkennbare Embeds
    public void sendEmbed(MessageChannel channel, MessageEmbed embed,String ownerId) {
        channel.sendMessageEmbeds(embed).queue(message -> {
            registerMessage(message, ownerId);
        });
    }

    private void registerMessage(Message message, String ownerId) {
        managedMessages.put(message.getId(), ownerId);

        message.addReaction(Emoji.fromUnicode(HEART)).queue(
                success -> {},
                error -> managedMessages.remove(message.getId())
        );
    }
//Todo
    @Override
    public void onMessageReactionAdd(MessageReactionAddEvent event) {

        // Eigene Reaktion des Bots ignorieren
        if (event.getUserId().equals(event.getJDA().getSelfUser().getId())) {
            return;
        }

        // Nur Nachrichten behandeln, die über diese Klasse gesendet wurden
        if (!managedMessages.containsKey(event.getMessageId())) {
            return;
        }
        // Nur auf das Herz reagieren
        if (!event.getReaction().getEmoji().getName().equals(HEART)) {
            return;
        }
        //Owner
        String ownerId = managedMessages.get(event.getMessageId());
        if (ownerId == null) {
            return;
        }
        if (!event.getUserId().equals(ownerId)) {
            return;
        }

        //managedMessages.remove(event.getMessageId());
        event.getChannel()
                .deleteMessageById(event.getMessageId())
                .queue(
                        success -> managedMessages.remove(event.getMessageId()),
                        error -> {}
                );

    }


}
