package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Student.QUICK_CHECK_STUDENT_IDENTITY_URL;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaStudentService;
import cn.binarywang.wx.miniapp.bean.student.WxMaQuickCheckStudentIdentityRequest;
import cn.binarywang.wx.miniapp.bean.student.WxMaQuickCheckStudentIdentityResult;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序学生身份验证服务实现。 */
@RequiredArgsConstructor
public class WxMaStudentServiceImpl implements WxMaStudentService {
  private final WxMaService service;

  @Override
  public WxMaQuickCheckStudentIdentityResult quickCheckStudentIdentity(
      WxMaQuickCheckStudentIdentityRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service,
        QUICK_CHECK_STUDENT_IDENTITY_URL,
        request,
        WxMaQuickCheckStudentIdentityResult.class);
  }
}
