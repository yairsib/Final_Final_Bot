package org.example;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            MyBot bot = new MyBot();

            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(bot);

            SwingUtilities.invokeLater(() -> new BotGui(bot));

            System.out.println("Bot + GUI started successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
