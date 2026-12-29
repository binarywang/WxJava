package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 上传对外收款账户申请图片返回结果。
 * <p>
 * 图片按应用隔离，仅限本应用在提交创建对外收款账户申请单时使用。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayUploadImageResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 上传后得到的图片ID，30天后过期；
   * 若已被用于提交申请单成功且所有相关申请单均已走完流程，图片ID将会立即失效。
   */
  @SerializedName("open_wx_pay_media_id")
  private String openWxPayMediaId;
}
