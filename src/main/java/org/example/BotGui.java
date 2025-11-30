package org.example;

import javax.swing.*;
import java.awt.*;

public class BotGui extends JFrame {

    private MyBot bot;

    public BotGui(MyBot bot) {
        this.bot = bot;

        setTitle("שליטה בבוט - Sadna_Test_YSI_Bot");
        setSize(600, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        init();

        setVisible(true);
    }

    private void init() {

        JButton sendNow = new JButton("שליחת סקר עכשיו");
        sendNow.setBounds(150, 50, 300, 50);
        sendNow.addActionListener(e -> new SurveyCreatorFrame(bot, false));
        add(sendNow);

        JButton delay = new JButton("שליחת סקר בעיכוב");
        delay.setBounds(150, 150, 300, 50);
        delay.addActionListener(e -> new SurveyCreatorFrame(bot, true));
        add(delay);

        JButton results = new JButton("תוצאות");
        results.setBounds(150, 250, 300, 50);
        results.addActionListener(e -> new SurveyResultsFrame(bot.getResults()));
        add(results);
    }
}
