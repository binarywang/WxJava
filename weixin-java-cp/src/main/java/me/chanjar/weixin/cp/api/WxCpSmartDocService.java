package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.smartdoc.*;

import java.util.List;

/** 企业微信智能文档服务。 */
public interface WxCpSmartDocService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101620">添加页面</a>。
   *
   * @param docId 智能文档 ID
   * @param info 新页面信息，不填 pageId
   * @return 添加页面响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocPageResult addPage(String docId, WxCpSmartDocPage info) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101621">更新页面</a>。
   *
   * @param docId 智能文档 ID
   * @param info 必须指定 pageId，未修改字段保持为 null
   * @return 更新页面响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocPageResult updatePage(String docId, WxCpSmartDocPage info) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101622">删除页面</a>。
   *
   * @param docId 智能文档 ID
   * @param pageId 页面 ID
   * @return 删除页面响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpBaseResp deletePage(String docId, String pageId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101619">获取页面结构</a>。
   *
   * @param docId 智能文档 ID
   * @return 获取页面结构响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocHierarchyResult getPageHierarchy(String docId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101623">添加内容块</a>。
   *
   * @param request 指定文档、页面和待添加的块，每个块需指定 type
   * @return 添加内容块响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocBlocksResult addBlocks(WxCpSmartDocBlocksRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101624">更新内容块</a>。
   *
   * @param request 指定文档、页面和待更新的块，每个块需指定 id
   * @return 更新内容块响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocBlocksResult updateBlocks(WxCpSmartDocBlocksRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101625">删除内容块</a>。
   *
   * @param docId 智能文档 ID
   * @param pageId 页面 ID
   * @param ids 待删除的内容块 ID 列表
   * @return 删除内容块响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpBaseResp deleteBlocks(String docId, String pageId, List<String> ids) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101626">获取内容块列表</a>。
   *
   * @param request 查询条件，下一批使用上次返回的 nextStart，每批最多 200 条
   * @return 获取内容块列表响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocBlocksResult getBlockList(WxCpSmartDocBlockListRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101627">提交 Markdown 导出任务</a>。
   *
   * @param docId 智能文档 ID
   * @param pageId 指定页面及其子块，传 null 导出整篇文档
   * @return 提交 Markdown 导出任务响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocExportTaskResult exportTask(String docId, String pageId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101627">查询导出任务进度，完成后返回 Markdown</a>。
   *
   * @param taskId 提交导出任务返回的任务 ID
   * @return 查询导出任务进度，完成后返回 Markdown响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocExportResult getExportResult(String taskId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101628">获取数据源，尚未绑定时会创建数据源</a>。
   *
   * @param docId 智能文档 ID
   * @return 获取数据源，尚未绑定时会创建数据源响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocDataSourceResult getSmartSheetInfo(String docId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101629">添加数据表</a>。
   *
   * @param docId 智能文档 ID
   * @param info 标题及排序位置
   * @return 添加数据表响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocSheetResult addSmartSheet(String docId, WxCpSmartDocSheet info) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101630">删除数据表</a>。
   *
   * @param docId 智能文档 ID
   * @param blockId 数据表的块 ID
   * @return 删除数据表响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpBaseResp deleteSmartSheet(String docId, String blockId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101631">更新数据表</a>。
   *
   * @param docId 智能文档 ID
   * @param info 指定 blockId 和需要变更的字段
   * @return 更新数据表响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocSheetResult updateSmartSheet(String docId, WxCpSmartDocSheet info) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101616">发布智能文档</a>。
   *
   * @param request 发布参数，默认仅企业内可见，指定成员时须提供 authList
   * @return 发布智能文档响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpSmartDocPublishResult publish(WxCpSmartDocPublishRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101617">取消发布智能文档</a>。
   *
   * @param docId 智能文档 ID
   * @return 取消发布智能文档响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpBaseResp cancelPublish(String docId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/101618">修改发布页可查看范围</a>。
   *
   * @param request 指定发布范围，范围为 4 时须提供成员或部门列表
   * @return 修改发布页可查看范围响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxCpBaseResp publishSetting(WxCpSmartDocPublishRequest request) throws WxErrorException;
}
