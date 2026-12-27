package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;

/** 数据表操作结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocSheetResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("info")
  private Info info;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Info implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("block_id")
    private String blockId;

    @SerializedName("title")
    private String title;

    @SerializedName("sheet_id")
    private String sheetId;

    @SerializedName("ss_docid")
    private String ssDocId;

    @SerializedName("after_id")
    private String afterId;
  }
}
