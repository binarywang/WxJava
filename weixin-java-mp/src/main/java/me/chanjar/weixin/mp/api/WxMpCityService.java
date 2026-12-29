package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.cityservice.WxMpCityServiceSendChannelMsgRequest;

/**
 * 服务号城市服务与微信就医助手接口.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxMpCityService {

  /**
   * 推送微信就医助手渠道消息.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cityservice/sendchannelmsg?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/medicalassistant/api_cityservice_sendchannelmsg.html
   * </pre>
   *
   * @param request 就医助手消息子状态、接收人与医疗业务详情
   * @throws IllegalArgumentException 必填参数缺失或跳转页面配置无效时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  void sendChannelMsg(WxMpCityServiceSendChannelMsgRequest request) throws WxErrorException;
}
