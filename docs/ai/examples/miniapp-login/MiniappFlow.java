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
  private final Map<String, String> phones = new HashMap<>();

  MiniappFlow(WxMaService service) {
    this.service = service;
  }

  synchronized String login(String code) throws WxErrorException {
    String openid = MiniappLogin.exchange(service, code);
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
    String current = phones.get(openid);
    if (phone.equals(current)) {
      return;
    }
    if (current != null || phones.containsValue(phone)) {
      throw new IllegalStateException("账号或号码已绑定");
    }
    phones.put(openid, phone);
  }

  private String identity(String session) {
    if (!sessions.containsKey(session)) {
      throw new IllegalArgumentException("无效会话");
    }
    return sessions.get(session);
  }
}
