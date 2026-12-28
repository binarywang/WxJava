package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 创建会员卡模板的完整资料。 */
@Getter
@Setter
@Accessors(chain = true)
public class CreateMembershipTemplateRequest extends MembershipTemplateConfig {
  private static final long serialVersionUID = 1L;

  /** 商家唯一请求单号，重试复用。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 与品牌关联的AppID。 */
  @SerializedName("appid")
  private String appid;

  /** 当前仅支持NORMAL。 */
  @SerializedName("card_type")
  private String cardType;

  /** 默认SYSTEM_ALLOCATE，商家自行分配使用MERCHANT_ALLOCATE，创建后不可修改。 */
  @SerializedName("code_mode")
  private String codeMode;

  /** 会员码展示类型，默认NONE_CODE。 */
  @SerializedName("code_type")
  private String codeType;
}
