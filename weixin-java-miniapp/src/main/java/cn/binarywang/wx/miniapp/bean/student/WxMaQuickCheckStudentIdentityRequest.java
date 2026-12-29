package cn.binarywang.wx.miniapp.bean.student;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 快速获取学生身份请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/student/api_quickcheckstudentidentity.html">快速获取学生身份</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaQuickCheckStudentIdentityRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户在业务方下的 openid，需为已开通接口权限小程序对应的用户 openid。 */
  @SerializedName("openid")
  private String openid;

  /** 用户授权查询 code，由授权插件返回，有效期两小时。 */
  @SerializedName("wx_studentcheck_code")
  private String wxStudentcheckCode;
}
