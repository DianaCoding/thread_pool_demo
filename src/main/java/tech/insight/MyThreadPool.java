package tech.insight;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * @BelongsProject: thread_pool_demo
 * @BelongsPackage: tech.insight
 * @Author: pengminwan
 * @CreateTime: 2026-02-28  15:51
 * @Description: TODO
 * @Version: 1.0
 */
public class MyThreadPool {
    //1.线程什么时候创建
    //2/线程的runnable是什么？是我没提交的command吗
//    List<Runnable> commandList = new ArrayList<>();
//
//    // 这里希望有一个容器能够在list为空的时候阻塞在isEmpty的判断，不去空转消耗cpu的资源
//    Thread thread = new Thread(() -> {
//        while(true) {
//            if(!commandList.isEmpty())
//            {
//                Runnable command = commandList.remove(0);
//                command.run();
//            }
//        }
//    });
    public BlockingQueue<Runnable> blockingQueue;
    private int corePoolSize ;
    private int maxPoolSize ;
    private int timeout ;
    private TimeUnit timeUnit ;
    private RejectHandle rejectHandle;

    public MyThreadPool(int corePoolSize, int maxPoolSize, int timeout, TimeUnit timeUnit,BlockingQueue blockingQueue, RejectHandle rejectHandle) {
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.timeout = timeout;
        this.timeUnit = timeUnit;
        this.blockingQueue = blockingQueue;
        this.rejectHandle = rejectHandle;
    }

    // 我们的线程池应该有多少个线程
    List<Thread> coreList = new ArrayList<>();
    List<Thread> supportList = new ArrayList<>();

    // 我们判断threadList有多少个元素 如果没到corePoolSize 那么我们就 创建线程
    void execute (Runnable command) {
//        commandList.add(command);
        if(coreList.size() < corePoolSize) {
            Thread thread = new coreThread();
            coreList.add(thread);
            thread.start();
        }
        if(blockingQueue.offer(command)){
            return;
        }
        if(coreList.size() + supportList.size() < maxPoolSize) {
            Thread thread = new supportThread();
            supportList.add(thread);
            thread.start();
        }
        if(!blockingQueue.offer(command)) {
            //阻塞队列满了能不能不抛异常，而是去记录在数据库中或者是发送消息，把抛异常这件事抽象成一件行为
            rejectHandle.reject(command, MyThreadPool.this);
        }
    }

    class coreThread extends Thread{
        @Override
        public void run() {
            while(true) {
                try {
                    //blockingQueue.take()会阻塞，直到有数据可用
                    Runnable command = blockingQueue.take();
                    command.run();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    class supportThread extends Thread{
        @Override
        public void run() {
            while(true) {
                try {
                    //blockingQueue.take()会阻塞，直到有数据可用
                    Runnable command = blockingQueue.poll(timeout, timeUnit);
                    if(command == null) {
                        break;
                    }
                    command.run();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println( Thread.currentThread().getName() + "线程结束了！");
        }
    }
}