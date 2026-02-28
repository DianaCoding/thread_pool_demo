package tech.insight;

/**
 * @BelongsProject: thread_pool_demo
 * @BelongsPackage: tech.insight
 * @Author: pengminwan
 * @CreateTime: 2026-02-28  16:48
 * @Description: TODO
 * @Version: 1.0
 */
public class ThrowRejectHandle implements  RejectHandle{
    @Override
    public void reject(Runnable rejectCommand, MyThreadPool threadPool) {
        throw new RuntimeException("阻塞队列满了");
    }
}