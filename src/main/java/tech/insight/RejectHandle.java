package tech.insight;

public interface RejectHandle {
    void reject(Runnable rejectCommand, MyThreadPool threadPool) ;
}
