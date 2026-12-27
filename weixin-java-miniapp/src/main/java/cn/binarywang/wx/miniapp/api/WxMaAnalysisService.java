package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.analysis.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Date;
import java.util.List;

/**
 * 小程序数据分析相关接口。
 * 文档：https://mp.weixin.qq.com/debug/wxadoc/dev/api/analysis.html
 *
 * @author <a href="https://github.com/charmingoh">Charming</a>
 * @since 2018-04-28
 */
public interface WxMaAnalysisService {

  /**
   * 查询概况趋势。
   * 温馨提示：小程序接口目前只能查询一天的数据，即 beginDate 和 endDate 一样
   *
   * @param beginDate        开始日期
   * @param endDate          结束日期，限定查询1天数据，end_date允许设置的最大值为昨日
   * @return                 概况趋势列表
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  List<WxMaSummaryTrend> getDailySummaryTrend(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取日访问趋势。
   * 温馨提示：小程序接口目前只能查询一天的数据，即 beginDate 和 endDate 一样
   *
   * @param beginDate        开始日期
   * @param endDate          结束日期，限定查询1天数据，end_date允许设置的最大值为昨日
   * @return                 日访问趋势列表
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  List<WxMaVisitTrend> getDailyVisitTrend(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取周访问趋势。
   * 限定查询一个自然周的数据，时间必须按照自然周的方式输入： 如：20170306(周一), 20170312(周日)
   *
   * @param beginDate        开始日期，为周一日期
   * @param endDate          结束日期，为周日日期，限定查询一周数据
   * @return                 周访问趋势列表（每项数据都是一个自然周汇总）
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  List<WxMaVisitTrend> getWeeklyVisitTrend(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取月访问趋势。
   * 限定查询一个自然月的数据，时间必须按照自然月的方式输入： 如：20170201(月初), 20170228(月末)
   *
   * @param beginDate        开始日期，为自然月第一天
   * @param endDate          结束日期，为自然月最后一天，限定查询一个月数据
   * @return                 月访问趋势列表（每项数据都是一个自然月汇总）
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  List<WxMaVisitTrend> getMonthlyVisitTrend(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取访问分布。
   * （此接口目前只能查询一天的数据，即 beginDate 和 endDate 一样）
   *
   * @param beginDate        开始日期
   * @param endDate          结束日期，限定查询1天数据，end_date允许设置的最大值为昨日
   * @return                 访问分布对象
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  WxMaVisitDistribution getVisitDistribution(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取日留存数据。
   * （此接口目前只能查询一天的数据，即 beginDate 和 endDate 一样）
   *
   * @param beginDate        开始日期
   * @param endDate          结束日期，限定查询 1 天数据，endDate 允许设置的最大值为昨日
   * @return                 日留存信息对象
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  WxMaRetainInfo getDailyRetainInfo(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取周留存数据。
   * 限定查询一个自然周的数据，时间必须按照自然周的方式输入： 如：20170306(周一), 20170312(周日)
   *
   * @param beginDate        开始日期，为周一日期
   * @param endDate          结束日期，为周日日期，限定查询一周数据
   * @return                 周留存信息对象
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  WxMaRetainInfo getWeeklyRetainInfo(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取月留存数据。
   * 限定查询一个自然月的数据，时间必须按照自然月的方式输入： 如：20170201(月初), 20170228(月末)
   *
   * @param beginDate        开始日期，为自然月第一天
   * @param endDate          结束日期，为自然月最后一天，限定查询一个月数据
   * @return                 月留存信息对象
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  WxMaRetainInfo getMonthlyRetainInfo(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取访问页面数据。
   * 温馨提示：此接口目前只能查询一天的数据，即 beginDate 和 endDate 一样
   *
   * @param beginDate        开始日期
   * @param endDate          结束日期，限定查询1天数据，end_date允许设置的最大值为昨日
   * @return                 访问页面数据列表
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  List<WxMaVisitPage> getVisitPage(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * 获取小程序新增或活跃用户的画像分布数据。
   * 时间范围支持昨天、最近7天、最近30天。
   * 其中，新增用户数为时间范围内首次访问小程序的去重用户数，
   * 活跃用户数为时间范围内访问过小程序的去重用户数。
   * 画像属性包括用户年龄、性别、省份、城市、终端类型、机型。
   *
   * @param beginDate        开始日期
   * @param endDate          结束日期，开始日期与结束日期相差的天数限定为0/6/29，分别表示查询最近1/7/30天数据，end_date允许设置的最大值为昨日
   * @return                 小程序新增或活跃用户的画像分布数据对象
   * @throws WxErrorException 获取失败时抛出，具体错误码请看文档
   */
  WxMaUserPortrait getUserPortrait(Date beginDate, Date endDate) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/data-analysis/others/api_getperformancedata.html">获取小程序性能指标</a>。
   *
   * @param request 模块、时间范围和过滤条件，时间跨度不能超过 30 天
   * @return 按指标及日期分组的性能数据
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaPerformanceDataResult getPerformanceData(WxMaPerformanceDataRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取小程序性能指标");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getscenelist.html">获取访问来源</a>。
   *
   * @return 可用于性能查询的来源名称和值
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaSceneListResult getSceneList() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取访问来源");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getversionlist.html">获取客户端版本</a>。
   *
   * @return 客户端和服务直达的版本列表
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaClientVersionListResult getClientVersionList() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取客户端版本");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getperformance.html">获取小程序耗时数据</a>。
   *
   * @param request 耗时类型、时间范围和过滤条件，访问来源由 getSceneList 获取
   * @return 查询时间段及对比时间段的耗时数据
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaPerformanceResult getPerformance(WxMaPerformanceRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取小程序耗时数据");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getjserrlist.html">查询 JavaScript 错误列表</a>。
   *
   * @param request 查询条件，limit 最大为 30，desc 为 1 降序、2 升序
   * @return 错误摘要、影响人数、次数及总条数
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaJsErrorListResult getJsErrorList(WxMaJsErrorListRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询 JavaScript 错误列表");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getjserrdetail.html">查询 JavaScript 错误详情</a>。
   *
   * @param request 错误列表返回的两项 MD5 和筛选条件，desc 为 0 升序、1 降序
   * @return 错误发生时间、用户、设备、堆栈等详情和总条数
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaJsErrorDetailResult getJsErrorDetail(WxMaJsErrorDetailRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询 JavaScript 错误详情");
  }
}
