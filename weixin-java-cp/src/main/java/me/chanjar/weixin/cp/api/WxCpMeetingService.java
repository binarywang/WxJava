package me.chanjar.weixin.cp.api;

import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeeting;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingAdvancedLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingAttendees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBackgroundImage;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBackgrounds;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBasicLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCallout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCalloutStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingControlSettings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCreateResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCustomerLinks;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingDeviceStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollee;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentApproval;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentConfig;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentConfigResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentDeletion;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentIds;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentImport;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollments;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingGuests;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingInvitees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayoutTemplates;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayouts;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingMraAddress;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingMraStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingNickname;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingParticipant;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhone;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhoneMembers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollDetail;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollTheme;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollThemeResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPolls;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingQuality;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRealtimeAttendees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordFile;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordFiles;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordQuery;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordSharing;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordStatistics;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomCall;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomConfig;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomControllers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomDevices;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomInfo;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomInventory;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomResponse;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRooms;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingStartRecords;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscript;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscriptParagraphs;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscriptSearch;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingUpdateResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingUserLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipJob;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipJobResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipUsers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingWaitingRoomUsers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpRoomMeetings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpUserMeetingIdResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinar;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinarGuests;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinarRequest;

/**
 * 企业微信会议接口。
 * 企业和开发者通过会议接口可以便捷地预定及管理会议，用于小组周会、部门例会等场景。
 * 调用接口的应用自动成为会议创建者，也可指定成员作为会议管理员辅助管理。
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93626
 *
 * @author <a href="https://github.com/wangmeng3486">wangmeng3486</a> created on  2023-01-31
 */
public interface WxCpMeetingService {
  /**
   * 创建预约会议（<a href="https://developer.work.weixin.qq.com/document/path/99104">基础功能</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/98148">高级功能</a>）。
   * 受邀人使用 invitees.userid，兼容通过 attendees.userid 传入的名单。
   *
   * @param meeting 预约信息，须提供管理员和标题
   * @return 完整响应JSON，需结构化结果时可使用 {@link #createWithResult(WxCpMeeting)}
   * @throws WxErrorException 企业微信接口调用失败
   */
  String create(WxCpMeeting meeting) throws WxErrorException;

