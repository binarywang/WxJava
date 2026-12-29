package cn.binarywang.wx.miniapp.bean.cloud;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取云开发统计数据响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_getcloudbasestatistics.html">获取云开发数据</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxCloudGetStatisticsResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 数据列定义。 */
  @SerializedName("data_column")
  private List<DataColumn> dataColumn;

  /** 数据行列表。 */
  @SerializedName("data_value")
  private List<DataRow> dataValue;

  /** 总行数。 */
  @SerializedName("total_num")
  private Integer totalNum;

  /** 数据列定义。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class DataColumn implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 列 ID。 */
    @SerializedName("col_id")
    private String colId;

    /** 列名。 */
    @SerializedName("col_name")
    private String colName;

    /** 数据类型：0-string，1-number，2-double。 */
    @SerializedName("col_data_type")
    private String colDataType;
  }

  /** 数据行。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class DataRow implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 单行各列数据值。 */
    @SerializedName("data_value")
    private List<String> dataValue;
  }
}
