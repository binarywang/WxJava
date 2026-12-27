package com.github.binarywang.wxpay.bean.smartguide;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 服务人员查询结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class SmartGuideQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private List<Guide> data;

  @SerializedName("total_count")
  private Integer totalCount;

  @SerializedName("limit")
  private Integer limit;

  @SerializedName("offset")
  private Integer offset;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Guide implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("guide_id")
    private String guideId;

    @SerializedName("store_id")
    private Long storeId;

    /** 解密后的姓名。 */
    @SerializedName("name")
    private String name;

    /** 解密后的手机号码，可能不返回。 */
    @SerializedName("mobile")
    private String mobile;

    @SerializedName("userid")
    private String userId;

    @SerializedName("work_id")
    private String workId;
  }
}
