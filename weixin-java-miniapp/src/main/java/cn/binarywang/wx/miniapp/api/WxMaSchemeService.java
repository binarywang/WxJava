package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.scheme.WxMaGenerateNfcSchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaGenerateSchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaQuerySchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaQuerySchemeResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * <pre>
 * 小程序Scheme码相关操作接口.
 *
 *
 * </pre>
 *
 * @author : cofedream
 * created on  : 2021-01-26
 */
public interface WxMaSchemeService {
  /**
   * 获取小程序scheme码
   *文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/url-scheme/urlscheme.generate.html
   * @param request 请求参数
   * @throws WxErrorException 生成失败时抛出，具体错误码请看文档
   */
  String generate(WxMaGenerateSchemeRequest request) throws WxErrorException;
  /**
   * 获取NFC 的小程序 scheme
   *文档地址：https://developers.weixin.qq.com/miniprogram/dev/server/API/qrcode-link/url-scheme/api_generatenfcscheme.html
   * @param request 请求参数
   * @throws WxErrorException 生成失败时抛出，具体错误码请看文档
   */
  String generateNFC(WxMaGenerateNfcSchemeRequest request) throws WxErrorException;

  /**
   * 查询小程序加密或明文 Scheme 的信息，或查询当天剩余访问次数。
   *
   * @param request 查询参数，查询 Scheme 信息时传入 Scheme 码，查询次数时将 queryType 设为 1
   * @return Scheme 信息或剩余访问次数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此查询时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/qrcode-link/url-scheme/api_queryscheme.html">微信官方文档</a>
   */
  default WxMaQuerySchemeResponse queryScheme(WxMaQuerySchemeRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 queryScheme");
  }
}
