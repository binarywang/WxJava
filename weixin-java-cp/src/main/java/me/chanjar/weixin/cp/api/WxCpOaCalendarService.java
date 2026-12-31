package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.oa.calendar.WxCpOaCalendar;

import java.util.List;

/**
 * 企业微信日历接口.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2020-09-20
 */
public interface WxCpOaCalendarService {
  /**
   * 创建日历.
   * <pre>
   * 该接口用于通过应用在企业内创建一个日历。
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/calendar/add?access_token=ACCESS_TOKEN
   *
   * 文档地址：https://developer.work.weixin.qq.com/document/path/93647
   * </pre>
   *
   * @param calendar 日历对象
   * @return 日历ID string
   * @throws WxErrorException .
   */
  String add(WxCpOaCalendar calendar) throws WxErrorException;

  /**
   * 创建日历（支持传入 agentid，仅旧的第三方多应用套件需要）.
   * <p>官方文档：<a href="https://developer.work.weixin.qq.com/document/path/93647">创建日历</a></p>
   *
   * @param calendar 日历对象
   * @param agentId  授权方安装的应用agentid，可空
   * @return 接口响应字符串（含 cal_id）
   * @throws WxErrorException 企业微信接口调用失败
   */
  default String add(WxCpOaCalendar calendar, Integer agentId) throws WxErrorException {
    return add(calendar);
  }

  /**
   * 更新日历.
   * <pre>
   * 该接口用于修改指定日历的信息。
   * 注意，更新操作是覆盖式，而不是增量式
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/calendar/update?access_token=ACCESS_TOKEN
   *
   * 文档地址：https://developer.work.weixin.qq.com/document/path/97716
   * </pre>
   *
   * @param calendar 日历对象
   * @throws WxErrorException .
   */
  void update(WxCpOaCalendar calendar) throws WxErrorException;

  /**
   * 更新日历（支持指定是否跳过公开范围更新）.
   * <p>官方文档：<a href="https://developer.work.weixin.qq.com/document/path/97716">更新日历</a></p>
   *
   * @param calendar        日历对象
   * @param skipPublicRange 是否不更新可订阅范围：0-否；1-是，可空
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void update(WxCpOaCalendar calendar, Integer skipPublicRange) throws WxErrorException {
    update(calendar);
  }

  /**
   * 获取日历.
   * <pre>
   * 该接口用于获取应用在企业内创建的日历信息。
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/calendar/get?access_token=ACCESS_TOKEN
   *
   * 文档地址：https://developer.work.weixin.qq.com/document/path/97717
   * </pre>
   *
   * @param calIds 日历id列表（一次最多1000条）
   * @return 日历对象列表 list
   * @throws WxErrorException .
   */
  List<WxCpOaCalendar> get(List<String> calIds) throws WxErrorException;

  /**
   * 删除日历.
   * <pre>
   * 该接口用于删除指定日历。
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/calendar/del?access_token=ACCESS_TOKEN
   *
   * 文档地址：https://developer.work.weixin.qq.com/document/path/97718
   * </pre>
   *
   * @param calId 日历id
   * @throws WxErrorException .
   */
  void delete(String calId) throws WxErrorException;
}
