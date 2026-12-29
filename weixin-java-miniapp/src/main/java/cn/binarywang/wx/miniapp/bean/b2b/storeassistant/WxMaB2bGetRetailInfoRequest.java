package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手门店信息查询请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_getretailinfo.html">门店信息查询</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaB2bGetRetailInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 门店管理员/员工 openid（与 mobilePhone 二选一，若都填优先使用 openid）。 */
  @SerializedName("openid")
  private String openid;

  /** 手机号（与 openid 二选一）。 */
  @SerializedName("mobile_phone")
  private String mobilePhone;
}
