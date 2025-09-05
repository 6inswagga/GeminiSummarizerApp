import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;

public class GeminiSummarizerApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GeminiSummarizerApp::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Gemini Summarizer (Swing)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 600);
        frame.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        JTextField apiKeyField = new JTextField();
        apiKeyField.setBorder(BorderFactory.createTitledBorder("Google API Key"));

        JButton fileButton = new JButton("Вибрати файл");
        JLabel fileLabel = new JLabel("Файл не вибрано");

        JTextArea inputTextArea = new JTextArea();
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        inputTextArea.setBorder(BorderFactory.createTitledBorder("Текст для узагальнення"));

        fileButton.addActionListener((ActionEvent e) -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                fileLabel.setText("Вибрано: " + selectedFile.getName());
                try {
                    String content = new String(Files.readAllBytes(selectedFile.toPath()));
                    inputTextArea.setText(content);
                } catch (IOException ex) {
                    fileLabel.setText("Помилка при зчитуванні файлу!");
                }
            }
        });

        topPanel.add(apiKeyField);
        topPanel.add(fileButton);
        topPanel.add(fileLabel);

        JTextArea outputTextArea = new JTextArea();
        outputTextArea.setLineWrap(true);
        outputTextArea.setWrapStyleWord(true);
        outputTextArea.setEditable(false);
        outputTextArea.setBorder(BorderFactory.createTitledBorder("Узагальнення"));

        JButton summarizeButton = new JButton("Створити узагальнення");
        summarizeButton.addActionListener((ActionEvent e) -> {
            String apiKey = apiKeyField.getText().trim();
            String text = inputTextArea.getText().trim();
            if (apiKey.isEmpty() || text.isEmpty()) {
                outputTextArea.setText("Будь ласка, введіть API ключ та текст.");
                return;
            }
            outputTextArea.setText("Обробка...");
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    try {
                        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;

                        URL url = new URL(endpoint);
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("POST");
                        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                        conn.setDoOutput(true);

                        String jsonInput = "{ \"contents\": [{\"parts\":[{\"text\":\"Summarize this content: "
                                + text.replace("\"", "'") + "\"}]}]}";

                        try (OutputStream os = conn.getOutputStream()) {
                            os.write(jsonInput.getBytes("utf-8"));
                        }

                        StringBuilder response = new StringBuilder();
                        try (BufferedReader br = new BufferedReader(
                                new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                            String responseLine;
                            while ((responseLine = br.readLine()) != null) {
                                response.append(responseLine.trim());
                            }
                        }
                        outputTextArea.setText(response.toString());
                    } catch (Exception ex) {
                        outputTextArea.setText("Помилка: " + ex.getMessage());
                    }
                    return null;
                }
            };
            worker.execute();
        });

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(inputTextArea), BorderLayout.CENTER);
        frame.add(summarizeButton, BorderLayout.WEST);
        frame.add(new JScrollPane(outputTextArea), BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}
