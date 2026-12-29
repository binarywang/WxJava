package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.WxOpenPcTicketResult;

/**
 * 微信开放平台网站应用调用 PC 微信能力（PC OpenSDK）相关接口.
 * <p>文档地址：<a href="https://developers.weixin.qq.com/doc/oplatform/Website_App/WeChat_PC_APIs/guideline.html">PC OpenSDK 接入指南</a></p>
 * <p>注意：本接口使用开放平台网站应用自身的普通 {@code access_token}（通过 {@code /cgi-bin/token?grant_type=client_credential} 获取），
 * 而非 OAuth2 网页授权 {@code access_token} 或第三方平台 {@code component_access_token}。</p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenPcService {

  /**
   * 获取网站应用/移动应用普通 access_token 的接口地址.
   */
  String API_CGI_BIN_TOKEN = "https://api.weixin.qq.com/cgi-bin/token";

  /**
   * 获取 PC OpenSDK 调用票据接口地址.
   */
  String API_PC_OPEN_SDK_TICKET = "https://api.weixin.qq.com/cgi-bin/pcopensdk/ticket";

  /**
   * 获取当前网站应用的普通 {@code access_token}（未过期时优先返回缓存）.
   * <p>文档地址：<a href="https://developers.weixin.qq.com/doc/oplatform/Website_App/WeChat_PC_APIs/getaccesstoken.html">获取普通 AccessToken</a></p>
   *
   * @return 普通 access_token
   * @throws IllegalStateException 未配置网站应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException      微信接口调用失败
   */
  String getAccessToken() throws WxErrorException;

  /**
   * 获取当前网站应用的普通 {@code access_token}.
   * <p>文档地址：<a href="https://developers.weixin.qq.com/doc/oplatform/Website_App/WeChat_PC_APIs/getaccesstoken.html">获取普通 AccessToken</a></p>
   *
   * @param forceRefresh 是否强制刷新
   * @return 普通 access_token
   * @throws IllegalStateException 未配置网站应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException      微信接口调用失败
   */
  String getAccessToken(boolean forceRefresh) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Website_App/WeChat_PC_APIs/guideline.html">获取 PC OpenSDK 一次性调用票据</a>。
   * <p>使用当前实例管理的网站应用普通 {@code access_token} 调用，过期时自动刷新重试。</p>
   *
   * @return 包含一次性 {@code ticket} 的结果对象（5 分钟内有效，仅可调用一次网站应用接口）
   * @throws IllegalStateException 未配置网站应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException      微信接口调用失败
   */
  WxOpenPcTicketResult getTicket() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Website_App/WeChat_PC_APIs/guideline.html">获取 PC OpenSDK 一次性调用票据</a>。
   * <p>适用于由外部中控服务统一维护并传入网站应用普通 {@code access_token} 的场景。</p>
   *
   * @param accessToken 网站应用的普通 {@code access_token}
   * @return 包含一次性 {@code ticket} 的结果对象（5 分钟内有效，仅可调用一次网站应用接口）
   * @throws IllegalArgumentException accessToken 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenPcTicketResult getTicket(String accessToken) throws WxErrorException;
}
