package com.example.javamultithreadingfuture.future.state;



public enum ThreadState {
    IDLE, STARTING, RUNNING, WAITING, FINISHED;

    @Override
    public String toString() {
        switch (this) {
            case IDLE: return "IDLE";
            case STARTING: return "STARTING";
            case RUNNING: return "RUNNING";
            case WAITING: return "WAITING";
            case FINISHED: return "FINISHED";
            default: return "";
        }
    }
}
