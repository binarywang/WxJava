package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.WxCpOaSchedule;

import java.util.List;

/**
 * 企业微信日程接口.
 * <p>官方文档：
 * <a href="https://developer.work.weixin.qq.com/document/path/93648">创建日程</a>、
 * <a href="https://developer.work.weixin.qq.com/document/path/97723">获取日历下的日程列表</a>、
 * <a href="https://developer.work.weixin.qq.com/document/path/97724">获取日程详情</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2020 -12-25
 */
public interface WxCpOaScheduleService {
  /**
   * 创建日程
   * <p>
   * 该接口用于在日历中创建一个日程。
   * <p>
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/add?access_token=ACCESS_TOKEN
   *
   * @param schedule the schedule
   * @param agentId  授权方安装的应用agentid。仅旧的第三方多应用套件需要填此参数
   * @return 日程ID string
   * @throws WxErrorException the wx error exception
   */
  String add(WxCpOaSchedule schedule, Integer agentId) throws WxErrorException;

  /**
   * 更新日程
   * <p>
   * 该接口用于在日历中更新指定的日程。
   * <p>
   * 注意，更新操作是覆盖式，而不是增量式
   * 不可更新组织者和日程所属日历ID
   * <p>
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/update?access_token=ACCESS_TOKEN
   *
   * @param schedule the schedule
   * @throws WxErrorException the wx error exception
   */
  void update(WxCpOaSchedule schedule) throws WxErrorException;

  /**
   * 获取日程详情
   * <p>
   * 该接口用于获取指定的日程详情。
   * <p>
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/get?access_token=ACCESS_TOKEN
   *
   * @param scheduleIds the schedule ids
   * @return the details
   * @throws WxErrorException the wx error exception
   */
  List<WxCpOaSchedule> getDetails(List<String> scheduleIds) throws WxErrorException;

  /**
   * 取消日程
   * 该接口用于取消指定的日程。
   * <p>
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/del?access_token=ACCESS_TOKEN
   *
   * @param scheduleId 日程id
   * @throws WxErrorException the wx error exception
   */
  void delete(String scheduleId) throws WxErrorException;

  /**
   * 获取日历下的日程列表
   * 该接口用于获取指定的日历下的日程列表。
   * 仅可获取应用自己创建的日历下的日程。
   * <p>
   * 请求方式： POST（HTTPS）
   * 请求地址： https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/get_by_calendar?access_token=ACCESS_TOKEN
   *
   * @param calId  日历ID
   * @param offset 分页，偏移量, 默认为0
   * @param limit  分页，预期请求的数据量，默认为500，取值范围 1 ~ 1000
   * @return the string
   * @throws WxErrorException the wx error exception
   */
  List<WxCpOaSchedule> listByCalendar(String calId, Integer offset, Integer limit) throws WxErrorException;

  /**
   * 新增日程参与者（增量式）.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/add_attendees?access_token=ACCESS_TOKEN">add_attendees</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/97721">新增日程参与者</a></p>
   *
   * @param scheduleId 日程 ID（创建日程时返回），不能为空
   * @param userIds    日程参与者 userid 列表，最多支持 1000 人，每个不超过 64 字节
   * @return 响应基类
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpBaseResp addAttendees(String scheduleId, List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现新增日程参与者");
  }

  /**
   * 删除日程参与者（增量式）.
   * <p>请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/del_attendees?access_token=ACCESS_TOKEN">del_attendees</a>
   * 文档：<a href="https://developer.work.weixin.qq.com/document/path/97722">删除日程参与者</a></p>
   *
   * @param scheduleId 日程 ID（创建日程时返回），不能为空
   * @param userIds    待移除的日程参与者 userid 列表，最多支持 1000 人，每个不超过 64 字节
   * @return 响应基类
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpBaseResp delAttendees(String scheduleId, List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现删除日程参与者");
  }

  /**
   * 更新重复日程（支持 op_mode 与 op_start_time 指定修改周期范围）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96204">更新重复日程</a>
   *
   * @param schedule    日程信息，必填
   * @param opMode      操作模式：0-全部修改，1-仅修改此日程，2-修改将来的所有日程，可为 null
   * @param opStartTime 周期开始时间 Unix 秒级时间戳；opMode 为 1 或 2 时必填
   * @return 更新后或分裂新生成的 schedule_id（若接口未返回则回退为原 scheduleId）
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default String update(WxCpOaSchedule schedule, Integer opMode, Long opStartTime) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现按操作模式更新重复日程");
  }

  /**
   * 取消/删除重复日程（支持 op_mode 与 op_start_time 指定删除周期范围）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96204">更新重复日程</a>
   *
   * @param scheduleId  日程 ID，必填
   * @param opMode      操作模式：0-全部删除，1-仅删除此日程，2-删除将来的所有日程，可为 null
   * @param opStartTime 周期开始时间 Unix 秒级时间戳；opMode 为 1 或 2 时必填
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  default void delete(String scheduleId, Integer opMode, Long opStartTime) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务未实现按操作模式删除重复日程");
  }
}
