package com.example.javamultithreadingfuture.util;


import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class MatrixLoader {

    public static double[][] loadFromFile(String path) throws Exception {
        List<String> lines = Files.readAllLines(Path.of(path));
        int n = Integer.parseInt(lines.get(0).trim());

        double[][] m = new double[n][n];

        for (int i = 0; i < n; i++) {
            String[] parts = lines.get(i + 1).trim().split("\\s+");
            for (int j = 0; j < n; j++) {
                m[i][j] = Double.parseDouble(parts[j]);
            }
        }
        return m;
    }
}
