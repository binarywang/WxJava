package me.chanjar.weixin.common.session;

import java.util.ArrayList;
import java.util.List;

/** 跟踪一次路由规则实际访问的会话，支持调用线程执行及嵌套路由。 */
public final class SessionAccessScope implements AutoCloseable {
  private static final ThreadLocal<SessionAccessScope> CURRENT = new ThreadLocal<>();
  private final SessionAccessScope parent;
  private final WxSessionManager manager;
  private final String sessionId;
  private List<InternalSession> accessed;
  private boolean closed;

  private SessionAccessScope(WxSessionManager manager, String sessionId) {
    this.manager = manager;
    this.sessionId = sessionId;
    this.parent = CURRENT.get();
    CURRENT.set(this);
  }

  /**
   * @param manager 规则接收的会话管理器
   * @param sessionId 自定义管理器使用的消息会话标识
   * @return 必须在当前线程按后进先出顺序关闭的访问范围
   */
  public static SessionAccessScope open(WxSessionManager manager, String sessionId) {
    return new SessionAccessScope(manager, sessionId);
  }

  static void record(StandardSessionManager manager, InternalSession session) {
    SessionAccessScope scope = CURRENT.get();
    if (scope != null && scope.manager == manager) {
      if (scope.accessed == null) {
        scope.accessed = new ArrayList<>(1);
      }
      scope.accessed.add(session);
    }
  }

  /** 结束本次规则的访问，恢复外层路由上下文。 */
  @Override
  public void close() {
    if (closed) {
      return;
    }
    if (CURRENT.get() != this) {
      throw new IllegalStateException("会话访问范围必须按创建的逆序关闭");
    }
    closed = true;
    if (parent == null) {
      CURRENT.remove();
    } else {
      CURRENT.set(parent);
    }
    if (accessed != null) {
      for (InternalSession session : accessed) {
        if (session.isValid()) {
          session.endAccess();
        }
      }
    } else if (!(manager instanceof StandardSessionManager) && manager instanceof InternalSessionManager) {
      // 第三方管理器未接入访问记录，保留原有回调方式。
      InternalSession session = ((InternalSessionManager) manager).findSession(sessionId);
      if (session != null) {
        session.endAccess();
      }
    }
  }
}