  /**
   * 修改预约会议（<a href="https://developer.work.weixin.qq.com/document/path/99047">基础功能</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/98154">高级功能</a>）。
   * 仅可修改预约状态的会议。受邀人优先使用 invitees.userid，也接受旧版 attendees.userid。
   *
   * @param meeting 包含会议ID及待修改字段的预约信息
   * @return 修改结果和无有效会议账号的受邀成员
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMeetingUpdateResult update(WxCpMeeting meeting) throws WxErrorException;


  /**
   * 取消预约会议（<a href="https://developer.work.weixin.qq.com/document/path/99048">基础功能</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/98153">高级功能</a>）。
   * 周期性会议会取消整个系列。取消单场请调用 {@link #cancel(String, String)}。
   *
   * @param meetingId 已预约的会议ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  void cancel(String meetingId) throws WxErrorException;

  /**
   * 获取会议详情（<a href="https://developer.work.weixin.qq.com/document/path/99049">基础功能</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/98149">高级功能</a>）。
   * 按入会码或子会议查询时使用 {@link #getDetail(String, String, String)}。
   *
   * @param meetingId 会议ID
   * @return 会议及参会成员详情
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMeeting getDetail(String meetingId) throws WxErrorException;

  /**
   * 获取成员会议ID列表（<a href="https://developer.work.weixin.qq.com/document/path/99050">基础功能</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/98714">高级功能</a>）。
   * 仅返回该应用创建的会议。时间区间最多180天。
   *
   * @param userId 企业成员的userid
   * @param cursor 上一页的next_cursor，首页可传null或"0"
   * @param limit 每页条数，默认和最大均为100
   * @param beginTime 开始Unix秒，可选
   * @param endTime 结束Unix秒，可选，未指定时间范围时默认为当前时间
   * @return 会议ID列表及下一页游标，游标缺省或为空表示已取完
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpUserMeetingIdResult getUserMeetingIds(String userId, String cursor, Integer limit,
                                                   Long beginTime, Long endTime) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98819">获取用户专属参会链接</a>。
   * 不支持个人会议号会议或网络研讨会。
   *
   * @param meetingId 会议ID
   * @return 用户专属字段及相应参会链接
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingCustomerLinks getCustomerShortUrls(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取用户专属参会链接");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98157">获取实时会中成员列表</a>。
   *
   * @param meetingId 会议ID
   * @param subMeetingId 周期性会议必填子会议ID，普通会议可传null
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，最多50名
   * @return 当前仍在会中的成员及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRealtimeAttendees getRealtimeAttendees(
    String meetingId, String subMeetingId, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取实时会中成员列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98188">修改成员在会中显示的昵称</a>。
   *
   * @param meetingId 会议ID
   * @param users 被操作的成员及终端，昵称最多20个字符
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setNicknames(String meetingId, List<WxCpMeetingNickname> users) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改成员在会中显示的昵称");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98876">获取网络研讨会报名信息</a>。
   * 会议须开启报名。
   *
   * @param meetingId 网络研讨会ID
   * @param status 可选，0全部，1待审批，2已拒绝，3已批准
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 可选，每页最多50条
   * @return 报名成员、答案及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollments getWebinarEnrollments(
    String meetingId, Integer status, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取网络研讨会报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98810">获取会议报名信息</a>。
   * 会议须开启报名。
   *
   * @param meetingId 会议ID
   * @param status 可选，0全部，1待审批，2已拒绝，3已批准
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 可选，每页最多50条
   * @return 报名成员、答案及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollments getEnrollments(
    String meetingId, Integer status, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98796">获取Rooms会议室下的会议列表</a>。
   *
   * @param meetingRoomId Rooms会议室ID，与设备ID二选一
   * @param roomsId Rooms设备ID，与会议室ID二选一
   * @param startTime 起始Unix秒，可选
   * @param endTime 结束Unix秒，可选，区间最多90天
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 可选，每页最多20条
   * @return 会议列表及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpRoomMeetings getRoomMeetings(
    String meetingRoomId, String roomsId, Long startTime, Long endTime, String cursor, Integer limit)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取Rooms会议室下的会议列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98156">获取已参会成员列表</a>。
   * 支持预约会议及网络研讨会。周期性会议的时间过滤不生效，请使用游标分页。
   *
   * @param meetingId 会议ID
   * @param subMeetingId 周期性会议必填子会议ID，普通会议可传null
   * @param startTime 可选，起始Unix秒
   * @param endTime 可选，结束Unix秒，指定区间最多31天
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 可选，每页最多100条
   * @return 已参会成员及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingAttendees getAttendees(
    String meetingId, String subMeetingId, Long startTime, Long endTime, String cursor, Integer limit)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取已参会成员列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98794">获取会议成员报名 ID</a>。
   *
   * @param meetingId 会议ID
   * @param tmpOpenIds 当场会议的成员临时ID，最多500个
   * @param sortingRules 可选，1优先手机号导入，2优先手动报名
   * @return 已报名成员的临时ID及对应报名ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentIds getEnrollmentIds(
    String meetingId, List<String> tmpOpenIds, Integer sortingRules) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议成员报名 ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98873">获取网络研讨会成员报名 ID</a>。
   *
   * @param meetingId 网络研讨会ID
   * @param tmpOpenIds 当场会议的成员临时ID，最多500个
   * @param sortingRules 可选，1优先手机号导入，2优先手动报名
   * @return 已报名成员的临时ID及对应报名ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentIds getWebinarEnrollmentIds(
    String meetingId, List<String> tmpOpenIds, Integer sortingRules) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取网络研讨会成员报名 ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98807">审批会议报名信息</a>。
   *
   * @param meetingId 会议ID
   * @param enrollIds 待审批的报名ID列表
   * @param action 1取消批准并恢复待审批，2拒绝，3批准
   * @return 成功处理的报名数量
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentApproval approveEnrollments(
    String meetingId, List<String> enrollIds, int action) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现审批会议报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98877">审批网络研讨会报名信息</a>。
   *
   * @param meetingId 网络研讨会ID
   * @param enrollIds 待审批的报名ID列表
   * @param action 1取消批准并恢复待审批，2拒绝，3批准
   * @return 成功处理的报名数量
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentApproval approveWebinarEnrollments(
    String meetingId, List<String> enrollIds, int action) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现审批网络研讨会报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98817">删除会议报名信息</a>。
   * 支持删除手动报名及导入的报名信息。
   *
   * @param meetingId 会议ID
   * @param enrollIds 待删除的报名ID列表
   * @return 成功删除的报名数量
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentDeletion deleteEnrollments(
    String meetingId, List<String> enrollIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现删除会议报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98881">删除网络研讨会报名信息</a>。
   * 支持删除手动报名及导入的报名信息。
   *
   * @param meetingId 网络研讨会ID
   * @param enrollIds 待删除的报名ID列表
   * @return 成功删除的报名数量
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentDeletion deleteWebinarEnrollments(
    String meetingId, List<String> enrollIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现删除网络研讨会报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98816">导入会议报名信息</a>。
   * 仅适用于已开启报名的会议。
   *
   * @param meetingId 会议ID
   * @param members 待导入的报名成员，手机号导入须提供国家或地区代码
   * @return 成功导入的数量、报名ID和电话入会报名码
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentImport importEnrollments(
    String meetingId, List<WxCpMeetingEnrollee> members) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现导入会议报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98880">导入网络研讨会报名信息</a>。
   * 仅适用于已开启报名的会议。
   *
   * @param meetingId 网络研讨会ID
   * @param members 待导入的报名成员，手机号导入须提供国家或地区代码
   * @return 成功导入的数量、报名ID和电话入会报名码
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentImport importWebinarEnrollments(
    String meetingId, List<WxCpMeetingEnrollee> members) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现导入网络研讨会报名信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98800">获取会议报名配置</a>。
   * 仅适用于已开启报名的会议。
   *
   * @param meetingId 会议ID
   * @return 审批方式、免报名设置及报名问题
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentConfig getEnrollmentConfig(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议报名配置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98874">获取网络研讨会报名配置</a>。
   * 仅适用于已开启报名的会议。
   *
   * @param meetingId 网络研讨会ID
   * @return 审批方式、免报名设置及报名问题
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentConfig getWebinarEnrollmentConfig(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取网络研讨会报名配置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98797">修改会议报名配置</a>。
   * 仅适用于已开启报名的会议。收集问题时，单选和多选最多支持8个选项。
   *
   * @param meetingId 会议ID
   * @param config 报名配置，可直接修改查询结果后传入
   * @return 修改后的报名问题数量
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentConfigResult setEnrollmentConfig(
    String meetingId, WxCpMeetingEnrollmentConfig config) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改会议报名配置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98875">修改网络研讨会报名配置</a>。
   * 仅适用于已开启报名的会议。收集问题时，单选和多选最多支持8个选项。
   *
   * @param meetingId 网络研讨会ID
   * @param config 报名配置，可直接修改查询结果后传入
   * @return 修改后的报名问题数量
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingEnrollmentConfigResult setWebinarEnrollmentConfig(
    String meetingId, WxCpMeetingEnrollmentConfig config) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改网络研讨会报名配置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98818">创建用户专属参会链接</a>。
   * 不支持网络研讨会。仅可操作当前应用创建的会议。
   *
   * @param meetingId 会议ID
   * @param userData 原始自定义字段，SDK将其与版本号封装为JSON并进行Base64编码，编码后最多256字节
   * @return 用户专属链接及对应的编码字段，使用与查询接口相同的列表结构
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingCustomerLinks createCustomerShortUrl(String meetingId, String userData)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现创建用户专属参会链接");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98160">获取会议受邀成员列表</a>。
   *
   * @param meetingId 会议ID
   * @param cursor 上页返回的游标，首页可传null
   * @return 受邀成员及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingInvitees getInvitees(String meetingId, String cursor) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议受邀成员列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98162">更新会议受邀成员列表</a>。
   * 成员须在应用可见范围内，实际人数上限与购买的会议室容量有关。
   *
   * @param meetingId 会议ID
   * @param userIds 受邀成员ID，最多2000人，须包含会议管理员
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setInvitees(String meetingId, List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现更新会议受邀成员列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98148">创建预约会议</a>。
   * 以结构化形式返回 {@link #create(WxCpMeeting)} 的结果。
   *
   * @param meeting 预约信息，须提供管理员和标题
   * @return 会议ID、无效账号及高级功能返回的会议号和链接
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingCreateResult createWithResult(WxCpMeeting meeting) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现创建预约会议");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98153">取消预约会议</a>。
   * 仅取消指定子会议。取消整个系列请调用 {@link #cancel(String)}。
   *
   * @param meetingId 会议ID
   * @param subMeetingId 必填，指定要取消的周期性子会议ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void cancel(String meetingId, String subMeetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现取消预约会议");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98149">获取会议详情</a>。
   *
   * @param meetingId 会议ID，与入会码二选一
   * @param meetingCode 入会码，与会议ID二选一
   * @param subMeetingId 指定周期性子会议ID，可选
   * @return 会议、参会人、子会议及分段规则
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeeting getDetail(String meetingId, String meetingCode, String subMeetingId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99508">分配高级功能账号</a>。
   * 仅限已配置会议调用权限的自建应用。提交后通过 getVipAssignmentResult 查询执行结果。
   *
   * @param userIds 应用可见范围内的成员ID，一次最多100名
   * @return 异步任务ID和无效成员ID列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingVipJob submitVipAssignment(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现分配高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99508">查询分配高级功能账号结果</a>。
   * 仅限已配置会议调用权限的自建应用。
   *
   * @param jobId 由 {@link #submitVipAssignment(List)} 返回的任务ID
   * @return 成功和失败的成员ID列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingVipJobResult getVipAssignmentResult(String jobId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现查询分配高级功能账号结果");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99509">取消高级功能账号</a>。
   * 仅限已配置会议调用权限的自建应用。提交后通过 getVipRevocationResult 查询执行结果。
   *
   * @param userIds 应用可见范围内的成员ID，一次最多100名
   * @return 异步任务ID和无效成员ID列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingVipJob submitVipRevocation(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现取消高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99509">查询取消高级功能账号结果</a>。
   * 仅限已配置会议调用权限的自建应用。
   *
   * @param jobId 由 {@link #submitVipRevocation(List)} 返回的任务ID
   * @return 成功和失败的成员ID列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingVipJobResult getVipRevocationResult(String jobId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现查询取消高级功能账号结果");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99510">获取高级功能账号列表</a>。
   * 仅限已配置会议调用权限的自建应用。请按 has_more 判断是否继续拉取，单页返回数量可能小于 limit。
   *
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 可选，默认100，最多200
   * @return 高级功能成员列表和下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingVipUsers listVipUsers(String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取高级功能账号列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99651">获取会议发起记录</a>。
   * 返回记录可能因可见范围过滤而少于请求条数。
   *
   * @param type 1发起成功，2因并发会议数达到上限而失败
   * @param beginTime 起始Unix秒，包含该时刻
   * @param endTime 结束Unix秒，不含该时刻，跨度最多30天
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 可选，默认200，最多1000
   * @return 可见范围内的发起记录和下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingStartRecords getStartRecords(
    int type, long beginTime, long endTime, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议发起记录");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98163">获取实时等候室成员列表</a>。
   * 仅会议进行中且开启等候室时可获取当前成员。
   *
   * @param meetingId 会议ID
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认10，最多50
   * @return 等候室成员及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingWaitingRoomUsers getWaitingRoomUsers(
    String meetingId, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取实时等候室成员列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98164">获取等候室成员记录</a>。
   * 包含曾进出等候室的成员，会前、会中和会后均可查询。
   *
   * @param meetingId 会议ID
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认20，最多50
   * @return 等候室成员及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingWaitingRoomUsers getWaitingRoomHistory(
    String meetingId, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取等候室成员记录");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98165">获取成员设备是否入会</a>。
   *
   * @param userId 企业内成员ID
   * @param meetingIds 本企业创建的会议ID列表
   * @param instanceIds 终端类型列表，传null查询所有设备
   * @return 成员入会的会议和终端类型
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingDeviceStatus checkDevicesInMeeting(
    String userId, List<String> meetingIds, List<Integer> instanceIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取成员设备是否入会");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99039">获取会议嘉宾列表</a>。
   *
   * @param meetingId 会议ID
   * @return 会议ID、入会码、标题及嘉宾列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingGuests getGuests(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议嘉宾列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99040">更新会议嘉宾列表</a>。
   *
   * @param meetingId 会议ID
   * @param guests 嘉宾列表，须提供国家或地区代码、手机号，姓名最多16个字符
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setGuests(String meetingId, List<WxCpMeeting.Guest> guests) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现更新会议嘉宾列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98821">获取会议健康度</a>。
   * 仅支持已结束的会议，时间窗口由服务端按当前时间判断。
   *
   * @param meetingId 会议ID
   * @param subMeetingId 周期性会议必传子会议ID，其他会议可传null
   * @param startTime 过去7天内的起始Unix秒，返回不早于此时刻的最近一场会议
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认和最大值均为50
   * @return 整场会议和各参会终端的健康度、告警及分页信息
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingQuality getMeetingQuality(
    String meetingId, String subMeetingId, long startTime, String cursor, Integer limit)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议健康度");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98175">管理会中设置</a>。
   * allow_unmute_self 仅在同时设置 mute_all 为 true 时生效。
   *
   * @param meetingId 会议ID
   * @param settings 待修改的会控选项，至少指定一项
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updateInMeetingSettings(String meetingId, WxCpMeetingControlSettings settings)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现管理会中设置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98180">管理联席主持人</a>。
   * 暂不支持对 MRA 设备执行此操作。
   *
   * @param meetingId 会议ID
   * @param user 目标成员的会中临时ID及终端类型
   * @param action true设置联席主持人，false撤销
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setCoHost(String meetingId, WxCpMeetingParticipant user, boolean action) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现管理联席主持人");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98184">静音成员</a>。
   * 终端类型应与被操作成员的实际设备一致。
   *
   * @param meetingId 会议ID
   * @param user 目标成员的会中临时ID及终端类型
   * @param mute true静音，false解除静音
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void muteUser(String meetingId, WxCpMeetingParticipant user, boolean mute) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现静音成员");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98189">关闭或开启成员视频</a>。
   * 开启视频仅支持 MRA 设备，其他终端仅支持关闭。
   *
   * @param meetingId 会议ID
   * @param user 目标成员的会中临时ID及终端类型
   * @param video true开启，false关闭，null使用服务端默认值（关闭）
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void switchUserVideo(String meetingId, WxCpMeetingParticipant user, Boolean video)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现关闭或开启成员视频");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98185">关闭成员屏幕共享</a>。
   * 暂不支持对 MRA 设备执行此操作。
   *
   * @param meetingId 会议ID
   * @param user 目标成员的会中临时ID及终端类型
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void closeScreenShare(String meetingId, WxCpMeetingParticipant user) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现关闭成员屏幕共享");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98186">管理等候室成员</a>。
   * allow_rejoin 对 MRA 设备不生效。
   *
   * @param meetingId 会议ID
   * @param users 目标成员列表，每个成员均须指定会中临时ID及终端类型
   * @param operateType 1从等候室移入会议，2从会议移入等候室，3移出等候室
   * @param allowRejoin 移出后是否允许再次入会，仅操作3可设置，其他操作传null
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void manageWaitingRoomUsers(
    String meetingId, List<WxCpMeetingParticipant> users, int operateType, Boolean allowRejoin)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现管理等候室成员");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98181">移出成员</a>。
   *
   * @param meetingId 会议ID
   * @param users 目标成员列表，每个成员均须指定会中临时ID及终端类型
   * @param allowRejoin 是否允许再次入会
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void kickOutUsers(
    String meetingId, List<WxCpMeetingParticipant> users, boolean allowRejoin)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现移出成员");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98187">结束会议</a>。
   * 周期性会议有后续场次时请勿回收会议号。快速会议会强制回收会议号。
   *
   * @param meetingId 会议ID
   * @param forceDismiss 有人参会时是否强制结束，null使用服务端默认值（强制）
   * @param retrieveCode 是否回收会议号，null使用服务端默认值（不回收）
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void dismiss(String meetingId, Boolean forceDismiss, Boolean retrieveCode) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现结束会议");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98192">获取会议录制列表</a>。
   * 时间跨度不超过31天。录制与文件列表兼容参数表和示例中的两组字段名。
   *
   * @param query 三选一的会议或成员标识、起止Unix秒及可选分页条件
   * @return 会议录制、转码状态、文件及共享信息
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRecordings listRecordings(WxCpMeetingRecordQuery query) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议录制列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98209">获取录制文件访问统计</a>。
   * 不指定起止时间时返回最近31天的数据。
   *
   * @param recordId 会议录制ID
   * @param meetingId 会议ID，仅请求示例包含，传null时省略
   * @param startTime 开始Unix秒，可选
   * @param endTime 结束Unix秒，可选，区间不超过31天
   * @return 每天观看与下载次数
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRecordStatistics getRecordStatistics(
    String recordId, String meetingId, Long startTime, Long endTime) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取录制文件访问统计");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98208">修改会议录制共享设置</a>。
   * 关闭共享将清除原有配置。开启密码或有效期时须提供对应值，关闭时不得提供。
   *
   * @param meetingId 会议ID
   * @param recordId 会议录制ID
   * @param config 共享权限、密码、到期时间与下载选项，可选
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updateRecordSharing(
    String meetingId, String recordId, WxCpMeetingRecordSharing config) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改会议录制共享设置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98206">删除会议录制</a>。
   * 此操作删除该录制ID下的所有云录制文件。
   *
   * @param meetingId 会议ID
   * @param recordId 会议录制ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void deleteRecording(String meetingId, String recordId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现删除会议录制");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98207">删除单个录制文件</a>。
   * 仅删除单个文件，删除整条云录制请调用 {@link #deleteRecording(String, String)}。
   *
   * @param meetingId 会议ID
   * @param fileId 录制文件ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void deleteRecordFile(String meetingId, String fileId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现删除单个录制文件");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98205">获取单个录制文件详情</a>。
   * 返回临时地址，请在有效期内使用。
   *
   * @param meetingId 会议ID
   * @param fileId 录制文件ID
   * @return 播放、音视频下载、会议纪要和智能转写文档
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRecordFile getRecordFile(String meetingId, String fileId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取单个录制文件详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98196">获取会议录制地址</a>。
   * 音视频下载地址默认6小时有效，纪要下载地址默认1小时有效。
   *
   * @param meetingId 会议ID
   * @param recordId 会议录制ID
   * @return 录制文件列表及音视频、纪要的临时访问地址
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRecordFiles getRecordFileList(String meetingId, String recordId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议录制地址");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98212">获取录制转写段落信息</a>。
   *
   * @param meetingId 会议ID
   * @param fileId 录制文件ID
   * @return 声纹识别状态、段落ID和时间范围
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingTranscriptParagraphs getTranscriptParagraphs(
    String meetingId, String fileId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取录制转写段落信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98211">获取录制转写详情</a>。
   * 可先使用 {@link #getTranscriptParagraphs(String, String)} 获取段落ID。
   *
   * @param meetingId 会议ID
   * @param fileId 录制文件ID
   * @param pid 起始段落ID，包含该段，传null从头开始
   * @param limit 查询段落数，传null默认全量
   * @return 段落、发言人、句子、词及时间位置
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingTranscript getTranscriptDetail(
    String meetingId, String fileId, String pid, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取录制转写详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98213">获取录制转写搜索结果</a>。
   *
   * @param meetingId 会议ID
   * @param fileId 录制文件ID
   * @param text 搜索文本
   * @return 命中段落、句子、词的偏移和对应时间线
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingTranscriptSearch searchTranscript(
    String meetingId, String fileId, String text) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取录制转写搜索结果");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98791">预定Rooms会议室</a>。
   * 仅支持已预约的非周期性会议，时长不能超过24小时。
   *
   * @param meetingId 会议ID
   * @param roomIds Rooms会议室ID列表
   * @param subjectVisible 开始前一小时是否显示会议主题，传null时默认显示
   * @return 已预订会议室的ID、名称和地址
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRooms bookRooms(
    String meetingId, List<String> roomIds, Boolean subjectVisible) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现预定Rooms会议室");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98792">释放Rooms会议室</a>。
   * 可一次释放多个已预订的会议室。
   *
   * @param meetingId 会议ID
   * @param roomIds Rooms会议室ID列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void releaseRooms(String meetingId, List<String> roomIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现释放Rooms会议室");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98795">获取Rooms会议室列表</a>。
   *
   * @param roomName 可选，会议室名称，支持模糊匹配
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认20，最多50
   * @return Rooms会议室、账号类型、预订状态及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRooms listRooms(String roomName, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取Rooms会议室列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98793">获取Rooms会议室详情</a>。
   * 描述和密码字段按接口返回的 Base64 文本保留。请勿记录完整响应。
   *
   * @param roomId Rooms会议室ID
   * @return 基本信息、账号、设备、专属会议号以及预订和呼叫状态
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomInfo getRoomInfo(String roomId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取Rooms会议室详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98802">获取Rooms会议室配置项</a>。
   *
   * @param roomId Rooms会议室ID
   * @return 会议设置和录制设置
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomConfig getRoomConfig(String roomId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取Rooms会议室配置项");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98798">获取设备列表</a>。
   *
   * @param roomName 可选，会议室名称，支持模糊匹配
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认20，最多50
   * @return 可用设备、健康状态及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomDevices listRoomDevices(String roomName, String cursor, Integer limit)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取设备列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98799">获取控制器列表</a>。
   *
   * @param controllerName 可选，控制器名称，支持模糊匹配
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认20，最多50
   * @return 控制器及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomControllers listRoomControllers(
    String controllerName, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取控制器列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98809">获取Rooms会议室资源</a>。
   *
   * @return 普通与专款设备的总数、使用数和过期数
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomInventory getRoomInventory() throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取Rooms会议室资源");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98804">呼叫Rooms会议室</a>。
   *
   * @param meetingId 会议ID
   * @param roomId Rooms会议室ID，与MRA地址二选一
   * @param address MRA呼叫地址，与会议室ID二选一
   * @return 呼叫ID，可用于取消本次呼叫
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomCall callRoom(
    String meetingId, String roomId, WxCpMeetingMraAddress address) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现呼叫Rooms会议室");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98805">取消呼叫Rooms会议室</a>。
   *
   * @param meetingId 会议ID
   * @param inviteId 呼叫接口返回的呼叫ID
   * @param roomId Rooms会议室ID，与MRA地址二选一
   * @param address MRA呼叫地址，与会议室ID二选一
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void cancelRoomCall(
    String meetingId, String inviteId, String roomId, WxCpMeetingMraAddress address)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现取消呼叫Rooms会议室");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98806">获取Rooms会议室应答状态</a>。
   *
   * @param meetingId 会议ID
   * @param roomId Rooms会议室ID，与MRA地址二选一
   * @param address MRA呼叫地址，与会议室ID二选一
   * @return 应答状态及最近一次应答时间
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingRoomResponse getRoomResponse(
    String meetingId, String roomId, WxCpMeetingMraAddress address) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取Rooms会议室应答状态");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98786">获取 MRA 状态信息</a>。
   * 适用于通过 API 创建的会议。
   *
   * @param meetingId 会议ID
   * @param tmpOpenId 会议中MRA设备的临时成员ID
   * @return 设备的角色、音视频状态、布局和举手状态
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingMraStatus getMraStatus(String meetingId, String tmpOpenId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取 MRA 状态信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98787">切换 MRA 默认布局</a>。
   * 显示自定义布局、个性布局或焦点视频时不支持设置默认布局。
   *
   * @param meetingId 会议ID
   * @param tmpOpenId 会议中MRA设备的临时成员ID
   * @param layout 分屏方式，1等分，2全屏，3为1+N
   * @param noVideoUser 非视频成员显示方式，1显示，2隐藏
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setMraDefaultLayout(
    String meetingId, String tmpOpenId, int layout, int noVideoUser) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现切换 MRA 默认布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98788">设置 MRA 举手或手放下</a>。
   *
   * @param meetingId 会议ID
   * @param tmpOpenId 会议中MRA设备的临时成员ID
   * @param raiseHand true举手，false放下
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setMraRaiseHand(String meetingId, String tmpOpenId, boolean raiseHand) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现设置 MRA 举手或手放下");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98789">挂断 MRA 呼叫</a>。
   * 仅挂断指定的会议室连接器呼叫。
   *
   * @param meetingId 会议ID
   * @param tmpOpenId 会议中MRA设备的临时成员ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void hangUpMra(String meetingId, String tmpOpenId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现挂断 MRA 呼叫");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98823">批量外呼</a>。
   * 支持会前或会中外呼，网络研讨会暂不支持。提交后可查询状态或接收外呼状态事件。
   *
   * @param meetingId 会议ID
   * @param numbers 电话号码和区号列表，可选填分机号，单次最多50路
   * @return 已发起呼叫的号码及其状态、未通过校验的号码
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingCallout callOut(String meetingId, List<WxCpMeetingPhone> numbers) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现批量外呼");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98824">获取会议的外呼状态</a>。
   * 包含客户端、API和网页的外呼，网络研讨会暂不支持。
   *
   * @param meetingId 会议ID
   * @param cursor 上页返回的游标，首页可传null
   * @param limit 每页数量，默认20，最多100
   * @return 各号码的外呼状态、临时成员ID和下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingCalloutStatus getCalloutStatus(
    String meetingId, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议的外呼状态");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98825">获取电话入会的成员ID</a>。
   *
   * @param meetingId 会议ID
   * @param numbers 电话号码和区号列表，可选填分机号，单次最多20个
   * @return 接通后的历史临时成员ID，同一座机可返回多条
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingPhoneMembers getPhoneMemberIds(
    String meetingId, List<WxCpMeetingPhone> numbers) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取电话入会的成员ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98834">创建会议投票主题</a>。
   * 仅进行中的会议可调用，操作者须为主持人或会议管理员。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param theme 投票主题及问题，每题2至10个选项
   * @return 新建的投票主题ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingPollThemeResult createPollTheme(
    String meetingId, String operatorUserId, int instanceId, WxCpMeetingPollTheme theme)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现创建会议投票主题");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98835">修改会议投票主题</a>。
   * 仅进行中的会议可调用，操作者须为主持人或会议管理员。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param themeId 投票主题ID
   * @param theme 完整的主题、问题和选项，覆盖原内容
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updatePollTheme(
    String meetingId, String operatorUserId, int instanceId, String themeId, WxCpMeetingPollTheme theme)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改会议投票主题");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98836">获取会议投票列表</a>。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @return 投票主题及各实例的状态
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingPolls listPolls(String meetingId, String operatorUserId, int instanceId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议投票列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98837">获取会议投票主题信息</a>。
   *
   * @param meetingId 会议ID，可传null
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param themeId 投票主题ID
   * @return 主题、问题及选项，不含投票结果
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingPollDetail getPollTheme(
    String meetingId, String operatorUserId, int instanceId, String themeId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议投票主题信息");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98838">获取会议投票详情</a>。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param pollId 投票实例ID
   * @return 问题、选项和投票统计，匿名投票不返回成员身份
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingPollDetail getPollDetail(
    String meetingId, String operatorUserId, int instanceId, String pollId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议投票详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98839">删除会议投票</a>。
   * 仅进行中的会议可调用，操作者须为主持人或会议管理员。删除最后一个实例时会同时删除主题。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param themeId 投票主题ID，与实例ID二选一
   * @param pollId 投票实例ID，与主题ID二选一
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void deletePoll(
    String meetingId, String operatorUserId, int instanceId, String themeId, String pollId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现删除会议投票");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98840">发起会议投票</a>。
   * 仅进行中的会议可调用，操作者须为主持人或会议管理员。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param themeId 投票主题ID
   * @return 新发起的投票实例ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingPollResult startPoll(
    String meetingId, String operatorUserId, int instanceId, String themeId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现发起会议投票");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98841">结束会议投票</a>。
   * 仅进行中的会议可调用，操作者须为主持人或会议管理员。
   *
   * @param meetingId 会议ID
   * @param operatorUserId 操作者标识，按文档传操作者的openid
   * @param instanceId 操作者入会使用的设备类型
   * @param themeId 投票主题ID
   * @param pollId 投票实例ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void finishPoll(
    String meetingId, String operatorUserId, int instanceId, String themeId, String pollId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现结束会议投票");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98842">创建网络研讨会</a>。
   * 封面、描述和展示人数需要开启活动页，允许观众回放须设置云录制。
   *
   * @param adminUserId 研讨会管理员的成员ID
   * @param request 研讨会主题、起止时间、入场方式、回放与可选配置
   * @return 研讨会ID、会议号、观众及嘉宾链接和人工审核信息
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWebinar createWebinar(String adminUserId, WxCpWebinarRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现创建网络研讨会");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98843">修改网络研讨会</a>。
   * 媒体配置按官方 JSON 请求示例发送单个对象。
   *
   * @param meetingId 网络研讨会ID
   * @param request 研讨会必填字段及可选的更新配置，传入主持人列表会覆盖原列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updateWebinar(String meetingId, WxCpWebinarRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改网络研讨会");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98870">取消网络研讨会</a>。
   *
   * @param meetingId 网络研讨会ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void cancelWebinar(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现取消网络研讨会");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98860">获取网络研讨会详情</a>。
   *
   * @param meetingId 网络研讨会ID，同时指定会议号时以ID为准
   * @param meetingCode 网络研讨会的会议号，未指定ID时必填
   * @return 会议状态、主持人、媒体设置、入场链接及回放和暖场配置
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWebinar getWebinar(String meetingId, String meetingCode) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取网络研讨会详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98871">获取网络研讨会嘉宾列表</a>。
   *
   * @param meetingId 网络研讨会ID，同时指定会议号时以ID为准
   * @param meetingCode 网络研讨会的会议号，未指定ID时必填
   * @return 内部、外部和链接嘉宾列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWebinarGuests getWebinarGuests(String meetingId, String meetingCode) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取网络研讨会嘉宾列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98872">更新网络研讨会嘉宾列表</a>。
   *
   * @param meetingId 网络研讨会ID
   * @param guests 内部或外部嘉宾列表，不接受链接嘉宾
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setWebinarGuests(String meetingId, List<WxCpWebinarGuests.Guest> guests) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现更新网络研讨会嘉宾列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98882">管理网络研讨会暖场配置</a>。
   * 同时提供图片和视频时仅使用图片。提交后可通过网络研讨会暖场上传结果事件获取处理结果。
   *
   * @param meetingId 网络研讨会ID
   * @param picture 暖场图片地址，可选，PNG或JPG，不超过5MB
   * @param video 暖场视频地址，可选，MP4，不超过1GB
   * @param allowInvitations 是否允许参会者邀请其他成员，省略时默认允许
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updateWebinarWarmUp(
    String meetingId, String picture, String video, Boolean allowInvitations) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现管理网络研讨会暖场配置");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98844">获取布局模板列表</a>。
   *
   * @return 企业下所有布局模板及渲染规则
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingLayoutTemplates listLayoutTemplates() throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取布局模板列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98845">添加会议基础布局</a>。
   *
   * @param meetingId 会议ID
   * @param layouts 基础布局，每场最多10个，会前指定受邀成员，会中指定参会成员
   * @param defaultOrder 可选，应用布局序号，从1开始
   * @return 新增布局及已选中的布局ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingLayouts addBasicLayouts(
    String meetingId, List<WxCpMeetingBasicLayout> layouts, Integer defaultOrder)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现添加会议基础布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98846">修改会议基础布局</a>。
   *
   * @param meetingId 会议ID
   * @param layoutId 布局ID
   * @param pages 更新后的基础布局页面
   * @param setDefault 是否应用此布局，省略时不设置
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updateBasicLayout(
    String meetingId, String layoutId, List<WxCpMeetingBasicLayout.Page> pages, Boolean setDefault)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改会议基础布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98861">添加会议高级布局</a>。
   *
   * @param meetingId 会议ID
   * @param layouts 高级布局列表，每场最多20个，仅支持H.323或SIP终端
   * @return 新增高级布局及各布局ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingLayouts addAdvancedLayouts(
    String meetingId, List<WxCpMeetingAdvancedLayout> layouts) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现添加会议高级布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98868">修改会议高级布局</a>。
   * 仅支持全量修改。会议正在使用的布局自动更新，成员个性布局需重新应用。
   *
   * @param meetingId 会议ID
   * @param layoutId 布局ID
   * @param layout 完整布局定义，各页须指定轮询开关
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void updateAdvancedLayout(
    String meetingId, String layoutId, WxCpMeetingAdvancedLayout layout) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现修改会议高级布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98847">设置会议默认布局</a>。
   *
   * @param meetingId 会议ID
   * @param layoutId 布局ID，传空字符串恢复会议默认布局，不接受null
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setDefaultLayout(String meetingId, String layoutId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现设置会议默认布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98869">设置高级布局</a>。
   * 指定成员时仅支持H.323或SIP终端。
   *
   * @param meetingId 会议ID
   * @param layoutId 布局ID，空字符串恢复默认布局
   * @param tmpOpenIds 指定终端的临时成员ID，最多20人，null或空列表应用到整场会议
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void applyAdvancedLayout(String meetingId, String layoutId, List<String> tmpOpenIds)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现设置高级布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98862">获取会议布局列表</a>。
   *
   * @param meetingId 会议ID
   * @return 当前选中的布局及基础、高级布局列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingLayouts listLayouts(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议布局列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98865">获取用户布局</a>。
   *
   * @param meetingId 会议ID
   * @param tmpOpenId 成员的临时ID
   * @param instanceId 终端设备类型，0表示PSTN
   * @return 成员的布局类型、选中ID与页面信息
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingUserLayout getUserLayout(
    String meetingId, String tmpOpenId, int instanceId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取用户布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98866">批量删除布局</a>。
   * 正在使用的布局须先切换或恢复默认后再删除。
   *
   * @param meetingId 会议ID
   * @param layoutIds 布局ID列表，最多20个
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void deleteLayouts(String meetingId, List<String> layoutIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现批量删除布局");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98851">添加会议背景</a>。
   * 上传异步完成，可通过素材上传结果事件确认。
   *
   * @param meetingId 会议ID
   * @param images 每场最多7张PNG图片，至少1920×1080且不超过10MB
   * @param defaultOrder 默认图片序号，从1开始，省略时为1
   * @return 新增背景ID、摘要及已选背景ID
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingBackgrounds addBackgrounds(
    String meetingId, List<WxCpMeetingBackgroundImage> images, Integer defaultOrder)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现添加会议背景");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98852">设置会议默认背景</a>。
   *
   * @param meetingId 会议ID
   * @param backgroundId 背景ID，传空字符串恢复会议默认背景，不接受null
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void setDefaultBackground(String meetingId, String backgroundId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现设置会议默认背景");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98856">获取会议背景列表</a>。
   *
   * @param meetingId 会议ID
   * @return 当前背景ID与背景列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMeetingBackgrounds listBackgrounds(String meetingId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现获取会议背景列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98853">删除会议背景</a>。
   *
   * @param meetingId 会议ID
   * @param backgroundId 待删除的背景ID，使用中需先切换或恢复默认黑色背景
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void deleteBackground(String meetingId, String backgroundId) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现删除会议背景");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98854">批量删除会议背景</a>。
   * 正在使用的背景须先切换或恢复默认后再删除。
   *
   * @param meetingId 会议ID
   * @param backgroundIds 背景ID列表
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  default void deleteBackgrounds(String meetingId, List<String> backgroundIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前会议服务未实现批量删除会议背景");
  }
}
