package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportDetail;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportPage;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatistics;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatus;

/**
 * 巡查上报和居民上报查询。仅支持在相应上报应用中配置了调用权限的自建应用。
 * 工单可能含有联系方式、地址和媒体信息，请勿记录原始报文。
 */
public interface WxCpGridReportService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93531">查询巡查上报网格及负责人</a>
   * （代开发文档：<a href="https://developer.work.weixin.qq.com/document/path/97146">97146</a>，GET）.
   *
   * @return 网格列表和各网格管理员的 userid
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpGridReportGrids listPatrolGrids() throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93532">查询巡查上报单位统计</a>。
   *
   * @param gridId 网格 ID，留空查询全单位
   * @return 单位或网格上报概况
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpGridReportStatus getPatrolCorpStatus(String gridId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93533">查询巡查上报成员统计</a>。
   *
   * @param userId 成员 userid，必填
   * @return 成员上报概况
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 必填标识为空
   */
  WxCpGridReportStatus getPatrolUserStatus(String userId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93534">查询巡查上报事件分类统计</a>。
   *
   * @param categoryId 留空查询所有一级分类，传一级分类 ID 则查询该分类下的二级分类
   * @return 分类上报与办结统计
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpGridReportStatistics getPatrolCategoryStatistics(String categoryId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93536">查询巡查上报事件列表</a>。
   *
   * @param beginCreateTime 筛选之后创建的工单，时间戳，可选
   * @param beginModifyTime 筛选之后修改的工单，时间戳，可选
   * @param cursor 上一页返回的游标，首次请求或变更查询条件时留空
   * @param limit 每页条数，不填默认 20，最多 50
   * @return 工单和下一页游标，游标为空表示最后一页
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 每页条数越界
   */
  WxCpGridReportPage listPatrolOrders(
    Long beginCreateTime, Long beginModifyTime, String cursor, Integer limit) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93535">查询巡查上报事件详情</a>。
   *
   * @param orderId 工单 ID，必填
   * @return 工单内容、当前处理人及历史流程
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 必填标识为空
   */
  WxCpGridReportDetail getPatrolOrder(String orderId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93514">查询居民上报网格及负责人</a>
   * （代开发文档：<a href="https://developer.work.weixin.qq.com/document/path/97153">97153</a>，GET）.
   *
   * @return 网格列表和各网格管理员的 userid
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpGridReportGrids listResidentGrids() throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93515">查询居民上报单位统计</a>。
   *
   * @param gridId 网格 ID，留空查询全单位
   * @return 单位或网格上报概况
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpGridReportStatus getResidentCorpStatus(String gridId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93516">查询居民上报成员统计</a>。
   *
   * @param userId 成员 userid，必填
   * @return 成员上报概况
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 必填标识为空
   */
  WxCpGridReportStatus getResidentUserStatus(String userId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93518">查询居民上报事件列表</a>。
   *
   * @param beginCreateTime 筛选之后创建的工单，时间戳，可选
   * @param beginModifyTime 筛选之后修改的工单，时间戳，可选
   * @param cursor 上一页返回的游标，首次请求或变更查询条件时留空
   * @param limit 每页条数，不填默认 20，最多 50
   * @return 工单和下一页游标，游标为空表示最后一页
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 每页条数越界
   */
  WxCpGridReportPage listResidentOrders(
    Long beginCreateTime, Long beginModifyTime, String cursor, Integer limit) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93519">查询居民上报事件详情</a>。
   *
   * @param orderId 工单 ID，必填
   * @return 工单内容、当前处理人及历史流程
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 必填标识为空
   */
  WxCpGridReportDetail getResidentOrder(String orderId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93517">查询居民上报事件分类统计</a>。
   *
   * @param categoryId 为空时获取全部一级分类统计，传一级分类ID查询其二级分类统计
   * @return 居民上报事件分类、累计上报数和累计办结数
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpGridReportStatistics getResidentCategoryStatistics(String categoryId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询居民上报事件分类统计");
  }
}
