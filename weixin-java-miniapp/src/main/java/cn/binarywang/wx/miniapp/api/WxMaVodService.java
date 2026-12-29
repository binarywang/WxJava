package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.io.File;
import java.util.List;

/**
 * 小程序短剧管理服务接口。
 * 提供短剧视频上传、管理、审核、播放等相关功能。
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/framework/open-ability/vod.html
 *
 */
public interface WxMaVodService {

  /**
   * 获取媒体列表。
   * 分页获取已上传的媒体文件列表。
   *
   * @param request          获取媒体列表请求对象
   * @return                 媒体信息列表
   * @throws WxErrorException 获取失败时抛出
   */
  List<WxMaVodMediaInfo> listMedia(WxMaVodListMediaRequest request) throws WxErrorException;

  /**
   * 获取剧集列表。
   * 分页获取已创建的剧集列表。
   *
   * @param request          获取剧集列表请求对象
   * @return                 剧集信息列表
   * @throws WxErrorException 获取失败时抛出
   */
  List<WxMaVodDramaInfo> listDrama(WxMaVodListDramaRequest request) throws WxErrorException;

  /**
   * 获取媒体播放链接。
   * 获取指定媒体文件的播放地址和相关信息。
   *
   * @param request          获取媒体播放链接请求对象
   * @return                 媒体播放信息对象
   * @throws WxErrorException 获取失败时抛出
   */
  WxMaVodMediaPlaybackInfo getMediaLink(WxMaVodGetMediaLinkRequest request) throws WxErrorException;

  /**
   * 获取媒体详情。
   * 获取指定媒体文件的详细信息。
   *
   * @param request          获取媒体详情请求对象
   * @return                 媒体信息对象
   * @throws WxErrorException 获取失败时抛出
   */
  WxMaVodMediaInfo getMedia(WxMaVodGetMediaRequest request) throws WxErrorException;

  /**
   * 删除媒体文件。
   * 删除指定的媒体文件，删除后无法恢复。
   *
   * @param request          删除媒体请求对象
   * @return                 删除是否成功
   * @throws WxErrorException 删除失败时抛出
   */
  boolean deleteMedia(WxMaVodDeleteMediaRequest request) throws WxErrorException;

  /**
   * 获取剧集详情。
   * 获取指定剧集的详细信息。
   *
   * @param request          获取剧集详情请求对象
   * @return                 剧集信息对象
   * @throws WxErrorException 获取失败时抛出
   */
  WxMaVodDramaInfo getDrama(WxMaVodGetDramaRequest request) throws WxErrorException;

  /**
   * 审核剧集。
   * 提交剧集进行内容审核。
   *
   * @param request          审核剧集请求对象
   * @return                 审核任务ID
   * @throws WxErrorException 审核提交失败时抛出
   */
  Integer auditDrama(WxMaVodAuditDramaRequest request) throws WxErrorException;

  /**
   * 获取CDN用量数据。
   * 查询指定时间段内的CDN流量使用情况。
   *
   * @param request          获取CDN用量请求对象
   * @return                 CDN用量数据响应对象
   * @throws WxErrorException 获取失败时抛出
   */
  WxMaVodGetCdnUsageResponse getCdnUsageData(WxMaVodGetCdnUsageRequest request) throws WxErrorException;

  /**
   * 获取CDN日志。
   * 获取指定时间段内的CDN访问日志。
   *
   * @param request          获取CDN日志请求对象
   * @return                 CDN日志响应对象
   * @throws WxErrorException 获取失败时抛出
   */
  WxMaVodGetCdnLogResponse getCdnLogs(WxMaVodGetCdnLogRequest request) throws WxErrorException;

  /**
   * 拉取上传。
   * 通过URL拉取视频文件到平台进行上传。
   *
   * @param request          拉取上传请求对象
   * @return                 拉取上传响应对象
   * @throws WxErrorException 拉取失败时抛出
   */
  WxMaVodPullUploadResponse pullUpload(WxMaVodPullUploadRequest request) throws WxErrorException;

