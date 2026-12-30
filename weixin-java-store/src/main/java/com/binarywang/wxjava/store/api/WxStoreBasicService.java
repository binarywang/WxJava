package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.base.ApiDomainIpResponse;
import com.binarywang.wxjava.store.bean.base.ApiQuotaResponse;
import com.binarywang.wxjava.store.bean.base.CallbackCheckParam;
import com.binarywang.wxjava.store.bean.base.CallbackCheckResponse;
import com.binarywang.wxjava.store.bean.base.RidInfoResponse;
import java.io.File;
import java.util.List;
import com.binarywang.wxjava.store.bean.address.AddressCodeResponse;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.image.StoreImageInfo;
import com.binarywang.wxjava.store.bean.image.UploadImageV2Response;
import com.binarywang.wxjava.store.bean.image.StoreImageResponse;
import com.binarywang.wxjava.store.bean.image.QualificationFileResponse;
import com.binarywang.wxjava.store.bean.open.OpenDownloadUrlParam;
import com.binarywang.wxjava.store.bean.open.OpenDownloadUrlResponse;
import com.binarywang.wxjava.store.bean.open.OpenUploadResponse;
import com.binarywang.wxjava.store.bean.shop.ShopH5UrlResponse;
import com.binarywang.wxjava.store.bean.shop.ShopInfoResponse;
import com.binarywang.wxjava.store.bean.shop.ShopQrCodeResponse;
import com.binarywang.wxjava.store.bean.shop.ShopTagLinkResponse;
import com.binarywang.wxjava.store.bean.video.VideoPlayInfoResponse;
import com.binarywang.wxjava.store.bean.video.VideoUploadInitResponse;
import com.binarywang.wxjava.store.bean.video.VideoUploadPartResponse;
import com.binarywang.wxjava.store.bean.wecom.WecomIdParam;
import com.binarywang.wxjava.store.bean.wecom.WecomIdResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 基础接口
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
public interface WxStoreBasicService {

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
  StoreImageInfo uploadImg(int respType, String imgUrl) throws WxErrorException;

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
  StoreImageInfo uploadImg(int respType, File file, int height, int width) throws WxErrorException;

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
   * @return 图片下载结果；调用方使用完 {@link StoreImageResponse#getFile()} 后必须删除该临时文件
   */
  StoreImageResponse getImg(String mediaId) throws WxErrorException;

  /**
   * 获取地址编码(最多获取4级)
   *
   * @param code 地址行政编码，不填或者填0时，拉取全国的省级行政编码
   * @return AddressCodeResponse
   */
  AddressCodeResponse getAddressCode(Integer code) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/resource/api_img_uploadv2.html">上传图片 V2</a>。
   *
   * @param sceneType 图片场景，170 表示售后
   * @param imgUrl 图片直链，不支持跳转
   * @return 包含图片链接的上传结果
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default UploadImageV2Response uploadImgV2(int sceneType, String imgUrl) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供图片 V2 或视频分块上传");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/resource/api_img_uploadv2.html">上传图片 V2</a>。
   *
   * @param sceneType 图片场景，170 表示售后
   * @param file 图片文件，售后场景最大 10 MB
   * @return 包含图片链接的上传结果
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default UploadImageV2Response uploadImgV2(int sceneType, File file) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供图片 V2 或视频分块上传");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/resource/api_video_initupload.html">申请上传视频</a>。
   *
   * @param sceneType 上传场景，162 商品视频，173 售后视频
   * @param fileType 文件类型，例如 mp4
   * @param fileSize 文件字节数
   * @return 本次上传凭据
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default VideoUploadInitResponse initVideoUpload(int sceneType, String fileType, long fileSize) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供图片 V2 或视频分块上传");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/resource/api_video_uploadpart.html">上传视频分块，可并发上传，相同编号覆盖原分块</a>。
   *
   * @param videoUploadKey 申请视频上传返回的凭据
   * @param partNum 从 1 开始的分块编号，最大 10000
   * @param media 分块内容，最大 2 MB，非末块至少 1 MB
   * @return 服务端计算的分块 SHA1
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default VideoUploadPartResponse uploadVideoPart(String videoUploadKey, int partNum, byte[] media) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供图片 V2 或视频分块上传");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/resource/api_video_finishupload.html">完成视频上传</a>。
   *
   * @param videoUploadKey 申请视频上传返回的凭据
   * @param partShas 按分块编号从 1 开始顺序排列的摘要，不能遗漏分块
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxStoreBaseResponse finishVideoUpload(String videoUploadKey, List<String> partShas) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供图片 V2 或视频分块上传");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/resource/api_video_getplayinfo.html">完成视频上传后轮询临时播放链接</a>。
   *
   * @param videoUploadKey 申请视频上传返回的凭据
   * @return 视频临时链接
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default VideoPlayInfoResponse getVideoPlayInfo(String videoUploadKey) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供图片 V2 或视频分块上传");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_getapidomainip.html">查询微信 API 服务器 IP</a>。
   *
   * @return api.weixin.qq.com 的 IP 地址或网段列表
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 当前服务实现未提供此能力
   */
  default ApiDomainIpResponse getApiDomainIp() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供查询微信 API 服务器 IP");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_clearapiquota.html">重置指定接口调用次数</a>。成功重置会消耗本账号当月的一次清零机会。
   *
   * @param cgiPath 以斜杠开头、不含域名的接口路径，例如 {@code /channels/ec/basics/info/get}
   * @return 微信返回的操作结果
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 当前服务实现未提供此能力
   */
  default WxStoreBaseResponse clearApiQuota(String cgiPath) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供重置指定接口调用次数");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_getapiquota.html">查询 API 调用额度</a>.
   *
   * @param cgiPath 以斜杠开头、不含域名和查询串的接口路径，例如 {@code /channels/ec/basics/info/get}
   * @return 每日调用额度与频率限制信息
   * @throws IllegalArgumentException cgiPath 为空、不以斜杠开头或包含协议/查询串时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default ApiQuotaResponse getApiQuota(String cgiPath) throws WxErrorException {
    throw new UnsupportedOperationException("getApiQuota is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_getridinfo.html">查询 rid 信息</a>.
   *
   * @param rid 调用接口报错返回的 rid（仅支持最近 7 天内的 rid）
   * @return 该 rid 对应的请求详情
   * @throws IllegalArgumentException rid 为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default RidInfoResponse getRidInfo(String rid) throws WxErrorException {
    throw new UnsupportedOperationException("getRidInfo is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_clearquota.html">重置 API 调用次数</a>（使用当前配置的 AppID）.
   *
   * @return 操作结果
   * @throws IllegalArgumentException 当前配置未设置 AppID 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxStoreBaseResponse clearQuota() throws WxErrorException {
    throw new UnsupportedOperationException("clearQuota is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_clearquota.html">重置 API 调用次数</a>.
   *
   * @param appid 要被清空的账号 AppID
   * @return 操作结果
   * @throws IllegalArgumentException appid 为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxStoreBaseResponse clearQuota(String appid) throws WxErrorException {
    throw new UnsupportedOperationException("clearQuota is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_clearquotabyappsecret.html">使用 AppSecret 重置 API 调用次数</a>（使用当前配置的 AppID 与 Secret）.
   *
   * @return 操作结果
   * @throws IllegalArgumentException 当前配置未设置 AppID 或 Secret 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxStoreBaseResponse clearQuotaByAppSecret() throws WxErrorException {
    throw new UnsupportedOperationException("clearQuotaByAppSecret is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_clearquotabyappsecret.html">使用 AppSecret 重置 API 调用次数</a>（无需 access_token）.
   *
   * @param appid     要被清空的账号 AppID
   * @param appsecret 账号唯一凭证密钥 AppSecret
   * @return 操作结果
   * @throws IllegalArgumentException appid 或 appsecret 为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxStoreBaseResponse clearQuotaByAppSecret(String appid, String appsecret) throws WxErrorException {
    throw new UnsupportedOperationException("clearQuotaByAppSecret is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_callbackcheck.html">网络通信检测</a>.
   *
   * @param param 检测参数（action 与 checkOperator）
   * @return DNS 解析与 PING 检测结果
   * @throws IllegalArgumentException param 为空、action 非 dns/ping/all 或 checkOperator 非 CHINANET/UNICOM/CAP/DEFAULT 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default CallbackCheckResponse checkCallback(CallbackCheckParam param) throws WxErrorException {
    throw new UnsupportedOperationException("checkCallback is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_callbackcheck.html">网络通信检测</a>.
   *
   * @param action        检测动作：dns / ping / all
   * @param checkOperator 检测运营商：CHINANET / UNICOM / CAP / DEFAULT
   * @return DNS 解析与 PING 检测结果
   * @throws IllegalArgumentException action 或 checkOperator 不合法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default CallbackCheckResponse checkCallback(String action, String checkOperator) throws WxErrorException {
    CallbackCheckParam param = new CallbackCheckParam();
    param.setAction(action);
    param.setCheckOperator(checkOperator);
    return checkCallback(param);
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_getcallbackip.html">获取微信推送服务器 IP</a>.
   *
   * @return 微信推送服务器 IP 列表响应
   * @throws WxErrorException 微信接口调用失败
   */
  default ApiDomainIpResponse getCallbackIp() throws WxErrorException {
    throw new UnsupportedOperationException("getCallbackIp is not implemented");
  }

  /**
   * 获取关联账号企微 id.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/wecom/api_shop_get_wecom_openid.html">获取关联账号企微id</a>
   * </p>
   *
   * @param param 查询参数（含 corpId 与可选 userId）
   * @return 企微关联 id 响应
   * @throws IllegalArgumentException param为空或corpId为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WecomIdResponse getWecomId(WecomIdParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getWecomId is not implemented");
  }

  /**
   * 获取关联账号企微 id.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/wecom/api_shop_get_wecom_openid.html">获取关联账号企微id</a>
   * </p>
   *
   * @param corpId 企微企业 corpid（必填）
   * @param userId 企微成员 userid（选填）
   * @return 企微关联 id 响应
   * @throws IllegalArgumentException corpId为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WecomIdResponse getWecomId(String corpId, String userId) throws WxErrorException {
    WecomIdParam param = new WecomIdParam();
    param.setCorpId(corpId);
    param.setUserId(userId);
    return getWecomId(param);
  }

  /**
   * 获取连接小程序文件下载链接.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_getdownloadurl.html">获取文件下载链接</a>
   * </p>
   *
   * @param param 查询参数（含 openid 与 orderId）
   * @return 文件下载链接及过期时间
   * @throws IllegalArgumentException param、openid或orderId为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default OpenDownloadUrlResponse getOpenDownloadUrl(OpenDownloadUrlParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getOpenDownloadUrl is not implemented");
  }

  /**
   * 获取连接小程序文件下载链接.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_getdownloadurl.html">获取文件下载链接</a>
   * </p>
   *
   * @param openid  下单用户 openid（必填）
   * @param orderId 用户下单的订单号（必填）
   * @return 文件下载链接及过期时间
   * @throws IllegalArgumentException openid或orderId为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default OpenDownloadUrlResponse getOpenDownloadUrl(String openid, String orderId) throws WxErrorException {
    OpenDownloadUrlParam param = new OpenDownloadUrlParam();
    param.setOpenid(openid);
    param.setOrderId(orderId);
    return getOpenDownloadUrl(param);
  }

  /**
   * 连接小程序上传资料（方式 0：本地文件二进制上传，最大支持 50MB）.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_uploadec.html">上传资料</a>
   * </p>
   *
   * @param openid 上传资料的用户 openid（必填）
   * @param file   待上传的本地文件（必填，不可为空且不超过 50MB）
   * @return 上传结果（含 media_id）
   * @throws IllegalArgumentException openid为空、文件不存在/为空或超过50MB时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default OpenUploadResponse uploadOpenFile(String openid, File file) throws WxErrorException {
    throw new UnsupportedOperationException("uploadOpenFile is not implemented");
  }

  /**
   * 连接小程序上传资料（方式 0：字节数组二进制上传，最大支持 50MB）.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_uploadec.html">上传资料</a>
   * </p>
   *
   * @param openid    上传资料的用户 openid（必填）
   * @param fileName  文件名（必填）
   * @param fileBytes 文件字节内容（必填，不可为空且不超过 50MB）
   * @return 上传结果（含 media_id）
   * @throws IllegalArgumentException openid/fileName为空或fileBytes为空/超过50MB时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default OpenUploadResponse uploadOpenFile(String openid, String fileName, byte[] fileBytes)
    throws WxErrorException {
    throw new UnsupportedOperationException("uploadOpenFile is not implemented");
  }

  /**
   * 连接小程序上传资料（方式 1：文件 URL 上传）.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_uploadec.html">上传资料</a>
   * </p>
   *
   * @param openid  上传资料的用户 openid（必填）
   * @param fileUrl 上传文件的 URL（必填）
   * @return 上传结果（含 media_id）
   * @throws IllegalArgumentException openid或fileUrl为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default OpenUploadResponse uploadOpenFileByUrl(String openid, String fileUrl) throws WxErrorException {
    throw new UnsupportedOperationException("uploadOpenFileByUrl is not implemented");
  }
}
