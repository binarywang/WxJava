package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘版本信息响应（/cgi-bin/wedrive/mng_pro_info）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/95856">微盘版本和容量管理</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveProInfoResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * true 为专业版，false 为非专业版.
   */
  @SerializedName("is_pro")
  private Boolean isPro;

  /**
   * 专业版 VIP 账号总数，无上限时可能为 0 或较大值.
   */
  @SerializedName("total_vip_acct_num")
  private Long totalVipAcctNum;

  /**
   * 已使用的 VIP 账号数.
   */
  @SerializedName("use_vip_acct_num")
  private Long useVipAcctNum;

  /**
   * 专业版到期时间戳（秒）.
   */
  @SerializedName("pro_expire_time")
  private Long proExpireTime;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpWeDriveProInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpWeDriveProInfoResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
