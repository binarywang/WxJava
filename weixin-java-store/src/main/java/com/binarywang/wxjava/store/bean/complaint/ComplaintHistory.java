package com.binarywang.wxjava.store.bean.complaint;

import com.binarywang.wxjava.store.bean.after.AfterSaleMediaFile;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 纠纷历史
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"phoneNumber", "content", "mediaInfos"})
@NoArgsConstructor
public class ComplaintHistory implements Serializable {

  private static final long serialVersionUID = -4706637116597650133L;
  /** 历史操作类型,见 {@link com.binarywang.wxjava.store.enums.ComplaintItemType } */
  @JsonProperty("item_type")
  private Integer itemType;

  /** 操作时间，Unix时间戳 */
  @JsonProperty("time")
  private Long time;

  /** 用户联系电话 */
  @JsonProperty("phone_number")
  private String phoneNumber;

  /** 相关文本内容 */
  @JsonProperty("content")
  private String content;

  /** 相关图片media_id列表 */
  @JsonProperty("media_id_list")
  private List<String> mediaIds;

  /** 相关多媒体信息列表，包含图片和视频（含 C2C 存储的多媒体） */
  @JsonProperty("media_infos")
  private List<AfterSaleMediaFile> mediaInfos;

  /** 售后类型, 1-仅退款 2-退货退款 */
  @JsonProperty("after_sale_type")
  private Integer afterSaleType;

  /** 售后原因，见 {@link com.binarywang.wxjava.store.enums.AfterSalesReason} */
  @JsonProperty("after_sale_reason")
  private Integer afterSaleReason;
}
