package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 创建门店小程序。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreApplyMerchantRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 一级类目ID。 */
  @SerializedName("first_catid")
  private Integer firstCatId;

  /** 二级类目ID。 */
  @SerializedName("second_catid")
  private Integer secondCatId;

  /** 头像临时素材ID。 */
  @SerializedName("headimg_mediaid")
  private String headImgMediaId;

  /** 昵称，4至30个字符。 */
  @SerializedName("nickname")
  private String nickname;

  @SerializedName("intro")
  private String intro;

  /** 类目资质临时素材ID。 */
  @SerializedName("qualification_list")
  private String qualificationList;

  /** 营业执照或组织代码证素材ID。 */
  @SerializedName("org_code")
  private String orgCode;

  /** 补充材料素材ID。 */
  @SerializedName("other_files")
  private String otherFiles;
}
