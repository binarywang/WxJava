package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 用户团购优惠列表查询。 */
@Data
public class VoucherListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("openid")
  private String openId;

  /** 不指定则查询所有状态 */
  @JsonProperty("status")
  private Integer status;

  /** 每页1至50张 */
  @JsonProperty("page_size")
  private Integer pageSize;

  /** 首页传空字符串，后续传上次返回值 */
  @JsonProperty("page_ctx")
  private String pageCtx = "";
}
