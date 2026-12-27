package cn.binarywang.wx.miniapp.bean.analysis;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 小程序耗时数据。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaPerformanceResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 原始查询结果。 */
  @SerializedName("default_time_data")
  private String defaultTimeData;

  /** 原始对比结果。 */
  @SerializedName("compare_time_data")
  private String compareTimeData;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Series implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("list")
    private List<Point> list;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Point implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("ref_date")
    private String refDate;

    @SerializedName("cost_time_type")
    private Integer costTimeType;

    /** 耗时（毫秒）。 */
    @SerializedName("cost_time")
    private Long costTime;
  }

  /**
   * @return 查询时段的每日耗时，未返回数据时为空列表
   */
  public List<Point> getDefaultTimeList() {
    return parseSeries(defaultTimeData);
  }

  /**
   * @return 对比时段的每日耗时，未返回数据时为空列表
   */
  public List<Point> getCompareTimeList() {
    return parseSeries(compareTimeData);
  }

  private static List<Point> parseSeries(String data) {
    if (data == null || data.trim().isEmpty()) {
      return Collections.emptyList();
    }
    Series series = WxMaGsonBuilder.create().fromJson(data, Series.class);
    return series == null || series.getList() == null ? Collections.emptyList() : series.getList();
  }
}
