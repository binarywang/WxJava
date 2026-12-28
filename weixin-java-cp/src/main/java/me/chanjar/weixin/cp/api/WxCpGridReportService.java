package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatistics;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatus;

/**
 * 巡查上报和居民上报查询。仅支持在相应上报应用中配置了调用权限的自建应用。
 * 工单可能含有联系方式、地址和媒体信息，请勿记录原始报文。
 */
public interface WxCpGridReportService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93531">查询巡查上报网格及负责人</a>。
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
}
