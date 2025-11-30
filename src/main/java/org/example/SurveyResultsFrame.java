package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class SurveyResultsFrame extends JFrame {

    public SurveyResultsFrame(Map<Integer, Map<String, Integer>> results) {

        setTitle("תוצאות הסקר");
        setSize(600, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JComboBox<Integer> questionSelector = new JComboBox<>();

        for (Integer key : results.keySet())
            questionSelector.addItem(key);

        add(questionSelector, BorderLayout.NORTH);

        JPanel chartPanel = new JPanel();
        chartPanel.setLayout(new BoxLayout(chartPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(chartPanel);
        add(scroll, BorderLayout.CENTER);

        questionSelector.addActionListener(e -> {
            chartPanel.removeAll();

            int selected = (Integer) questionSelector.getSelectedItem();

            Map<String, Integer> qResults = results.get(selected);

            int total = qResults.values().stream().mapToInt(i -> i).sum();

            for (String ans : qResults.keySet()) {

                int count = qResults.get(ans);
                double percent = total == 0 ? 0 : (count * 100.0 / total);

                JPanel row = new JPanel(new BorderLayout());
                row.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                JLabel label = new JLabel(ans + " - " + String.format("%.1f%%", percent));
                row.add(label, BorderLayout.WEST);

                JPanel bar = new JPanel();
                bar.setBackground(Color.BLUE);
                bar.setPreferredSize(new Dimension((int)(percent * 3), 20));

                row.add(bar, BorderLayout.CENTER);

                chartPanel.add(row);
            }

            chartPanel.revalidate();
            chartPanel.repaint();
        });

        setVisible(true);
    }
}
