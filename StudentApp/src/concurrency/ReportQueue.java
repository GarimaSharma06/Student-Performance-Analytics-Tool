package concurrency;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Limited size ki shared queue (generic). Yahi MONITOR object hai.
 * wait()      = condition poori hone tak thread ruk jata hai (lock chhod kar)
 * notifyAll() = ruke hue threads ko jagata hai
 */
public class ReportQueue<T> {

    private final Queue<T> items = new LinkedList<>();
    private final int capacity;
    private boolean closed = false;     // producer ka kaam khatam?

    public ReportQueue(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(T item) throws InterruptedException {
        // GUARDED BLOCK: 'if' nahi, 'while' (jagne ke baad dobara check)
        while (items.size() == capacity) {
            wait();
        }
        items.add(item);
        notifyAll();
    }

    // Queue band aur khali ho to null return hota hai
    public synchronized T take() throws InterruptedException {
        while (items.isEmpty() && !closed) {
            wait();
        }
        T item = items.poll();
        notifyAll();
        return item;
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}
