package me.chanjar.weixin.channel.api;

import java.io.File;
import me.chanjar.weixin.channel.bean.address.AddressCodeResponse;
import me.chanjar.weixin.channel.bean.base.ApiDomainIpResponse;
import me.chanjar.weixin.channel.bean.base.ApiQuotaResponse;
import me.chanjar.weixin.channel.bean.base.CallbackCheckResponse;
import me.chanjar.weixin.channel.bean.base.CallbackIpResponse;
import me.chanjar.weixin.channel.bean.base.RidInfoResponse;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.channel.bean.image.ChannelImageInfo;
import me.chanjar.weixin.channel.bean.image.ChannelImageResponse;
import me.chanjar.weixin.channel.bean.image.QualificationFileResponse;
import me.chanjar.weixin.channel.bean.shop.ShopH5UrlResponse;
import me.chanjar.weixin.channel.bean.shop.ShopInfoResponse;
import me.chanjar.weixin.channel.bean.shop.ShopQrCodeResponse;
import me.chanjar.weixin.channel.bean.shop.ShopTagLinkResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 基础接口
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @deprecated 请迁移至 {@link com.binarywang.wxjava.store.api.WxStoreBasicService}。
 */
@Deprecated
public interface WxChannelBasicService {

  /**
   * 获取店铺基本信息
   *
   * @return 店铺基本信息
   */
  ShopInfoResponse getShopInfo() throws WxErrorException;

  /**
   * 获取店铺H5链接
   *
   * @return 店铺H5链接
   * @throws WxErrorException 异常
   */
  ShopH5UrlResponse getShopH5Url() throws WxErrorException;

  /**
   * 获取店铺二维码
   *
   * @param qrcodeType 二维码类型，1:二维码；2:标准物料；3:送礼物物料
   * @return 店铺二维码
   * @throws WxErrorException 异常
   */
  ShopQrCodeResponse getShopQrCode(int qrcodeType) throws WxErrorException;

  /**
   * 获取店铺口令
   *
   * @return 店铺口令
   * @throws WxErrorException 异常
   */
  ShopTagLinkResponse getShopTagLink() throws WxErrorException;

  /**
   * 上传图片
   *
   * @param respType 0:media_id和pay_media_id；1:图片链接（商品信息相关图片请务必使用此参数得到链接）
   * @param imgUrl   图片url
   * @return 图片信息
   *
   * @throws WxErrorException 异常
   */
  ChannelImageInfo uploadImg(int respType, String imgUrl) throws WxErrorException;

  /**
   * 上传图片
   *
   * @param respType 0:media_id和pay_media_id；1:图片链接（商品信息相关图片请务必使用此参数得到链接）
   * @param file     图片文件
   * @param height   图片的高，单位：像素
   * @param width    图片的宽，单位：像素
   * @return 图片信息
   *
   * @throws WxErrorException 异常
   */
  ChannelImageInfo uploadImg(int respType, File file, int height, int width) throws WxErrorException;

  /**
   * 上传资质图片
   *
   * @param file 资质图片
   * @return 结果
   *
   * @throws WxErrorException 异常
   */
  QualificationFileResponse uploadQualificationFile(File file) throws WxErrorException;

  /**
   * 根据media_id获取图片
   *
   * @param mediaId media_id
   */
  ChannelImageResponse getImg(String mediaId) throws WxErrorException;

  /**
   * 获取地址编码(最多获取4级)
   *
   * @param code 地址行政编码，不填或者填0时，拉取全国的省级行政编码
   * @return AddressCodeResponse
   */
  AddressCodeResponse getAddressCode(Integer code) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/basic/api_clearapiquota.html">重置指定 API 调用次数</a>。
   * 每次清零成功会占用账号当月的一次清零机会。
   *
   * @param cgiPath 以 {@code /channels/ec/} 开头的接口路径，例如 {@code /channels/ec/basics/info/get}
   * @return 微信返回的操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxChannelBaseResponse clearApiQuota(String cgiPath) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/basic/api_getapidomainip.html">获取微信 API 服务器 IP</a>。
   *
   * @return 调用 api.weixin.qq.com 所用的微信服务器 IP 地址或网段列表
   * @throws WxErrorException 微信接口调用失败
   */
  default ApiDomainIpResponse getApiDomainIp() throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 查询 API 调用额度.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/openapi/quota/get?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_getapiquota.html
   * </pre>
   *
   * @param cgiPath api 请求路径（以 {@code /} 开头，不含域名）
   * @return API 调用额度与频率限制详情
   * @throws IllegalArgumentException cgiPath 为空或不以 {@code /} 开头时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default ApiQuotaResponse getApiQuota(String cgiPath) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 重置当前账号 API 调用次数.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/clear_quota?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_clearquota.html
   * </pre>
   *
   * @return 微信返回的操作结果
   * @throws IllegalArgumentException 未配置 appid 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxChannelBaseResponse clearQuota() throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 重置指定账号 API 调用次数.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/clear_quota?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_clearquota.html
   * </pre>
   *
   * @param appid 要被清空的账号 appid
   * @return 微信返回的操作结果
   * @throws IllegalArgumentException appid 为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxChannelBaseResponse clearQuota(String appid) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 使用当前配置的 AppID 和 AppSecret 重置 API 调用次数（无需 access_token）.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/clear_quota/v2
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_clearquotabyappsecret.html
   * </pre>
   *
   * @return 微信返回的操作结果
   * @throws IllegalArgumentException 未配置 appid 或 secret 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxChannelBaseResponse clearQuotaByAppSecret() throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 使用指定 AppID 和 AppSecret 重置 API 调用次数（无需 access_token）.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/clear_quota/v2
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_clearquotabyappsecret.html
   * </pre>
   *
   * @param appid     要被清空的账号 appid
   * @param appsecret 唯一凭证密钥 AppSecret
   * @return 微信返回的操作结果
   * @throws IllegalArgumentException appid 或 appsecret 为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxChannelBaseResponse clearQuotaByAppSecret(String appid, String appsecret) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 查询 rid 信息.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/openapi/rid/get?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_getridinfo.html
   * </pre>
   *
   * @param rid 调用接口报错返回的 rid（仅支持最近 7 天）
   * @return rid 对应的请求详情
   * @throws IllegalArgumentException rid 为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default RidInfoResponse getRidInfo(String rid) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 网络通信检测.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/cgi-bin/callback/check?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_callbackcheck.html
   * </pre>
   *
   * @param action        检测动作：dns / ping / all
   * @param checkOperator 检测运营商：CHINANET / UNICOM / CAP / DEFAULT
   * @return DNS 解析和 PING 检测结果
   * @throws IllegalArgumentException 参数无效时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default CallbackCheckResponse callbackCheck(String action, String checkOperator) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 获取微信推送服务器 IP.
   * <pre>
   * 请求地址：GET https://api.weixin.qq.com/cgi-bin/getcallbackip?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/channels/api/basic/api_getcallbackip.html
   * </pre>
   *
   * @return 微信推送服务器 IP 地址列表
   * @throws WxErrorException 微信接口调用失败
   */
  default CallbackIpResponse getCallbackIp() throws WxErrorException {
    throw new UnsupportedOperationException();
  }
}
