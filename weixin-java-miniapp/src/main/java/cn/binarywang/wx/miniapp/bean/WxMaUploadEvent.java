package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 微信消息推送中的 upload_event 复合节点（用于无忧退理赔结果 wxainsurance_claim_result 与短剧媒资上传完成 secvod_upload_event）.
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaUploadEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 支付单号（wxainsurance_claim_result）. */
  @SerializedName("OrderNo")
  @WxXmlAlias("OrderNo")
  @WxXmlCData
  private String orderNo;

  /** 保单状态：5-理赔成功，6-理赔失败（wxainsurance_claim_result）. */
  @SerializedName("Status")
  @WxXmlAlias("Status")
  private Integer status;

  /** 理赔成功时间戳（wxainsurance_claim_result）. */
  @SerializedName("FinishTime")
  @WxXmlAlias("FinishTime")
  private Long finishTime;

  /** 理赔失败原因（wxainsurance_claim_result）. */
  @SerializedName("PayFailReason")
  @WxXmlAlias("PayFailReason")
  @WxXmlCData
  private String payFailReason;

  /** 媒资 id（secvod_upload_event）. */
  @SerializedName("media_id")
  @WxXmlAlias("media_id")
  private Long mediaId;

  /** 透传上传接口中开发者设置的值（secvod_upload_event）. */
  @SerializedName("source_context")
  @WxXmlAlias("source_context")
  @WxXmlCData
  private String sourceContext;

  /** 错误码，上传失败时非 0（secvod_upload_event）. */
  @SerializedName("errcode")
  @WxXmlAlias("errcode")
  private Integer errcode;

  /** 错误提示（secvod_upload_event）. */
  @SerializedName("errmsg")
  @WxXmlAlias("errmsg")
  @WxXmlCData
  private String errmsg;
}
