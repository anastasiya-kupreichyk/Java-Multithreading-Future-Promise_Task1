package com.example.javamultithreadingfuture.task;

import com.example.javamultithreadingfuture.MainWindow;
import com.example.javamultithreadingfuture.future.Promise;

import javax.swing.*;
import java.util.concurrent.TimeUnit;

public class MatrixInversionTask implements Runnable {

    private final double[][] matrix;
    private final Promise<double[][]> promise;
    private final MainWindow window;

    public MatrixInversionTask(double[][] matrix, Promise<double[][]> promise, MainWindow window) {
        this.matrix = matrix;
        this.promise = promise;
        this.window = window;
    }

    @Override
    public void run() {
        try {
            SwingUtilities.invokeLater(() -> window.appendLog("Worker thread started matrix inversion"));
            TimeUnit.SECONDS.sleep(2);

            // Проверяем вырожденность
            if (isSingular(matrix)) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        window,
                        "Матрица вырожденная, обратной не существует!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                ));
                promise.setException(new RuntimeException("Matrix is singular"));
                return;
            }

            double[][] result = invert(matrix);
            promise.setResult(result);

            SwingUtilities.invokeLater(() -> {
                window.appendLog("Worker thread finished computation");
                window.setResultMatrix(result);
            });

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> window.appendLog("ERROR: " + e.getMessage()));
            promise.setException(e);
        }
    }

    // Проверка на вырожденность через детерминант (для небольших матриц)
    private boolean isSingular(double[][] a) {
        int n = a.length;
        double[][] temp = new double[n][n];
        for (int i = 0; i < n; i++)
            System.arraycopy(a[i], 0, temp[i], 0, n);

        int[] index = new int[n];
        try {
            gaussian(temp, index);
        } catch (Exception e) {
            return true;
        }

        for (int i = 0; i < n; i++)
            if (temp[index[i]][i] == 0)
                return true;

        return false;
    }

    // Алгоритм инверсии
    private double[][] invert(double[][] a) {
        int n = a.length;
        double[][] x = new double[n][n];
        double[][] b = new double[n][n];
        int[] index = new int[n];

        for (int i = 0; i < n; ++i) b[i][i] = 1;

        gaussian(a, index);

        for (int i = 0; i < n - 1; ++i)
            for (int j = i + 1; j < n; ++j)
                for (int k = 0; k < n; ++k)
                    b[index[j]][k] -= a[index[j]][i] * b[index[i]][k];

        for (int i = 0; i < n; ++i) {
            x[n - 1][i] = b[index[n - 1]][i] / a[index[n - 1]][n - 1];
            for (int j = n - 2; j >= 0; --j) {
                x[j][i] = b[index[j]][i];
                for (int k = j + 1; k < n; ++k)
                    x[j][i] -= a[index[j]][k] * x[k][i];
                x[j][i] /= a[index[j]][j];
            }
        }
        return x;
    }

    private void gaussian(double[][] a, int[] index) {
        int n = index.length;
        double[] c = new double[n];

        for (int i = 0; i < n; ++i) index[i] = i;

        for (int i = 0; i < n; ++i) {
            double c1 = 0;
            for (int j = 0; j < n; ++j) {
                double c0 = Math.abs(a[i][j]);
                if (c0 > c1) c1 = c0;
            }
            c[i] = c1;
        }

        int k = 0;
        for (int j = 0; j < n - 1; ++j) {
            double pi1 = 0;
            for (int i = j; i < n; ++i) {
                double pi0 = Math.abs(a[index[i]][j]) / c[index[i]];
                if (pi0 > pi1) {
                    pi1 = pi0;
                    k = i;
                }
            }

            int itmp = index[j];
            index[j] = index[k];
            index[k] = itmp;

            for (int i = j + 1; i < n; ++i) {
                double pj = a[index[i]][j] / a[index[j]][j];
                a[index[i]][j] = pj;
                for (int l = j + 1; l < n; ++l)
                    a[index[i]][l] -= pj * a[index[j]][l];
            }
        }
    }
}
