package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.student.WxMaQuickCheckStudentIdentityRequest;
import cn.binarywang.wx.miniapp.bean.student.WxMaQuickCheckStudentIdentityResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序学生身份验证接口。
 */
public interface WxMaStudentService {

  /**
   * 快速获取学生身份。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/student/api_quickcheckstudentidentity.html">快速获取学生身份</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/quickcheckstudentidentity?access_token=ACCESS_TOKEN
   *
   * @param request 请求参数，包含 openid 与 wxStudentcheckCode
   * @return 学生身份绑定状态与是否为学生的结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaQuickCheckStudentIdentityResult quickCheckStudentIdentity(
      WxMaQuickCheckStudentIdentityRequest request) throws WxErrorException;

  /**
   * 快速获取学生身份。
   *
   * @param openid 用户在业务方下的 openid
   * @param wxStudentcheckCode 授权插件返回的查询 code
   * @return 学生身份绑定状态与是否为学生的结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaQuickCheckStudentIdentityResult quickCheckStudentIdentity(
      String openid, String wxStudentcheckCode) throws WxErrorException {
    return quickCheckStudentIdentity(
        new WxMaQuickCheckStudentIdentityRequest()
            .setOpenid(openid)
            .setWxStudentcheckCode(wxStudentcheckCode));
  }
}
