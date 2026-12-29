package cn.binarywang.wx.miniapp.bean.cityservice;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 城市服务校验实名信息响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_checkrealnameinfo.html">校验实名信息</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaCheckRealNameInfoResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** openid 验证结果（V_OP_NA / V_OP_NM_MA / V_OP_NM_UM，多个结果时用分号连接）。 */
  @SerializedName("verify_openid")
  private String verifyOpenid;

  /** real_name 与证件号校验结果（V_NM_ID_MA / V_NM_ID_UM，当 verify_openid 为 V_OP_NM_MA 时返回）。 */
  @SerializedName("verify_real_name")
  private String verifyRealName;
}
