package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 小程序交易账单申请结果，请勿记录下载地址和授权头。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayBill extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("hash_type")
  private String hashType;

  /** 原始账单摘要，GZIP文件解压后校验。 */
  @SerializedName("hash_value")
  private String hashValue;

  /** 下载地址，30秒内有效。 */
  @SerializedName("download_url")
  private String downloadUrl;

  /** 可选的HTTPS下载Authorization头。 */
  @SerializedName("auth")
  private String auth;
}
