package example;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;

public final class AccountAdapter {
  public static WxMpMenu read(WxMpService mp, String account) throws WxErrorException {
    try {
      if (account == null || account.trim().isEmpty() || !mp.switchover(account)) {
        throw new IllegalArgumentException("未知公众号");
      }
      return mp.getMenuService().menuGet();
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }
}
