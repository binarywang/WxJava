import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** One instance per configured application. All state is local to this demo. */
class MiniappFlow {
  private final WxMaService service;
  private final Map<String, String> accounts = new HashMap<>();
  private final Map<String, String> sessions = new HashMap<>();
  private final Map<String, String> owners = new HashMap<>();

  MiniappFlow(WxMaService service) {
    this.service = service;
  }

  synchronized String login(String code) throws WxErrorException {
    String openid = MiniappLogin.exchange(service, code);
    if (openid == null || openid.trim().isEmpty()) {
      throw new IllegalArgumentException("缺少登录身份");
    }
    accounts.computeIfAbsent(openid, key -> UUID.randomUUID().toString());
    String session = UUID.randomUUID().toString();
    sessions.put(session, openid);
    return session;
  }

  synchronized String account(String session) {
    return accounts.get(identity(session));
  }

  synchronized void bind(String session, String code) throws WxErrorException {
    String openid = identity(session);
    WxMaPhoneNumberInfo info = MiniappPhone.resolve(service, code, openid);
    if (info == null || info.getCountryCode() == null || info.getPurePhoneNumber() == null
        || !info.getCountryCode().matches("[0-9]+") || !info.getPurePhoneNumber().matches("[0-9]+")) {
      throw new IllegalArgumentException("手机号信息不完整");
    }
    String phone = info.getCountryCode() + ":" + info.getPurePhoneNumber();
    String owner = owners.putIfAbsent(phone, openid);
    if (owner != null && !owner.equals(openid)) {
      throw new IllegalStateException("号码已绑定");
    }
  }

  private String identity(String session) {
    if (!sessions.containsKey(session)) {
      throw new IllegalArgumentException("无效会话");
    }
    return sessions.get(session);
  }
}
