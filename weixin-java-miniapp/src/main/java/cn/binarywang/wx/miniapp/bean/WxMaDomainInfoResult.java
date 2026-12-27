package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/** 小程序域名配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaDomainInfoResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("requestdomain")
  private List<String> requestDomain;

  @SerializedName("wsrequestdomain")
  private List<String> wsRequestDomain;

  @SerializedName("uploaddomain")
  private List<String> uploadDomain;

  @SerializedName("downloaddomain")
  private List<String> downloadDomain;

  @SerializedName("udpdomain")
  private List<String> udpDomain;

  @SerializedName("bizdomain")
  private List<String> bizDomain;
}
