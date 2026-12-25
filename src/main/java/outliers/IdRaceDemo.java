package outliers;

import java.util.concurrent.atomic.AtomicLong;

public class IdRaceDemo {
    static Long nextId = 0L;
    static final AtomicLong safeId = new AtomicLong(0);

    public static void main(String[] args) throws InterruptedException {
        Runnable work = () -> {
            for (int i = 0; i < 100_000; i++) {
                nextId++;
                safeId.getAndIncrement();
            }
        };
        Thread wanjiku = new Thread(work);
        Thread otieno = new Thread(work);
        wanjiku.start();
        otieno.start();
        wanjiku.join();
        otieno.join();
        System.out.println("nextId++   = " + nextId);
        System.out.println("AtomicLong = " + safeId.get());
    }
}
