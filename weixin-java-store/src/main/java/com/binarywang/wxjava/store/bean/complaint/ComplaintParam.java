package com.binarywang.wxjava.store.bean.complaint;

import com.binarywang.wxjava.store.bean.after.AfterSaleMediaFile;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 纠纷单留言
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"content", "mediaFiles"})
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComplaintParam implements Serializable {

  private static final long serialVersionUID = 6146118590005718327L;
  /** 纠纷单号 */
  @JsonProperty("complaint_id")
  private String complaintId;

  /** 留言内容，最多500字 */
  @JsonProperty("content")
  private String content;

  /** 图片media_id列表，所有留言总图片数量最多20张 */
  @JsonProperty("media_id_list")
  private List<String> mediaIds;

  /** 留言/举证材料列表，支持图片和视频（C2C 链接） */
  @JsonProperty("media_files")
  private List<AfterSaleMediaFile> mediaFiles;

  /**
   * 构造纠纷单留言/举证参数（保留原 3 参兼容）.
   */
  public ComplaintParam(String complaintId, String content, List<String> mediaIds) {
    this(complaintId, content, mediaIds, null);
  }
}
