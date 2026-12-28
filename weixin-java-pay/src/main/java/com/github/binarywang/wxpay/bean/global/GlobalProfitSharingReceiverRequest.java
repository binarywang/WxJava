package com.github.binarywang.wxpay.bean.global;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外分账接收方申请，传入的名称在请求副本上加密。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingReceiverRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 机构或服务商必填二级商户号。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** PERSONAL_OPENID对应的应用ID。 */
  @SerializedName("appid")
  private String appId;

  /** PERSONAL_SUB_OPENID对应的子商户应用ID。 */
  @SerializedName("sub_appid")
  private String subAppId;

  /** 接收方类型，必填。 */
  @SerializedName("type")
  private String type;

  /** 接收方账号，必填。 */
  @SerializedName("account")
  private String account;

  /** 商户全称必填，个人姓名选填，传明文。 */
  @SpecEncrypt
  @SerializedName("name")
  private String name;

  /** 传个人姓名时须确认已获授权。 */
  @SerializedName("authorized")
  private Boolean authorized;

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
}
