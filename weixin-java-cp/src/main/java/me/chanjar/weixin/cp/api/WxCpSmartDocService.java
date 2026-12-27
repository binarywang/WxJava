package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.smartdoc.*;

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
}
