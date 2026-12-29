package cn.binarywang.wx.miniapp.bean.kefu;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 小程序在线客服列表响应.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_getonlinekflist.html">获取在线客服列表</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaKfOnlineList extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 在线客服列表. */
  @SerializedName("kf_online_list")
  private List<KfOnlineInfo> kfOnlineList;

  public static WxMaKfOnlineList fromJson(String json) {
    return WxMaGsonBuilder.create().fromJson(json, WxMaKfOnlineList.class);
  }

  /** 在线客服信息. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class KfOnlineInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 完整客服账号（格式：账号前缀@公众号微信号）. */
    @SerializedName("kf_account")
    private String kfAccount;

    /** 客服在线状态：0-不在线，1-web 在线. */
    @SerializedName("status")
    private Integer status;

    /** 客服编号. */
    @SerializedName("kf_id")
    private String kfId;

    /** 客服当前正在接待的会话数. */
    @SerializedName("accepted_case")
    private Integer acceptedCase;

    /** 客服 openid. */
    @SerializedName("kf_openid")
    private String kfOpenid;
  }
}
