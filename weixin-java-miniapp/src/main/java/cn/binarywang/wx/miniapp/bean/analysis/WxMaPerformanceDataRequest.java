package cn.binarywang.wx.miniapp.bean.analysis;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 小程序性能指标查询参数。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaPerformanceDataRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 10016打开率、10017启动耗时、10021页面切换耗时、10022内存指标、10023内存异常。 */
  @SerializedName("module")
  private Integer module;

  @SerializedName("time")
  private TimeRange time;

  /** 查询条件。 */
  @SerializedName("params")
  private List<Filter> params;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TimeRange implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 开始时间戳（秒）。 */
    @SerializedName("begin_timestamp")
    private Long beginTimestamp;

    /** 结束时间戳（秒）。 */
    @SerializedName("end_timestamp")
    private Long endTimestamp;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Filter implements Serializable {
    private static final long serialVersionUID = 1L;

    /** networktype、device_level或device。 */
    @SerializedName("field")
    private String field;

    /** 对应条件值。 */
    @SerializedName("value")
    private String value;
  }
}
