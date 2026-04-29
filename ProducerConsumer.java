import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/* Demonstrates the Producer-Consumer synchronization problem.
 * A producer adds items to a bounded buffer while consumers remove items.
 * Semaphores are used to prevent buffer overflow, underflow, and race conditions. */
public class ProducerConsumer {

    public static void main(String[] args) {
        System.out.println("=== Producer-Consumer Problem ===\n");

        final int bufferSize = 5;
        final int numberOfProducers = 1;
        final int numberOfConsumers = 2;
        final int itemsPerProducer = 4;

        System.out.println("Buffer size: " + bufferSize);
        System.out.println("Producers: " + numberOfProducers
                + " (each producing " + itemsPerProducer + " items)");
        System.out.println("Consumers: " + numberOfConsumers);
        System.out.println();

        BoundedBuffer buffer = new BoundedBuffer(bufferSize);
        ArrayList<Thread> threads = new ArrayList<>();

        /* Create producer threads and add them to the thread list. */
        for (int i = 1; i <= numberOfProducers; i++) {
            Thread producer = new Thread(
                    new Producer(buffer, itemsPerProducer, i)
            );
            producer.setName("Producer-" + i);
            threads.add(producer);
        }

        /* Total items are divided evenly among consumers */
        int totalItems = numberOfProducers * itemsPerProducer;
        int itemsPerConsumer = totalItems / numberOfConsumers;

        /* Create consumer threads and divide the total items evenly among them. */
        for (int i = 1; i <= numberOfConsumers; i++) {
            Thread consumer = new Thread(
                    new Consumer(buffer, itemsPerConsumer, i)
            );
            consumer.setName("Consumer-" + i);
            threads.add(consumer);
        }

        System.out.println("Starting all threads...\n");

        /* Start all producer and consumer threads. */
        for (Thread thread : threads) {
            thread.start();
        }

        /* Wait for all producer and consumer threads to finish. */
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Main thread was interrupted.");
            }
        }

        System.out.println("\n=== Producer-Consumer Demo Complete ===");
    }
}

/* Shared bounded buffer used by the producer and consumer threads.
 * empty counts open buffer slots, full counts filled slots, and mutex protects
 * the critical section where the buffer is modified. */
class BoundedBuffer {
    private final int[] buffer;
    private int in = 0;
    private int out = 0;
    private int count = 0;

    private final Semaphore mutex = new Semaphore(1);
    private final Semaphore empty;
    private final Semaphore full = new Semaphore(0);

    public BoundedBuffer(int capacity) {
        buffer = new int[capacity];
        empty = new Semaphore(capacity);
    }

    /* Adds an item to the buffer.
     * The producer must wait for an empty slot, then acquire mutex before
     * changing the shared buffer. */
    public void produce(int item) throws InterruptedException {
        System.out.printf("[%s] Waiting for buffer space...%n",
                Thread.currentThread().getName());

        empty.acquire();

        System.out.printf("[%s] Waiting for mutex lock...%n",
                Thread.currentThread().getName());

        mutex.acquire();

        System.out.printf("[%s] Acquired lock, producing...%n",
                Thread.currentThread().getName());

        buffer[in] = item;
        in = (in + 1) % buffer.length;
        count++;

        System.out.printf("[%s] Produced item %d, buffer count: %d%n",
                Thread.currentThread().getName(), item, count);

        mutex.release();
        full.release();

        System.out.printf("[%s] Released lock%n",
                Thread.currentThread().getName());
    }

    /* Removes an item from the buffer.
     * The consumer must wait for a full slot, then acquire mutex before
     * changing the shared buffer. */
    public int consume() throws InterruptedException {
        System.out.printf("[%s] Waiting for items in buffer...%n",
                Thread.currentThread().getName());

        full.acquire();

        System.out.printf("[%s] Waiting for mutex lock...%n",
                Thread.currentThread().getName());

        mutex.acquire();

        System.out.printf("[%s] Acquired lock, consuming...%n",
                Thread.currentThread().getName());

        int item = buffer[out];
        out = (out + 1) % buffer.length;
        count--;

        System.out.printf("[%s] Consumed item %d, buffer count: %d%n",
                Thread.currentThread().getName(), item, count);

        mutex.release();
        empty.release();

        System.out.printf("[%s] Released lock%n",
                Thread.currentThread().getName());

        return item;
    }
}

/* Producer task.
 * Each producer creates a fixed number of items and places them into the
 * shared bounded buffer. */
class Producer implements Runnable {
    private final BoundedBuffer buffer;
    private final int itemsToProduce;
    private final int producerId;

    public Producer(BoundedBuffer buffer, int itemsToProduce, int producerId) {
        this.buffer = buffer;
        this.itemsToProduce = itemsToProduce;
        this.producerId = producerId;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= itemsToProduce; i++) {
                int item = producerId * 100 + i;

                buffer.produce(item);

                /* Simulate time needed to produce the next item. */
                Thread.sleep((long) (Math.random() * 500 + 100));
            }

            System.out.printf("[%s] Finished producing %d items.%n",
                    Thread.currentThread().getName(), itemsToProduce);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf("[%s] Interrupted.%n",
                    Thread.currentThread().getName());
        }
    }
}

/* Consumer task.
 * Each consumer removes a fixed number of items from the shared bounded buffer. */
class Consumer implements Runnable {
    private final BoundedBuffer buffer;
    private final int itemsToConsume;
    private final int consumerId;

    public Consumer(BoundedBuffer buffer, int itemsToConsume, int consumerId) {
        this.buffer = buffer;
        this.itemsToConsume = itemsToConsume;
        this.consumerId = consumerId;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= itemsToConsume; i++) {
                buffer.consume();

                /* Simulate time needed to consume the next item. */
                Thread.sleep((long) (Math.random() * 500 + 100));
            }

            System.out.printf("[%s] Finished consuming %d items.%n",
                    Thread.currentThread().getName(), itemsToConsume);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf("[%s] Interrupted.%n",
                    Thread.currentThread().getName());
        }
    }
}