package org.example.queue;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Queue {
    public static BlockingQueue<String> releaseQueue = new LinkedBlockingQueue<>();
}
