package com.example.javamultithreadingfuture.app;

import com.example.javamultithreadingfuture.MainWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Запуск GUI в потоке Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainWindow());
    }
}
