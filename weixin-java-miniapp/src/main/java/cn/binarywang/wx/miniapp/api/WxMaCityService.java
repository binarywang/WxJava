package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCheckRealNameInfoRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCheckRealNameInfoResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceGetServicePathRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceGetServicePathResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendChannelMsgRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendMsgDataRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendMsgDataResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaTransportCodeBusinessViewRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaTransportCodeBusinessViewResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序城市服务与医疗助手基础接口。
 */
public interface WxMaCityService {

  /**
   * 获取城市服务限定页面链接。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_cityserviceservicehomepath.html">获取城市服务限定页面链接</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cityservice/getservicepath?access_token=ACCESS_TOKEN
   *
   * @param request 城市服务路径类型与渠道等查询参数
   * @return 城市服务结果路径、businessType 等信息
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaCityServiceGetServicePathResult getServicePath(WxMaCityServiceGetServicePathRequest request)
      throws WxErrorException;

  /**
   * 城市服务消息通路发消息。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_cityservice_sendmsgdata.html">消息通路发消息</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cityservice/sendmsgdata?access_token=ACCESS_TOKEN
   *
   * @param request 消息通路发送请求参数
   * @return 包含结果页跳转地址的响应对象
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaCityServiceSendMsgDataResult sendMsgData(WxMaCityServiceSendMsgDataRequest request)
      throws WxErrorException;

  /**
   * 校验用户实名信息。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_checkrealnameinfo.html">校验实名信息</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/realname/checkrealnameinfo?access_token=ACCESS_TOKEN
   *
   * @param request 实名校验请求（openid、姓名、证件号、证件类型、code）
   * @return openid 与姓名证件号匹配核验结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaCheckRealNameInfoResult checkRealNameInfo(WxMaCheckRealNameInfoRequest request)
      throws WxErrorException;

  /**
   * 获取乘车码仿原生跳转页面参数。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_transportcode_getbusinessview.html">仿原生跳转</a>
   * <br>请求方式：POST https://api.weixin.qq.com/intp/transportcode/getbusinessview?access_token=ACCESS_TOKEN
   *
   * @param request 页面跳转类型参数
   * @return 仿原生跳转业务类型、参数串及过期时间
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaTransportCodeBusinessViewResult getTransportCodeBusinessView(
      WxMaTransportCodeBusinessViewRequest request) throws WxErrorException;

  /**
   * 获取乘车码仿原生跳转页面参数。
   *
   * @param pathType 需要跳转的页面类型（0~6）
   * @return 仿原生跳转业务类型、参数串及过期时间
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaTransportCodeBusinessViewResult getTransportCodeBusinessView(int pathType)
      throws WxErrorException {
    return getTransportCodeBusinessView(
        new WxMaTransportCodeBusinessViewRequest().setPathType(pathType));
  }

  /**
   * 推送微信就医助手渠道消息。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/medicalassistant/api_cityservice_sendchannelmsg.html">消息推送接口</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cityservice/sendchannelmsg?access_token=ACCESS_TOKEN
   *
   * @param request 就医助手消息子状态、接收人与医疗业务详情
   * @return 微信基础响应结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse sendChannelMsg(WxMaCityServiceSendChannelMsgRequest request)
      throws WxErrorException;
}
