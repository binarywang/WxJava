package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.novel.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.List;

/** 小程序小说作品、章节、授权与阅读运营接口。 */
public interface WxMaNovelService {

  /**
   * 创建作品。
   *
   * @param request 作品资料及可选推荐信息
   * @return 包含分配的作品 ID
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_createbook.html">微信官方文档</a>
   */
  WxMaNovelCreateBookResponse createBook(WxMaNovelCreateBookRequest request) throws WxErrorException;

  /**
   * 编辑作品。审核中的作品不可修改。
   *
   * @param request 作品 ID 和待修改的信息
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_updatebook.html">微信官方文档</a>
   */
  WxMaBaseResponse updateBook(WxMaNovelUpdateBookRequest request) throws WxErrorException;

  /**
   * 删除作品及其所有授权关系。审核中的作品不可删除。
   *
   * @param bookId 作品 ID
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_deletebook.html">微信官方文档</a>
   */
  WxMaBaseResponse deleteBook(String bookId) throws WxErrorException;

  /**
   * 分页查询当前小程序的作品。
   *
   * @param request 分页参数和数据版本选择
   * @return 作品列表、总数和可选游标
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_listbook.html">微信官方文档</a>
   */
  WxMaNovelListBookResponse listBook(WxMaNovelListBookRequest request) throws WxErrorException;

  /**
   * 按作品 ID 或提供方主键获取作品资料。
   *
   * @param request 作品标识和数据版本选择
   * @return 作品资料
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_getbook.html">微信官方文档</a>
   */
  WxMaNovelGetBookResponse getBook(WxMaNovelGetBookRequest request) throws WxErrorException;

  /**
   * 提交作品审核。作品至少有一章，设置分卷时须覆盖全部章节。
   *
   * @param bookId 作品 ID
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_auditbook.html">微信官方文档</a>
   */
  WxMaBaseResponse auditBook(String bookId) throws WxErrorException;

  /**
   * 上传一个章节。同一作品须串行上传。
   *
   * @param request 作品 ID 和章节内容
   * @return 新章节 ID
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_createchapter.html">微信官方文档</a>
   */
  WxMaNovelCreateChapterResponse createChapter(WxMaNovelCreateChapterRequest request) throws WxErrorException;

  /**
   * 批量上传章节。同一作品须串行上传，每批最多 10 章。
   *
   * @param request 作品 ID 和章节列表
   * @return 章节 ID 和冲突的提供方章节主键
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_batchcreatechapter.html">微信官方文档</a>
   */
  WxMaNovelBatchCreateChapterResponse batchCreateChapter(WxMaNovelBatchCreateChapterRequest request) throws WxErrorException;

  /**
   * 删除指定章节。按卷管理的作品需同步更新卷边界。
   *
   * @param request 作品及章节 ID
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_deletechapter.html">微信官方文档</a>
   */
  WxMaBaseResponse deleteChapter(WxMaNovelDeleteChapterRequest request) throws WxErrorException;

  /**
   * 替换章节内容。成功后原章节 ID 失效，新章节继承原提供方主键。
   *
   * @param request 作品及章节 ID、新标题和正文
   * @return 替换后新章节 ID
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_replacechapter.html">微信官方文档</a>
   */
  WxMaNovelReplaceChapterResponse replaceChapter(WxMaNovelReplaceChapterRequest request) throws WxErrorException;

  /**
   * 分页查询作品章节。
   *
   * @param request 作品 ID、编辑或发布版本、分卷和分页参数
   * @return 章节列表与总数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_listchapter.html">微信官方文档</a>
   */
  WxMaNovelListChapterResponse listChapter(WxMaNovelListChapterRequest request) throws WxErrorException;

  /**
   * 获取章节的详细资料。
   *
   * @param request 作品及章节 ID 和编辑或发布版本
   * @return 章节资料与正文
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_getchapter.html">微信官方文档</a>
   */
  WxMaNovelGetChapterResponse getChapter(WxMaNovelGetChapterRequest request) throws WxErrorException;

