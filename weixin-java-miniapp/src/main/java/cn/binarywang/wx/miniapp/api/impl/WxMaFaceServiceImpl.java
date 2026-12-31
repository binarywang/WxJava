package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaFaceService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.face.WxMaFaceGetVerifyIdRequest;
import cn.binarywang.wx.miniapp.bean.face.WxMaFaceGetVerifyIdResponse;
import cn.binarywang.wx.miniapp.bean.face.WxMaFaceQueryVerifyInfoRequest;
import cn.binarywang.wx.miniapp.bean.face.WxMaFaceQueryVerifyInfoResponse;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Face.GET_VERIFY_ID_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Face.QUERY_VERIFY_INFO_URL;

/**
 * 微信小程序人脸核身相关接口实现.
 *
 * @author <a href="https://github.com/github-copilot">GitHub Copilot</a>
 */
@RequiredArgsConstructor
public class WxMaFaceServiceImpl implements WxMaFaceService {
  private final WxMaService service;

  @Override
  public WxMaFaceGetVerifyIdResponse getVerifyId(WxMaFaceGetVerifyIdRequest request)
    throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("获取人脸核身会话标识请求参数不能为空");
    }
    try {
      String responseContent = this.service.post(GET_VERIFY_ID_URL, request.toJson());
      WxMaFaceGetVerifyIdResponse response = WxMaFaceGetVerifyIdResponse.fromJson(responseContent);
      if (response != null && response.getErrcode() != null && response.getErrcode() != 0) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaFaceQueryVerifyInfoResponse queryVerifyInfo(WxMaFaceQueryVerifyInfoRequest request)
    throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("查询人脸核身验证结果请求参数不能为空");
    }
    try {
      String responseContent = this.service.post(QUERY_VERIFY_INFO_URL, request.toJson());
      WxMaFaceQueryVerifyInfoResponse response = WxMaFaceQueryVerifyInfoResponse.fromJson(responseContent);
      if (response != null && response.getErrcode() != null && response.getErrcode() != 0) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
