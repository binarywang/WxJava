package cn.binarywang.wx.miniapp.bean.analysis;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 小程序性能指标。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaPerformanceDataResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("body")
    private Body body;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Body implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("tables")
    private List<Table> tables;

    @SerializedName("count")
    private Integer count;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Table implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private String id;

    @SerializedName("lines")
    private List<Line> lines;

    @SerializedName("zh")
    private String zh;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Line implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("fields")
    private List<Field> fields;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Field implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("refdate")
    private String refDate;

    @SerializedName("value")
    private String value;
  }
}
