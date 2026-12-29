package cn.binarywang.wx.miniapp.bean.student;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 快速获取学生身份响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/student/api_quickcheckstudentidentity.html">快速获取学生身份</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaQuickCheckStudentIdentityResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 绑定状态：1-未绑定，2-审核中，3-已绑定。 */
  @SerializedName("bind_status")
  private Integer bindStatus;

  /** 用户学生身份绑定状态说明：true-是学生，false-不是学生。 */
  @SerializedName("is_student")
  private Boolean isStudent;
}
