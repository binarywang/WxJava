package me.chanjar.weixin.channel.message;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.channel.api.WxChannelService;
import me.chanjar.weixin.common.api.WxErrorExceptionHandler;
import me.chanjar.weixin.common.api.WxMessageDuplicateChecker;
import me.chanjar.weixin.common.api.WxMessageInMemoryDuplicateCheckerSingleton;
import me.chanjar.weixin.common.session.SessionAccessScope;
import me.chanjar.weixin.common.session.StandardSessionManager;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.common.util.LogExceptionHandler;
import org.apache.commons.lang3.StringUtils;

/**
 * 消息路由器
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Data
@Slf4j
public class WxChannelMessageRouter {
  /** 规则列表 */
  private final List<WxChannelMessageRouterRule<? extends WxChannelMessage>> rules = new ArrayList<>();
  /** 线程池 */
  private ExecutorService executorService;
  /** 异常处理器 */
  private WxErrorExceptionHandler exceptionHandler;
  /** 消息重复检查器 */
  private WxMessageDuplicateChecker messageDuplicateChecker;

  /**
   * 默认最多缓存 1000 个任务，队列满后扩容至 100 个线程，饱和时由调用线程执行。
   */
  public WxChannelMessageRouter() {
    ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("WxChMsgRouter-pool-%d").build();
    this.executorService = new ThreadPoolExecutor(2, 100,
      60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(1000), namedThreadFactory,
      (task, pool) -> {
        if (pool.isShutdown()) {
          throw new java.util.concurrent.RejectedExecutionException("消息路由线程池已关闭");
        }
        task.run();
      });
    //this.sessionManager = new StandardSessionManager();
    this.exceptionHandler = new LogExceptionHandler();
    this.messageDuplicateChecker = WxMessageInMemoryDuplicateCheckerSingleton.getInstance();
    // 只回收默认线程池的空闲线程，外部执行器由调用方管理。
    ThreadPoolExecutor pool = (ThreadPoolExecutor) this.executorService;
    pool.setKeepAliveTime(60, TimeUnit.SECONDS);
    pool.allowCoreThreadTimeOut(true);
  }

  /**
   * 使用自定义的 {@link ExecutorService}.
   */
  public WxChannelMessageRouter(ExecutorService executorService) {
    this.executorService = executorService;
    this.exceptionHandler = new LogExceptionHandler();
    this.messageDuplicateChecker = WxMessageInMemoryDuplicateCheckerSingleton.getInstance();
  }

  /**
   * 系统退出前，应该调用该方法
   */
  public void shutDownExecutorService() {
    this.executorService.shutdown();
  }

  /**
   * 系统退出前，应该调用该方法，增加了超时时间检测
   */
  public void shutDownExecutorService(Integer second) {
    this.executorService.shutdown();
    try {
      if (!this.executorService.awaitTermination(second, TimeUnit.SECONDS)) {
        this.executorService.shutdownNow();
        if (!this.executorService.awaitTermination(second, TimeUnit.SECONDS)) {
          log.error("线程池未关闭！");
        }
      }
    } catch (InterruptedException ie) {
      this.executorService.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }

  /**
   * <pre>
   * 设置自定义的 {@link ExecutorService}
   * 如果不调用该方法，默认使用内置的
   * </pre>
   */
  public void setExecutorService(ExecutorService executorService) {
    this.executorService = executorService;
  }

  /**
   * 消息路由入口
   *
   * @param message 消息
   * @param content 原始消息（解密之后的）
   * @param appId   appId
   * @param service 服务实例
   * @return 返回值
   */
  public Object route(final WxChannelMessage message, final String content, final String appId,
    final WxChannelService service) {
    return this.route(message, content, appId, new HashMap<>(2), service, new StandardSessionManager());
  }

  /**
   * 路由微信消息
   *
   * @param message 消息
   * @param content 消息原始内容
   * @param context 上下文
   * @return Object
   */
  public Object route(final WxChannelMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxChannelService service, final WxSessionManager sessionManager) {
    // 如果是重复消息，那么就不做处理
    if (isMsgDuplicated(message)) {
      log.info("收到重复消息，{}", content);
      return null;
    }

    final List<WxChannelMessageRouterRule<? extends WxChannelMessage>> matchRules = new ArrayList<>();

    // 收集匹配的规则
    for (final WxChannelMessageRouterRule<? extends WxChannelMessage> rule : this.rules) {
      if (rule.isMatch(message)) {
        matchRules.add(rule);
        if (!rule.isNext()) {
          break;
        }
      }
    }

    if (matchRules.isEmpty()) {
      return null;
    }
    Object result = null;
    for (final WxChannelMessageRouterRule<? extends WxChannelMessage> rule : matchRules) {
      // 返回最后一个非异步的rule的执行结果
      if (rule.isAsync()) {
        this.executorService.submit(() -> {
          try (SessionAccessScope ignored = SessionAccessScope.open(sessionManager, message.getFromUser())) {
            rule.process(message, content, appId, context, service, sessionManager, exceptionHandler);
          } catch (Throwable error) {
            log.error("异步消息处理失败", error);
          }
        });
      } else {
        try (SessionAccessScope ignored = SessionAccessScope.open(sessionManager, message.getFromUser())) {
          result = rule.process(message, content, appId, context, service, sessionManager, exceptionHandler);
        }
      }
    }

    return result;
  }

  /**
   * 判断消息是否重复
   *
   * @param wxMessage 消息
   * @return 是否重复
   */
  protected boolean isMsgDuplicated(WxChannelMessage wxMessage) {
    String messageId = this.generateMessageId(wxMessage);
    return this.messageDuplicateChecker.isDuplicate(messageId);
  }

  /**
   * 生成消息id
   *
   * @return 消息id
   */
  protected String generateMessageId(WxChannelMessage wxMessage) {
    StringBuilder sb = new StringBuilder();
    if (wxMessage.getMsgId() == null) {
      sb.append(wxMessage.getCreateTime())
        .append("-").append(wxMessage.getFromUser())
        .append("-").append(StringUtils.trimToEmpty(wxMessage.getEvent()));
    } else {
      sb.append(wxMessage.getMsgId())
        .append("-").append(wxMessage.getCreateTime())
        .append("-").append(wxMessage.getFromUser());
    }

    if (StringUtils.isNotEmpty(wxMessage.getToUser())) {
      sb.append("-").append(wxMessage.getToUser());
    }
    return sb.toString();
  }
}
