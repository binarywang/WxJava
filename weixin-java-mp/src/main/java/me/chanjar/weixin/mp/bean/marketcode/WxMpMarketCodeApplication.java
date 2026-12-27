package me.chanjar.weixin.mp.bean.marketcode;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 一物一码申请单，生成完成后按码段下载。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpMarketCodeApplication implements Serializable {
  private static final long serialVersionUID = 1L;

  /** FINISH表示生成完成。 */
  @SerializedName("status")
  private String status;

  /** 申请单号。 */
  @SerializedName("application_id")
  private Long applicationId;

  /** 外部单号。 */
  @SerializedName("isv_application_id")
  private String isvApplicationId;

  @SerializedName("create_time")
  private Long createTime;

  @SerializedName("update_time")
  private Long updateTime;

  /** 生成的二维码分段。 */
  @SerializedName("code_generate_list")
  private List<CodeRange> codeGenerateList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CodeRange implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 起始位置，含此位置。 */
    @SerializedName("code_start")
    private Long codeStart;

    /** 结束位置，含此位置。 */
    @SerializedName("code_end")
    private Long codeEnd;
  }
}
