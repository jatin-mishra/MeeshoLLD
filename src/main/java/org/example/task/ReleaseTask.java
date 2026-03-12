package org.example.task;

import org.example.queue.Queue;

public class ReleaseTask implements Runnable {
    private String orderId;

    public ReleaseTask(String orderId){
        this.orderId = orderId;
    }

    @Override
    public void run() {
        Queue.releaseQueue.add(orderId);
    }
}
