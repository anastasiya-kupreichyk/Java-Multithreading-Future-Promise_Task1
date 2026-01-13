package com.example.javamultithreadingfuture;

import com.example.javamultithreadingfuture.future.Promise;
import com.example.javamultithreadingfuture.future.state.ThreadState;
import com.example.javamultithreadingfuture.task.MatrixInversionTask;
import com.example.javamultithreadingfuture.util.MatrixLoader;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    private JTextArea logArea;
    private JTextArea resultArea;
    private JLabel mainThreadStatus;
    private JLabel workerThreadStatus;
    private JTextField[][] matrixFields;
    private double[][] matrixFromFile;

    private ThreadState mainState = ThreadState.IDLE;
    private ThreadState workerState = ThreadState.IDLE;

    public MainWindow() {
        setTitle("Future & Promise - Matrix Inversion Simulator");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Сначала загружаем матрицу из файла
        try {
            matrixFromFile = MatrixLoader.loadFromFile("src/main/resources/matrix.txt");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки матрицы: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            matrixFromFile = new double[][]{{1,1,1},{1,1,1},{1,1,1}}; // fallback
        }

        initUI();
        setVisible(true);

        // Заполняем поля матрицы значениями из файла
        populateMatrixFields(matrixFromFile);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // TOP: статус потоков
        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        mainThreadStatus = new JLabel("Main Thread: " + mainState);
        workerThreadStatus = new JLabel("Worker Thread: " + workerState);
        topPanel.add(mainThreadStatus);
        topPanel.add(workerThreadStatus);

        // CENTER: матрица и результат
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        // Левая панель: матрица + кнопки
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        int n = matrixFromFile.length;
        JPanel matrixPanel = new JPanel(new GridLayout(n, n, 5, 5));
        matrixFields = new JTextField[n][n];

        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                matrixFields[i][j] = new JTextField();
                matrixPanel.add(matrixFields[i][j]);
            }

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        JButton runNonBlockingBtn = new JButton("Run Non-Blocking");
        JButton runBlockingBtn = new JButton("Run & Block Main Thread");
        buttonsPanel.add(runNonBlockingBtn);
        buttonsPanel.add(runBlockingBtn);

        leftPanel.add(new JLabel("Matrix Input:"), BorderLayout.NORTH);
        leftPanel.add(matrixPanel, BorderLayout.CENTER);
        leftPanel.add(buttonsPanel, BorderLayout.SOUTH);

        // Правая панель: результат
        JPanel rightPanel = new JPanel(new BorderLayout());
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        rightPanel.add(new JLabel("Result Matrix:"), BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        centerPanel.add(leftPanel);
        centerPanel.add(rightPanel);

        // Нижняя панель: логи
        logArea = new JTextArea();
        logArea.setEditable(false);

        // Слушатели кнопок
        runNonBlockingBtn.addActionListener(e -> runCalculation(false));
        runBlockingBtn.addActionListener(e -> runCalculation(true));

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(new JScrollPane(logArea), BorderLayout.SOUTH);
    }

    private void populateMatrixFields(double[][] matrix) {
        int n = matrix.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                matrixFields[i][j].setText(String.valueOf(matrix[i][j]));
    }

    private void runCalculation(boolean blockMainThread) {
        appendLog("Main: Creating Promise<double[][]>");
        setMainState(ThreadState.RUNNING);
        setWorkerState(ThreadState.STARTING);

        double[][] matrix = readMatrix();
        Promise<double[][]> promise = new Promise<>();

        MatrixInversionTask task = new MatrixInversionTask(matrix, promise, this);
        Thread worker = new Thread(task, "Worker-Thread-1");
        worker.start();

        setWorkerState(ThreadState.RUNNING);
        appendLog("Main: Started Worker-Thread-1");

        if (blockMainThread) {
            setMainState(ThreadState.WAITING);
            new Thread(() -> waitForResult(promise)).start();
        } else {
            new Thread(() -> waitForResult(promise)).start();
        }
    }
    public void setResultMatrix(double[][] matrix) {
        resultArea.setText(formatMatrix(matrix));
    }


    private void waitForResult(Promise<double[][]> promise) {
        try {
            double[][] result = promise.get();
            SwingUtilities.invokeLater(() -> {
                setWorkerState(ThreadState.FINISHED);
                setMainState(ThreadState.RUNNING);
                appendLog("Main: Received result from Promise");
                resultArea.setText(formatMatrix(result));
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                appendLog("ERROR: " + e.getMessage());
            });
        }
    }

    private double[][] readMatrix() {
        int n = matrixFields.length;
        double[][] m = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                m[i][j] = Double.parseDouble(matrixFields[i][j].getText());
        return m;
    }

    public void appendLog(String msg) {
        logArea.append(msg + "\n");
    }


    public void setMainState(ThreadState state) {
        mainState = state;
        mainThreadStatus.setText("Main Thread: " + state);
    }

    public void setWorkerState(ThreadState state) {
        workerState = state;
        workerThreadStatus.setText("Worker Thread: " + state);
    }

    private String formatMatrix(double[][] m) {
        StringBuilder sb = new StringBuilder();
        for (double[] row : m) {
            for (double v : row) sb.append(String.format("%10.4f", v));
            sb.append("\n");
        }
        return sb.toString();
    }
}
