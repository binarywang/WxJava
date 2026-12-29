package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetHospNoticeListRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetHospNoticeListResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetMsgRelationRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetMsgRelationResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetRealNameRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetRealNameResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedHopsNoticeResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedPreviewHopsNoticeRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedPublicHopsNoticeRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedSetHopsNoticeRequest;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序城市服务长辈就医接口。
 */
public interface WxMaElderMedicalService {

  /**
   * 查询老年患者实名信息。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_cityservice_getmedrealname.html">查询用户实名API</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cityservice/getmedrealname?access_token=ACCESS_TOKEN
   *
   * @param request 业务方 appId、用户 openId 与 wxmedAuthcode
   * @return 加密后的实名信息、加密算法与密钥版本号
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaElderMedGetRealNameResult getMedRealName(WxMaElderMedGetRealNameRequest request)
      throws WxErrorException;

  /**
   * 检查用户长辈就医开通状态。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_cityservice_getmsgrelation.html">查询用户是否开通</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cityservice/getmsgrelation?access_token=ACCESS_TOKEN
   *
   * @param request 业务 id（长辈就医为 130）与用户 openId
   * @return 是否已开通状态
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaElderMedGetMsgRelationResult getMsgRelation(WxMaElderMedGetMsgRelationRequest request)
      throws WxErrorException;

  /**
   * 检查用户长辈就医开通状态（默认 businessId 为 130）。
   *
   * @param openId 微信用户 openid
   * @return 是否已开通状态
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaElderMedGetMsgRelationResult getMsgRelation(String openId) throws WxErrorException {
    return getMsgRelation(new WxMaElderMedGetMsgRelationRequest().setOpenId(openId));
  }

  /**
   * 查询当前医院所有公告（含草稿状态，微信侧保留最近五条）。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_intp_eldermed_gethospnoticelist.html">查询所有公告</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/eldermedical/gethospnoticelist?access_token=ACCESS_TOKEN
   *
   * @param request 业务方公众号 appId 与公告类型（1-挂号前就医须知，2-来院须知）
   * @return 公告列表与预览人员 openid
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaElderMedGetHospNoticeListResult getHospNoticeList(
      WxMaElderMedGetHospNoticeListRequest request) throws WxErrorException;

  /**
   * 查询当前医院所有公告。
   *
   * @param appId 业务方公众号的 appid
   * @param noticeType 公告类型：1-挂号前的就医须知，2-来院须知
   * @return 公告列表与预览人员 openid
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaElderMedGetHospNoticeListResult getHospNoticeList(String appId, int noticeType)
      throws WxErrorException {
    return getHospNoticeList(
        new WxMaElderMedGetHospNoticeListRequest().setAppId(appId).setNoticeType(noticeType));
  }

  /**
   * 设置医院公告草稿预览人员名单。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_previewhopsnotice.html">公告草稿预览设置</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/eldermedical/previewhopsnotice?access_token=ACCESS_TOKEN
   *
   * @param request 预览人员微信号、操作类型与公告信息
   * @return 公告草稿 ID 响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaElderMedHopsNoticeResult previewHopsNotice(WxMaElderMedPreviewHopsNoticeRequest request)
      throws WxErrorException;

  /**
   * 正式发布草稿状态下的医院公告，发布后公告所有人可见。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_intp_eldermed_publichopsnotice.html">正式发布公告</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/eldermedical/publichopsnotice?access_token=ACCESS_TOKEN
   *
   * @param request 公众号 appId、公告类型与公告 ID
   * @return 已发布的公告 ID 响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaElderMedHopsNoticeResult publicHopsNotice(WxMaElderMedPublicHopsNoticeRequest request)
      throws WxErrorException;

  /**
   * 正式发布草稿状态下的医院公告。
   *
   * @param appId 业务方公众号的 appid
   * @param noticeType 公告类型：1-挂号前的就医须知，2-来院须知
   * @param noticeId 公告 ID
   * @return 已发布的公告 ID 响应
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaElderMedHopsNoticeResult publicHopsNotice(
      String appId, int noticeType, long noticeId) throws WxErrorException {
    return publicHopsNotice(
        new WxMaElderMedPublicHopsNoticeRequest()
            .setAppId(appId)
            .setNoticeType(noticeType)
            .setNoticeId(noticeId));
  }

  /**
   * 添加或覆盖医院公告草稿。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_sethopsnotice.html">添加公告草稿</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/eldermedical/sethopsnotice?access_token=ACCESS_TOKEN
   *
   * @param request 公众号 appId、公告类型、富文本公告内容及可选公告 ID
   * @return 公告草稿 ID 响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaElderMedHopsNoticeResult setHopsNotice(WxMaElderMedSetHopsNoticeRequest request)
      throws WxErrorException;
}
