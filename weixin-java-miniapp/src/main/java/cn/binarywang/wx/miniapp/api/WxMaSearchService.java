package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.search.WxMaSearchSubmitPagesRequest;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序搜一搜服务接口。
 */
public interface WxMaSearchService {

  /**
   * 搜一搜数据推送。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/wxsearch/api_submitpages.html">搜一搜数据推送</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/search/wxaapi_submitpages?access_token=ACCESS_TOKEN
   *
   * @param request 推送的小程序页面路径、参数与结构化数据请求
   * @return 微信基础响应结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse submitPages(WxMaSearchSubmitPagesRequest request) throws WxErrorException;
}