  /**
   * 调整章节顺序，仅在作品采用追加排序时生效。
   *
   * @param request 目标章节及交换或插入操作
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_reorderchapter.html">微信官方文档</a>
   */
  WxMaBaseResponse reorderChapter(WxMaNovelReorderChapterRequest request) throws WxErrorException;

  /**
   * 批量调整章节 seq，仅在作品采用 seq 递增排序时生效。
   *
   * @param request 作品 ID 和章节相对顺序列表
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_updatechapterseq.html">微信官方文档</a>
   */
  WxMaBaseResponse updateChapterSeq(WxMaNovelUpdateChapterSeqRequest request) throws WxErrorException;

  /**
   * 批量为指定账号授予小说权限。
   *
   * @param books 授出作品、被授权账号和到期时间
   * @return 每条授权关系的处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/auth/api_addbookauth.html">微信官方文档</a>
   */
  WxMaNovelBookAuthBatchResponse addBookAuth(List<WxMaNovelBookGrant> books) throws WxErrorException;

  /**
   * 按偏移分页查询授出或收到的作品授权。
   *
   * @param request 授权方向、作品筛选及分页参数
   * @return 作品授权记录与可选总数
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/auth/api_querybookauth.html">微信官方文档</a>
   */
  WxMaNovelQueryBookAuthResponse queryBookAuth(WxMaNovelQueryBookAuthRequest request) throws WxErrorException;

  /**
   * 删除指定账号的单部作品授权。
   *
   * @param request 作品和被授权账号
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/auth/api_delbookauth.html">微信官方文档</a>
   */
  WxMaBaseResponse deleteBookAuth(WxMaNovelDeleteBookAuthRequest request) throws WxErrorException;

  /**
   * 批量为其他账号开通小说权限。
   *
   * @param infos 被授权账号和到期时间，每次最多 20 条
   * @return 每条授权关系的处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/auth/api_addbookauthbyappid.html">微信官方文档</a>
   */
  WxMaNovelBookAuthBatchResponse addBookAuthByAppid(List<WxMaNovelAccountGrant> infos) throws WxErrorException;

  /**
   * 按游标查询账号授权或筛选作品授权。
   *
   * @param request 授权方向、筛选条件及分页参数
   * @return 账号或作品授权列表及下一页游标
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/auth/api_querybookauthv2.html">微信官方文档</a>
   */
  WxMaNovelQueryBookAuthV2Response queryBookAuthV2(WxMaNovelQueryBookAuthV2Request request) throws WxErrorException;

  /**
   * 删除对指定账号的授权。
   *
   * @param granteeAppid 被授权账号 AppID
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/auth/api_delbookauthbyappid.html">微信官方文档</a>
   */
  WxMaBaseResponse deleteBookAuthByAppid(String granteeAppid) throws WxErrorException;

  /**
   * 修改作品及章节预览设置。
   *
   * @param setting 默认预览字数与可选的分章节设置
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/preview/api_setpreviewsetting.html">微信官方文档</a>
   */
  WxMaBaseResponse setPreviewSetting(WxMaNovelPreviewSetting setting) throws WxErrorException;

  /**
   * 查询作品的预览设置。
   *
   * @param bookId 作品 ID
   * @return 预览配置
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/preview/api_getpreviewsetting.html">微信官方文档</a>
   */
  WxMaNovelPreviewSettingResponse getPreviewSetting(String bookId) throws WxErrorException;

  /**
   * 覆盖指定类型的读后推荐小说。
   *
   * @param request 目标平台和完整推荐作品列表
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/other/api_novelreadersetrecmdnovel.html">微信官方文档</a>
   */
  WxMaBaseResponse setRecommendedNovel(WxMaNovelRecommendedNovelRequest request) throws WxErrorException;
}
