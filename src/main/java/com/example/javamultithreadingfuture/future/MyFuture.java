package com.example.javamultithreadingfuture.future;

public interface MyFuture<T> {
    T get() throws InterruptedException;
    boolean isDone();
}
