package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SurveyCreatorFrame extends JFrame {

    private final MyBot bot;
    private final boolean delayed;

    private JPanel questionsPanel;
    private final List<QuestionBlock> blocks = new ArrayList<>();

    public SurveyCreatorFrame(MyBot bot, boolean delayed) {

        this.bot = bot;
        this.delayed = delayed;

        setTitle("יצירת סקר - עד 3 שאלות");
        setSize(650, 700);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JButton addQuestionBtn = new JButton("➕ הוסף שאלה");
        addQuestionBtn.addActionListener(e -> addNewQuestionBlock());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.add(addQuestionBtn);

        add(topBar, BorderLayout.NORTH);

        questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(questionsPanel);
        add(scroll, BorderLayout.CENTER);

        JButton sendBtn = new JButton(delayed ? "שלח סקר בעיכוב" : "שלח סקר עכשיו");
        sendBtn.setPreferredSize(new Dimension(200, 50));

        sendBtn.addActionListener(e -> submitSurvey());

        JPanel bottomBar = new JPanel();
        bottomBar.add(sendBtn);

        add(bottomBar, BorderLayout.SOUTH);

        setVisible(true);

        addNewQuestionBlock();
    }

    private void addNewQuestionBlock() {
        if (blocks.size() >= 3) {
            JOptionPane.showMessageDialog(this, "ניתן ליצור עד 3 שאלות.");
            return;
        }

        QuestionBlock block = new QuestionBlock("שאלה " + (blocks.size() + 1));
        blocks.add(block);
        questionsPanel.add(block);
        questionsPanel.revalidate();
        questionsPanel.repaint();
    }

    private void submitSurvey() {

        /* 👇 הוספתי את הבדיקה כאן — לפני שליחת הסקר 👇 */
        if (bot.getCommunity().size() < 3) {
            JOptionPane.showMessageDialog(this,
                    "לא ניתן לשלוח סקר — חייבים לפחות 3 משתמשים רשומים.",
                    "שגיאה",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        /* ☝☝☝   זה כל מה שהתבקש   ☝☝☝ */

        try {
            Survey survey = new Survey();

            for (QuestionBlock block : blocks) {
                SurveyQuestion q = block.buildQuestion();
                survey.addQuestion(q);
            }

            if (!delayed) {
                bot.sendSurvey(survey);
                JOptionPane.showMessageDialog(this, "הסקר נשלח!");
            } else {
                int minutes = Integer.parseInt(
                        JOptionPane.showInputDialog("בעוד כמה דקות לשלוח?"));

                new Thread(() -> {
                    try { Thread.sleep(minutes * 60000L); } catch (Exception ignored) {}
                    bot.sendSurvey(survey);
                }).start();

                JOptionPane.showMessageDialog(this, "הסקר ישלח בעוד " + minutes + " דקות.");
            }

            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "שגיאה: " + ex.getMessage());
        }
    }

    private static class QuestionBlock extends JPanel {

        private JTextField questionField;
        private final List<JTextField> answerFields = new ArrayList<>();

        public QuestionBlock(String title) {

            setBorder(BorderFactory.createTitledBorder(title));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setMaximumSize(new Dimension(600, 350));

            JLabel qLabel = new JLabel("שאלה:");
            questionField = new JTextField();
            questionField.setMaximumSize(new Dimension(500, 30));

            add(qLabel);
            add(questionField);
            add(Box.createVerticalStrut(10));

            add(new JLabel("תשובות (2 עד 4):"));
            add(Box.createVerticalStrut(5));

            for (int i = 1; i <= 4; i++) {
                JTextField answer = new JTextField();
                answer.setMaximumSize(new Dimension(500, 30));
                answerFields.add(answer);
                add(answer);
                add(Box.createVerticalStrut(5));
            }

            JButton gptBtn = new JButton("צור שאלה דרך GPT");
            gptBtn.setAlignmentX(Component.RIGHT_ALIGNMENT);

            gptBtn.addActionListener(e -> {
                String topic = JOptionPane.showInputDialog(this, "נושא לשאלה:");
                if (topic == null || topic.isEmpty()) return;

                try {
                    SurveyQuestion q = GPTClient.createQuestion(topic);

                    questionField.setText(q.getQuestion());

                    List<String> answers = q.getAnswers();

                    for (int i = 0; i < 4; i++) {
                        if (i < answers.size())
                            answerFields.get(i).setText(answers.get(i));
                        else
                            answerFields.get(i).setText("");
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "שגיאה ב-GPT: " + ex.getMessage());
                }
            });

            add(Box.createVerticalStrut(10));
            add(gptBtn);
            add(Box.createVerticalStrut(10));
        }

        public SurveyQuestion buildQuestion() {

            String q = questionField.getText().trim();
            if (q.isEmpty()) throw new RuntimeException("יש שאלה ריקה.");

            List<String> ans = new ArrayList<>();

            for (JTextField field : answerFields) {
                if (!field.getText().trim().isEmpty())
                    ans.add(field.getText().trim());
            }

            if (ans.size() < 2)
                throw new RuntimeException("חייבות להיות לפחות 2 תשובות.");

            return new SurveyQuestion(q, ans);
        }
    }
}
