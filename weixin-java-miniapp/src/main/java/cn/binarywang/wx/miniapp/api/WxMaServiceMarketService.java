package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaServiceMarketRequest;
import cn.binarywang.wx.miniapp.bean.WxMaServiceMarketResult;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序服务市场。 */
public interface WxMaServiceMarketService {

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/wx-service-market/api_invokeservice.html">调用服务市场接口</a>。
   *
   * @param request 调用参数，异步接口需将 async 设为 true
   * @return 同步调用返回数据，异步调用返回供查询的 requestId
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaServiceMarketResult invokeService(WxMaServiceMarketRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/wx-service-market/api_servicemarketretrieve.html">查询服务市场异步处理结果</a>。
   *
   * @param requestId invokeService 返回的 requestId
   * @return 服务商返回的处理结果，错误码 9301015 表示尚未处理完成
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaServiceMarketResult retrieveServiceResult(String requestId) throws WxErrorException;
}
