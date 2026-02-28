package tech.insight;

/**
 * @BelongsProject: thread_pool_demo
 * @BelongsPackage: tech.insight
 * @Author: pengminwan
 * @CreateTime: 2026-02-28  16:49
 * @Description: TODO
 * @Version: 1.0
 */
public class DiscardRejectHandle implements  RejectHandle{
    @Override
    public void reject(Runnable rejectCommand, MyThreadPool threadPool) {
        threadPool.blockingQueue.poll();
        threadPool.execute(rejectCommand);
    }
}