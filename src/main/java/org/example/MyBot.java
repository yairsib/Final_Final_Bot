package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import com.squareup.okhttp.*;
import org.json.JSONObject;
import org.telegram.telegrambots.meta.api.methods.polls.SendPoll;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.Instant;
import java.util.*;

public class MyBot extends TelegramLongPollingBot {

    private Set<Long> community = new HashSet<>();
    private Map<Integer, Map<String, Integer>> results = new HashMap<>();

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasPollAnswer()) {
            int pollIndex = update.getPollAnswer().getPollId().hashCode();
            long userId = update.getPollAnswer().getUser().getId();
            List<Integer> opts = update.getPollAnswer().getOptionIds();

            if (opts.size() > 0) {
                int index = opts.get(0);
                results.get(pollIndex)
                        .compute(currentQuestionAnswers.get(index),
                                (k,v)->v+1);
            }

            return;
        }

        if (!update.hasMessage() || !update.getMessage().hasText())
            return;

        long chatId = update.getMessage().getChatId();
        String t = update.getMessage().getText().trim().toLowerCase();

        if (t.equals("היי") || t.equals("hi") || t.equals("/start")) {
            if (community.add(chatId)) {
                sendToAll("משתמש חדש הצטרף! כמות: " + community.size());
            }
        }
    }

    /* ------------------ שליחת סקר ------------------ */

    private List<String> currentQuestionAnswers;

    public void sendSurvey(Survey survey) {

        int index = 0;

        for (SurveyQuestion q : survey.getQuestions()) {

            currentQuestionAnswers = q.getAnswers();

            Map<String, Integer> map = new LinkedHashMap<>();
            for (String a : q.getAnswers()) map.put(a, 0);

            int pollKey = q.hashCode();
            results.put(pollKey, map);

            for (long chatId : community) {
                SendPoll poll = new SendPoll();
                poll.setChatId(chatId);
                poll.setQuestion(q.getQuestion());
                poll.setOptions(q.getAnswers());
                poll.setIsAnonymous(false);
                poll.setCloseDate((int) (Instant.now().getEpochSecond() + 300));

                try {
                    execute(poll);
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }
            }

            try { Thread.sleep(1000); } catch (Exception ignored) {}
            index++;
        }
    }

    /* --------------- שירותי עזר ---------------- */

    private void sendToAll(String msg) {
        for (long id : community) send(id, msg);
    }

    private void send(long chatId, String text) {
        try {
            SendMessage m = new SendMessage();
            m.setChatId(chatId);
            m.setText(text);
            execute(m);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    public Map<Integer, Map<String,Integer>> getResults() {
        return results;
    }

    @Override
    public String getBotUsername() {
        return "Sadna_Test_YSI_Bot";
    }

    @Override
    public String getBotToken() {
        return "8512313968:AAFNeX39gG1h3BC-TDHcovy8XZpjMB0wO68";
    }

    public Set<Long> getCommunity() {
        return community;
    }
}
