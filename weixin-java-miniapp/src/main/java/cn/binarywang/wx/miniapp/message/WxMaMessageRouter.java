package cn.binarywang.wx.miniapp.message;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import lombok.Data;
import me.chanjar.weixin.common.api.MessageRouterExecutors;
import me.chanjar.weixin.common.api.WxErrorExceptionHandler;
import me.chanjar.weixin.common.api.WxMessageDuplicateChecker;
import me.chanjar.weixin.common.api.WxMessageInMemoryDuplicateCheckerSingleton;
import me.chanjar.weixin.common.session.SessionAccessScope;
import me.chanjar.weixin.common.session.StandardSessionManager;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.common.util.LogExceptionHandler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
public class WxMaMessageRouter {
  private final Logger log = LoggerFactory.getLogger(WxMaMessageRouter.class);
  private final List<WxMaMessageRouterRule> rules = new ArrayList<>();

  private final WxMaService wxMaService;

  private ExecutorService executorService;

  private WxSessionManager sessionManager;

  private WxErrorExceptionHandler exceptionHandler;

  private WxMessageDuplicateChecker messageDuplicateChecker;

  public WxMaMessageRouter(WxMaService wxMaService) {
    this.wxMaService = wxMaService;
    this.executorService = MessageRouterExecutors.newFixedPool("WxMaMessageRouter");
    this.sessionManager = new StandardSessionManager();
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
  public WxMaMessageRouter(WxMaService wxMaService, ExecutorService executorService) {
    this.wxMaService = wxMaService;
    this.executorService = executorService;
    this.sessionManager = new StandardSessionManager();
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
        if (!this.executorService.awaitTermination(second, TimeUnit.SECONDS))
          log.error("线程池未关闭！");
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
   * 开始一个新的Route规则.
   */
  public WxMaMessageRouterRule rule() {
    return new WxMaMessageRouterRule(this);
  }

  /**
   * 处理微信消息.
   */
  public WxMaOutMessage route(final WxMaMessage wxMessage, final Map<String, Object> context) {
    if (isMsgDuplicated(wxMessage)) {
      // 如果是重复消息，那么就不做处理
      return null;
    }

    final List<WxMaMessageRouterRule> matchRules = new ArrayList<>();
    // 收集匹配的规则
    for (final WxMaMessageRouterRule rule : this.rules) {
      if (rule.test(wxMessage)) {
        matchRules.add(rule);
        if (!rule.isReEnter()) {
          break;
        }
      }
    }

    if (matchRules.isEmpty()) {
      return null;
    }

    WxMaOutMessage result = null;
    for (final WxMaMessageRouterRule rule : matchRules) {
      // 返回最后一个非异步的rule的执行结果
      if (rule.isAsync()) {
        //获取当前线程使用的实际appId，兼容只有一个appId，且未显式设置当前使用的appId的情况
        String miniAppId = this.wxMaService.getWxMaConfig().getAppid();
        this.executorService.submit(() -> {
          try (SessionAccessScope ignored = SessionAccessScope.open(sessionManager, wxMessage.getFromUser())) {
            String previous = WxMaConfigHolder.get();
            try {
              this.wxMaService.switchoverTo(miniAppId);
              rule.service(wxMessage, context, wxMaService, sessionManager, exceptionHandler);
            } finally {
              if (previous == null || "default".equals(previous)) {
                WxMaConfigHolder.remove();
              } else {
                WxMaConfigHolder.set(previous);
              }
            }
          } catch (Throwable error) {
            log.error("异步消息处理失败", error);
          }
        });
      } else {
        try (SessionAccessScope ignored = SessionAccessScope.open(sessionManager, wxMessage.getFromUser())) {
          result = rule.service(wxMessage, context, this.wxMaService, this.sessionManager, this.exceptionHandler);
        }
      }
    }

    return result;
  }

  public WxMaOutMessage route(final WxMaMessage wxMessage) {
    return this.route(wxMessage, new HashMap<>(2));
  }

  protected boolean isMsgDuplicated(WxMaMessage wxMessage) {
    StringBuilder messageId = new StringBuilder();
    if (wxMessage.getMsgId() == null) {
      messageId.append(wxMessage.getCreateTime())
        .append("-").append(wxMessage.getFromUser())
        .append("-").append(StringUtils.trimToEmpty(wxMessage.getEvent()));
    } else {
      messageId.append(wxMessage.getMsgId())
        .append("-").append(wxMessage.getCreateTime())
        .append("-").append(wxMessage.getFromUser());
    }

    if (StringUtils.isNotEmpty(wxMessage.getToUser())) {
      messageId.append("-").append(wxMessage.getToUser());
    }

    if (StringUtils.isNotEmpty(wxMessage.getTraceId())) {
      messageId.append("-").append(wxMessage.getTraceId());
    }

    if (wxMessage.getEventType() != null) {
      messageId.append("-et:").append(wxMessage.getEventType());
      if (StringUtils.isNotEmpty(wxMessage.getAppid())) {
        messageId.append("-app:").append(wxMessage.getAppid());
      }
      if (wxMessage.getSpuId() != null) {
        messageId.append("-spu:").append(wxMessage.getSpuId());
      }
      if (wxMessage.getTotalUsedQuota() != null) {
        messageId.append("-uq:").append(wxMessage.getTotalUsedQuota());
      }
      if (StringUtils.isNotEmpty(wxMessage.getValidityEndTime())) {
        messageId.append("-vet:").append(wxMessage.getValidityEndTime());
      }
    }

    return this.messageDuplicateChecker.isDuplicate(messageId.toString());
  }
}
