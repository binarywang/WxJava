package example.wxjava;

import example.Sessions;
import org.springframework.stereotype.Component;

@Component
public class SessionBridge implements MiniappLoginService.Sessions {
  private final Sessions sessions;

  public SessionBridge(Sessions sessions) {
    this.sessions = sessions;
  }

  @Override
  public String issue(String appId, String openId) {
    return sessions.issue(appId, openId);
  }
}
