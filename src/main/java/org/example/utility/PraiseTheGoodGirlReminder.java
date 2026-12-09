package org.example.utility;

import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.util.Set;
import java.util.concurrent.*;

public class PraiseTheGoodGirlReminder extends ListenerAdapter {
    private static final String HEART = "❤️";

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1, runnable -> {
                Thread thread = new Thread(runnable, "PraiseTheGoodGirlReminder");
                thread.setDaemon(true);
                return thread;
            });

    private final ConcurrentMap<String, ReminderTask> reminders =
            new ConcurrentHashMap<>();

    private static class ReminderTask {
        String ownerId;
        MessageChannel channel;
        ScheduledFuture<?> future;
        volatile boolean stopped = false;
        Set<String> reminderMessageIds = ConcurrentHashMap.newKeySet();
    }

    public void startReminder(String originalMessageId, MessageChannel channel, String ownerId) {


        ReminderTask task = new ReminderTask();
        task.ownerId = ownerId;
        task.channel = channel;

        ReminderTask previous = reminders.putIfAbsent(originalMessageId, task);

        if (previous != null) {
            return;
        }
        task.future = scheduler.scheduleAtFixedRate(() -> {

            channel.sendMessage("Miaaaauuuuuu Miaaauuuu Miaauuuuuu Miauuu <@" + ownerId + ">")
                    .queue(message -> {
                        if (task.stopped) {
                            channel.deleteMessageById(message.getId()).queue();
                        } else {
                            task.reminderMessageIds.add(message.getId());
                        }
                    });

        }, 1, 1, TimeUnit.MINUTES);
    }

    @Override
    public void onMessageReactionAdd(MessageReactionAddEvent event) {

        // Bot-eigene Reaktion ignorieren
        if (event.getUserId().equals(event.getJDA().getSelfUser().getId())) {
            return;
        }

        // Nur Herz-Reaktionen berücksichtigen
        if (!event.getReaction().getEmoji().getName().equals(HEART)) {
            return;
        }

        ReminderTask task = reminders.get(event.getMessageId());

        if (task == null) {
            return;
        }

        // Nur der Meeting-Ersteller darf die Erinnerungen beenden
        if (!event.getUserId().equals(task.ownerId)) {
            return;
        }

        stopReminder(event.getMessageId(), task);
    }

    private void stopReminder(String originalMessageId, ReminderTask task) {
        if (!reminders.remove(originalMessageId, task)) {
            task.stopped = true;
            return;
        }

        // Wiederholung beenden
        if (task.future != null) {
            task.future.cancel(false);
        }

        // Alle bereits gesendeten Miau-Nachrichten löschen
        for (String messageId : task.reminderMessageIds) {
            task.channel.deleteMessageById(messageId).queue(
                    success -> {
                    },
                    error -> {
                    }
            );
        }

        task.reminderMessageIds.clear();
    }
}

