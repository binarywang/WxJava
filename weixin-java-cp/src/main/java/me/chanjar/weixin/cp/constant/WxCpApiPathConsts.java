package me.chanjar.weixin.cp.constant;


/**
 * <pre>
 *  企业微信api地址常量类
 *  Created by BinaryWang on 2019-06-02.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxCpApiPathConsts {
  /**
   * The constant DEFAULT_CP_BASE_URL.
   */
  String DEFAULT_CP_BASE_URL = "https://qyapi.weixin.qq.com";

  /**
   * The constant GET_JSAPI_TICKET.
   */
  String GET_JSAPI_TICKET = "/cgi-bin/get_jsapi_ticket";
  /**
   * The constant GET_AGENT_CONFIG_TICKET.
   */
  String GET_AGENT_CONFIG_TICKET = "/cgi-bin/ticket/get?&type=agent_config";
  /**
   * The constant GET_CALLBACK_IP.
   */
  String GET_CALLBACK_IP = "/cgi-bin/getcallbackip";
  /**
   * The constant GET_API_DOMAIN_IP.
   */
  String GET_API_DOMAIN_IP = "/cgi-bin/get_api_domain_ip";
  /**
   * The constant BATCH_REPLACE_PARTY.
   */
  String BATCH_REPLACE_PARTY = "/cgi-bin/batch/replaceparty";
  /**
   * The constant BATCH_SYNC_USER.
   */
  String BATCH_SYNC_USER = "/cgi-bin/batch/syncuser";
  /**
   * The constant BATCH_REPLACE_USER.
   */
  String BATCH_REPLACE_USER = "/cgi-bin/batch/replaceuser";
  /**
   * The constant BATCH_GET_RESULT.
   */
  String BATCH_GET_RESULT = "/cgi-bin/batch/getresult?jobid=";
  /**
   * The constant JSCODE_TO_SESSION.
   */
  String JSCODE_TO_SESSION = "/cgi-bin/miniprogram/jscode2session";
  /**
   * The constant GET_TOKEN.
   */
  String GET_TOKEN = "/cgi-bin/gettoken?corpid=%s&corpsecret=%s";
  /**
   * The constant WEBHOOK_SEND.
   */
  String WEBHOOK_SEND = "/cgi-bin/webhook/send?key=";
  /**
   * 群机器人文件上传接口.
   */
  String WEBHOOK_UPLOAD_MEDIA = "/cgi-bin/webhook/upload_media";

  /** 第三方应用智慧硬件接口。 */
  interface DeviceData {
    /** 获取门禁通行原始数据。 */
    String GET_ACCESS_CONTROL_DATA = "/cgi-bin/devicedata/get_accesscontrol_data";

    /** 获取考勤打卡原始数据。 */
    String GET_CHECKIN_DATA = "/cgi-bin/devicedata/get_checkin_data";

    /** 获取温度检测原始数据。 */
    String GET_TEMPERATURE_DATA = "/cgi-bin/devicedata/get_temperature_data";

    /** 读取门禁通行规则。 */
    String GET_ACCESS_CONTROL_RULE = "/cgi-bin/devicedata/get_accesscontrol_rule";

    /** 写入门禁通行规则。 */
    String ADD_ACCESS_CONTROL_RULE = "/cgi-bin/devicedata/add_accesscontrol_rule";

    /** 修改门禁通行规则。 */
    String MOD_ACCESS_CONTROL_RULE = "/cgi-bin/devicedata/mod_accesscontrol_rule";

    /** 删除门禁通行规则。 */
    String DEL_ACCESS_CONTROL_RULE = "/cgi-bin/devicedata/del_accesscontrol_rule";

    /** 获取硬件授权结果。 */
    String GET_AUTH_INFO = "/cgi-bin/devicedata/get_auth_info";
  }

  /**
   * 消息推送相关接口
   * https://work.weixin.qq.com/api/doc/90000/90135/90235
   */
  interface Message {

    /**
     * 发送应用消息
     */
    String MESSAGE_SEND = "/cgi-bin/message/send";

    /**
     * 查询应用消息发送统计
     */
    String GET_STATISTICS = "/cgi-bin/message/get_statistics";

    /**
     * 发送「学校通知」
     * https://developer.work.weixin.qq.com/document/path/92321
     */
    String EXTERNAL_CONTACT_MESSAGE_SEND = "/cgi-bin/externalcontact/message/send";

    /**
     * 撤回应用消息
     * https://developer.work.weixin.qq.com/document/path/94867
     */
    String MESSAGE_RECALL = "/cgi-bin/message/recall";

    /**
     * 互联企业发送应用消息
     * https://developer.work.weixin.qq.com/document/path/90250
     */
    String LINKEDCORP_MESSAGE_SEND = "/cgi-bin/linkedcorp/message/send";

  }

  /**
   * The interface Agent.
   */
  interface Agent {
    /**
     * The constant AGENT_GET.
     */
    String AGENT_GET = "/cgi-bin/agent/get?agentid=%d";
    /**
     * The constant AGENT_SET.
     */
    String AGENT_SET = "/cgi-bin/agent/set";
    /**
     * The constant AGENT_LIST.
     */
    String AGENT_LIST = "/cgi-bin/agent/list";
    /**
     * The constant AGENT_GET_ADMIN_LIST.
     */
    String AGENT_GET_ADMIN_LIST = "/cgi-bin/agent/get_admin_list";
    /**
     * 设置历史已授权应用成员敏感信息迁移完成.
     */
    String SET_APP_MIGRATE_FLAG = "/cgi-bin/agent/set_app_migrate_flag";
    /**
     * 读取历史已授权应用成员敏感信息迁移状态.
     */
    String GET_APP_MIGRATE_FLAG = "/cgi-bin/agent/get_app_migrate_flag";
  }

  /**
   * The interface Work bench.
   */
  interface WorkBench {
    /** 获取应用在成员工作台展示的数据。 */
    String WORKBENCH_DATA_GET = "/cgi-bin/agent/get_workbench_data";

    /**
     * The constant WORKBENCH_TEMPLATE_SET.
     */
    String WORKBENCH_TEMPLATE_SET = "/cgi-bin/agent/set_workbench_template";
    /**
     * The constant WORKBENCH_TEMPLATE_GET.
     */
    String WORKBENCH_TEMPLATE_GET = "/cgi-bin/agent/get_workbench_template";
    /**
     * The constant WORKBENCH_DATA_SET.
     */
    String WORKBENCH_DATA_SET = "/cgi-bin/agent/set_workbench_data";
    /**
     * The constant WORKBENCH_BATCH_DATA_SET.
     */
    String WORKBENCH_BATCH_DATA_SET = "/cgi-bin/agent/batch_set_workbench_data";
  }

  /**
   * The interface O auth 2.
   */
  interface OAuth2 {
    /**
     * The constant GET_USER_INFO.
     */
    String GET_USER_INFO = "/cgi-bin/user/getuserinfo?code=%s&agentid=%d";
    /**
     * The constant GET_SCHOOL_USER_INFO.
     */
    String GET_SCHOOL_USER_INFO = "/cgi-bin/school/getuserinfo?code=%s";
    /**
     * The constant GET_USER_DETAIL.
     */
    String GET_USER_DETAIL = "/cgi-bin/auth/getuserdetail";
    /**
     * The constant URL_OAUTH2_AUTHORIZE.
     */
    String URL_OAUTH2_AUTHORIZE = "https://open.weixin.qq.com/connect/oauth2/authorize";
    /**
     * The constant GET_USER_INFO without agentId.
     */
    String GET_USER_AUTH_INFO = "/cgi-bin/auth/getuserinfo?code=%s";
    /**
     * The constant GET_TFA_INFO.
     */
    String GET_TFA_INFO = "/cgi-bin/auth/get_tfa_info";
  }

  /**
   * The interface Chat.
   */
  interface Chat {
    /**
     * The constant APPCHAT_CREATE.
     */
    String APPCHAT_CREATE = "/cgi-bin/appchat/create";
    /**
     * The constant APPCHAT_UPDATE.
     */
    String APPCHAT_UPDATE = "/cgi-bin/appchat/update";
    /**
     * The constant APPCHAT_GET_CHATID.
     */
    String APPCHAT_GET_CHATID = "/cgi-bin/appchat/get?chatid=";
    /**
     * The constant APPCHAT_SEND.
     */
    String APPCHAT_SEND = "/cgi-bin/appchat/send";
  }

  /**
   * The interface Department.
   */
  interface Department {
    /**
     * The constant DEPARTMENT_CREATE.
     */
    String DEPARTMENT_CREATE = "/cgi-bin/department/create";
    /**
     * The constant DEPARTMENT_UPDATE.
     */
    String DEPARTMENT_UPDATE = "/cgi-bin/department/update";
    /**
     * The constant DEPARTMENT_GET.
     */
    String DEPARTMENT_GET = "/cgi-bin/department/get?id=%d";
    /**
     * The constant DEPARTMENT_DELETE.
     */
    String DEPARTMENT_DELETE = "/cgi-bin/department/delete?id=%d";
    /**
     * The constant DEPARTMENT_LIST.
     */
    String DEPARTMENT_LIST = "/cgi-bin/department/list";
    /**
     * The constant DEPARTMENT_SIMPLE_LIST.
     */
    String DEPARTMENT_SIMPLE_LIST = "/cgi-bin/department/simplelist";
  }

  /**
   * The interface Media.
   */
  interface Media {
    /**
     * The constant MEDIA_GET.
     */
    String MEDIA_GET = "/cgi-bin/media/get";
    /**
     * The constant MEDIA_UPLOAD.
     */
    String MEDIA_UPLOAD = "/cgi-bin/media/upload?type=";
    /**
     * The constant IMG_UPLOAD.
     */
    String IMG_UPLOAD = "/cgi-bin/media/uploadimg";
    /**
     * The constant JSSDK_MEDIA_GET.
     */
    String JSSDK_MEDIA_GET = "/cgi-bin/media/get/jssdk";

    /** The constant GET_UPLOAD_BY_URL_RESULT. */
    String GET_UPLOAD_BY_URL_RESULT = "/cgi-bin/media/get_upload_by_url_result";

    /** The constant UPLOAD_BY_URL. */
    String UPLOAD_BY_URL = "/cgi-bin/media/upload_by_url";
  }

  /**
   * The interface Menu.
   */
  interface Menu {
    /**
     * The constant MENU_CREATE.
     */
    String MENU_CREATE = "/cgi-bin/menu/create?agentid=%d";
    /**
     * The constant MENU_DELETE.
     */
    String MENU_DELETE = "/cgi-bin/menu/delete?agentid=%d";
    /**
     * The constant MENU_GET.
     */
    String MENU_GET = "/cgi-bin/menu/get?agentid=%d";
  }

  /**
   * The interface Oa.
   */
  interface Oa {
    /** 删除智能表格成员额外权限规则。 */
    String WEDOC_SMARTSHEET_DELETE_RULE = "/cgi-bin/wedoc/smartsheet/content_priv/delete_rule";

    /** 更新智能表格额外权限规则的成员。 */
    String WEDOC_SMARTSHEET_MOD_RULE_MEMBER = "/cgi-bin/wedoc/smartsheet/content_priv/mod_rule_member";

    /** 新增智能表格成员额外权限规则。 */
    String WEDOC_SMARTSHEET_CREATE_RULE = "/cgi-bin/wedoc/smartsheet/content_priv/create_rule";

    /** 更新智能表格子表权限。 */
    String WEDOC_SMARTSHEET_UPDATE_SHEET_PRIV = "/cgi-bin/wedoc/smartsheet/content_priv/update_sheet_priv";

    /** 查询智能表格子表权限。 */
    String WEDOC_SMARTSHEET_GET_SHEET_PRIV = "/cgi-bin/wedoc/smartsheet/content_priv/get_sheet_priv";

    /** 文档批量撤销高级功能账号。 */
    String WEDOC_VIP_BATCH_DEL = "/cgi-bin/wedoc/vip/batch_del";

    /** 文档分页查询高级功能账号。 */
    String WEDOC_VIP_LIST = "/cgi-bin/wedoc/vip/list";

    /** 分配文档高级功能账号。 */
    String WEDOC_VIP_BATCH_ADD = "/cgi-bin/wedoc/vip/batch_add";

    /**
     * 打卡
     * https://developer.work.weixin.qq.com/document/path/94204
     */
    String GET_CORP_CHECKIN_OPTION = "/cgi-bin/checkin/getcorpcheckinoption";
    /**
     * The constant GET_CHECKIN_DATA.
     */
    String GET_CHECKIN_DATA = "/cgi-bin/checkin/getcheckindata";
    /**
     * The constant GET_CHECKIN_OPTION.
     */
    String GET_CHECKIN_OPTION = "/cgi-bin/checkin/getcheckinoption";
    /**
     * The constant GET_CHECKIN_DAY_DATA.
     */
    String GET_CHECKIN_DAY_DATA = "/cgi-bin/checkin/getcheckin_daydata";
    /**
     * The constant GET_CHECKIN_MONTH_DATA.
     */
    String GET_CHECKIN_MONTH_DATA = "/cgi-bin/checkin/getcheckin_monthdata";
    /**
     * The constant GET_CHECKIN_SCHEDULE_DATA.
     */
    String GET_CHECKIN_SCHEDULE_DATA = "/cgi-bin/checkin/getcheckinschedulist";
    /**
     * The constant SET_CHECKIN_SCHEDULE_DATA.
     */
    String SET_CHECKIN_SCHEDULE_DATA = "/cgi-bin/checkin/setcheckinschedulist";
    /**
     * The constant ADD_CHECK_IN_USER_FACE.
     */
    String ADD_CHECK_IN_USER_FACE = "/cgi-bin/checkin/addcheckinuserface";
    /** 创建打卡规则。 */
    String ADD_CHECKIN_OPTION = "/cgi-bin/checkin/add_checkin_option";
    /** 修改打卡规则。 */
    String UPDATE_CHECKIN_OPTION = "/cgi-bin/checkin/update_checkin_option";
    /** 清空打卡规则数组元素。 */
    String CLEAR_CHECKIN_OPTION_ARRAY_FIELD = "/cgi-bin/checkin/clear_checkin_option_array_field";
    /** 删除打卡规则。 */
    String DEL_CHECKIN_OPTION = "/cgi-bin/checkin/del_checkin_option";
    /** 为打卡人员补卡（95803）。 */
    String PUNCH_CORRECTION = "/cgi-bin/checkin/punch_correction";
    /** 添加打卡记录（99647）。 */
    String ADD_CHECKIN_RECORD = "/cgi-bin/checkin/add_checkin_record";
    /** 获取设备打卡数据（94126）。 */
    String GET_HARDWARE_CHECKIN_DATA = "/cgi-bin/hardware/get_hardware_checkin_data";
    /** 批量获取汇报记录单号（93393）。 */
    String JOURNAL_GET_RECORD_LIST = "/cgi-bin/oa/journal/get_record_list";
    /** 获取汇报记录详情（93394）。 */
    String JOURNAL_GET_RECORD_DETAIL = "/cgi-bin/oa/journal/get_record_detail";
    /** 获取汇报统计数据（93395）。 */
    String JOURNAL_GET_STAT_LIST = "/cgi-bin/oa/journal/get_stat_list";
    /** 下载汇报关联微盘文件（98021）。 */
    String JOURNAL_DOWNLOAD_WEDRIVE_FILE = "/cgi-bin/oa/journal/download_wedrive_file";

    /**
     * 审批
     * https://developer.work.weixin.qq.com/document/path/91956
     */
    String COPY_TEMPLATE = "/cgi-bin/oa/approval/copytemplate";
    /**
     * The constant GET_TEMPLATE_DETAIL.
     */
    String GET_TEMPLATE_DETAIL = "/cgi-bin/oa/gettemplatedetail";
    /**
     * The constant CREATE_TEMPLATE.
     */
    String CREATE_TEMPLATE = "/cgi-bin/oa/approval/create_template";
    /**
     * The constant CREATE_TEMPLATE.
     */
    String UPDATE_TEMPLATE = "/cgi-bin/oa/approval/update_template";
    /**
     * The constant APPLY_EVENT.
     */
    String APPLY_EVENT = "/cgi-bin/oa/applyevent";
    /**
     * The constant GET_APPROVAL_INFO.
     */
    String GET_APPROVAL_INFO = "/cgi-bin/oa/getapprovalinfo";
    /**
     * The constant GET_APPROVAL_DETAIL.
     */
    String GET_APPROVAL_DETAIL = "/cgi-bin/oa/getapprovaldetail";
    /**
     * The constant GET_APPROVAL_DATA.
     */
    String GET_APPROVAL_DATA = "/cgi-bin/corp/getapprovaldata";

    /**
     * The constant GET_CORP_CONF.
     */
    String GET_CORP_CONF = "/cgi-bin/oa/vacation/getcorpconf";
    /**
     * The constant GET_USER_VACATION_QUOTA.
     */
    String GET_USER_VACATION_QUOTA = "/cgi-bin/oa/vacation/getuservacationquota";
    /**
     * The constant SET_ONE_USER_QUOTA.
     */
    String SET_ONE_USER_QUOTA = "/cgi-bin/oa/vacation/setoneuserquota";

    /**
     * 公费电话
     * https://developer.work.weixin.qq.com/document/path/93662
     */
    String GET_DIAL_RECORD = "/cgi-bin/dial/get_dial_record";

    /**
     * 日程
     * https://developer.work.weixin.qq.com/document/path/93624
     */
    String CALENDAR_ADD = "/cgi-bin/oa/calendar/add";
    /**
     * The constant CALENDAR_UPDATE.
     */
    String CALENDAR_UPDATE = "/cgi-bin/oa/calendar/update";
    /**
     * The constant CALENDAR_GET.
     */
    String CALENDAR_GET = "/cgi-bin/oa/calendar/get";
    /**
     * The constant CALENDAR_DEL.
     */
    String CALENDAR_DEL = "/cgi-bin/oa/calendar/del";

    /**
     * The constant SCHEDULE_ADD.
     */
    String SCHEDULE_ADD = "/cgi-bin/oa/schedule/add";
    /**
     * The constant SCHEDULE_UPDATE.
     */
    String SCHEDULE_UPDATE = "/cgi-bin/oa/schedule/update";
    /**
     * The constant SCHEDULE_GET.
     */
    String SCHEDULE_GET = "/cgi-bin/oa/schedule/get";
    /**
     * The constant SCHEDULE_DEL.
     */
    String SCHEDULE_DEL = "/cgi-bin/oa/schedule/del";
    /**
     * The constant SCHEDULE_LIST.
     */
    String SCHEDULE_LIST = "/cgi-bin/oa/schedule/get_by_calendar";
    /**
     * 新增日程参与者（97721）。
     */
    String SCHEDULE_ADD_ATTENDEES = "/cgi-bin/oa/schedule/add_attendees";
    /**
     * 删除日程参与者（97722）。
     */
    String SCHEDULE_DEL_ATTENDEES = "/cgi-bin/oa/schedule/del_attendees";

    /**
     * 会议
     * https://developer.work.weixin.qq.com/document/path/93626
     */
    String MEETING_ADD = "/cgi-bin/meeting/create";
    /**
     * The constant MEETING_UPDATE.
     */
    String MEETING_UPDATE = "/cgi-bin/meeting/update";
    /**
     * The constant MEETING_CANCEL.
     */
    String MEETING_CANCEL = "/cgi-bin/meeting/cancel";
    /**
     * The constant MEETING_DETAIL.
     */
    String MEETING_DETAIL = "/cgi-bin/meeting/get_info";
    /**
     * The constant GET_USER_MEETING_ID.
     */
    String GET_USER_MEETING_ID = "/cgi-bin/meeting/get_user_meetingid";

    /** 获取用户专属参会链接。 */
    String MEETING_GET_CUSTOMER_SHORT_URLS = "/cgi-bin/meeting/get_customer_short_url";

    /** 获取实时会中成员列表。 */
    String MEETING_GET_REALTIME_ATTENDEES = "/cgi-bin/meeting/get_realtime_attendee_list";

    /** 修改成员在会中显示的昵称。 */
    String MEETING_SET_NICKNAMES = "/cgi-bin/meeting/realcontrol/set_nicknames";

    /** 获取网络研讨会报名信息。 */
    String MEETING_GET_WEBINAR_ENROLLMENTS = "/cgi-bin/meeting/webinar/enroll/list";

    /** 获取会议报名信息。 */
    String MEETING_GET_ENROLLMENTS = "/cgi-bin/meeting/enroll/list";

    /** 获取Rooms会议室下的会议列表。 */
    String MEETING_GET_ROOM_MEETINGS = "/cgi-bin/meeting/rooms/list_meetings";

    /** 获取已参会成员列表。 */
    String MEETING_GET_ATTENDEES = "/cgi-bin/meeting/get_attendee_list";

    /** 获取会议成员报名 ID。 */
    String MEETING_GET_ENROLLMENT_IDS = "/cgi-bin/meeting/enroll/query_by_tmp_openid";

    /** 获取网络研讨会成员报名 ID。 */
    String MEETING_GET_WEBINAR_ENROLLMENT_IDS = "/cgi-bin/meeting/webinar/enroll/query_by_tmp_openid";

    /** 审批会议报名信息。 */
    String MEETING_APPROVE_ENROLLMENTS = "/cgi-bin/meeting/enroll/approve";

    /** 审批网络研讨会报名信息。 */
    String MEETING_APPROVE_WEBINAR_ENROLLMENTS = "/cgi-bin/meeting/webinar/enroll/approve";

    /** 删除会议报名信息。 */
    String MEETING_DELETE_ENROLLMENTS = "/cgi-bin/meeting/enroll/delete";

    /** 删除网络研讨会报名信息。 */
    String MEETING_DELETE_WEBINAR_ENROLLMENTS = "/cgi-bin/meeting/webinar/enroll/delete";

    /** 导入会议报名信息。 */
    String MEETING_IMPORT_ENROLLMENTS = "/cgi-bin/meeting/enroll/import";

    /** 导入网络研讨会报名信息。 */
    String MEETING_IMPORT_WEBINAR_ENROLLMENTS = "/cgi-bin/meeting/webinar/enroll/import";

    /** 获取会议报名配置。 */
    String MEETING_GET_ENROLLMENT_CONFIG = "/cgi-bin/meeting/enroll/get_config";

    /** 获取网络研讨会报名配置。 */
    String MEETING_GET_WEBINAR_ENROLLMENT_CONFIG = "/cgi-bin/meeting/webinar/enroll/get_config";

    /** 修改会议报名配置。 */
    String MEETING_SET_ENROLLMENT_CONFIG = "/cgi-bin/meeting/enroll/set_config";

    /** 修改网络研讨会报名配置。 */
    String MEETING_SET_WEBINAR_ENROLLMENT_CONFIG = "/cgi-bin/meeting/webinar/enroll/set_config";

    /** 创建用户专属参会链接。 */
    String MEETING_CREATE_CUSTOMER_SHORT_URL = "/cgi-bin/meeting/create_customer_short_url";

    /** 获取会议受邀成员列表。 */
    String MEETING_GET_INVITEES = "/cgi-bin/meeting/get_invitees";

    /** 更新会议受邀成员列表。 */
    String MEETING_SET_INVITEES = "/cgi-bin/meeting/set_invitees";

    /** 分配高级功能账号。 */
    String MEETING_SUBMIT_VIP_ASSIGNMENT = "/cgi-bin/meeting/vip/submit_batch_add_job";

    /** 查询分配高级功能账号结果。 */
    String MEETING_GET_VIP_ASSIGNMENT_RESULT = "/cgi-bin/meeting/vip/batch_add_job_result";

    /** 取消高级功能账号。 */
    String MEETING_SUBMIT_VIP_REVOCATION = "/cgi-bin/meeting/vip/submit_batch_del_job";

    /** 查询取消高级功能账号结果。 */
    String MEETING_GET_VIP_REVOCATION_RESULT = "/cgi-bin/meeting/vip/batch_del_job_result";

    /** 获取高级功能账号列表。 */
    String MEETING_LIST_VIP_USERS = "/cgi-bin/meeting/vip/list";

    /** 获取会议发起记录。 */
    String MEETING_GET_START_RECORDS = "/cgi-bin/meeting/statistics/get_start_list";

    /** 获取实时等候室成员列表。 */
    String MEETING_GET_WAITING_ROOM_USERS = "/cgi-bin/meeting/waitingroom/get_current_user_list";

    /** 获取等候室成员记录。 */
    String MEETING_GET_WAITING_ROOM_HISTORY = "/cgi-bin/meeting/waitingroom/get_user_list";

    /** 获取成员设备是否入会。 */
    String MEETING_CHECK_DEVICES_IN_MEETING = "/cgi-bin/meeting/check_device_in_meeting";

    /** 获取会议嘉宾列表。 */
    String MEETING_GET_GUESTS = "/cgi-bin/meeting/get_guests";

    /** 更新会议嘉宾列表。 */
    String MEETING_SET_GUESTS = "/cgi-bin/meeting/set_guests";

    /** 获取会议健康度。 */
    String MEETING_GET_QUALITY = "/cgi-bin/meeting/get_quality";

    /** 管理会中设置。 */
    String MEETING_UPDATE_IN_MEETING_SETTINGS = "/cgi-bin/meeting/realcontrol/set";

    /** 管理联席主持人。 */
    String MEETING_SET_CO_HOST = "/cgi-bin/meeting/realcontrol/set_cohost";

    /** 静音成员。 */
    String MEETING_MUTE_USER = "/cgi-bin/meeting/realcontrol/mute_user";

    /** 关闭或开启成员视频。 */
    String MEETING_SWITCH_USER_VIDEO = "/cgi-bin/meeting/realcontrol/switch_user_video";

    /** 关闭成员屏幕共享。 */
    String MEETING_CLOSE_SCREEN_SHARE = "/cgi-bin/meeting/realcontrol/close_screen_share";

    /** 管理等候室成员。 */
    String MEETING_MANAGE_WAITING_ROOM_USERS = "/cgi-bin/meeting/realcontrol/manage_waiting_room_users";

    /** 移出成员。 */
    String MEETING_KICK_OUT_USERS = "/cgi-bin/meeting/realcontrol/kickout_users";

    /** 结束会议。 */
    String MEETING_DISMISS = "/cgi-bin/meeting/realcontrol/dismiss";

    /** 获取会议录制列表。 */
    String MEETING_LIST_RECORDINGS = "/cgi-bin/meeting/record/list";

    /** 获取录制文件访问统计。 */
    String MEETING_GET_RECORD_STATISTICS = "/cgi-bin/meeting/record/get_statistics";

    /** 修改会议录制共享设置。 */
    String MEETING_UPDATE_RECORD_SHARING = "/cgi-bin/meeting/record/update_sharing_config";

    /** 删除会议录制。 */
    String MEETING_DELETE_RECORDING = "/cgi-bin/meeting/record/delete";

    /** 删除单个录制文件。 */
    String MEETING_DELETE_RECORD_FILE = "/cgi-bin/meeting/record/delete_file";

    /** 获取单个录制文件详情。 */
    String MEETING_GET_RECORD_FILE = "/cgi-bin/meeting/record/get_file";

    /** 获取会议录制地址。 */
    String MEETING_GET_RECORD_FILE_LIST = "/cgi-bin/meeting/record/get_file_list";

    /** 获取录制转写段落信息。 */
    String MEETING_GET_TRANSCRIPT_PARAGRAPHS = "/cgi-bin/meeting/record/transcript/get_paragraph_list";

    /** 获取录制转写详情。 */
    String MEETING_GET_TRANSCRIPT_DETAIL = "/cgi-bin/meeting/record/transcript/get_detail";

    /** 获取录制转写搜索结果。 */
    String MEETING_SEARCH_TRANSCRIPT = "/cgi-bin/meeting/record/transcript/search";

    /** 预定Rooms会议室。 */
    String MEETING_BOOK_ROOMS = "/cgi-bin/meeting/rooms/book";

    /** 释放Rooms会议室。 */
    String MEETING_RELEASE_ROOMS = "/cgi-bin/meeting/rooms/release";

    /** 获取Rooms会议室列表。 */
    String MEETING_LIST_ROOMS = "/cgi-bin/meeting/rooms/list";

    /** 获取Rooms会议室详情。 */
    String MEETING_GET_ROOM_INFO = "/cgi-bin/meeting/rooms/get_info";

    /** 获取Rooms会议室配置项。 */
    String MEETING_GET_ROOM_CONFIG = "/cgi-bin/meeting/rooms/get_config";

    /** 获取设备列表。 */
    String MEETING_LIST_ROOM_DEVICES = "/cgi-bin/meeting/rooms/list_devices";

    /** 获取控制器列表。 */
    String MEETING_LIST_ROOM_CONTROLLERS = "/cgi-bin/meeting/rooms/list_controllers";

    /** 获取Rooms会议室资源。 */
    String MEETING_GET_ROOM_INVENTORY = "/cgi-bin/meeting/rooms/get_inventory";

    /** 呼叫Rooms会议室。 */
    String MEETING_CALL_ROOM = "/cgi-bin/meeting/rooms/call";

    /** 取消呼叫Rooms会议室。 */
    String MEETING_CANCEL_ROOM_CALL = "/cgi-bin/meeting/rooms/cancel_call";

    /** 获取Rooms会议室应答状态。 */
    String MEETING_GET_ROOM_RESPONSE = "/cgi-bin/meeting/rooms/get_response_status";

    /** 获取 MRA 状态信息。 */
    String MEETING_GET_MRA_STATUS = "/cgi-bin/meeting/mra/query_status";

    /** 切换 MRA 默认布局。 */
    String MEETING_SET_MRA_DEFAULT_LAYOUT = "/cgi-bin/meeting/mra/set_default_layout";

    /** 设置 MRA 举手或手放下。 */
    String MEETING_SET_MRA_RAISE_HAND = "/cgi-bin/meeting/mra/set_raise_hand";

    /** 挂断 MRA 呼叫。 */
    String MEETING_HANG_UP_MRA = "/cgi-bin/meeting/mra/hangup";

    /** 批量外呼。 */
    String MEETING_CALL_OUT = "/cgi-bin/meeting/phone/callout";

    /** 获取会议的外呼状态。 */
    String MEETING_GET_CALLOUT_STATUS = "/cgi-bin/meeting/phone/get_callout_status";

    /** 获取电话入会的成员ID。 */
    String MEETING_GET_PHONE_MEMBER_IDS = "/cgi-bin/meeting/phone/get_tmp_openid";

    /** 创建会议投票主题。 */
    String MEETING_CREATE_POLL_THEME = "/cgi-bin/meeting/poll/create_theme";

    /** 修改会议投票主题。 */
    String MEETING_UPDATE_POLL_THEME = "/cgi-bin/meeting/poll/update_theme";

    /** 获取会议投票列表。 */
    String MEETING_LIST_POLLS = "/cgi-bin/meeting/poll/get_poll_list";

    /** 获取会议投票主题信息。 */
    String MEETING_GET_POLL_THEME = "/cgi-bin/meeting/poll/get_theme_info";

    /** 获取会议投票详情。 */
    String MEETING_GET_POLL_DETAIL = "/cgi-bin/meeting/poll/get_poll_detail";

    /** 删除会议投票。 */
    String MEETING_DELETE_POLL = "/cgi-bin/meeting/poll/delete";

    /** 发起会议投票。 */
    String MEETING_START_POLL = "/cgi-bin/meeting/poll/start";

    /** 结束会议投票。 */
    String MEETING_FINISH_POLL = "/cgi-bin/meeting/poll/finish";

    /** 创建网络研讨会。 */
    String MEETING_CREATE_WEBINAR = "/cgi-bin/meeting/webinar/create";

    /** 修改网络研讨会。 */
    String MEETING_UPDATE_WEBINAR = "/cgi-bin/meeting/webinar/update";

    /** 取消网络研讨会。 */
    String MEETING_CANCEL_WEBINAR = "/cgi-bin/meeting/webinar/cancel";

    /** 获取网络研讨会详情。 */
    String MEETING_GET_WEBINAR = "/cgi-bin/meeting/webinar/get";

    /** 获取网络研讨会嘉宾列表。 */
    String MEETING_GET_WEBINAR_GUESTS = "/cgi-bin/meeting/webinar/list_guest";

    /** 更新网络研讨会嘉宾列表。 */
    String MEETING_SET_WEBINAR_GUESTS = "/cgi-bin/meeting/webinar/update_guest_list";

    /** 管理网络研讨会暖场配置。 */
    String MEETING_UPDATE_WEBINAR_WARM_UP = "/cgi-bin/meeting/webinar/update_warm_up";

    /** 获取布局模板列表。 */
    String MEETING_LIST_LAYOUT_TEMPLATES = "/cgi-bin/meeting/layout/list_template";

    /** 添加会议基础布局。 */
    String MEETING_ADD_BASIC_LAYOUTS = "/cgi-bin/meeting/layout/add";

    /** 修改会议基础布局。 */
    String MEETING_UPDATE_BASIC_LAYOUT = "/cgi-bin/meeting/layout/update";

    /** 添加会议高级布局。 */
    String MEETING_ADD_ADVANCED_LAYOUTS = "/cgi-bin/meeting/advanced_layout/add";

    /** 修改会议高级布局。 */
    String MEETING_UPDATE_ADVANCED_LAYOUT = "/cgi-bin/meeting/advanced_layout/update";

    /** 设置会议默认布局。 */
    String MEETING_SET_DEFAULT_LAYOUT = "/cgi-bin/meeting/layout/set_default";

    /** 设置高级布局。 */
    String MEETING_APPLY_ADVANCED_LAYOUT = "/cgi-bin/meeting/advanced_layout/apply";

    /** 获取会议布局列表。 */
    String MEETING_LIST_LAYOUTS = "/cgi-bin/meeting/advanced_layout/list";

    /** 获取用户布局。 */
    String MEETING_GET_USER_LAYOUT = "/cgi-bin/meeting/advanced_layout/get_user_layout";

    /** 批量删除布局。 */
    String MEETING_DELETE_LAYOUTS = "/cgi-bin/meeting/advanced_layout/batch_delete";

    /** 添加会议背景。 */
    String MEETING_ADD_BACKGROUNDS = "/cgi-bin/meeting/layout/add_background";

    /** 设置会议默认背景。 */
    String MEETING_SET_DEFAULT_BACKGROUND = "/cgi-bin/meeting/layout/set_default_background";

    /** 获取会议背景列表。 */
    String MEETING_LIST_BACKGROUNDS = "/cgi-bin/meeting/layout/list_background";

    /** 删除会议背景。 */
    String MEETING_DELETE_BACKGROUND = "/cgi-bin/meeting/layout/delete_background";

    /** 批量删除会议背景。 */
    String MEETING_DELETE_BACKGROUNDS = "/cgi-bin/meeting/layout/batch_delete_background";

    /**
     * 会议室
     * https://developer.work.weixin.qq.com/document/path/93624
     */
    String MEETINGROOM_ADD = "/cgi-bin/oa/meetingroom/add";
    /**
     * The constant MEETINGROOM_LIST.
     */
    String MEETINGROOM_LIST = "/cgi-bin/oa/meetingroom/list";
    /**
     * The constant MEETINGROOM_EDIT.
     */
    String MEETINGROOM_EDIT = "/cgi-bin/oa/meetingroom/edit";
    /**
     * The constant MEETINGROOM_DEL.
     */
    String MEETINGROOM_DEL = "/cgi-bin/oa/meetingroom/del";
    /**
     * The constant MEETINGROOM_GET_BOOKING_INFO.
     */
    String MEETINGROOM_GET_BOOKING_INFO = "/cgi-bin/oa/meetingroom/get_booking_info";
    /**
     * The constant MEETINGROOM_BOOK.
     */
    String MEETINGROOM_BOOK = "/cgi-bin/oa/meetingroom/book";
    /**
     * The constant MEETINGROOM_BOOK_BY_SCHEDULE.
     */
    String MEETINGROOM_BOOK_BY_SCHEDULE = "/cgi-bin/oa/meetingroom/book_by_schedule";
    /**
     * The constant MEETINGROOM_BOOK_BY_MEETING.
     */
    String MEETINGROOM_BOOK_BY_MEETING = "/cgi-bin/oa/meetingroom/book_by_meeting";
    /**
     * The constant MEETINGROOM_CANCEL_BOOK.
     */
    String MEETINGROOM_CANCEL_BOOK = "/cgi-bin/oa/meetingroom/cancel_book";
    /**
     * The constant MEETINGROOM_BOOKINFO_GET.
     */
    String MEETINGROOM_BOOKINFO_GET = "/cgi-bin/oa/meetingroom/bookinfo/get";

    /** 微盘批量分配高级功能账号。 */
    String WEDRIVE_VIP_BATCH_ADD = "/cgi-bin/wedrive/vip/batch_add";

    /** 微盘批量撤销高级功能账号。 */
    String WEDRIVE_VIP_BATCH_DEL = "/cgi-bin/wedrive/vip/batch_del";

    /** 微盘分页查询高级功能账号。 */
    String WEDRIVE_VIP_LIST = "/cgi-bin/wedrive/vip/list";

    /**
     * 微盘
     * https://developer.work.weixin.qq.com/document/path/93654
     */
    String SPACE_CREATE = "/cgi-bin/wedrive/space_create";
    /**
     * The constant SPACE_RENAME.
     */
    String SPACE_RENAME = "/cgi-bin/wedrive/space_rename";
    /**
     * The constant SPACE_DISMISS.
     */
    String SPACE_DISMISS = "/cgi-bin/wedrive/space_dismiss";
    /**
     * The constant SPACE_INFO.
     */
    String SPACE_INFO = "/cgi-bin/wedrive/space_info";
    /**
     * The constant SPACE_ACL_ADD.
     */
    String SPACE_ACL_ADD = "/cgi-bin/wedrive/space_acl_add";
    /**
     * The constant SPACE_ACL_DEL.
     */
    String SPACE_ACL_DEL = "/cgi-bin/wedrive/space_acl_del";
    /**
     * The constant SPACE_SETTING.
     */
    String SPACE_SETTING = "/cgi-bin/wedrive/space_setting";
    /**
     * The constant SPACE_SHARE.
     */
    String SPACE_SHARE = "/cgi-bin/wedrive/space_share";
    /**
     * The constant FILE_LIST.
     */
    String FILE_LIST = "/cgi-bin/wedrive/file_list";
    /**
     * The constant FILE_UPLOAD.
     */
    String FILE_UPLOAD = "/cgi-bin/wedrive/file_upload";
    /**
     * The constant FILE_DOWNLOAD.
     */
    String FILE_DOWNLOAD = "/cgi-bin/wedrive/file_download";
    /**
     * The constant FILE_RENAME.
     */
    String FILE_RENAME = "/cgi-bin/wedrive/file_rename";
    /**
     * The constant FILE_CREATE.
     */
    String FILE_CREATE = "/cgi-bin/wedrive/file_create";
    /**
     * The constant FILE_MOVE.
     */
    String FILE_MOVE = "/cgi-bin/wedrive/file_move";
    /**
     * The constant FILE_DELETE.
     */
    String FILE_DELETE = "/cgi-bin/wedrive/file_delete";
    /**
     * The constant FILE_INFO.
     */
    String FILE_INFO = "/cgi-bin/wedrive/file_info";
    /**
     * The constant FILE_ACL_ADD.
     */
    String FILE_ACL_ADD = "/cgi-bin/wedrive/file_acl_add";
    /**
     * The constant FILE_ACL_DEL.
     */
    String FILE_ACL_DEL = "/cgi-bin/wedrive/file_acl_del";
    /**
     * The constant FILE_SETTING.
     */
    String FILE_SETTING = "/cgi-bin/wedrive/file_setting";

    /** 修改文件安全设置。 */
    String FILE_SECURE_SETTING = "/cgi-bin/wedrive/file_secure_setting";

    /** 新版获取空间信息（97878）。 */
    String NEW_SPACE_INFO = "/cgi-bin/wedrive/new_space_info";

    /** 获取文件权限信息（97891）。 */
    String GET_FILE_PERMISSION = "/cgi-bin/wedrive/get_file_permission";

    /** 获取微盘专业版信息（95856）。 */
    String MNG_PRO_INFO = "/cgi-bin/wedrive/mng_pro_info";

    /** 获取微盘容量信息（95856）。 */
    String MNG_CAPACITY = "/cgi-bin/wedrive/mng_capacity";

    /** 微盘分块上传初始化（98004）。 */
    String FILE_UPLOAD_INIT = "/cgi-bin/wedrive/file_upload_init";

    /** 微盘分块上传分片（98004）。 */
    String FILE_UPLOAD_PART = "/cgi-bin/wedrive/file_upload_part";

    /** 微盘分块上传完成（98004）。 */
    String FILE_UPLOAD_FINISH = "/cgi-bin/wedrive/file_upload_finish";
    /**
     * The constant FILE_SHARE.
     */
    String FILE_SHARE = "/cgi-bin/wedrive/file_share";

    /**
     * 审批流程引擎
     * https://developer.work.weixin.qq.com/document/path/90269
     */
    String GET_OPEN_APPROVAL_DATA = "/cgi-bin/corp/getopenapprovaldata";

    /**
     * 文档
     * https://developer.work.weixin.qq.com/document/path/97392
     */
    /**
     * The constant WEDOC_CREATE_DOC.
     */
    String WEDOC_CREATE_DOC = "/cgi-bin/wedoc/create_doc";
    /**
     * The constant WEDOC_RENAME_DOC.
     */
    String WEDOC_RENAME_DOC = "/cgi-bin/wedoc/rename_doc";
    /**
     * The constant WEDOC_DEL_DOC.
     */
    String WEDOC_DEL_DOC = "/cgi-bin/wedoc/del_doc";
    /**
     * The constant WEDOC_GET_DOC_BASE_INFO.
     */
    String WEDOC_GET_DOC_BASE_INFO = "/cgi-bin/wedoc/get_doc_base_info";
    /**
     * The constant WEDOC_DOC_SHARE.
     */
    String WEDOC_DOC_SHARE = "/cgi-bin/wedoc/doc_share";
    /**
     * The constant WEDOC_DOC_GET_AUTH.
     */
    String WEDOC_DOC_GET_AUTH = "/cgi-bin/wedoc/doc_get_auth";
    /**
     * The constant WEDOC_MOD_DOC_JOIN_RULE.
     */
    String WEDOC_MOD_DOC_JOIN_RULE = "/cgi-bin/wedoc/mod_doc_join_rule";
    /**
     * The constant WEDOC_MOD_DOC_MEMBER.
     */
    String WEDOC_MOD_DOC_MEMBER = "/cgi-bin/wedoc/mod_doc_member";
    /**
     * The constant WEDOC_MOD_DOC_SAFETY_SETTING.
     */
    String WEDOC_MOD_DOC_SAFETY_SETTING = "/cgi-bin/wedoc/mod_doc_safty_setting";

    /**
     * @deprecated Use {@link #WEDOC_MOD_DOC_SAFETY_SETTING} instead.
     */
    @Deprecated
    String WEDOC_MOD_DOC_SAFTY_SETTING = WEDOC_MOD_DOC_SAFETY_SETTING;
    /**
     * The constant WEDOC_CREATE_FORM.
     */
    String WEDOC_CREATE_FORM = "/cgi-bin/wedoc/create_collect";
    /**
     * 创建收集表（标准路径）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/97462
     */
    String WEDOC_CREATE_FORM_URL = "/cgi-bin/wedoc/create_form";
    /**
     * The constant WEDOC_MODIFY_FORM.
     */
    String WEDOC_MODIFY_FORM = "/cgi-bin/wedoc/modify_collect";
    /**
     * 编辑收集表（标准路径）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/97816
     */
    String WEDOC_MODIFY_FORM_URL = "/cgi-bin/wedoc/modify_form";
    /**
     * The constant WEDOC_GET_FORM_INFO.
     */
    String WEDOC_GET_FORM_INFO = "/cgi-bin/wedoc/get_form_info";
    /**
     * The constant WEDOC_GET_FORM_STATISTIC.
     */
    String WEDOC_GET_FORM_STATISTIC = "/cgi-bin/wedoc/get_form_statistic";
    /**
     * The constant WEDOC_GET_FORM_ANSWER.
     */
    String WEDOC_GET_FORM_ANSWER = "/cgi-bin/wedoc/get_form_answer";

    /**
     * The constant WEDOC_SPREADSHEET_BATCH_UPDATE.
     */
    String WEDOC_SPREADSHEET_BATCH_UPDATE = "/cgi-bin/wedoc/spreadsheet/batch_update";

    /**
     * The constant WEDOC_SPREADSHEET_GET_SHEET_PROPERTIES.
     */
    String WEDOC_SPREADSHEET_GET_SHEET_PROPERTIES = "/cgi-bin/wedoc/spreadsheet/get_sheet_properties";

    /**
     * The constant WEDOC_SPREADSHEET_GET_SHEET_RANGE_DATA.
     */
    String WEDOC_SPREADSHEET_GET_SHEET_RANGE_DATA = "/cgi-bin/wedoc/spreadsheet/get_sheet_range_data";

    /**
     * The constant WEDOC_GET_DOC_DATA.
     */
    String WEDOC_GET_DOC_DATA = "/cgi-bin/wedoc/get_doc_data";

    /**
     * 获取文档数据（新版结构化文档树接口）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101161
     */
    String WEDOC_DOCUMENT_GET = "/cgi-bin/wedoc/document/get";

    /**
     * 编辑文档内容（新版批量更新接口）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/97626
     */
    String WEDOC_DOCUMENT_BATCH_UPDATE = "/cgi-bin/wedoc/document/batch_update";

    /**
     * 上传图片（新版 Base64 JSON 上传接口）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/99933
     */
    String WEDOC_IMAGE_UPLOAD = "/cgi-bin/wedoc/image_upload";

    /**
     * 上传文件（Base64 JSON 上传接口）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101870
     */
    String WEDOC_FILE_UPLOAD = "/cgi-bin/wedoc/file_upload";

    /**
     * 文档分块上传初始化.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101871
     */
    String WEDOC_FILE_UPLOAD_INIT = "/cgi-bin/wedoc/file_upload_init";

    /**
     * 文档分块上传分片.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101871
     */
    String WEDOC_FILE_UPLOAD_PART = "/cgi-bin/wedoc/file_upload_part";

    /**
     * 文档分块上传完成.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101871
     */
    String WEDOC_FILE_UPLOAD_FINISH = "/cgi-bin/wedoc/file_upload_finish";

    /**
     * The constant WEDOC_MOD_DOC.
     */
    String WEDOC_MOD_DOC = "/cgi-bin/wedoc/mod_doc";

    /**
     * The constant WEDOC_UPLOAD_DOC_IMAGE.
     */
    String WEDOC_UPLOAD_DOC_IMAGE = "/cgi-bin/wedoc/upload_doc_image";

    /**
     * The constant WEDOC_ADD_ADMIN.
     */
    String WEDOC_ADD_ADMIN = "/cgi-bin/wedoc/add_admin";

    /**
     * The constant WEDOC_DEL_ADMIN.
     */
    String WEDOC_DEL_ADMIN = "/cgi-bin/wedoc/del_admin";

    /**
     * The constant WEDOC_GET_ADMIN_LIST.
     */
    String WEDOC_GET_ADMIN_LIST = "/cgi-bin/wedoc/get_admin_list";

    /**
     * The constant WEDOC_SMARTSHEET_GET_SHEET_AUTH.
     */
    String WEDOC_SMARTSHEET_GET_SHEET_AUTH = "/cgi-bin/wedoc/smartsheet/get_sheet_auth";

    /**
     * The constant WEDOC_SMARTSHEET_MOD_SHEET_AUTH.
     */
    String WEDOC_SMARTSHEET_MOD_SHEET_AUTH = "/cgi-bin/wedoc/smartsheet/mod_sheet_auth";

    /**
     * The constant WEDOC_SMARTSHEET_GET_SHEET.
     */
    String WEDOC_SMARTSHEET_GET_SHEET = "/cgi-bin/wedoc/smartsheet/get_sheet";

    /**
     * The constant WEDOC_SMARTSHEET_ADD_SHEET.
     */
    String WEDOC_SMARTSHEET_ADD_SHEET = "/cgi-bin/wedoc/smartsheet/add_sheet";

    /**
     * The constant WEDOC_SMARTSHEET_DELETE_SHEET.
     */
    String WEDOC_SMARTSHEET_DELETE_SHEET = "/cgi-bin/wedoc/smartsheet/delete_sheet";

    /**
     * The constant WEDOC_SMARTSHEET_UPDATE_SHEET.
     */
    String WEDOC_SMARTSHEET_UPDATE_SHEET = "/cgi-bin/wedoc/smartsheet/update_sheet";

    /**
     * The constant WEDOC_SMARTSHEET_GET_VIEWS.
     */
    String WEDOC_SMARTSHEET_GET_VIEWS = "/cgi-bin/wedoc/smartsheet/get_views";

    /**
     * The constant WEDOC_SMARTSHEET_ADD_VIEW.
     */
    String WEDOC_SMARTSHEET_ADD_VIEW = "/cgi-bin/wedoc/smartsheet/add_view";

    /**
     * The constant WEDOC_SMARTSHEET_DELETE_VIEWS.
     */
    String WEDOC_SMARTSHEET_DELETE_VIEWS = "/cgi-bin/wedoc/smartsheet/delete_views";

    /**
     * The constant WEDOC_SMARTSHEET_UPDATE_VIEW.
     */
    String WEDOC_SMARTSHEET_UPDATE_VIEW = "/cgi-bin/wedoc/smartsheet/update_view";

    /**
     * The constant WEDOC_SMARTSHEET_GET_FIELDS.
     */
    String WEDOC_SMARTSHEET_GET_FIELDS = "/cgi-bin/wedoc/smartsheet/get_fields";

    /**
     * The constant WEDOC_SMARTSHEET_ADD_FIELDS.
     */
    String WEDOC_SMARTSHEET_ADD_FIELDS = "/cgi-bin/wedoc/smartsheet/add_fields";

    /**
     * The constant WEDOC_SMARTSHEET_DELETE_FIELDS.
     */
    String WEDOC_SMARTSHEET_DELETE_FIELDS = "/cgi-bin/wedoc/smartsheet/delete_fields";

    /**
     * The constant WEDOC_SMARTSHEET_UPDATE_FIELDS.
     */
    String WEDOC_SMARTSHEET_UPDATE_FIELDS = "/cgi-bin/wedoc/smartsheet/update_fields";

    /**
     * The constant WEDOC_SMARTSHEET_GET_RECORDS.
     */
    String WEDOC_SMARTSHEET_GET_RECORDS = "/cgi-bin/wedoc/smartsheet/get_records";

    /**
     * The constant WEDOC_SMARTSHEET_ADD_RECORDS.
     */
    String WEDOC_SMARTSHEET_ADD_RECORDS = "/cgi-bin/wedoc/smartsheet/add_records";

    /**
     * 智能表格工作表 Webhook 添加记录（无 access_token，按工作表 Webhook 地址调用）.
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101240
     */
    String WEDOC_SMARTSHEET_WEBHOOK = "/cgi-bin/wedoc/smartsheet/webhook";

    /**
     * The constant WEDOC_SMARTSHEET_DELETE_RECORDS.
     */
    String WEDOC_SMARTSHEET_DELETE_RECORDS = "/cgi-bin/wedoc/smartsheet/delete_records";

    /**
     * The constant WEDOC_SMARTSHEET_UPDATE_RECORDS.
     */
    String WEDOC_SMARTSHEET_UPDATE_RECORDS = "/cgi-bin/wedoc/smartsheet/update_records";

    /** 添加页面。 */
    String WEDOC_SMARTDOC_ADD_PAGE = "/cgi-bin/wedoc/smartdoc/add_page";
    /** 更新页面。 */
    String WEDOC_SMARTDOC_UPDATE_PAGE = "/cgi-bin/wedoc/smartdoc/update_page";
    /** 删除页面。 */
    String WEDOC_SMARTDOC_DELETE_PAGE = "/cgi-bin/wedoc/smartdoc/delete_page";
    /** 获取页面结构。 */
    String WEDOC_SMARTDOC_GET_PAGE_HIERARCHY = "/cgi-bin/wedoc/smartdoc/get_page_hierarchy";
    /** 添加内容块。 */
    String WEDOC_SMARTDOC_ADD_BLOCKS = "/cgi-bin/wedoc/smartdoc/add_blocks";
    /** 更新内容块。 */
    String WEDOC_SMARTDOC_UPDATE_BLOCKS = "/cgi-bin/wedoc/smartdoc/update_blocks";
    /** 删除内容块。 */
    String WEDOC_SMARTDOC_DELETE_BLOCKS = "/cgi-bin/wedoc/smartdoc/delete_blocks";
    /** 获取内容块列表。 */
    String WEDOC_SMARTDOC_GET_BLOCK_LIST = "/cgi-bin/wedoc/smartdoc/get_block_list";
    /** 提交 Markdown 导出任务。 */
    String WEDOC_SMARTDOC_EXPORT_TASK = "/cgi-bin/wedoc/smartdoc/export_task";
    /** 查询导出任务进度，完成后返回 Markdown。 */
    String WEDOC_SMARTDOC_GET_EXPORT_RESULT = "/cgi-bin/wedoc/smartdoc/get_export_result";
    /** 获取数据源，尚未绑定时会创建数据源。 */
    String WEDOC_SMARTDOC_GET_SMARTSHEET_INFO = "/cgi-bin/wedoc/smartdoc/get_smartsheet_info";
    /** 添加数据表。 */
    String WEDOC_SMARTDOC_ADD_SMARTSHEET = "/cgi-bin/wedoc/smartdoc/add_smartsheet";
    /** 删除数据表。 */
    String WEDOC_SMARTDOC_DELETE_SMARTSHEET = "/cgi-bin/wedoc/smartdoc/delete_smartsheet";
    /** 更新数据表。 */
    String WEDOC_SMARTDOC_UPDATE_SMARTSHEET = "/cgi-bin/wedoc/smartdoc/update_smartsheet";
    /** 发布智能文档。 */
    String WEDOC_SMARTDOC_PUBLISH = "/cgi-bin/wedoc/smartdoc/publish";
    /** 取消发布智能文档。 */
    String WEDOC_SMARTDOC_CANCEL_PUBLISH = "/cgi-bin/wedoc/smartdoc/cancel_publish";
    /** 修改发布页可查看范围。 */
    String WEDOC_SMARTDOC_PUBLISH_SETTING = "/cgi-bin/wedoc/smartdoc/publish_setting";
    String WEDOC_SMARTSHEET_ADD_FIELD_GROUP = "/cgi-bin/wedoc/smartsheet/add_field_group";
    String WEDOC_SMARTSHEET_DELETE_FIELD_GROUPS = "/cgi-bin/wedoc/smartsheet/delete_field_groups";
    String WEDOC_SMARTSHEET_UPDATE_FIELD_GROUP = "/cgi-bin/wedoc/smartsheet/update_field_group";
    String WEDOC_SMARTSHEET_GET_FIELD_GROUPS = "/cgi-bin/wedoc/smartsheet/get_field_groups";

    String WEDOC_SMARTSHEET_GROUPCHAT_LIST = "/cgi-bin/wedoc/smartsheet/groupchat/list";
    String WEDOC_SMARTSHEET_GROUPCHAT_GET = "/cgi-bin/wedoc/smartsheet/groupchat/get";
    String WEDOC_SMARTSHEET_GROUPCHAT_UPDATE = "/cgi-bin/wedoc/smartsheet/groupchat/update";

    /**
     * 邮件
     * https://developer.work.weixin.qq.com/document/path/95486
     */
    /**
     * The constant EXMAIL_APP_COMPOSE_SEND.
     */
    String EXMAIL_APP_COMPOSE_SEND = "/cgi-bin/exmail/app/compose_send";

  }

  /**
   * The interface School.
   */
  interface School {
    /** 设置班级群创建方式。 */
    String SET_CHAT_CREATE_MODE = "/cgi-bin/school/set_chat_create_mode";

    /** 获取班级群创建方式。 */
    String GET_CHAT_CREATE_MODE = "/cgi-bin/school/get_chat_create_mode";

    /**
     * The constant GET_HEALTH_REPORT_STAT.
     */
    String GET_HEALTH_REPORT_STAT = "/cgi-bin/health/get_health_report_stat";
    /**
     * The constant GET_REPORT_JOBIDS.
     */
    String GET_REPORT_JOBIDS = "/cgi-bin/health/get_report_jobids";
    /**
     * The constant GET_REPORT_JOB_INFO.
     */
    String GET_REPORT_JOB_INFO = "/cgi-bin/health/get_report_job_info";
    /**
     * The constant GET_REPORT_ANSWER.
     */
    String GET_REPORT_ANSWER = "/cgi-bin/health/get_report_answer";

    /**
     * The constant GET_TEACHER_CUSTOMIZE_HEALTH_INFO.
     */
    String GET_TEACHER_CUSTOMIZE_HEALTH_INFO = "/cgi-bin/school/user/get_teacher_customize_health_info";
    /**
     * The constant GET_STUDENT_CUSTOMIZE_HEALTH_INFO.
     */
    String GET_STUDENT_CUSTOMIZE_HEALTH_INFO = "/cgi-bin/school/user/get_student_customize_health_info";
    /**
     * The constant GET_HEALTH_QRCODE.
     */
    String GET_HEALTH_QRCODE = "/cgi-bin/school/user/get_health_qrcode";

    /**
     * The constant BATCH_CREATE_STUDENT.
     */
    String BATCH_CREATE_STUDENT = "/cgi-bin/school/user/batch_create_student";
    /**
     * The constant BATCH_DELETE_STUDENT.
     */
    String BATCH_DELETE_STUDENT = "/cgi-bin/school/user/batch_delete_student";
    /**
     * The constant BATCH_UPDATE_STUDENT.
     */
    String BATCH_UPDATE_STUDENT = "/cgi-bin/school/user/batch_update_student";
    /**
     * The constant BATCH_CREATE_PARENT.
     */
    String BATCH_CREATE_PARENT = "/cgi-bin/school/user/batch_create_parent";
    /**
     * The constant BATCH_DELETE_PARENT.
     */
    String BATCH_DELETE_PARENT = "/cgi-bin/school/user/batch_delete_parent";
    /**
     * The constant BATCH_UPDATE_PARENT.
     */
    String BATCH_UPDATE_PARENT = "/cgi-bin/school/user/batch_update_parent";

    /**
     * The constant CREATE_STUDENT.
     */
    String CREATE_STUDENT = "/cgi-bin/school/user/create_student";
    /**
     * The constant DELETE_STUDENT.
     */
    String DELETE_STUDENT = "/cgi-bin/school/user/delete_student?userid=";
    /**
     * The constant UPDATE_STUDENT.
     */
    String UPDATE_STUDENT = "/cgi-bin/school/user/update_student";
    /**
     * The constant CREATE_PARENT.
     */
    String CREATE_PARENT = "/cgi-bin/school/user/create_parent";
    /**
     * The constant UPDATE_PARENT.
     */
    String UPDATE_PARENT = "/cgi-bin/school/user/update_parent";
    /**
     * The constant DELETE_PARENT.
     */
    String DELETE_PARENT = "/cgi-bin/school/user/delete_parent?userid=";
    /**
     * The constant GET_USER.
     */
    String GET_USER = "/cgi-bin/school/user/get?userid=";
    /**
     * The constant GET_USER_LIST.
     */
    String GET_USER_LIST = "/cgi-bin/school/user/list?department_id=%s&fetch_child=%d";
    /**
     * The constant GET_USER_LIST_PARENT.
     */
    String GET_USER_LIST_PARENT = "/cgi-bin/school/user/list_parent?department_id=";
    /**
     * The constant SET_ARCH_SYNC_MODE.
     */
    String SET_ARCH_SYNC_MODE = "/cgi-bin/school/set_arch_sync_mode";
    /**
     * The constant SET_UPGRADE_INFO.
     */
    String SET_UPGRADE_INFO = "/cgi-bin/school/set_upgrade_info";

    /**
     * The constant DEPARTMENT_CREATE.
     */
    String DEPARTMENT_CREATE = "/cgi-bin/school/department/create";
    /**
     * The constant DEPARTMENT_UPDATE.
     */
    String DEPARTMENT_UPDATE = "/cgi-bin/school/department/update";
    /**
     * The constant DEPARTMENT_DELETE.
     */
    String DEPARTMENT_DELETE = "/cgi-bin/school/department/delete?id=";
    /**
     * The constant DEPARTMENT_LIST.
     */
    String DEPARTMENT_LIST = "/cgi-bin/school/department/list";

    /**
     * The constant GET_PAYMENT_RESULT.
     */
    String GET_PAYMENT_RESULT = "/cgi-bin/school/get_payment_result";
    /**
     * The constant GET_TRADE.
     */
    String GET_TRADE = "/cgi-bin/school/get_trade";
    /**
     * The constant GET_ALLOW_SCOPE.
     */
    String GET_ALLOW_SCOPE = "/cgi-bin/school/agent/get_allow_scope?agentid=";

    /**
     * 上课直播
     */
    String GET_LIVING_INFO = "/cgi-bin/school/living/get_living_info?livingid=";
    /**
     * The constant GET_WATCH_STAT.
     */
    String GET_WATCH_STAT = "/cgi-bin/school/living/get_watch_stat";

    /** 获取观看直播统计V2。 */
    String GET_WATCH_STAT_V2 = "/cgi-bin/school/living/get_watch_stat_v2";
    /**
     * The constant GET_UNWATCH_STAT.
     */
    String GET_UNWATCH_STAT = "/cgi-bin/school/living/get_unwatch_stat";

    /** 获取未观看直播统计V2。 */
    String GET_UNWATCH_STAT_V2 = "/cgi-bin/school/living/get_unwatch_stat_v2";

    /**
     * 手机号转外部联系人ID.
     */
    String BATCH_TO_EXTERNAL_USERID = "/cgi-bin/externalcontact/batch_to_external_userid";

    /**
     * 设置「老师可查看班级」的模式.
     */
    String SET_TEACHER_VIEW_MODE = "/cgi-bin/school/set_teacher_view_mode";

    /**
     * 获取「老师可查看班级」的模式.
     */
    String GET_TEACHER_VIEW_MODE = "/cgi-bin/school/get_teacher_view_mode";
  }

  /**
   * The interface Living.
   */
  interface Living {
    /**
     * The constant GET_LIVING_CODE.
     */
    String GET_LIVING_CODE = "/cgi-bin/living/get_living_code";
    /**
     * The constant GET_LIVING_INFO.
     */
    String GET_LIVING_INFO = "/cgi-bin/living/get_living_info?livingid=";
    /**
     * The constant GET_WATCH_STAT.
     */
    String GET_WATCH_STAT = "/cgi-bin/living/get_watch_stat";
    /**
     * The constant GET_LIVING_SHARE_INFO.
     */
    String GET_LIVING_SHARE_INFO = "/cgi-bin/living/get_living_share_info";
    /**
     * The constant GET_USER_ALL_LIVINGID.
     */
    String GET_USER_ALL_LIVINGID = "/cgi-bin/living/get_user_all_livingid";

    /**
     * The constant CREATE.
     */
    String CREATE = "/cgi-bin/living/create";
    /**
     * The constant MODIFY.
     */
    String MODIFY = "/cgi-bin/living/modify";
    /**
     * The constant CANCEL.
     */
    String CANCEL = "/cgi-bin/living/cancel";
    /**
     * The constant DELETE_REPLAY_DATA.
     */
    String DELETE_REPLAY_DATA = "/cgi-bin/living/delete_replay_data";
  }

  /**
   * The interface Msg audit.
   */
  interface MsgAudit {
    /**
     * The constant GET_PERMIT_USER_LIST.
     */
    String GET_PERMIT_USER_LIST = "/cgi-bin/msgaudit/get_permit_user_list";
    /**
     * The constant GET_GROUP_CHAT.
     */
    String GET_GROUP_CHAT = "/cgi-bin/msgaudit/groupchat/get";
    /**
     * The constant CHECK_SINGLE_AGREE.
     */
    String CHECK_SINGLE_AGREE = "/cgi-bin/msgaudit/check_single_agree";
    /**
     * 获取群聊会话同意情况（91782）.
     */
    String CHECK_ROOM_AGREE = "/cgi-bin/msgaudit/check_room_agree";
    /**
     * 获取机器人信息（91774）.
     */
    String GET_ROBOT_INFO = "/cgi-bin/msgaudit/get_robot_info";
  }

  /**
   * The interface Tag.
   */
  interface Tag {
    /**
     * The constant TAG_CREATE.
     */
    String TAG_CREATE = "/cgi-bin/tag/create";
    /**
     * The constant TAG_UPDATE.
     */
    String TAG_UPDATE = "/cgi-bin/tag/update";
    /**
     * The constant TAG_DELETE.
     */
    String TAG_DELETE = "/cgi-bin/tag/delete?tagid=%s";
    /**
     * The constant TAG_LIST.
     */
    String TAG_LIST = "/cgi-bin/tag/list";
    /**
     * The constant TAG_GET.
     */
    String TAG_GET = "/cgi-bin/tag/get?tagid=%s";
    /**
     * The constant TAG_ADD_TAG_USERS.
     */
    String TAG_ADD_TAG_USERS = "/cgi-bin/tag/addtagusers";
    /**
     * The constant TAG_DEL_TAG_USERS.
     */
    String TAG_DEL_TAG_USERS = "/cgi-bin/tag/deltagusers";
  }

  /**
   * The interface Task card.
   */
  interface TaskCard {
    /**
     * The constant UPDATE_TASK_CARD.
     */
    String UPDATE_TASK_CARD = "/cgi-bin/message/update_taskcard";
    /**
     * The constant UPDATE_TEMPLATE_CARD.
     */
    String UPDATE_TEMPLATE_CARD = "/cgi-bin/message/update_template_card";
  }

  /**
   * The interface Tp.
   */
  interface Tp {
    /**
     * The constant JSCODE_TO_SESSION.
     */
    String JSCODE_TO_SESSION = "/cgi-bin/service/miniprogram/jscode2session";
    /**
     * The constant GET_CORP_TOKEN.
     */
    String GET_CORP_TOKEN = "/cgi-bin/service/get_corp_token";
    /**
     * The constant GET_PERMANENT_CODE.
     */
    String GET_PERMANENT_CODE = "/cgi-bin/service/get_permanent_code";
    /**
     * The constant GET_V2_PERMANENT_CODE.
     */
    String GET_V2_PERMANENT_CODE = "/cgi-bin/service/v2/get_permanent_code";
    /**
     * The constant GET_SUITE_TOKEN.
     */
    String GET_SUITE_TOKEN = "/cgi-bin/service/get_suite_token";
    /**
     * The constant GET_PROVIDER_TOKEN.
     */
    String GET_PROVIDER_TOKEN = "/cgi-bin/service/get_provider_token";
    /**
     * The constant GET_PREAUTH_CODE.
     */
    String GET_PREAUTH_CODE = "/cgi-bin/service/get_pre_auth_code";
    /**
     * 设置授权配置.
     */
    String SET_SESSION_INFO = "/cgi-bin/service/set_session_info";
    /**
     * The constant GET_AUTH_INFO.
     */
    String GET_AUTH_INFO = "/cgi-bin/service/get_auth_info";
    /**
     * The constant GET_AUTH_CORP_JSAPI_TICKET.
     */
    String GET_AUTH_CORP_JSAPI_TICKET = "/cgi-bin/get_jsapi_ticket";
    /**
     * The constant GET_SUITE_JSAPI_TICKET.
     */
    String GET_SUITE_JSAPI_TICKET = "/cgi-bin/ticket/get";
    /**
     * The constant GET_USERINFO3RD.
     */
    String GET_USERINFO3RD = "/cgi-bin/service/auth/getuserinfo3rd";
    /**
     * The constant GET_USERDETAIL3RD.
     */
    String GET_USERDETAIL3RD = "/cgi-bin/service/auth/getuserdetail3rd";
    /**
     * The constant GET_LOGIN_INFO.
     */
    String GET_LOGIN_INFO = "/cgi-bin/service/get_login_info";

    /**
     * The constant GET_CUSTOMIZED_AUTH_URL.
     */
    String GET_CUSTOMIZED_AUTH_URL = "/cgi-bin/service/get_customized_auth_url";

    /**
     * The constant GET_TEMPLATE_LIST.
     */
    String GET_TEMPLATE_LIST = "/cgi-bin/service/get_template_list";

    /**
     * The constant GET_CUSTOMIZED_APP_DETAIL.
     */
    String GET_CUSTOMIZED_APP_DETAIL = "/cgi-bin/service/get_customized_app_detail";

    /**
     * The constant CONTACT_SEARCH.
     */
    String CONTACT_SEARCH = "/cgi-bin/service/contact/search";
    /**
     * The constant GET_ADMIN_LIST.
     */
    String GET_ADMIN_LIST = "/cgi-bin/service/get_admin_list";
    /**
     * The constant GET_APP_QRCODE.
     */
    String GET_APP_QRCODE = "/cgi-bin/service/get_app_qrcode";

    /**
     * 查询注册状态.
     */
    String GET_REGISTER_INFO = "/cgi-bin/service/get_register_info";

    /**
     * 设置授权应用可见范围.
     */
    String AGENT_SET_SCOPE = "/cgi-bin/agent/set_scope";

    /**
     * 设置通讯录同步完成.
     */
    String CONTACT_SYNC_SUCCESS = "/cgi-bin/sync/contact_sync_success";

    /**
     * 获取应用权限详情.
     */
    String GET_AGENT_PERMISSIONS = "/cgi-bin/agent/get_permissions";

    /**
     * 收银台创建收款订单.
     */
    String PAYTOOL_OPEN_ORDER = "/cgi-bin/paytool/open_order";

    /**
     * 收银台取消收款订单.
     */
    String PAYTOOL_CLOSE_ORDER = "/cgi-bin/paytool/close_order";

    /**
     * 收银台获取收款订单列表.
     */
    String PAYTOOL_GET_ORDER_LIST = "/cgi-bin/paytool/get_order_list";

    /**
     * 收银台获取收款订单详情.
     */
    String PAYTOOL_GET_ORDER_DETAIL = "/cgi-bin/paytool/get_order_detail";

    /**
     * 收银台获取发票列表.
     */
    String PAYTOOL_GET_INVOICE_LIST = "/cgi-bin/paytool/get_invoice_list";

    /**
     * 收银台标记开票状态.
     */
    String PAYTOOL_MARK_INVOICE_STATUS = "/cgi-bin/paytool/mark_invoice_status";

    /**
     * 通讯录批量搜索.
     */
    String CONTACT_BATCH_SEARCH = "/cgi-bin/service/contact/batchsearch";

    /**
     * 异步通讯录id转译.
     */
    String CONTACT_ID_TRANSLATE = "/cgi-bin/service/contact/id_translate";

    /**
     * 通讯录userid排序.
     */
    String CONTACT_SORT = "/cgi-bin/service/contact/sort";

    /**
     * 获取成员授权列表.
     */
    String LIST_MEMBER_AUTH = "/cgi-bin/user/list_member_auth";

    /**
     * 查询成员用户是否已授权.
     */
    String CHECK_MEMBER_AUTH = "/cgi-bin/user/check_member_auth";

    /**
     * 获取选人ticket对应的用户.
     */
    String LIST_SELECTED_TICKET_USER = "/cgi-bin/user/list_selected_ticket_user";

    /**
     * 获客助手组件获取代支付流水.
     */
    String CUSTOMER_ACQUISITION_GET_BILL_LIST = "/cgi-bin/service/customer_acquisition/get_bill_list";

    /**
     * 服务商上传临时素材.
     */
    String SERVICE_MEDIA_UPLOAD = "/cgi-bin/service/media/upload";

    /**
     * 数据与智能专区下单购买.
     */
    String ADVANCED_API_CREATE_ORDER = "/cgi-bin/advanced_api/create_order";

    /**
     * 数据与智能专区获取订单列表.
     */
    String ADVANCED_API_LIST_ORDER = "/cgi-bin/advanced_api/list_order";

    /**
     * 数据与智能专区获取企业已购信息.
     */
    String ADVANCED_API_GET_CORP_BUY_INFO = "/cgi-bin/advanced_api/get_corp_buy_info";

    /**
     * 自建应用迁移成代开发应用.
     */
    String CLAIM_CUSTOMIZED_APP = "/cgi-bin/agent/claim_customized_app";

    /**
     * 设置历史已授权代开发应用成员敏感信息迁移完成.
     */
    String SET_APP_MIGRATE_FLAG = "/cgi-bin/agent/set_app_migrate_flag";

    /**
     * 读取历史已授权代开发应用成员敏感信息迁移状态.
     */
    String GET_APP_MIGRATE_FLAG = "/cgi-bin/agent/get_app_migrate_flag";

    /**
     * The constant CORPID_TO_OPENCORPID.
     */
    String CORPID_TO_OPENCORPID = "/cgi-bin/service/corpid_to_opencorpid";

    /**
     * The constant GET_ORDER.
     */
// 获取订单详情
    String GET_ORDER = "/cgi-bin/service/get_order";

    /**
     * The constant GET_ORDER_LIST.
     */
// 获取订单列表
    String GET_ORDER_LIST = "/cgi-bin/service/get_order_list";

    /**
     * The constant PROLONG_TRY.
     */
// 延长试用期
    String PROLONG_TRY = "/cgi-bin/service/prolong_try";

  }

  /**
   * The interface License.
   */
  interface License {
    /**
     * The constant CREATE_NEW_ORDER.
     */
    String CREATE_NEW_ORDER = "/cgi-bin/license/create_new_order";
    /**
     * The constant CREATE_RENEW_ORDER_JOB.
     */
    String CREATE_RENEW_ORDER_JOB = "/cgi-bin/license/create_renew_order_job";
    /**
     * The constant SUBMIT_ORDER_JOB.
     */
    String SUBMIT_ORDER_JOB = "/cgi-bin/license/submit_order_job";
    /**
     * The constant LIST_ORDER.
     */
    String LIST_ORDER = "/cgi-bin/license/list_order";
    /**
     * The constant GET_ORDER.
     */
    String GET_ORDER = "/cgi-bin/license/get_order";
    /**
     * The constant LIST_ORDER_ACCOUNT.
     */
    String LIST_ORDER_ACCOUNT = "/cgi-bin/license/list_order_account";
    /**
     * The constant ACTIVE_ACCOUNT.
     */
    String ACTIVE_ACCOUNT = "/cgi-bin/license/active_account";
    /**
     * The constant BATCH_ACTIVE_ACCOUNT.
     */
    /**
     * 批量激活账号.
     */
    String BATCH_ACTIVE_ACCOUNT = "/cgi-bin/license/batch_active_account";
    /**
     * 指定账号类型激活.
     */
    String ACTIVE_ACCOUNT_BY_TYPE = "/cgi-bin/license/active_account_by_type";
    /**
     * The constant GET_ACTIVE_INFO_BY_CODE.
     */
    String GET_ACTIVE_INFO_BY_CODE = "/cgi-bin/license/get_active_info_by_code";
    /**
     * The constant BATCH_GET_ACTIVE_INFO_BY_CODE.
     */
    String BATCH_GET_ACTIVE_INFO_BY_CODE = "/cgi-bin/license/batch_get_active_info_by_code";
    /**
     * The constant LIST_ACTIVED_ACCOUNT.
     */
    String LIST_ACTIVED_ACCOUNT = "/cgi-bin/license/list_actived_account";
    /**
     * The constant GET_ACTIVE_INFO_BY_USER.
     */
    String GET_ACTIVE_INFO_BY_USER = "/cgi-bin/license/get_active_info_by_user";
    /**
     * The constant BATCH_TRANSFER_LICENSE.
     */
    String BATCH_TRANSFER_LICENSE = "/cgi-bin/license/batch_transfer_license";
    /**
     * 获取应用的接口许可状态.
     */
    String GET_APP_LICENSE_INFO = "/cgi-bin/license/get_app_license_info";
    /**
     * 设置企业的许可自动激活状态.
     */
    String SET_AUTO_ACTIVE_STATUS = "/cgi-bin/license/set_auto_active_status";
    /**
     * 查询企业的许可自动激活状态.
     */
    String GET_AUTO_ACTIVE_STATUS = "/cgi-bin/license/get_auto_active_status";
    /**
     * 分配激活码给下游/下级企业.
     */
    String BATCH_SHARE_ACTIVE_CODE = "/cgi-bin/license/batch_share_active_code";
    /**
     * 取消接口许可订单.
     */
    String CANCEL_ORDER = "/cgi-bin/license/cancel_order";
    /**
     * 民生优惠条件查询.
     */
    String SUPPORT_POLICY_QUERY = "/cgi-bin/license/support_policy_query";
    /**
     * 创建多企业新购任务.
     */
    String CREATE_NEW_ORDER_JOB = "/cgi-bin/license/create_new_order_job";
    /**
     * 提交多企业新购订单.
     */
    String SUBMIT_NEW_ORDER_JOB = "/cgi-bin/license/submit_new_order_job";
    /**
     * 获取多企业新购订单提交结果.
     */
    String NEW_ORDER_JOB_RESULT = "/cgi-bin/license/new_order_job_result";
    /**
     * 获取多企业订单详情.
     */
    String GET_UNION_ORDER = "/cgi-bin/license/get_union_order";
    /**
     * 提交余额支付订单任务.
     */
    String SUBMIT_PAY_JOB = "/cgi-bin/license/submit_pay_job";
    /**
     * 获取订单支付结果.
     */
    String PAY_JOB_RESULT = "/cgi-bin/license/pay_job_result";
    /**
     * 充值账户余额查询.
     */
    String GET_ACCOUNT_BALANCE = "/cgi-bin/service/get_account_balance";
  }

  /**
   * The interface User.
   */
  interface User {
    /** 创建通讯录隐藏规则。 */
    String CONTACT_RULE_CREATE = "/cgi-bin/contactrule/create";
    /** 查询通讯录隐藏规则。 */
    String CONTACT_RULE_LIST = "/cgi-bin/contactrule/list";
    /** 修改通讯录隐藏规则。 */
    String CONTACT_RULE_UPDATE = "/cgi-bin/contactrule/update";
    /** 删除通讯录隐藏规则。 */
    String CONTACT_RULE_DELETE = "/cgi-bin/contactrule/delete";
    /**
     * The constant USER_AUTHENTICATE.
     */
    String USER_AUTHENTICATE = "/cgi-bin/user/authsucc?userid=";
    /**
     * 登录二次验证（新版POST接口）.
     */
    String USER_TFA_SUCC = "/cgi-bin/user/tfa_succ";
    /**
     * The constant USER_CREATE.
     */
    String USER_CREATE = "/cgi-bin/user/create";
    /**
     * The constant USER_UPDATE.
     */
    String USER_UPDATE = "/cgi-bin/user/update";
    /**
     * The constant USER_DELETE.
     */
    String USER_DELETE = "/cgi-bin/user/delete?userid=";
    /**
     * The constant USER_BATCH_DELETE.
     */
    String USER_BATCH_DELETE = "/cgi-bin/user/batchdelete";
    /**
     * The constant USER_GET.
     */
    String USER_GET = "/cgi-bin/user/get?userid=";
    /**
     * The constant USER_LIST.
     */
    String USER_LIST = "/cgi-bin/user/list?department_id=";
    /**
     * The constant USER_SIMPLE_LIST.
     */
    String USER_SIMPLE_LIST = "/cgi-bin/user/simplelist?department_id=";
    /**
     * The constant BATCH_INVITE.
     */
    String BATCH_INVITE = "/cgi-bin/batch/invite";
    /**
     * The constant USER_CONVERT_TO_OPENID.
     */
    String USER_CONVERT_TO_OPENID = "/cgi-bin/user/convert_to_openid";
    /**
     * The constant USER_CONVERT_TO_USERID.
     */
    String USER_CONVERT_TO_USERID = "/cgi-bin/user/convert_to_userid";
    /**
     * The constant GET_USER_ID.
     */
    String GET_USER_ID = "/cgi-bin/user/getuserid";
    /**
     * The constant GET_USER_ID_BY_EMAIL.
     */
    String GET_USER_ID_BY_EMAIL = "/cgi-bin/user/get_userid_by_email";
    /**
     * The constant GET_EXTERNAL_CONTACT.
     */
    String GET_EXTERNAL_CONTACT = "/cgi-bin/crm/get_external_contact?external_userid=";
    /**
     * The constant GET_JOIN_QR_CODE.
     */
    String GET_JOIN_QR_CODE = "/cgi-bin/corp/get_join_qrcode?size_type=";
    /**
     * The constant GET_ACTIVE_STAT.
     */
    String GET_ACTIVE_STAT = "/cgi-bin/user/get_active_stat";
    /**
     * The constant USERID_TO_OPEN_USERID.
     */
    String USERID_TO_OPEN_USERID = "/cgi-bin/batch/userid_to_openuserid";
    /**
     * The constant OPEN_USERID_TO_USERID.
     */
    String OPEN_USERID_TO_USERID = "/cgi-bin/batch/openuserid_to_userid";

    /**
     * The constant USER_LIST_ID.
     */
    String USER_LIST_ID = "/cgi-bin/user/list_id";
  }

  /**
   * The interface External contact.
   */
  interface ExternalContact {
    /** 按自然日查询客户群统计。 */
    String GROUP_CHAT_STATISTIC_BY_DAY = "/cgi-bin/externalcontact/groupchat/statistic_group_by_day";

    /**
     * The constant GET_EXTERNAL_CONTACT.
     */
    @Deprecated
    String GET_EXTERNAL_CONTACT = "/cgi-bin/crm/get_external_contact?external_userid=";

    /**
     * The constant ADD_CONTACT_WAY.
     */
    String ADD_CONTACT_WAY = "/cgi-bin/externalcontact/add_contact_way";
    /**
     * The constant GET_CONTACT_WAY.
     */
    String GET_CONTACT_WAY = "/cgi-bin/externalcontact/get_contact_way";
    /**
     * The constant LIST_CONTACT_WAY.
     */
    String LIST_CONTACT_WAY = "/cgi-bin/externalcontact/list_contact_way";
    /**
     * The constant UPDATE_CONTACT_WAY.
     */
    String UPDATE_CONTACT_WAY = "/cgi-bin/externalcontact/update_contact_way";
    /**
     * The constant DEL_CONTACT_WAY.
     */
    String DEL_CONTACT_WAY = "/cgi-bin/externalcontact/del_contact_way";
    /**
     * The constant CLOSE_TEMP_CHAT.
     */
    String CLOSE_TEMP_CHAT = "/cgi-bin/externalcontact/close_temp_chat";
    /**
     * The constant GET_FOLLOW_USER_LIST.
     */
    String GET_FOLLOW_USER_LIST = "/cgi-bin/externalcontact/get_follow_user_list";
    /**
     * The constant GET_CONTACT_DETAIL.
     */
    String GET_CONTACT_DETAIL = "/cgi-bin/externalcontact/get?external_userid=";
    /**
     * The constant CONVERT_TO_OPENID.
     */
    String CONVERT_TO_OPENID = "/cgi-bin/externalcontact/convert_to_openid";
    /**
     * The constant UNIONID_TO_EXTERNAL_USERID.
     */
    String UNIONID_TO_EXTERNAL_USERID = "/cgi-bin/externalcontact/unionid_to_external_userid";
    /**
     * The constant UNIONID_TO_EXTERNAL_USERID_3RD.
     */
    String UNIONID_TO_EXTERNAL_USERID_3RD = "/cgi-bin/service/externalcontact/unionid_to_external_userid_3rd";
    /**
     * The constant GET_NEW_EXTERNAL_USERID.
     */
    String GET_NEW_EXTERNAL_USERID = "/cgi-bin/externalcontact/get_new_external_userid";
    /**
     * 转换客户群成员 external_userid.
     */
    String GROUPCHAT_GET_NEW_EXTERNAL_USERID = "/cgi-bin/externalcontact/groupchat/get_new_external_userid";
    /**
     * The constant TO_SERVICE_EXTERNAL_USERID.
     */
    String TO_SERVICE_EXTERNAL_USERID = "/cgi-bin/externalcontact/to_service_external_userid";
    /**
     * The constant FROM_SERVICE_EXTERNAL_USERID.
     */
    String FROM_SERVICE_EXTERNAL_USERID = "/cgi-bin/externalcontact/from_service_external_userid";
    /**
     * The constant FINISH_EXTERNAL_USERID_MIGRATION.
     */
    String FINISH_EXTERNAL_USERID_MIGRATION = "/cgi-bin/externalcontact/finish_external_userid_migration";
    /**
     * The constant GET_CONTACT_DETAIL_BATCH.
     */
    String GET_CONTACT_DETAIL_BATCH = "/cgi-bin/externalcontact/batch/get_by_user?";

    String GET_CONTACT_LIST = "/cgi-bin/externalcontact/contact_list?";

    /**
     * The constant UPDATE_REMARK.
     */
    String UPDATE_REMARK = "/cgi-bin/externalcontact/remark";
    /**
     * The constant LIST_EXTERNAL_CONTACT.
     */
    String LIST_EXTERNAL_CONTACT = "/cgi-bin/externalcontact/list?userid=";
    /**
     * The constant LIST_UNASSIGNED_CONTACT.
     */
    String LIST_UNASSIGNED_CONTACT = "/cgi-bin/externalcontact/get_unassigned_list";

    /**
     * The constant TRANSFER_UNASSIGNED_CONTACT.
     */
    @Deprecated
    String TRANSFER_UNASSIGNED_CONTACT = "/cgi-bin/externalcontact/transfer";
    /**
     * The constant TRANSFER_CUSTOMER.
     */
    String TRANSFER_CUSTOMER = "/cgi-bin/externalcontact/transfer_customer";
    /**
     * The constant TRANSFER_RESULT.
     */
    String TRANSFER_RESULT = "/cgi-bin/externalcontact/transfer_result";
    /**
     * The constant RESIGNED_TRANSFER_CUSTOMER.
     */
    String RESIGNED_TRANSFER_CUSTOMER = "/cgi-bin/externalcontact/resigned/transfer_customer";
    /**
     * The constant RESIGNED_TRANSFER_RESULT.
     */
    String RESIGNED_TRANSFER_RESULT = "/cgi-bin/externalcontact/resigned/transfer_result";
    /**
     * The constant GROUP_CHAT_LIST.
     */
    String GROUP_CHAT_LIST = "/cgi-bin/externalcontact/groupchat/list";
    /**
     * The constant GROUP_CHAT_INFO.
     */
    String GROUP_CHAT_INFO = "/cgi-bin/externalcontact/groupchat/get";
    /**
     * The constant OPENID_TO_CHATID.
     */
    String OPENID_TO_CHATID = "/cgi-bin/externalcontact/opengid_to_chatid";
    /**
     * The constant GROUP_CHAT_TRANSFER.
     */
    String GROUP_CHAT_TRANSFER = "/cgi-bin/externalcontact/groupchat/transfer";
    /**
     * The constant GROUP_CHAT_ONJOB_TRANSFER.
     */
    String GROUP_CHAT_ONJOB_TRANSFER = "/cgi-bin/externalcontact/groupchat/onjob_transfer";
    /**
     * The constant LIST_USER_BEHAVIOR_DATA.
     */
    String LIST_USER_BEHAVIOR_DATA = "/cgi-bin/externalcontact/get_user_behavior_data";
    /**
     * The constant LIST_GROUP_CHAT_DATA.
     */
    String LIST_GROUP_CHAT_DATA = "/cgi-bin/externalcontact/groupchat/statistic";
    /**
     * The constant ADD_JOIN_WAY.
     */
    String ADD_JOIN_WAY = "/cgi-bin/externalcontact/groupchat/add_join_way";
    /**
     * The constant GET_JOIN_WAY.
     */
    String GET_JOIN_WAY = "/cgi-bin/externalcontact/groupchat/get_join_way";
    /**
     * The constant UPDATE_JOIN_WAY.
     */
    String UPDATE_JOIN_WAY = "/cgi-bin/externalcontact/groupchat/update_join_way";
    /**
     * The constant DEL_JOIN_WAY.
     */
    String DEL_JOIN_WAY = "/cgi-bin/externalcontact/groupchat/del_join_way";
    /**
     * 获取群模板列表（92229）.
     */
    String GET_ROOM_TEMPLATE_LIST = "/cgi-bin/externalcontact/groupchat/get_room_template_list";
    /**
     * The constant ADD_MSG_TEMPLATE.
     */
    String ADD_MSG_TEMPLATE = "/cgi-bin/externalcontact/add_msg_template";
    /**
     * 提醒成员群发
     */
    String REMIND_GROUP_MSG_SEND = "/cgi-bin/externalcontact/remind_groupmsg_send";
    /**
     * 停止企业群发
     */
    String CANCEL_GROUP_MSG_SEND = "/cgi-bin/externalcontact/cancel_groupmsg_send";
    /**
     * The constant SEND_WELCOME_MSG.
     */
    String SEND_WELCOME_MSG = "/cgi-bin/externalcontact/send_welcome_msg";

    /**
     * The constant GET_CORP_TAG_LIST.
     */
    String GET_CORP_TAG_LIST = "/cgi-bin/externalcontact/get_corp_tag_list";
    /**
     * The constant ADD_CORP_TAG.
     */
    String ADD_CORP_TAG = "/cgi-bin/externalcontact/add_corp_tag";
    /**
     * The constant EDIT_CORP_TAG.
     */
    String EDIT_CORP_TAG = "/cgi-bin/externalcontact/edit_corp_tag";
    /**
     * The constant DEL_CORP_TAG.
     */
    String DEL_CORP_TAG = "/cgi-bin/externalcontact/del_corp_tag";
    /**
     * The constant MARK_TAG.
     */
    String MARK_TAG = "/cgi-bin/externalcontact/mark_tag";

    /**
     * The constant ADD_MOMENT_TASK.
     */
    String ADD_MOMENT_TASK = "/cgi-bin/externalcontact/add_moment_task";
    /**
     * The constant GET_MOMENT_TASK_RESULT.
     */
    String GET_MOMENT_TASK_RESULT = "/cgi-bin/externalcontact/get_moment_task_result";

    /**
     * 停止发表企业朋友圈
     */
    String CANCEL_MOMENT_TASK = "/cgi-bin/externalcontact/cancel_moment_task";

    /**
     * The constant GET_MOMENT_LIST.
     */
    String GET_MOMENT_LIST = "/cgi-bin/externalcontact/get_moment_list";
    /**
     * The constant GET_MOMENT_TASK.
     */
    String GET_MOMENT_TASK = "/cgi-bin/externalcontact/get_moment_task";
    /**
     * The constant GET_MOMENT_CUSTOMER_LIST.
     */
    String GET_MOMENT_CUSTOMER_LIST = "/cgi-bin/externalcontact/get_moment_customer_list";
    /**
     * The constant GET_MOMENT_SEND_RESULT.
     */
    String GET_MOMENT_SEND_RESULT = "/cgi-bin/externalcontact/get_moment_send_result";
    /**
     * The constant GET_MOMENT_COMMENTS.
     */
    String GET_MOMENT_COMMENTS = "/cgi-bin/externalcontact/get_moment_comments";

    /**
     * The constant GET_GROUP_MSG_SEND_RESULT.
     */
    String GET_GROUP_MSG_SEND_RESULT = "/cgi-bin/externalcontact/get_groupmsg_send_result";
    /**
     * The constant GET_GROUP_MSG_TASK.
     */
    String GET_GROUP_MSG_TASK = "/cgi-bin/externalcontact/get_groupmsg_task";
    /**
     * The constant GET_GROUP_MSG_LIST_V2.
     */
    String GET_GROUP_MSG_LIST_V2 = "/cgi-bin/externalcontact/get_groupmsg_list_v2";
    /**
     * The constant GET_GROUP_MSG_RESULT.
     */
    String GET_GROUP_MSG_RESULT = "/cgi-bin/externalcontact/get_group_msg_result";


    /**
     * The constant GET_PRODUCT_ALBUM.
     */
    String GET_PRODUCT_ALBUM = "/cgi-bin/externalcontact/get_product_album";
    /**
     * The constant GET_PRODUCT_ALBUM_LIST.
     */
    String GET_PRODUCT_ALBUM_LIST = "/cgi-bin/externalcontact/get_product_album_list";
    /**
     * The constant ADD_PRODUCT_ALBUM.
     */
    String ADD_PRODUCT_ALBUM = "/cgi-bin/externalcontact/add_product_album";
    /**
     * The constant UPDATE_PRODUCT_ALBUM.
     */
    String UPDATE_PRODUCT_ALBUM = "/cgi-bin/externalcontact/update_product_album";
    /**
     * The constant DELETE_PRODUCT_ALBUM.
     */
    String DELETE_PRODUCT_ALBUM = "/cgi-bin/externalcontact/delete_product_album";

    /**
     * The constant GROUP_WELCOME_TEMPLATE_ADD.
     */
    String GROUP_WELCOME_TEMPLATE_ADD = "/cgi-bin/externalcontact/group_welcome_template/add";
    /**
     * The constant GROUP_WELCOME_TEMPLATE_EDIT.
     */
    String GROUP_WELCOME_TEMPLATE_EDIT = "/cgi-bin/externalcontact/group_welcome_template/edit";
    /**
     * The constant GROUP_WELCOME_TEMPLATE_GET.
     */
    String GROUP_WELCOME_TEMPLATE_GET = "/cgi-bin/externalcontact/group_welcome_template/get";
    /**
     * The constant GROUP_WELCOME_TEMPLATE_DEL.
     */
    String GROUP_WELCOME_TEMPLATE_DEL = "/cgi-bin/externalcontact/group_welcome_template/del";

    /**
     * The constant UPLOAD_ATTACHMENT.
     */
    String UPLOAD_ATTACHMENT = "/cgi-bin/media/upload_attachment";

    /**
     * The constant GET_SUBSCRIBE_QR_CODE.
     */
    String GET_SUBSCRIBE_QR_CODE = "/cgi-bin/externalcontact/get_subscribe_qr_code";
    /**
     * The constant SET_SUBSCRIBE_MODE.
     */
    String SET_SUBSCRIBE_MODE = "/cgi-bin/externalcontact/set_subscribe_mode";
    /**
     * The constant GET_SUBSCRIBE_MODE.
     */
    String GET_SUBSCRIBE_MODE = "/cgi-bin/externalcontact/get_subscribe_mode";
    /**
     * The constant EXTERNAL_CONTACT_GET.
     */
    String EXTERNAL_CONTACT_GET = "/cgi-bin/externalcontact/get?external_userid=";

    /**
     * The constant ADD_INTERCEPT_RULE.
     */
    String ADD_INTERCEPT_RULE = "/cgi-bin/externalcontact/add_intercept_rule";
    /**
     * The constant UPDATE_INTERCEPT_RULE.
     */
    String UPDATE_INTERCEPT_RULE = "/cgi-bin/externalcontact/update_intercept_rule";
    /**
     * The constant DEL_INTERCEPT_RULE.
     */
    String DEL_INTERCEPT_RULE = "/cgi-bin/externalcontact/del_intercept_rule";
    /**
     * 获取敏感词规则列表
     */
    String GET_INTERCEPT_RULE_LIST = "/cgi-bin/externalcontact/get_intercept_rule_list";
    /**
     * 获取敏感词规则详情
     */
    String GET_INTERCEPT_RULE = "/cgi-bin/externalcontact/get_intercept_rule";
    /**
     * 获取当前仍然有效的获客链接
     */
    String CUSTOMER_ACQUISITION_LINK_LIST = "/cgi-bin/externalcontact/customer_acquisition/list_link";
    /**
     * 获取获客链接详情
     */
    String CUSTOMER_ACQUISITION_LINK_GET = "/cgi-bin/externalcontact/customer_acquisition/get";
    /**
     * 创建获客链接
     */
    String CUSTOMER_ACQUISITION_LINK_CREATE = "/cgi-bin/externalcontact/customer_acquisition/create_link";
    /**
     * 编辑获客链接
     */
    String CUSTOMER_ACQUISITION_LINK_UPDATE = "/cgi-bin/externalcontact/customer_acquisition/update_link";
    /**
     * 删除获客链接
     */
    String CUSTOMER_ACQUISITION_LINK_DELETE = "/cgi-bin/externalcontact/customer_acquisition/delete_link";
    /**
     * 获取获客客户列表
     */
    String CUSTOMER_ACQUISITION_CUSTOMER = "/cgi-bin/externalcontact/customer_acquisition/customer";
    /**
     * 查询剩余使用量
     */
    String CUSTOMER_ACQUISITION_QUOTA = "/cgi-bin/externalcontact/customer_acquisition_quota";

    /**
     * 查询链接使用详情
     */
    String CUSTOMER_ACQUISITION_STATISTIC = "/cgi-bin/externalcontact/customer_acquisition/statistic";

    /**
     * 检查用户是否配置了客户联系功能使用权限.
     */
    String CHECK_FOLLOW_USER = "/cgi-bin/externalcontact/check_follow_user";

    /** 获取成员多次收消息详情。 */
    String CUSTOMER_ACQUISITION_GET_CHAT_INFO = "/cgi-bin/externalcontact/customer_acquisition/get_chat_info";

    /**
     * 生成代支付key.
     */
    String CUSTOMER_ACQUISITION_CREATE_ONCE_KEY = "/cgi-bin/externalcontact/customer_acquisition/create_once_key";

    /**
     * 获取组件授权信息.
     */
    String CUSTOMER_ACQUISITION_GET_COMP_AUTH_INFO = "/cgi-bin/externalcontact/customer_acquisition/get_comp_auth_info";

    /**
     * 获取客户可建联成员.
     */
    String CUSTOMER_ACQUISITION_APP_GET_PERMIT = "/cgi-bin/externalcontact/customer_acquisition_app/get_permit";
  }

  /**
   * The interface Kf.
   */
  interface Kf {
    /**
     * The constant ACCOUNT_ADD.
     */
    String ACCOUNT_ADD = "/cgi-bin/kf/account/add";
    /**
     * The constant ACCOUNT_UPD.
     */
    String ACCOUNT_UPD = "/cgi-bin/kf/account/update";
    /**
     * The constant ACCOUNT_DEL.
     */
    String ACCOUNT_DEL = "/cgi-bin/kf/account/del";
    /**
     * The constant ACCOUNT_LIST.
     */
    String ACCOUNT_LIST = "/cgi-bin/kf/account/list";
    /**
     * The constant ADD_CONTACT_WAY.
     */
    String ADD_CONTACT_WAY = "/cgi-bin/kf/add_contact_way";

    /**
     * The constant SERVICER_ADD.
     */
    String SERVICER_ADD = "/cgi-bin/kf/servicer/add";
    /**
     * The constant SERVICER_DEL.
     */
    String SERVICER_DEL = "/cgi-bin/kf/servicer/del";
    /**
     * The constant SERVICER_LIST.
     */
    String SERVICER_LIST = "/cgi-bin/kf/servicer/list?open_kfid=";

    /**
     * The constant SERVICE_STATE_GET.
     */
    String SERVICE_STATE_GET = "/cgi-bin/kf/service_state/get";
    /**
     * The constant SERVICE_STATE_TRANS.
     */
    String SERVICE_STATE_TRANS = "/cgi-bin/kf/service_state/trans";

    /**
     * The constant SYNC_MSG.
     */
    String SYNC_MSG = "/cgi-bin/kf/sync_msg";
    /**
     * The constant SEND_MSG.
     */
    String SEND_MSG = "/cgi-bin/kf/send_msg";

    /**
     * The constant SEND_MSG_ON_EVENT.
     */
    String SEND_MSG_ON_EVENT = "/cgi-bin/kf/send_msg_on_event";
    /**
     * The constant CUSTOMER_BATCH_GET.
     */
    String CUSTOMER_BATCH_GET = "/cgi-bin/kf/customer/batchget";
    /**
     * The constant GET_CORP_STATISTIC.
     */
    String GET_CORP_STATISTIC = "/cgi-bin/kf/get_corp_statistic";

    /**
     * 微信客服组件获取客服数据统计.
     */
    String GET_STATISTIC = "/cgi-bin/kf/get_statistic";

    /**
     * The constant GET_SERVICER_STATISTIC.
     */
    String GET_SERVICER_STATISTIC = "/cgi-bin/kf/get_servicer_statistic";

    /**
     * The constant CUSTOMER_GET_UPGRADE_SERVICE_CONFIG.
     */
    String CUSTOMER_GET_UPGRADE_SERVICE_CONFIG = "/cgi-bin/kf/customer/get_upgrade_service_config";
    /**
     * The constant CUSTOMER_UPGRADE_SERVICE.
     */
    String CUSTOMER_UPGRADE_SERVICE = "/cgi-bin/kf/customer/upgrade_service";
    /**
     * The constant CUSTOMER_CANCEL_UPGRADE_SERVICE.
     */
    String CUSTOMER_CANCEL_UPGRADE_SERVICE = "/cgi-bin/kf/customer/cancel_upgrade_service";

    /** 添加知识库分组。 */
    String KNOWLEDGE_ADD_GROUP = "/cgi-bin/kf/knowledge/add_group";
    /** 删除知识库分组。 */
    String KNOWLEDGE_DEL_GROUP = "/cgi-bin/kf/knowledge/del_group";
    /** 修改知识库分组。 */
    String KNOWLEDGE_MOD_GROUP = "/cgi-bin/kf/knowledge/mod_group";
    /** 获取知识库分组列表。 */
    String KNOWLEDGE_LIST_GROUP = "/cgi-bin/kf/knowledge/list_group";
    /** 添加知识库问答。 */
    String KNOWLEDGE_ADD_INTENT = "/cgi-bin/kf/knowledge/add_intent";
    /** 删除知识库问答。 */
    String KNOWLEDGE_DEL_INTENT = "/cgi-bin/kf/knowledge/del_intent";
    /** 修改知识库问答。 */
    String KNOWLEDGE_MOD_INTENT = "/cgi-bin/kf/knowledge/mod_intent";
    /** 获取知识库问答列表。 */
    String KNOWLEDGE_LIST_INTENT = "/cgi-bin/kf/knowledge/list_intent";

  }

  /**
   * The interface Export.
   */
  interface Export {
    /**
     * The constant SIMPLE_USER.
     */
    String SIMPLE_USER = "/cgi-bin/export/simple_user";
    /**
     * The constant USER.
     */
    String USER = "/cgi-bin/export/user";
    /**
     * The constant DEPARTMENT.
     */
    String DEPARTMENT = "/cgi-bin/export/department";
    /**
     * The constant TAG_USER.
     */
    String TAG_USER = "/cgi-bin/export/taguser";
    /**
     * The constant GET_RESULT.
     */
    String GET_RESULT = "/cgi-bin/export/get_result?jobid=%s";
  }

  interface CorpGroup {
    /** 删除上下游对接规则。 */
    String CHAIN_DELETE_RULE = "/cgi-bin/corpgroup/rule/delete_rule";

    /** 更新上下游对接规则。 */
    String CHAIN_MODIFY_RULE = "/cgi-bin/corpgroup/rule/modify_rule";

    /** 新增上下游对接规则。 */
    String CHAIN_ADD_RULE = "/cgi-bin/corpgroup/rule/add_rule";

    /** 查询上下游对接规则详情。 */
    String CHAIN_GET_RULE_INFO = "/cgi-bin/corpgroup/rule/get_rule_info";

    /** 获取上下游对接规则 ID 列表。 */
    String CHAIN_LIST_IDS = "/cgi-bin/corpgroup/rule/list_ids";

    /** 批量查询上下游客户原有的临时外部联系人 ID。 */
    String CHAIN_EXTERNAL_USERID_TO_PENDING_ID = "/cgi-bin/corpgroup/batch/external_userid_to_pending_id";

    /** 获取上下游未添加客户的临时外部联系人 ID。 */
    String CHAIN_UNIONID_TO_PENDING_ID = "/cgi-bin/corpgroup/unionid_to_pending_id";

    /** 查询上下游已添加客户的外部联系人 ID。 */
    String CHAIN_UNIONID_TO_EXTERNAL_USERID = "/cgi-bin/corpgroup/unionid_to_external_userid";

    /** 批量导入上下游联系人。 */
    String IMPORT_CHAIN_CONTACT = "/cgi-bin/corpgroup/import_chain_contact";

    /** 从上下游移除企业。 */
    String REMOVE_CORP = "/cgi-bin/corpgroup/corp/remove_corp";

    /** 查询下级企业加入的上下游。 */
    String GET_CORP_SHARED_CHAIN_LIST = "/cgi-bin/corpgroup/get_corp_shared_chain_list";

    /** 查询上下游成员自定义 ID。 */
    String GET_CHAIN_USER_CUSTOM_ID = "/cgi-bin/corpgroup/corp/get_chain_user_custom_id";

    /** 查询上下游企业详情。 */
    String GET_CHAIN_CORPINFO = "/cgi-bin/corpgroup/corp/get_chain_corpinfo";

    /** 获取上下游分组中的企业。 */
    String GET_CHAIN_CORPINFO_LIST = "/cgi-bin/corpgroup/corp/get_chain_corpinfo_list";

    /** 获取上下游通讯录分组。 */
    String GET_CHAIN_GROUP = "/cgi-bin/corpgroup/corp/get_chain_group";

    /** 获取上下游列表。 */
    String GET_CHAIN_LIST = "/cgi-bin/corpgroup/corp/get_chain_list";

    /**
     * 获取应用共享信息
     * https://developer.work.weixin.qq.com/document/path/93403
     */
    String LIST_SHARE_APP_INFO = "/cgi-bin/corpgroup/corp/list_app_share_info";
    /**
     * 获取下级/下游企业的access_token
     * https://developer.work.weixin.qq.com/document/path/93359
     */
    String CORP_GET_TOKEN = "/cgi-bin/corpgroup/corp/gettoken";
    /**
     * 获取下级/下游企业小程序session
     * https://developer.work.weixin.qq.com/document/path/93355
     */
    String MA_TRANSFER_SESSION = "/cgi-bin/miniprogram/transfer_session";
    /**
     * 上下游获取异步任务结果
     * https://developer.work.weixin.qq.com/document/path/95823
     */
    String GET_CHAIN_TASK_RESULT = "/cgi-bin/corpgroup/getresult";
  }

  interface LinkedCorp {
    /**
     * 获取应用的可见范围
     * https://developer.work.weixin.qq.com/document/path/93172
     */
    String GET_PERM_LIST = "/cgi-bin/linkedcorp/agent/get_perm_list";
    /**
     * 获取互联企业成员详细信息
     * https://developer.work.weixin.qq.com/document/path/93171
     */
    String GET_USER = "/cgi-bin/linkedcorp/user/get";
    /**
     * 获取互联企业部门成员
     * https://developer.work.weixin.qq.com/document/path/93168
     */
    String GET_USER_SIMPLELIST = "/cgi-bin/linkedcorp/user/simplelist";
    /**
     * 获取互联企业部门成员详情
     * https://developer.work.weixin.qq.com/document/path/93169
     */
    String GET_USER_LIST = "/cgi-bin/linkedcorp/user/list";
    /**
     * 获取互联企业部门列表
     * https://developer.work.weixin.qq.com/document/path/93170
     */
    String GET_DEPARTMENT_LIST = "/cgi-bin/linkedcorp/department/list";
    /**
     * 发送应用消息
     * https://developer.work.weixin.qq.com/document/path/90250
     */
    String SENG_MESSAGE = "/cgi-bin/linkedcorp/message/send";
  }

  interface IdConvert {

    /**
     * 将企业主体下的客户标签ID转换成服务商主体下的客户标签ID。
     */
    String EXTERNAL_TAG_ID = "/cgi-bin/idconvert/external_tagid";

    /**
     * 将微信客户的unionid转为第三方主体的external_userid
     * 该接口有调用频率限制，当subject_type为0时，按企业作如下的限制：10万次/小时、48万次/天、750万次/月
     */
    String UNION_ID_TO_EXTERNAL_USER_ID = "/cgi-bin/idconvert/unionid_to_external_userid";

    /**
     * 将企业主体下的微信客服ID转换成服务商主体下的微信客服ID
     */
    String OPEN_KF_ID = "/cgi-bin/idconvert/open_kfid";

    /**
     * 将应用获取的外部用户临时idtmp_external_userid，转换为external_userid。
     */
    String CONVERT_TMP_EXTERNAL_USER_ID = "/cgi-bin/idconvert/convert_tmp_external_userid";

    /**
     * 获取接口大批量调用凭据.
     */
    String APPLY_MASS_CALL_TICKET = "/cgi-bin/corp/apply_mass_call_ticket";

    /**
     * 完成第三方应用 external_userid 迁移.
     */
    String FINISH_EXTERNAL_USERID_MIGRATION = "/cgi-bin/service/externalcontact/finish_external_userid_migration";

    /**
     * 获取企业 ID 迁移状态.
     */
    String GET_OPENID_MIGRATION = "/cgi-bin/corp/get_openid_migration";

    /**
     * ID 迁移完成状态的设置.
     */
    String FINISH_OPENID_MIGRATION = "/cgi-bin/service/finish_openid_migration";

    /**
     * 申请群 ID 的升级.
     */
    String APPLY_TO_UPGRADE_CHAT_ID = "/cgi-bin/idconvert/apply_to_upgrade_chatid";

    /**
     * 群 ID 转换接口.
     */
    String CHAT_ID = "/cgi-bin/idconvert/chatid";

    /**
     * 转换 external_userid（企业主体转服务商主体）.
     */
    String GET_NEW_EXTERNAL_USERID = "/cgi-bin/externalcontact/get_new_external_userid";

    /**
     * 转换客户群成员 external_userid.
     */
    String GROUPCHAT_GET_NEW_EXTERNAL_USERID = "/cgi-bin/externalcontact/groupchat/get_new_external_userid";
  }

  /**
   * 智能机器人相关接口
   * 官方文档: https://developer.work.weixin.qq.com/document/path/101039
   */
  interface IntelligentRobot {
    /**
     * 创建智能机器人
     */
    String CREATE_ROBOT = "/cgi-bin/intelligent_robot/create";
    
    /**
     * 删除智能机器人
     */
    String DELETE_ROBOT = "/cgi-bin/intelligent_robot/delete";
    
    /**
     * 更新智能机器人
     */
    String UPDATE_ROBOT = "/cgi-bin/intelligent_robot/update";
    
    /**
     * 查询智能机器人
     */
    String GET_ROBOT = "/cgi-bin/intelligent_robot/get";
    
    /**
     * 智能机器人会话
     */
    String CHAT = "/cgi-bin/intelligent_robot/chat";
    
    /**
     * 重置智能机器人会话
     */
    String RESET_SESSION = "/cgi-bin/intelligent_robot/reset_session";

    /**
     * 智能机器人主动发送消息
     * 官方文档: https://developer.work.weixin.qq.com/document/path/100719
     */
    String SEND_MESSAGE = "/cgi-bin/intelligent_robot/send_message";

    /**
     * 智能机器人主动回复消息（通过回调返回的 response_url 调用）
     * 官方文档: https://developer.work.weixin.qq.com/document/path/101138
     */
    String AIBOT_RESPONSE = "/cgi-bin/aibot/response";
  }

  /**
   * 人事助手相关接口.
   * 官方文档：https://developer.work.weixin.qq.com/document/path/99132
   */
  interface Hr {
    /**
     * 获取员工档案字段信息.
     */
    String GET_FIELD_INFO = "/cgi-bin/hr/get_fields";

    /**
     * 获取员工档案数据.
     */
    String GET_EMPLOYEE_FIELD_INFO = "/cgi-bin/hr/get_staff_info";

    /**
     * 更新员工档案数据.
     */
    String UPDATE_EMPLOYEE_FIELD_INFO = "/cgi-bin/hr/update_staff_info";
  }

  /**
   * 待办相关接口.
   * 官方文档：https://developer.work.weixin.qq.com/document/path/101524
   */
  interface Todo {
    /**
     * 获取待办详情
     * https://developer.work.weixin.qq.com/document/path/101524
     */
    String TODO_GET = "/cgi-bin/todo/get";

    /**
     * 更新待办状态
     * https://developer.work.weixin.qq.com/document/path/101534
     */
    String TODO_UPDATE = "/cgi-bin/todo/update";
  }

  /** 安全管理高级功能账号。 */
  interface SecurityVip {
    /** 查询安全管理高级功能账号列表。 */
    String LIST_VIP_USERS = "/cgi-bin/security/vip/list";

    /** 查询安全管理高级功能账号取消分配结果。 */
    String BATCH_DEL_JOB_RESULT = "/cgi-bin/security/vip/batch_del_job_result";

    /** 批量取消分配安全管理高级功能账号。 */
    String SUBMIT_BATCH_DEL_JOB = "/cgi-bin/security/vip/submit_batch_del_job";

    /** 查询安全管理高级功能账号分配结果。 */
    String BATCH_ADD_JOB_RESULT = "/cgi-bin/security/vip/batch_add_job_result";

    /** 批量分配安全管理高级功能账号。 */
    String SUBMIT_BATCH_ADD_JOB = "/cgi-bin/security/vip/submit_batch_add_job";

  }

  /** 安全管理与审计日志。 */
  interface Security {
    /** 获取企业微信域名IP信息。 */
    String GET_SERVER_DOMAIN_IP = "/cgi-bin/security/get_server_domain_ip";

    /** 查询文件操作记录。 */
    String GET_FILE_OPER_RECORD = "/cgi-bin/security/get_file_oper_record";

    /** 查询截屏/录屏操作记录。 */
    String GET_SCREEN_OPER_RECORD = "/cgi-bin/security/get_screen_oper_record";

    /** 获取成员操作记录。 */
    String MEMBER_OPER_LOG_LIST = "/cgi-bin/security/member_oper_log/list";

    /** 获取管理端操作日志。 */
    String ADMIN_OPER_LOG_LIST = "/cgi-bin/security/admin_oper_log/list";
  }

  /** 安全管理可信设备。 */
  interface SecurityTrustDevice {
    /** 导入可信企业设备。 */
    String IMPORT = "/cgi-bin/security/trustdevice/import";

    /** 获取设备信息。 */
    String LIST = "/cgi-bin/security/trustdevice/list";

    /** 获取成员使用设备。 */
    String GET_BY_USER = "/cgi-bin/security/trustdevice/get_by_user";

    /** 删除设备信息。 */
    String DELETE = "/cgi-bin/security/trustdevice/delete";

    /** 确认为可信设备。 */
    String APPROVE = "/cgi-bin/security/trustdevice/approve";

    /** 驳回可信设备申请。 */
    String REJECT = "/cgi-bin/security/trustdevice/reject";
  }

  /** 客户联系、客户朋友圈规则组及其标签。 */
  interface ExternalContactStrategy {
    /** 删除规则组下的客户标签或标签组。 */
    String DEL_STRATEGY_TAG = "/cgi-bin/externalcontact/del_strategy_tag";

    /** 编辑规则组下的客户标签或标签组。 */
    String EDIT_STRATEGY_TAG = "/cgi-bin/externalcontact/edit_strategy_tag";

    /** 为一级规则组添加客户标签。 */
    String ADD_STRATEGY_TAG = "/cgi-bin/externalcontact/add_strategy_tag";

    /** 获取规则组下的客户标签。 */
    String GET_STRATEGY_TAG_LIST = "/cgi-bin/externalcontact/get_strategy_tag_list";

    /** 删除客户朋友圈规则组。 */
    String MOMENT_STRATEGY_DEL = "/cgi-bin/externalcontact/moment_strategy/del";

    /** 编辑客户朋友圈规则组及管理范围。 */
    String MOMENT_STRATEGY_EDIT = "/cgi-bin/externalcontact/moment_strategy/edit";

    /** 创建客户朋友圈规则组。 */
    String MOMENT_STRATEGY_CREATE = "/cgi-bin/externalcontact/moment_strategy/create";

    /** 获取客户朋友圈规则组管理范围。 */
    String MOMENT_STRATEGY_GET_RANGE = "/cgi-bin/externalcontact/moment_strategy/get_range";

    /** 获取客户朋友圈规则组详情。 */
    String MOMENT_STRATEGY_GET = "/cgi-bin/externalcontact/moment_strategy/get";

    /** 获取客户朋友圈规则组列表。 */
    String MOMENT_STRATEGY_LIST = "/cgi-bin/externalcontact/moment_strategy/list";

    /** 删除客户联系规则组。 */
    String CUSTOMER_STRATEGY_DEL = "/cgi-bin/externalcontact/customer_strategy/del";

    /** 编辑客户联系规则组及管理范围。 */
    String CUSTOMER_STRATEGY_EDIT = "/cgi-bin/externalcontact/customer_strategy/edit";

    /** 创建客户联系规则组。 */
    String CUSTOMER_STRATEGY_CREATE = "/cgi-bin/externalcontact/customer_strategy/create";

    /** 获取客户联系规则组管理范围。 */
    String CUSTOMER_STRATEGY_GET_RANGE = "/cgi-bin/externalcontact/customer_strategy/get_range";

    /** 获取客户联系规则组详情。 */
    String CUSTOMER_STRATEGY_GET = "/cgi-bin/externalcontact/customer_strategy/get";

    /** 获取客户联系规则组列表。 */
    String CUSTOMER_STRATEGY_LIST = "/cgi-bin/externalcontact/customer_strategy/list";

  }

  /** 电子发票报销。 */
  interface ReimburseInvoice {
    /** 批量更新电子发票报销状态。 */
    String UPDATE_STATUS_BATCH = "/cgi-bin/card/invoice/reimburse/updatestatusbatch";

    /** 更新单张电子发票报销状态。 */
    String UPDATE_INVOICE_STATUS = "/cgi-bin/card/invoice/reimburse/updateinvoicestatus";

    /** 批量查询电子发票。 */
    String GET_INVOICE_BATCH = "/cgi-bin/card/invoice/reimburse/getinvoiceinfobatch";

    /** 查询电子发票。 */
    String GET_INVOICE_INFO = "/cgi-bin/card/invoice/reimburse/getinvoiceinfo";

  }

  /** 居民联系的网格与事件分类。 */
  interface Grid {
    /** 查询网格列表。 */
    String LIST_GRIDS = "/cgi-bin/report/grid/list";

    /** 删除网格和子网格。 */
    String DELETE_GRID = "/cgi-bin/report/grid/delete";

    /** 编辑网格。 */
    String UPDATE_GRID = "/cgi-bin/report/grid/update";

    /** 添加网格。 */
    String ADD_GRID = "/cgi-bin/report/grid/add";

    /** 查询网格事件分类列表。 */
    String LIST_CATA = "/cgi-bin/report/grid/list_cata";

    /** 删除网格事件分类。 */
    String DELETE_CATA = "/cgi-bin/report/grid/delete_cata";

    /** 修改网格事件分类。 */
    String UPDATE_CATA = "/cgi-bin/report/grid/update_cata";

    /** 添加网格事件分类。 */
    String ADD_CATA = "/cgi-bin/report/grid/add_cata";

    /** 查询成员管理和参与的网格。 */
    String GET_USER_GRID_INFO = "/cgi-bin/report/grid/get_user_grid_info";

  }

  /** 巡查上报与居民上报。 */
  interface GridReport {
    /** 查询居民上报事件分类统计。 */
    String RESIDENT_CATEGORY_STATISTIC = "/cgi-bin/report/resident/category_statistic";

    /** 居民上报事件详情。 */
    String RESIDENT_GET_ORDER_INFO = "/cgi-bin/report/resident/get_order_info";

    /** 居民上报事件列表。 */
    String RESIDENT_GET_ORDER_LIST = "/cgi-bin/report/resident/get_order_list";

    /** 居民上报成员统计。 */
    String RESIDENT_GET_USER_STATUS = "/cgi-bin/report/resident/get_user_status";

    /** 居民上报单位统计。 */
    String RESIDENT_GET_CORP_STATUS = "/cgi-bin/report/resident/get_corp_status";

    /** 居民上报网格及负责人。 */
    String RESIDENT_GET_GRID_INFO = "/cgi-bin/report/resident/get_grid_info";

    /** 巡查上报事件详情。 */
    String PATROL_GET_ORDER_INFO = "/cgi-bin/report/patrol/get_order_info";

    /** 巡查上报事件列表。 */
    String PATROL_GET_ORDER_LIST = "/cgi-bin/report/patrol/get_order_list";

    /** 巡查上报事件分类统计。 */
    String PATROL_CATEGORY_STATISTIC = "/cgi-bin/report/patrol/category_statistic";

    /** 巡查上报成员统计。 */
    String PATROL_GET_USER_STATUS = "/cgi-bin/report/patrol/get_user_status";

    /** 巡查上报单位统计。 */
    String PATROL_GET_CORP_STATUS = "/cgi-bin/report/patrol/get_corp_status";

    /** 巡查上报网格及负责人。 */
    String PATROL_GET_GRID_INFO = "/cgi-bin/report/patrol/get_grid_info";

  }

  /** 企业邮箱。 */
  interface Exmail {
    /** 更新成员邮箱功能属性。 */
    String EXMAIL_USEROPTION_UPDATE = "/cgi-bin/exmail/useroption/update";

    /** 获取成员邮箱功能属性。 */
    String EXMAIL_USEROPTION_GET = "/cgi-bin/exmail/useroption/get";

    /** 查询成员邮箱未读数。 */
    String EXMAIL_MAIL_GET_NEWCOUNT = "/cgi-bin/exmail/mail/get_newcount";

    /** 启用或禁用邮箱账号。 */
    String EXMAIL_ACCOUNT_ACT_EMAIL = "/cgi-bin/exmail/account/act_email";

    /** 分页查询邮箱高级功能账号。 */
    String EXMAIL_VIP_LIST = "/cgi-bin/exmail/vip/list";

    /** 删除公共邮箱客户端专用密码。 */
    String EXMAIL_PUBLICMAIL_DELETE_AUTH_CODE = "/cgi-bin/exmail/publicmail/delete_auth_code";

    /** 查询公共邮箱客户端专用密码元数据。 */
    String EXMAIL_PUBLICMAIL_GET_AUTH_CODE_LIST = "/cgi-bin/exmail/publicmail/get_auth_code_list";

    /** 批量撤销邮箱高级功能。 */
    String EXMAIL_VIP_BATCH_DEL = "/cgi-bin/exmail/vip/batch_del";

    /** 批量分配邮箱高级功能。 */
    String EXMAIL_VIP_BATCH_ADD = "/cgi-bin/exmail/vip/batch_add";

    /** 搜索公共邮箱。 */
    String EXMAIL_PUBLICMAIL_SEARCH = "/cgi-bin/exmail/publicmail/search";

    /** 批量查询公共邮箱详情。 */
    String EXMAIL_PUBLICMAIL_GET = "/cgi-bin/exmail/publicmail/get";

    /** 删除公共邮箱。 */
    String EXMAIL_PUBLICMAIL_DELETE = "/cgi-bin/exmail/publicmail/delete";

    /** 更新公共邮箱。 */
    String EXMAIL_PUBLICMAIL_UPDATE = "/cgi-bin/exmail/publicmail/update";

    /** 创建公共邮箱。 */
    String EXMAIL_PUBLICMAIL_CREATE = "/cgi-bin/exmail/publicmail/create";

    /** 搜索邮件群组。 */
    String EXMAIL_GROUP_SEARCH = "/cgi-bin/exmail/group/search";

    /** 获取邮件群组详情。 */
    String EXMAIL_GROUP_GET = "/cgi-bin/exmail/group/get";

    /** 删除邮件群组。 */
    String EXMAIL_GROUP_DELETE = "/cgi-bin/exmail/group/delete";

    /** 更新邮件群组。 */
    String EXMAIL_GROUP_UPDATE = "/cgi-bin/exmail/group/update";

    /** 创建邮件群组。 */
    String EXMAIL_GROUP_CREATE = "/cgi-bin/exmail/group/create";

    /** 查询应用邮箱账号及别名。 */
    String EXMAIL_APP_GET_EMAIL_ALIAS = "/cgi-bin/exmail/app/get_email_alias";

    /** 更新应用邮箱账号。 */
    String EXMAIL_APP_UPDATE_EMAIL_ALIAS = "/cgi-bin/exmail/app/update_email_alias";

    /** 读取应用邮箱邮件原文。 */
    String EXMAIL_APP_READ_MAIL = "/cgi-bin/exmail/app/read_mail";

    /** 分页查询应用收件箱。 */
    String EXMAIL_APP_GET_MAIL_LIST = "/cgi-bin/exmail/app/get_mail_list";

  }

  /** 企业微信对外收款。 */
  interface ExternalPay {
    /** 查询商户号详情。 */
    String GET_MERCHANT = "/cgi-bin/externalpay/getmerchant";

    /** 设置已绑定商户号的使用范围。 */
    String SET_MERCHANT_USE_SCOPE = "/cgi-bin/externalpay/set_mch_use_scope";

    /** 获取对外收款记录。 */
    String LIST_BILLS = "/cgi-bin/externalpay/get_bill_list";

    /** 获取收款项目的商户单号。 */
    String GET_PAYMENT_INFO = "/cgi-bin/externalpay/get_payment_info";

    /** 获取资金流水。 */
    String LIST_FUND_FLOWS = "/cgi-bin/externalpay/get_fund_flow";
  }

  /** 企业微信小程序收款。 */
  interface MiniAppPay {
    /** 提交图片（上传对外收款账户申请图片）。 */
    String UPLOAD_IMAGE = "/cgi-bin/miniapppay/upload_image";

    /** 提交创建对外收款账户的申请单。 */
    String APPLY_MCH = "/cgi-bin/miniapppay/apply_mch";

    /** 查询申请单状态。 */
    String GET_APPLYMENT_STATUS = "/cgi-bin/miniapppay/get_applyment_status";

    /** 小程序下单。 */
    String CREATE_ORDER = "/cgi-bin/miniapppay/create_order";

    /** 获取支付签名。 */
    String GET_SIGN = "/cgi-bin/miniapppay/get_sign";

    /** 查询订单。 */
    String GET_ORDER = "/cgi-bin/miniapppay/get_order";

    /** 关闭订单。 */
    String CLOSE_ORDER = "/cgi-bin/miniapppay/close_order";

    /** 申请退款。 */
    String REFUND = "/cgi-bin/miniapppay/refund";

    /** 查询退款。 */
    String GET_REFUND_DETAIL = "/cgi-bin/miniapppay/get_refund_detail";

    /** 申请交易账单。 */
    String GET_BILL = "/cgi-bin/miniapppay/get_bill";
  }

  /** 企业微信数据与智能专区。 */
  interface ChatData {
    /** 设置公钥。 */
    String SET_PUBLIC_KEY = "/cgi-bin/chatdata/set_public_key";

    /** 获取会话存档授权成员列表。 */
    String GET_AUTH_USER_LIST = "/cgi-bin/chatdata/get_auth_user_list";

    /** 设置专区接收回调事件。 */
    String SET_RECEIVE_CALLBACK = "/cgi-bin/chatdata/set_receive_callback";

    /** 设置成员会话组件敏感信息隐藏配置。 */
    String SET_HIDE_SENSITIVEINFO_CONFIG = "/cgi-bin/chatdata/set_hide_sensitiveinfo_config";

    /** 获取成员会话组件敏感信息隐藏配置。 */
    String GET_HIDE_SENSITIVEINFO_CONFIG = "/cgi-bin/chatdata/get_hide_sensitiveinfo_config";

    /** 设置日志打印级别。 */
    String SET_LOG_LEVEL = "/cgi-bin/chatdata/set_log_level";

    /** 获取当前日志打印级别。 */
    String GET_LOG_LEVEL = "/cgi-bin/chatdata/get_log_level";

    /** 上传临时文件到数据专区。 */
    String UPLOAD_MEDIA = "/cgi-bin/chatdata/upload_media";

    /** 获取文件内容存档授权成员列表。 */
    String DOCDATA_GET_AUTH_USER_LIST = "/cgi-bin/docdata/get_auth_user_list";

    /** 应用同步调用专区程序。 */
    String SYNC_CALL_PROGRAM = "/cgi-bin/chatdata/sync_call_program";

    /** 创建专区程序异步调用任务。 */
    String ASYNC_PROGRAM_TASK = "/cgi-bin/chatdata/async_program_task";

    /** 获取专区程序异步任务结果。 */
    String ASYNC_PROGRAM_RESULT = "/cgi-bin/chatdata/async_program_result";

    /** 开启专区调试模式。 */
    String OPEN_DEBUG_MODE = "/cgi-bin/chatdata/open_debug_mode";

    /** 关闭专区调试模式。 */
    String CLOSE_DEBUG_MODE = "/cgi-bin/chatdata/close_debug_mode";

    /** 获取专区调试模式状态。 */
    String CHECK_DEBUG_MODE = "/cgi-bin/chatdata/check_debug_mode";

    /** 获取数据与智能专区授权信息。 */
    String GET_CORP_AUTH_INFO = "/cgi-bin/chatdata/get_corp_auth_info";

    /** 获取文件内容存档授权信息。 */
    String DOCDATA_GET_AUTH_INFO = "/cgi-bin/docdata/get_auth_info";
  }

  /**
   * 紧急通知应用接口.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91623">紧急通知应用</a></p>
   */
  interface Pstncc {
    /** 发起语音电话（91627）。 */
    String CALL = "/cgi-bin/pstncc/call";

    /** 获取接听状态（91628）。 */
    String GET_STATES = "/cgi-bin/pstncc/getstates";
  }

  /**
   * 高级功能成员申请管理接口.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99860">高级功能</a></p>
   */
  interface AdvancedFeature {
    /** 设置审批单审批信息（99880）。 */
    String SET_APPROVAL_DETAIL = "/cgi-bin/advanced_feature/set_approval_detail";

    /** 批量获取申请单 ID（99883）。 */
    String GET_APPLY_ID_LIST = "/cgi-bin/advanced_feature/get_apply_id_list";

    /** 获取申请单详细信息（99885）。 */
    String GET_APPROVAL_INFO = "/cgi-bin/advanced_feature/get_approval_info";
  }
}
