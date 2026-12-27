package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 券码上传结果，部分成功时保留失败明细。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VoucherUploadResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_id")
  private String productId;

  @JsonProperty("total_count")
  private Integer totalCount;

  @JsonProperty("success_count")
  private Integer successCount;

  @JsonProperty("success_codes")
  private List<String> successCodes;

  @JsonProperty("fail_count")
  private Integer failCount;

  @JsonProperty("fail_codes")
  private List<Failure> failCodes;

  @Data
  public static class Failure implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("code")
    private String code;

    @JsonProperty("errcode")
    private Integer errcode;

    @JsonProperty("errmsg")
    private String errmsg;
  }
}
