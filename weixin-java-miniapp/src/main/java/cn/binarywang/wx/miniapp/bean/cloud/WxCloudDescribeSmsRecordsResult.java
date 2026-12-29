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
 * 云开发查询短信记录响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_describesmsrecords.html">查询短信记录</a>
 * <br>兼容顶层返回及 {@code Response} 包装结构，调用方统一通过 {@link #getSmsRecords()}、{@link #getTotalCount()}、{@link #getRequestId()} 读取。
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxCloudDescribeSmsRecordsResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 发送记录列表。 */
  @SerializedName("SmsRecords")
  private List<SmsRecord> smsRecords;

  /** 记录总数。 */
  @SerializedName("TotalCount")
  private Integer totalCount;

  /** 唯一请求 ID。 */
  @SerializedName("RequestId")
  private String requestId;

  /** 兼容云调用或网关返回的 Response 包装对象。 */
  @SerializedName("Response")
  private ResponseWrapper response;

  /** 若网关返回 Response 包装结构，将其字段展开至顶层便捷读取。 */
  public WxCloudDescribeSmsRecordsResult normalize() {
    if (this.response != null) {
      if (this.smsRecords == null) {
        this.smsRecords = this.response.getSmsRecords();
      }
      if (this.totalCount == null) {
        this.totalCount = this.response.getTotalCount();
      }
      if (this.requestId == null) {
        this.requestId = this.response.getRequestId();
      }
    }
    return this;
  }

  /** Response 包装对象。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class ResponseWrapper implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("SmsRecords")
    private List<SmsRecord> smsRecords;

    @SerializedName("TotalCount")
    private Integer totalCount;

    @SerializedName("RequestId")
    private String requestId;
  }

  /** 单条短信发送记录。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class SmsRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 手机号码。 */
    @SerializedName("Mobile")
    private String mobile;

    /** 短信内容。 */
    @SerializedName("Content")
    private String content;

    /** 短信内容长度。 */
    @SerializedName("ContentSize")
    private Integer contentSize;

    /** 计费条数。 */
    @SerializedName("Fee")
    private Integer fee;

    /** 发送时间。 */
    @SerializedName("CreateTime")
    private String createTime;

    /** 用户接收时间。 */
    @SerializedName("ReceivedTime")
    private String receivedTime;

    /** 状态：sent（成功），error（失败）。 */
    @SerializedName("Status")
    private String status;

    /** 备注。 */
    @SerializedName("Remarks")
    private String remarks;
  }
}