  /**
   * 获取任务状态。
   * 查询异步任务的执行状态和结果。
   *
   * @param request          获取任务状态请求对象
   * @return                 任务状态响应对象
   * @throws WxErrorException 获取失败时抛出
   */
  WxMaVodGetTaskResponse getTask(WxMaVodGetTaskRequest request) throws WxErrorException;

  /**
   * 单文件上传（简化版）。
   * 直接上传单个视频文件到平台。
   *
   * @param file             要上传的文件
   * @param mediaName        媒体文件名称
   * @param mediaType        媒体文件类型
   * @return                 单文件上传结果
   * @throws WxErrorException 上传失败时抛出
   */
  WxMaVodSingleFileUploadResult uploadSingleFile(File file, String mediaName, String mediaType) throws WxErrorException;

  /**
   * 单文件上传（完整版）。
   * 上传视频文件和封面图片到平台。
   *
   * @param file             要上传的视频文件
   * @param mediaName        媒体文件名称
   * @param mediaType        媒体文件类型
   * @param coverType        封面图片类型
   * @param coverData        封面图片文件
   * @param sourceContext    来源上下文信息
   * @return                 单文件上传结果
   * @throws WxErrorException 上传失败时抛出
   */
  WxMaVodSingleFileUploadResult uploadSingleFile(File file, String mediaName, String mediaType, String coverType, File coverData, String sourceContext) throws WxErrorException;

  /**
   * 申请上传。
   * 申请分片上传的上传凭证和上传地址。
   *
   * @param request          申请上传请求对象
   * @return                 申请上传响应对象
   * @throws WxErrorException 申请失败时抛出
   */
  WxMaVodApplyUploadResponse applyUpload(WxMaVodApplyUploadRequest request) throws WxErrorException;

  /**
   * 确认上传。
   * 确认分片上传完成，合并所有分片文件。
   *
   * @param request          确认上传请求对象
   * @return                 确认上传响应对象
   * @throws WxErrorException 确认失败时抛出
   */
  WxMaVodCommitUploadResponse commitUpload(WxMaVodCommitUploadRequest request) throws WxErrorException;

  /**
   * 上传分片。
   * 上传文件的一个分片。
   *
   * @param file             分片文件
   * @param uploadId         上传ID
   * @param partNumber       分片编号
   * @param resourceType     资源类型
   * @return                 分片上传结果
   * @throws WxErrorException 上传失败时抛出
   */
  WxMaVodUploadPartResult uploadPart(File file, String uploadId, Integer partNumber, Integer resourceType) throws WxErrorException;

  /**
   * 提交剧集替换审核。剧目须已通过审核，替换审核通过后应在 7 天内正式替换。
   *
   * @param request 剧目 ID 和待替换的剧集列表
   * @return 受理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/auditdrama/api_submitreplacemedias.html">微信官方文档</a>
   */
  default WxMaBaseResponse submitReplaceMedias(WxMaVodSubmitReplaceMediasRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 submitReplaceMedias");
  }

  /**
   * 替换已通过审核的剧集。成功后可用新媒体 ID 获取播放链接。
   *
   * @param request 剧目 ID 和新旧剧集媒体 ID
   * @return 替换结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/auditdrama/api_replacedramamedia.html">微信官方文档</a>
   */
  default WxMaBaseResponse replaceDramaMedia(WxMaVodReplaceDramaMediaRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 replaceDramaMedia");
  }

  /**
   * 提交剧目基本信息修改审核。微信审核通过后修改生效。
   *
   * @param request 剧目 ID 和待修改的基本资料
   * @return 受理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/auditdrama/api_submitmodifydramabasicinforeq.html">微信官方文档</a>
   */
  default WxMaBaseResponse submitModifyDramaBasicInfo(WxMaVodSubmitModifyDramaBasicInfoRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 submitModifyDramaBasicInfo");
  }

  /**
   * 查询指定剧目和审核类型的最新审核记录。
   *
   * @param request 剧目 ID 和审核类型
   * @return 最新审核记录
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/auditdrama/api_getdramalatestauditinfo.html">微信官方文档</a>
   */
  default WxMaVodGetDramaLatestAuditInfoResponse getDramaLatestAuditInfo(WxMaVodGetDramaLatestAuditInfoRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getDramaLatestAuditInfo");
  }

