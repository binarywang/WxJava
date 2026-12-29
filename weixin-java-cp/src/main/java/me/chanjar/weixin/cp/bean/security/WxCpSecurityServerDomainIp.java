package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 企业微信域名与IP信息返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityServerDomainIp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 域名列表。 */
  @SerializedName("domain_list")
  private List<DomainInfo> domainList;

  /** IP列表。 */
  @SerializedName("ip_list")
  private List<IpInfo> ipList;

  /** 域名信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DomainInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 域名。 */
    @SerializedName("domain")
    private String domain;

    /** 泛域名（兼容官方字段拼写 universal_domian）。 */
    @SerializedName(value = "universal_domian", alternate = "universal_domain")
    private String universalDomain;

    /** 协议，如 TCP、UDP。 */
    @SerializedName("protocol")
    private String protocol;

    /** 端口号列表。 */
    @SerializedName("port")
    private List<Integer> port;

    /** 是否必要：0-否，1-是。 */
    @SerializedName("is_necessary")
    private Integer isNecessary;

    /** 域名涉及的功能描述信息。 */
    @SerializedName("description")
    private String description;
  }

  /** IP信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class IpInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** IP地址。 */
    @SerializedName("ip")
    private String ip;

    /** 协议，如 TCP、UDP。 */
    @SerializedName("protocol")
    private String protocol;

    /** 端口号列表。 */
    @SerializedName("port")
    private List<Integer> port;

    /** 是否必要：0-否，1-是。 */
    @SerializedName("is_necessary")
    private Integer isNecessary;

    /** IP涉及的功能描述信息。 */
    @SerializedName("description")
    private String description;
  }
}
