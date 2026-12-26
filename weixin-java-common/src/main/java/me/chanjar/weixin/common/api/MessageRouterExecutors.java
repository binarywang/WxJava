package me.chanjar.weixin.common.api;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** 固定线程数的消息路由默认执行器。 */
public final class MessageRouterExecutors {
  private MessageRouterExecutors() {
  }

  /**
   * 为单个路由创建独立的 100 线程执行器。队列最多容纳 1000 个任务，
   * 饱和时由提交线程执行，可能增加消息回调延迟。执行器关闭后拒绝新任务。
   *
   * @param routerName 用于工作线程命名的路由名称
   * @return 由该路由负责关闭的执行器
   */
  public static ThreadPoolExecutor newFixedPool(String routerName) {
    ThreadFactory factory = new ThreadFactoryBuilder().setNameFormat(routerName.replace("%", "%%") + "-pool-%d").build();
    return new ThreadPoolExecutor(100, 100, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(1000),
      factory, (task, pool) -> {
        if (pool.isShutdown()) {
          throw new RejectedExecutionException("消息路由线程池已关闭");
        }
        task.run();
      });
  }
}
