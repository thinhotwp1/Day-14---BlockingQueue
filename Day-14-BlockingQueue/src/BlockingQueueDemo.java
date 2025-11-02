import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;


// 1. Lớp Producer (Người sản xuất)
class Producer implements Runnable {
    
    // Chỉ cần tham chiếu đến BlockingQueue
    private final BlockingQueue<Integer> buffer;

    public Producer(BlockingQueue<Integer> buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        try {
            Random random = new Random();
            while (true) {
                int item = random.nextInt(100);
                System.out.println("Producer [" + Thread.currentThread().getName() + "] đang tạo item: " + item);
                
                // 2. KHÔNG cần synchronized, KHÔNG cần if, KHÔNG cần wait/notify
                // Chỉ cần gọi put(). Tự động 'wait' nếu buffer đầy.
                buffer.put(item); 
                
                System.out.println("Producer [" + Thread.currentThread().getName() + "] ĐÃ THÊM: " + item);
                System.out.println("Buffer size: " + buffer.size());
                Thread.sleep(random.nextInt(1000)); // Giả lập thời gian sản xuất
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// 3. Lớp Consumer (Người tiêu thụ)
class Consumer implements Runnable {

    private final BlockingQueue<Integer> buffer;

    public Consumer(BlockingQueue<Integer> buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // 4. KHÔNG cần synchronized, KHÔNG cần if, KHÔNG cần wait/notify
                // Chỉ cần gọi take(). Tự động 'wait' nếu buffer rỗng.
                int item = buffer.take();

                System.out.println("Consumer [" + Thread.currentThread().getName() + "] ĐÃ LẤY: " + item);
                Thread.sleep(new Random().nextInt(2500)); // Giả lập thời gian tiêu thụ
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// 5. Hàm Main
public class BlockingQueueDemo {
    public static void main(String[] args) {
        
        // Tạo buffer với kích thước CỐ ĐỊNH là 5
        /*
            ArrayBlockingQueue (Hàng đợi 1 đầu - FIFO):
            Hoạt động giống như hàng người xếp hàng ở siêu thị.
            Người mới (put) luôn đi vào cuối hàng (Tail).
            Người được phục vụ (take) luôn lấy từ đầu hàng (Head).
            Luôn là FIFO (First-In, First-Out).
         */
        BlockingQueue<Integer> sharedBuffer = new ArrayBlockingQueue<>(5);

        /*
            LinkedBlockingDeque (Hàng đợi 2 đầu - Double-Ended):
            Hoạt động giống như một chồng đĩa, bạn có thể thêm/lấy từ cả trên lẫn dưới.
            Bạn có các phương thức:
            putFirst(), takeFirst() (Thêm/lấy từ đầu)
            putLast(), takeLast() (Thêm/lấy từ cuối)
            Điều này cho phép nó hoạt động như cả FIFO (dùng putLast và takeFirst) hoặc LIFO (dùng putFirst và takeFirst).
         */
//        BlockingQueue<Integer> sharedBuffer = new LinkedBlockingDeque<>();

        // Tạo và chạy các luồng
        Thread producer1 = new Thread(new Producer(sharedBuffer), "P-1");
        Thread producer2 = new Thread(new Producer(sharedBuffer), "P-2");
        Thread consumer1 = new Thread(new Consumer(sharedBuffer), "C-1");
        Thread consumer2 = new Thread(new Consumer(sharedBuffer), "C-2");

        producer1.start();
        producer2.start();
        consumer1.start();
        consumer2.start();
    }
}