  /**
   * 分页查询短剧流量包的使用明细。
   *
   * @param request 筛选条件和分页参数
   * @return 流量包总数及使用明细
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/usagedata/api_listpackages.html">微信官方文档</a>
   */
  default WxMaVodListPackagesResponse listPackages(WxMaVodListPackagesRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 listPackages");
  }

  /**
   * 查询当前小程序获授权的剧目，包含剧目授权和账号授权带来的播放权限。
   *
   * @param request 授权方筛选和分页参数
   * @return 被授权的剧目及分页总数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizedrama/api_getauthorizedobjects.html">微信官方文档</a>
   */
  default WxMaVodAuthorizationObjectsResponse getAuthorizedObjects(WxMaVodGetAuthorizedObjectsRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getAuthorizedObjects");
  }

  /**
   * 批量授予剧目的播放权限（官方正文顶部误标 GET，实为带 JSON Body 的 POST 接口，详见错误码 43002/44002）。
   *
   * @param request 剧目 ID 列表、被授权方 AppID 和可选到期时间戳
   * @return 各剧目的授权结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizedrama/api_authorizedrama.html">微信官方文档</a>
   */
  default WxMaVodDramaAuthorizationResultResponse authorizeDrama(WxMaVodAuthorizeDramaRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 authorizeDrama");
  }

  /**
   * 批量解除剧目的播放授权。
   *
   * @param request 剧目 ID 列表和被授权方 AppID
   * @return 各剧目的解除结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizedrama/api_deauthorizedrama.html">微信官方文档</a>
   */
  default WxMaVodDramaAuthorizationResultResponse deauthorizeDrama(WxMaVodDeauthorizeDramaRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 deauthorizeDrama");
  }

  /**
   * 查询当前小程序授予的剧目播放权限。
   *
   * @param request 剧目、被授权方筛选及分页参数
   * @return 剧目播放授权记录和分页总数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizedrama/api_getauthorizeobjects.html">微信官方文档</a>
   */
  default WxMaVodAuthorizationObjectsResponse getAuthorizeObjects(WxMaVodGetAuthorizeObjectsRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getAuthorizeObjects");
  }

  /**
   * 为指定小程序开通短剧账号授权。
   *
   * @param request 被授权方 AppID 和可选到期时间
   * @return 授权结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizeapp/api_authorizeapp.html">微信官方文档</a>
   */
  default WxMaBaseResponse authorizeApp(WxMaVodAuthorizeAppRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 authorizeApp");
  }

  /**
   * 解除指定小程序的短剧账号授权。
   *
   * @param request 被授权方 AppID
   * @return 解除结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizeapp/api_deauthorizeapp.html">微信官方文档</a>
   */
  default WxMaBaseResponse deauthorizeApp(WxMaVodDeauthorizeAppRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 deauthorizeApp");
  }

