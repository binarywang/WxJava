package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;

public final class MultiAccountService {
  private MultiAccountService() {
  }

  // 仅用于顶层任务。account 必须由服务端从已授权的业务账号映射得到。
  public static WxMpMenu read(WxMpService mp, String account) throws WxErrorException {
    try {
      if (account == null || account.chars().allMatch(Character::isWhitespace) || !mp.switchover(account)) {
        throw new IllegalArgumentException("未知公众号");
      }
      return mp.getMenuService().menuGet();
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }
}
