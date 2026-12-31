package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 商家举证保障单请求参数。
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"content", "mediaFiles"})
@JsonInclude(Include.NON_NULL)
public class GuaranteeProofRequest extends GuaranteeOrderIdParam {

  private static final long serialVersionUID = 6599721896742974275L;

  /** 举证内容。 */
  @JsonProperty("content")
  private String content;

  /** 举证图片 media_id 列表。 */
  @JsonProperty("pic_list")
  private List<String> picList;

  /** 举证材料列表，支持图片和视频（C2C 链接）。 */
  @JsonProperty("media_files")
  private List<AfterSaleMediaFile> mediaFiles;

  public GuaranteeProofRequest(String guaranteeOrderId, String content, List<String> picList) {
    super(guaranteeOrderId);
    this.content = content;
    this.picList = picList;
  }
}
