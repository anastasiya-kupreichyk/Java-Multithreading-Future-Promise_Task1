package com.example.javamultithreadingfuture.future;

public class Promise<T> implements MyFuture<T> {

    private T result;
    private Exception exception;
    private boolean done = false;

    public synchronized void setResult(T result) {
        if (done) return;
        this.result = result;
        this.done = true;
        notifyAll();
    }

    public synchronized void setException(Exception e) {
        if (done) return;
        this.exception = e;
        this.done = true;
        notifyAll();
    }

    @Override
    public synchronized T get() throws InterruptedException {
        while (!done) {
            wait();
        }
        if (exception != null) {
            throw new RuntimeException(exception);
        }
        return result;
    }

    @Override
    public synchronized boolean isDone() {
        return done;
    }
}
