package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 导入可信企业设备返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityTrustDeviceImportResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 导入结果列表。 */
  @SerializedName("result")
  private List<ResultItem> result;

  /** 单台设备导入结果。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ResultItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 导入设备记录的标识，对应请求中设备的顺序，从1开始。 */
    @SerializedName("device_index")
    private Integer deviceIndex;

    /** 设备的唯一标识，仅导入成功的记录返回。 */
    @SerializedName("device_code")
    private String deviceCode;

    /** 当重复导入(status=2)时，与当前导入记录冲突的设备的device_code。 */
    @SerializedName("duplicated_device_code")
    private String duplicatedDeviceCode;

    /** 导入结果：1-成功，2-重复导入，3-不支持的设备，4-数据格式错误。 */
    @SerializedName("status")
    private Integer status;
  }
}