  /**
   * 查询当前小程序授予其他小程序的短剧账号授权。
   *
   * @return 账号授权记录
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizeapp/api_getauthorizeapps.html">微信官方文档</a>
   */
  default WxMaVodAuthorizationObjectsResponse getAuthorizeApps() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getAuthorizeApps");
  }

  /**
   * 向指定主体或小程序授予剧目版权。
   *
   * @param request 被授权对象、剧目列表和可选到期时间
   * @return 各剧目的授权结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizecopyright/api_authorizecopyright.html">微信官方文档</a>
   */
  default WxMaVodDramaAuthorizationResultResponse authorizeCopyright(WxMaVodAuthorizeCopyrightRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 authorizeCopyright");
  }

  /**
   * 解除指定主体或小程序的剧目版权授权。
   *
   * @param request 被授权对象和剧目列表
   * @return 各剧目的解除结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizecopyright/api_deauthorizecopyright.html">微信官方文档</a>
   */
  default WxMaVodDramaAuthorizationResultResponse deauthorizeCopyright(WxMaVodDeauthorizeCopyrightRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 deauthorizeCopyright");
  }

  /**
   * 查询当前小程序授出的剧目版权授权。
   *
   * @param request 授权对象、剧目筛选和分页参数
   * @return 版权授权记录和总数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizecopyright/api_getcopyrightauthorizationlist.html">微信官方文档</a>
   */
  default WxMaVodCopyrightAuthorizationListResponse getCopyrightAuthorizationList(WxMaVodGetCopyrightAuthorizationListRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getCopyrightAuthorizationList");
  }

  /**
   * 查询当前小程序收到的剧目版权授权。
   *
   * @param request 授权方筛选和分页参数
   * @return 被授权记录和总数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizecopyright/api_getcopyrightauthorizedlist.html">微信官方文档</a>
   */
  default WxMaVodCopyrightAuthorizationListResponse getCopyrightAuthorizedList(WxMaVodGetCopyrightAuthorizedListRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getCopyrightAuthorizedList");
  }

  /**
   * 控制播放器原始视频播放或推荐位。
   *
   * @param entryType 2002 为原始视频，1 为剧结束，2 为选集推荐，3 为剧集简介页推荐
   * @param enabled 是否开启
   * @return 平台操作结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_setplayerdramarecmdswitch.html">微信官方文档</a>
   */
  default WxMaBaseResponse setPlayerDramaRecommendationSwitch(int entryType, boolean enabled) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 setPlayerDramaRecommendationSwitch");
  }

  /**
   * 覆盖刷剧组件的剧目列表。
   *
   * @param dramas 完整列表，最多 1000 部。传空列表可清空设置
   * @return 平台操作结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_developersetflushdrama.html">微信官方文档</a>
   */
  default WxMaBaseResponse setFlushDrama(List<WxMaDramaNamedItem> dramas) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 setFlushDrama");
  }

  /**
   * 覆盖指定位置的推荐剧目列表。
   *
   * @param request 推荐位置、作用剧目和完整推荐列表
   * @return 平台操作结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_developersetrecmddrama.html">微信官方文档</a>
   */
  default WxMaBaseResponse setRecommendedDrama(WxMaDramaRecommendRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 setRecommendedDrama");
  }

  /**
   * 为指定短剧设置上架时间。
   *
   * @param dramas 已获授权的短剧及各自的上架时间
   * @return 平台操作结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_developerpublishdrama.html">微信官方文档</a>
   */
  default WxMaBaseResponse publishDrama(List<WxMaDramaPublishItem> dramas) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 publishDrama");
  }

  /**
   * 查询已上架的短剧。
   *
   * @return 已上架短剧与秒级上架时间
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_developergetpublisheddrama.html">微信官方文档</a>
   */
  default WxMaDramaPublishedListResponse getPublishedDrama() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getPublishedDrama");
  }

  /**
   * 设置小程序下各剧目的变现模式和会员功能。
   *
   * @param dramas 短剧及变现配置
   * @return 平台操作结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_developersetiaadrama.html">微信官方文档</a>
   */
  default WxMaBaseResponse setDramaMonetization(List<WxMaDramaMonetizationItem> dramas) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 setDramaMonetization");
  }

  /**
   * 查询剧目变现模式和会员功能。
   *
   * @param dramas 待查询短剧
   * @return 短剧变现配置列表
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_developergetiaadrama.html">微信官方文档</a>
   */
  default WxMaDramaMonetizationListResponse getDramaMonetization(List<WxMaDramaIdentity> dramas) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getDramaMonetization");
  }

  /**
   * 批量处理短剧合作推广计划。由短剧提审方调用，加入计划每批最多 100 部。
   *
   * @param actionType 操作类型，1 为加入，2 为查询，3 为退出
   * @param dramas 待处理短剧
   * @return 操作结果，查询时另含各剧目的状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_batchprocessdramapromotion.html">微信官方文档</a>
   */
  default WxMaDramaPromotionResponse batchProcessDramaPromotion(int actionType, List<WxMaDramaIdentity> dramas) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 batchProcessDramaPromotion");
  }

  /**
   * 批量获取短剧合作推广活动。
   *
   * @param eventIds 筛选活动 ID，最多 50 个。省略或传空集合可查全部
   * @return 活动 ID、名称、链接和对应剧目
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/dramaOthersAPI/api_getfinderevent.html">微信官方文档</a>
   */
  default WxMaDramaFinderEventResponse getFinderEvent(List<String> eventIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getFinderEvent");
  }
}
