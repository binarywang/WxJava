package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * @author 清心
 * create on 2022-10-01 18:25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WxOpenMaPrefetchDomainResult extends WxOpenResult {
  private static final long serialVersionUID = 2594726105194650311L;

  @SerializedName("prefetch_dns_domain")
  private List<PreDnsDomain> prefetchDnsDomain;

  @SerializedName("size_limit")
  private Integer sizeLimit;

  @Data
  public static class PreDnsDomain implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("url")
    private String url;

    @SerializedName("status")
    private Integer status;
  }

}
