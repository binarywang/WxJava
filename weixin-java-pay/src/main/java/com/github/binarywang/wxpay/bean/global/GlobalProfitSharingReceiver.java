package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外分账接收关系及审核结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingReceiver implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("type")
  private String type;

  @SerializedName("account")
  private String account;

  /** 按微信返回值保留，请勿记录到日志。 */
  @SerializedName("name")
  private String name;

  /** 分账关系类型。 */
  @SerializedName("relation_type")
  private String relationType;

  /** 自定义关系，CUSTOM时必填。 */
  @SerializedName("custom_relation")
  private String customRelation;

  /** 分账场景。 */
  @SerializedName("scene")
  private String scene;

  /** 商户接收方主营业务范围。 */
  @SerializedName("major_service")
  private String majorService;

  /** 预计最高分账比例，单位为万分之一。 */
  @SerializedName("expected_ratio")
  private Integer expectedRatio;

  /** 申请函文件ID。 */
  @SerializedName("application_file_id")
  private String applicationFileId;

  /** 合作关系证明文件ID。 */
  @SerializedName("partnership_file_id")
  private String partnershipFileId;

  /** INIT待审核，EFFECTIVE生效，AUDIT_FAILED未通过。 */
  @SerializedName("state")
  private String state;

  /** 审核失败原因。 */
  @SerializedName("fail_reason")
  private String failReason;

  /** 失败详情和修改建议。 */
  @SerializedName("fail_description")
  private String failDescription;
}
