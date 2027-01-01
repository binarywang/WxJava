package me.chanjar.weixin.cp.constant;

import lombok.experimental.UtilityClass;

/**
 * <pre>
 * 企业微信常量
 * Created by Binary Wang on 2018/8/25.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@UtilityClass
public class WxCpConsts {
  /**
   * 企业微信端推送过来的事件类型.
   * 参考文档：https://work.weixin.qq.com/api/doc#12974
   */
  @UtilityClass
  public static class EventType {
    /**
     * 成员关注事件.
     */
    public static final String SUBSCRIBE = "subscribe";

    /**
     * 成员取消关注事件.
     */
    public static final String UNSUBSCRIBE = "unsubscribe";

    /**
     * 进入应用事件.
     */
    public static final String ENTER_AGENT = "enter_agent";

    /**
     * 上报地理位置.
     */
    public static final String LOCATION = "LOCATION";

    /**
     * 异步任务完成事件推送.
     */
    public static final String BATCH_JOB_RESULT = "batch_job_result";

    /**
     * 企业微信通讯录变更事件.
     */
    public static final String CHANGE_CONTACT = "change_contact";

    /** 公共邮箱变更。 */
    public static final String PUBLIC_EMAIL_CHANGE = "public_email_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97495">应用邮箱收信事件</a>。 */
    public static final String APP_EMAIL_CHANGE = "app_email_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98781">会议或网络研讨会变更</a>。 */
    public static final String MEETING_CHANGE = "meeting_change";

    /** 会议统计事件，区别于预约会议变更。 */
    public static final String MEETING_STATISTICS = "meeting_statistics";

    /**
     * 企业微信模板卡片事件推送
     */
    public static final String TEMPLATE_CARD_EVENT = "template_card_event";

    /**
     * 点击菜单拉取消息的事件推送.
     */
    public static final String CLICK = "click";

    /**
     * 点击菜单跳转链接的事件推送.
     */
    public static final String VIEW = "view";

    /**
     * 点击菜单跳转小程序的事件推送.
     * <p>文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90240">接收事件格式</a>
     */
    public static final String VIEW_MINIPROGRAM = "view_miniprogram";

    /**
     * 扫码推事件的事件推送.
     */
    public static final String SCANCODE_PUSH = "scancode_push";

    /**
     * 扫码推事件且弹出“消息接收中”提示框的事件推送.
     */
    public static final String SCANCODE_WAITMSG = "scancode_waitmsg";

    /**
     * 弹出系统拍照发图的事件推送.
     */
    public static final String PIC_SYSPHOTO = "pic_sysphoto";

    /**
     * 弹出拍照或者相册发图的事件推送.
     */
    public static final String PIC_PHOTO_OR_ALBUM = "pic_photo_or_album";

    /**
     * 弹出微信相册发图器的事件推送.
     */
    public static final String PIC_WEIXIN = "pic_weixin";

    /**
     * 弹出地理位置选择器的事件推送.
     */
    public static final String LOCATION_SELECT = "location_select";

    /**
     * 任务卡片事件推送.
     */
    public static final String TASKCARD_CLICK = "taskcard_click";

    /**
     * 企业互联共享应用事件回调.
     */
    public static final String SHARE_AGENT_CHANGE = "share_agent_change";

    /**
     * 上下游共享应用事件回调.
     */
    public static final String SHARE_CHAIN_CHANGE = "share_chain_change";

    /**
     * 通用模板卡片右上角菜单事件推送.
     */
    public static final String TEMPLATE_CARD_MENU_EVENT = "template_card_menu_event";

    /**
     * 长期未使用应用停用预警事件.
     */
    public static final String INACTIVE_ALERT = "inactive_alert";

    /**
     * 长期未使用应用临时停用事件.
     */
    public static final String CLOSE_INACTIVE_AGENT = "close_inactive_agent";

    /**
     * 长期未使用应用重新启用事件.
     */
    public static final String REOPEN_INACTIVE_AGENT = "reopen_inactive_agent";

    /**
     * 应用低活跃预警事件.
     */
    public static final String LOW_ACTIVE_ALERT = "low_active_alert";

    /**
     * 低活跃应用事件.
     */
    public static final String LOW_ACTIVE = "low_active";

    /**
     * 低活跃应用活跃恢复事件.
     */
    public static final String ACTIVE_RESTORED = "active_restored";

    /**
     * {@code 企业成员添加外部联系人事件推送 & 会话存档客户同意进行聊天内容存档事件回调事件}
     */
    public static final String CHANGE_EXTERNAL_CONTACT = "change_external_contact";

    /**
     * 客户群事件推送
     */
    public static final String CHANGE_EXTERNAL_CHAT = "change_external_chat";

    /**
     * 企业客户标签事件推送
     */
    public static final String CHANGE_EXTERNAL_TAG = "change_external_tag";

    /**
     * 企业微信审批事件推送（自建应用审批）
     * https://developer.work.weixin.qq.com/document/path/90269
     */
    public static final String OPEN_APPROVAL_CHANGE = "open_approval_change";

    /**
     * 企业微信审批事件推送（系统审批）
     */
    public static final String SYS_APPROVAL_CHANGE = "sys_approval_change";

    /**
     * 修改日历事件
     */
    public static final String MODIFY_CALENDAR = "modify_calendar";

    /**
     * 删除日历事件
     */
    public static final String DELETE_CALENDAR = "delete_calendar";

    /**
     * 添加日程事件
     */
    public static final String ADD_SCHEDULE = "add_schedule";

    /**
     * 修改日程事件
     */
    public static final String MODIFY_SCHEDULE = "modify_schedule";

    /**
     * 删除日程事件
     */
    public static final String DELETE_SCHEDULE = "delete_schedule";

    /**
     * 日程回执事件
     */
    public static final String RESPOND_SCHEDULE = "respond_schedule";

    /**
     * 会议室预定事件.
     */
    public static final String BOOK_MEETING_ROOM = "book_meeting_room";

    /**
     * 会议室取消事件.
     */
    public static final String CANCEL_MEETING_ROOM = "cancel_meeting_room";

    /**
     * 家校通讯录事件
     */
    public static final String CHANGE_SCHOOL_CONTACT = "change_school_contact";

    /**
     * 产生会话回调事件
     */
    public static final String MSGAUDIT_NOTIFY = "msgaudit_notify";

    /**
     * 直播回调事件
     */
    public static final String LIVING_STATUS_CHANGE = "living_status_change";

    /**
     * 微信客服消息事件
     */
    public static final String KF_MSG_OR_EVENT = "kf_msg_or_event";

    /**
     * 客服账号授权变更事件
     */
    public static final String KF_ACCOUNT_AUTH_CHANGE = "kf_account_auth_change";

    /**
     * 获客助手事件通知
     */
    public static final String CUSTOMER_ACQUISITION = "customer_acquisition";

    /**
     * <a href="https://developer.work.weixin.qq.com/document/path/96488#%E5%9B%9E%E8%B0%83%E5%BC%82%E6%AD%A5%E4%BB%BB%E5%8A%A1%E7%BB%93%E6%9E%9C">异步上传临时素材结果回调通知</a>
     */
    public static final String UPLOAD_MEDIA_JOB_FINISH = "upload_media_job_finish";

    /** <a href="https://developer.work.weixin.qq.com/document/path/95796">上下游变更回调事件</a>。 */
    public static final String CHANGE_CHAIN = "change_chain";

    /** <a href="https://developer.work.weixin.qq.com/document/path/100080">安全管理回调通知（域名IP变更）</a>。 */
    public static final String SECURITY = "security";

    /** <a href="https://developer.work.weixin.qq.com/document/path/99998">数据与智能专区应用接收通知事件</a>。 */
    public static final String PROGRAM_NOTIFY = "program_notify";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97833">文档/收集表变更回调事件</a>。 */
    public static final String DOC_CHANGE = "doc_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97214">考勤打卡原始数据回调</a>。 */
    public static final String DEVICE_CHECKIN_DATA_REPORT = "device_checkin_data_report";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97215">门禁通行原始数据回调</a>。 */
    public static final String DEVICE_ACCESSCONTROL_DATA_REPORT = "device_accesscontrol_data_report";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97216">体温检测原始数据回调</a>。 */
    public static final String DEVICE_TEMPERATURE_DATA_REPORT = "device_temperature_data_report";

    /** <a href="https://developer.work.weixin.qq.com/document/path/100987">智能表格字段/记录变更回调事件</a>。 */
    public static final String SMART_SHEET_CHANGE = "smart_sheet_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/99876">高级功能成员申请提交回调事件</a>。 */
    public static final String SUBMIT_VIP_ACCOUNT_APPROVAL = "submit_vip_account_approval";

    /** <a href="https://developer.work.weixin.qq.com/document/path/99877">高级功能成员申请终止回调事件</a>。 */
    public static final String FINISH_VIP_ACCOUNT_APPROVAL = "finish_vip_account_approval";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97898">微盘容量不足事件</a>。 */
    public static final String WEDRIVE_INSUFFICIENT_CAPACITY = "wedrive_insufficient_capacity";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97899">微盘空间变更事件</a>。 */
    public static final String WEDRIVE_SPACE_CHANGE = "wedrive_space_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/97900">微盘文件变更事件</a>。 */
    public static final String WEDRIVE_FILE_CHANGE = "wedrive_file_change";

  }

  /**
   * 获客助手事件通知CHANGE_TYPE
   * https://developer.work.weixin.qq.com/document/path/97299
   */
  @UtilityClass
  public static class CustomerAcquisitionChangeType {

    /**
     * 获客额度即将耗尽事件
     */
    public static final String BALANCE_LOW = "balance_low";

    /**
     * 使用量已经耗尽事件
     */
    public static final String BALANCE_EXHAUSTED = "balance_exhausted";

    /**
     * 获客链接不可用事件
     */
    public static final String LINK_UNAVAILABLE = "link_unavailable";

    /**
     * 微信客户发起会话事件
     */
    public static final String CUSTOMER_START_CHAT = "customer_start_chat";

    /** 成员多次收消息事件。 */
    public static final String MESSAGE_FROM_CUSTOMER = "message_from_customer";

    /** 客户删除成员事件。 */
    public static final String DEL_FOLLOW_USER = "del_follow_user";

    /** 微信客户打开获客链接事件。 */
    public static final String OPEN_PROFILE = "open_profile";

    /** 获客额度即将过期事件。 */
    public static final String QUOTA_EXPIRE_SOON = "quota_expire_soon";

    /** 可用获客额度从零恢复事件。 */
    public static final String BALANCE_INCREASED = "balance_increased";

    /**
     * 删除获客链接事件
     */
    public static final String DELETE_LINK = "delete_link";

    /**
     * 通过获客链接申请好友事件
     */
    public static final String friend_request = "friend_request";

    /**
     * 通过获客链接申请好友事件.
     */
    public static final String FRIEND_REQUEST = "friend_request";

    /**
     * 获客链接成员异常事件.
     */
    public static final String MEMBER_INTERCEPTED = "member_intercepted";

  }

  /**
   * 会话存档事件CHANGE_TYPE
   * https://developer.work.weixin.qq.com/document/path/92005
   */
  @UtilityClass
  public static class MsgAuditChangeType {

    /**
     * The constant MSG_AUDIT_APPROVED.
     */
    public static final String MSG_AUDIT_APPROVED = "msg_audit_approved";

  }

  /**
   * 会话存档媒体类型
   * https://developer.work.weixin.qq.com/document/path/91774
   */
  @UtilityClass
  public static class MsgAuditMediaType {

    /**
     * 图片
     */
    public static final String IMAGE = "image";

    /**
     * 语音
     */
    public static final String VOICE = "voice";

    /**
     * 视频
     */
    public static final String VIDEO = "video";

    /**
     * 表情
     */
    public static final String EMOTION = "emotion";

    /**
     * 文件
     */
    public static final String FILE = "file";

    /**
     * 音频存档消息
     */
    public static final String MEETING_VOICE_CALL = "meeting_voice_call";

    /**
     * 音频共享文档消息
     */
    public static final String VOIP_DOC_SHARE = "voip_doc_share";

    @UtilityClass
    public static class MsgAuditSuffix {

      public static final String JPG = ".jpg";
      public static final String PNG = ".png";
      public static final String GIF = ".gif";
      public static final String MP4 = ".mp4";
      public static final String AMR = ".amr";

    }

  }

  /**
   * 家校通讯录变更事件CHANGE_TYPE
   */
  @UtilityClass
  public static class SchoolContactChangeType {

    /**
     * 部门变更事件
     * https://developer.work.weixin.qq.com/document/path/92052
     */
    public static final String CREATE_DEPARTMENT = "create_department";
    /**
     * The constant UPDATE_DEPARTMENT.
     */
    public static final String UPDATE_DEPARTMENT = "update_department";
    /**
     * The constant DELETE_DEPARTMENT.
     */
    public static final String DELETE_DEPARTMENT = "delete_department";

    /**
     * 成员变更事件
     * https://developer.work.weixin.qq.com/document/path/92032
     */
    public static final String CREATE_STUDENT = "create_student";
    /**
     * The constant UPDATE_STUDENT.
     */
    public static final String UPDATE_STUDENT = "update_student";
    /**
     * The constant DELETE_STUDENT.
     */
    public static final String DELETE_STUDENT = "delete_student";
    /**
     * The constant CREATE_PARENT.
     */
    public static final String CREATE_PARENT = "create_parent";
    /**
     * The constant UPDATE_PARENT.
     */
    public static final String UPDATE_PARENT = "update_parent";
    /**
     * The constant DELETE_PARENT.
     */
    public static final String DELETE_PARENT = "delete_parent";
    /**
     * The constant SUBSCRIBE.
     */
    public static final String SUBSCRIBE = "subscribe";
    /**
     * The constant UNSUBSCRIBE.
     */
    public static final String UNSUBSCRIBE = "unsubscribe";

  }

  /**
   * 企业外部联系人变更事件的CHANGE_TYPE
   */
  @UtilityClass
  public static class ExternalContactChangeType {
    /**
     * 新增外部联系人
     */
    public static final String ADD_EXTERNAL_CONTACT = "add_external_contact";
    /**
     * 编辑外部联系人
     */
    public static final String EDIT_EXTERNAL_CONTACT = "edit_external_contact";
    /**
     * 删除外部联系人
     */
    public static final String DEL_EXTERNAL_CONTACT = "del_external_contact";

    /**
     * 外部联系人免验证添加成员事件
     */
    public static final String ADD_HALF_EXTERNAL_CONTACT = "add_half_external_contact";
    /**
     * 删除跟进成员事件
     */
    public static final String DEL_FOLLOW_USER = "del_follow_user";
    /**
     * 客户接替失败事件
     */
    public static final String TRANSFER_FAIL = "transfer_fail";

    /**
     * The type External contact transfer fail reason.
     */
    @UtilityClass
    public static class ExternalContactTransferFailReason {
      /**
       * 客户拒绝
       */
      public static final String CUSTOMER_REFUSED = "customer_refused";
      /**
       * 接替成员的客户数达到上限
       */
      public static final String CUSTOMER_LIMIT_EXCEED = "customer_limit_exceed";
    }
  }

  /**
   * The type External chat change type.
   */
  @UtilityClass
  public static class ExternalChatChangeType {
    /**
     * 客户群变更事件
     */
    public static final String CREATE = "create";
    /**
     * 客户群变更事件
     */
    public static final String UPDATE = "update";
    /**
     * 客户群解散事件
     */
    public static final String DISMISS = "dismiss";

    /**
     * The type External chat update detail.
     */
    @UtilityClass
    public static class ExternalChatUpdateDetail {
      /**
       * 成员入群
       */
      public static final String ADD_MEMBER = "add_member";
      /**
       * 成员退群
       */
      public static final String DEL_MEMBER = "del_member";
      /**
       * 群主变更
       */
      public static final String CHANGE_OWNER = "change_owner";
      /**
       * 群名变更
       */
      public static final String CHANGE_NAME = "change_name";
      /**
       * 群公告变更
       */
      public static final String CHANGE_NOTICE = "change_notice";
    }
  }

  /**
   * The type External tag change type.
   */
  @UtilityClass
  public static class ExternalTagChangeType {

    /**
     * 创建企业客户标签
     */
    public static final String CREATE = "create";
    /**
     * 变更企业客户标签
     */
    public static final String UPDATE = "update";
    /**
     * 删除企业客户标签
     */
    public static final String DELETE = "delete";
    /**
     * 重排企业客户标签
     */
    public static final String SHUFFLE = "shuffle";
  }

  /**
   * The type Tage type.
   */
  @UtilityClass
  public static class TageType {
    /**
     * 标签
     */
    public static final String TAG = "tag";
    /**
     * 标签组
     */
    public static final String TAG_GROUP = "tag_group";
  }


  /**
   * 企业微信通讯录变更事件.
   */
  @UtilityClass
  public static class ContactChangeType {
    /**
     * 新增成员事件.
     */
    public static final String CREATE_USER = "create_user";

    /**
     * 更新成员事件.
     */
    public static final String UPDATE_USER = "update_user";

    /**
     * 删除成员事件.
     */
    public static final String DELETE_USER = "delete_user";

    /**
     * 新增部门事件.
     */
    public static final String CREATE_PARTY = "create_party";

    /**
     * 更新部门事件.
     */
    public static final String UPDATE_PARTY = "update_party";

    /**
     * 删除部门事件.
     */
    public static final String DELETE_PARTY = "delete_party";

    /**
     * 标签成员变更事件.
     */
    public static final String UPDATE_TAG = "update_tag";

  }

  /**
   * 互联企业发送应用消息的消息类型.
   */
  @UtilityClass
  public static class LinkedCorpMsgType {
    /**
     * 文本消息.
     */
    public static final String TEXT = "text";
    /**
     * 图片消息.
     */
    public static final String IMAGE = "image";
    /**
     * 视频消息.
     */
    public static final String VIDEO = "video";
    /**
     * 图文消息（点击跳转到外链）.
     */
    public static final String NEWS = "news";
    /**
     * 图文消息（点击跳转到图文消息页面）.
     */
    public static final String MPNEWS = "mpnews";
    /**
     * markdown消息.
     * （目前仅支持markdown语法的子集，微工作台（原企业号）不支持展示markdown消息）
     */
    public static final String MARKDOWN = "markdown";
    /**
     * 发送文件.
     */
    public static final String FILE = "file";
    /**
     * 文本卡片消息.
     */
    public static final String TEXTCARD = "textcard";

    /**
     * 小程序通知消息.
     */
    public static final String MINIPROGRAM_NOTICE = "miniprogram_notice";
  }

  /**
   * 群机器人的消息类型.
   */
  @UtilityClass
  public static class GroupRobotMsgType {
    /**
     * 文本消息.
     */
    public static final String TEXT = "text";

    /**
     * 图片消息.
     */
    public static final String IMAGE = "image";

    /**
     * markdown消息.
     */
    public static final String MARKDOWN = "markdown";

    /**
     * markdown_v2消息.
     */
    public static final String MARKDOWN_V2 = "markdown_v2";

    /**
     * 图文消息（点击跳转到外链）.
     */
    public static final String NEWS = "news";

    /**
     * 文件类型消息.
     */
    public static final String FILE = "file";

    /**
     * 文件类型消息.
     */
    public static final String VOICE = "voice";

    /**
     * 模版类型消息.
     */
    public static final String TEMPLATE_CARD = "template_card";

  }

  /**
   * 应用推送消息的消息类型.
   */
  @UtilityClass
  public static class AppChatMsgType {
    /**
     * 文本消息.
     */
    public static final String TEXT = "text";
    /**
     * 图片消息.
     */
    public static final String IMAGE = "image";
    /**
     * 语音消息.
     */
    public static final String VOICE = "voice";
    /**
     * 视频消息.
     */
    public static final String VIDEO = "video";
    /**
     * 发送文件（CP专用）.
     */
    public static final String FILE = "file";
    /**
     * 文本卡片消息（CP专用）.
     */
    public static final String TEXTCARD = "textcard";
    /**
     * 图文消息（点击跳转到外链）.
     */
    public static final String NEWS = "news";
    /**
     * 图文消息（点击跳转到图文消息页面）.
     */
    public static final String MPNEWS = "mpnews";
    /**
     * markdown消息.
     */
    public static final String MARKDOWN = "markdown";
  }

  /**
   * The type Work bench type.
   */
  @UtilityClass
  public static class WorkBenchType {
    /**
     * The constant KEYDATA.
     */
    /*
     * 关键数据型
     * */
    public static final String KEYDATA = "keydata";
    /**
     * The constant IMAGE.
     */
    /*
     * 图片型
     * */
    public static final String IMAGE = "image";
    /**
     * The constant LIST.
     */
    /*
     * 列表型
     * */
    public static final String LIST = "list";
    /**
     * The constant WEBVIEW.
     */
    /*
     * webview型
     * */
    public static final String WEBVIEW = "webview";
  }

  /**
   * The type Welcome msg type.
   */
  @UtilityClass
  public static class WelcomeMsgType {
    /**
     * 图片消息.
     */
    public static final String IMAGE = "image";
    /**
     * 图文消息.
     */
    public static final String LINK = "link";
    /**
     * 视频消息.
     */
    public static final String VIDEO = "video";
    /**
     * 小程序消息.
     */
    public static final String MINIPROGRAM = "miniprogram";

    /**
     * 文件消息.
     */
    public static final String FILE = "file";
  }

  /**
   * The type Product attachment type.
   */
  @UtilityClass
  public static class ProductAttachmentType {

    /**
     * 图片消息.
     */
    public static final String IMAGE = "image";

  }

  /** 应用邮箱和公共邮箱变更事件的 ChangeType。 */
  @UtilityClass
  public static class MailChangeType {
    /** 收到邮件。 */
    public static final String RECEIVE_EMAIL = "receive_email";
  }

  /** 会议或网络研讨会事件的 ChangeType。 */
  @UtilityClass
  public static class MeetingChangeType {
    /** 用户报名。 */
    public static final String ENROLL = "enroll";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98401">停止云录制事件</a>。 */
    public static final String STOP_RECORDING = "stop_recording";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98402">云录制已完成事件</a>。 */
    public static final String RECORDING_COMPLETE = "recording_complete";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98783">会议室应答事件</a>。 */
    public static final String MEETING_ROOM_RESPONSE = "meeting_room_response";

    /** <a href="https://developer.work.weixin.qq.com/document/path/99081">修改会议事件</a>。 */
    public static final String MODIFY_MEETING = "modify_meeting";

    /** <a href="https://developer.work.weixin.qq.com/document/path/99082">取消会议事件</a>。 */
    public static final String CANCEL_MEETING = "cancel_meeting";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98333">会议开始事件</a>。 */
    public static final String MEETING_START = "meeting_start";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98337">会议结束事件</a>。 */
    public static final String MEETING_END = "meeting_end";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98341">会议全体静音事件</a>。 */
    public static final String MEETING_MUTE_ALL = "meeting_mute_all";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98345">会议解除全体静音事件</a>。 */
    public static final String MEETING_UNMUTE_ALL = "meeting_unmute_all";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98348">成员入会事件</a>。 */
    public static final String JOIN_MEETING = "join_meeting";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98352">成员离会事件</a>。 */
    public static final String QUIT_MEETING = "quit_meeting";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98353">成员等待主持人入会事件</a>。 */
    public static final String JOIN_MEETING_BEFORE_HOST = "join_meeting_before_host";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98354">成员进入等候室事件</a>。 */
    public static final String JOIN_WAITING_ROOM = "join_waiting_room";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98355">成员离开等候室事件</a>。 */
    public static final String QUIT_WAITING_ROOM = "quit_waiting_room";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98393">成员从等候室进入会议事件</a>。 */
    public static final String JOIN_FROM_MEETING_ROOM = "join_from_meeting_room";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98394">成员从会议中被移入等候室事件</a>。 */
    public static final String MOVE_TO_WAITING_ROOM = "move_to_waiting_room";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98395">共享屏幕开启事件</a>。 */
    public static final String OPEN_SCREEN_SHARE = "open_screen_share";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98396">共享屏幕结束事件</a>。 */
    public static final String CLOSE_SCREEN_SHARE = "close_screen_share";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98397">会议成员角色变更事件</a>。 */
    public static final String ROLE_CHANGE = "role_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98771">网络研讨会成员角色变更事件</a>。 */
    public static final String WEBINAR_ROLE_CHANGE = "webinar_role_change";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98773">网络研讨会暖场上传结果</a>。 */
    public static final String WEBINAR_WARM_UP_UPLOAD = "webinar_warm_up_upload";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98774">PSTN 外呼状态更新事件</a>。 */
    public static final String PSTN_STATUS_UPDATE = "pstn_status_update";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98775">素材上传结果</a>。 */
    public static final String MEDIUM_UPLOAD = "medium_upload";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98398">开始云录制事件</a>。 */
    public static final String START_RECORDING = "start_recording";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98399">暂停云录制事件</a>。 */
    public static final String PAUSE_RECORDING = "pause_recording";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98400">恢复云录制事件</a>。 */
    public static final String RESUME_RECORDING = "resume_recording";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98404">删除云录制事件</a>。 */
    public static final String DELETE_RECORDING = "delete_recording";

    /** <a href="https://developer.work.weixin.qq.com/document/path/98782">用户取消报名事件</a>。 */
    public static final String CANCEL_ENROLL = "cancel_enroll";
  }

  /** 会议统计事件的 ChangeType。 */
  @UtilityClass
  public static class MeetingStatisticsType {
    /** <a href="https://developer.work.weixin.qq.com/document/path/99648">会议发起事件</a>。 */
    public static final String START_MEETING = "start_meeting";
  }

  /**
   * 上下游变更回调事件 ChangeType.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/95796">上下游变更回调</a></p>
   */
  @UtilityClass
  public static class ChainChangeType {
    /** 创建上下游空间。 */
    public static final String CREATE_CHAIN = "create_chain";
    /** 更新上下游空间。 */
    public static final String UPDATE_CHAIN = "update_chain";
    /** 删除上下游空间。 */
    public static final String DELETE_CHAIN = "delete_chain";
    /** 新增上下游分组。 */
    public static final String CREATE_GROUP = "create_group";
    /** 更新上下游分组。 */
    public static final String UPDATE_GROUP = "update_group";
    /** 删除上下游分组。 */
    public static final String DELETE_GROUP = "delete_group";
    /** 企业加入上下游。 */
    public static final String CORP_JOIN = "corp_join";
    /** 更新企业。 */
    public static final String UPDATE_CORP = "update_corp";
    /** 移除企业。 */
    public static final String REMOVE_CORP = "remove_corp";
  }

  /**
   * 安全管理回调通知事件 ChangeType.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100080">企业微信域名IP变更事件</a></p>
   */
  @UtilityClass
  public static class SecurityChangeType {
    /** 企业微信域名或 IP 变更。 */
    public static final String CHANGE_DOMAIN_IP = "change_domain_ip";
  }

  /**
   * 文档/收集表变更事件 ChangeType.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97316">文档回调通知</a></p>
   */
  @UtilityClass
  public static class DocChangeType {
    /** 修改文档成员事件（97833）。 */
    public static final String DOC_MEMBER_CHANGE = "doc_member_change";
    /** 删除文档事件（97834）。 */
    public static final String DELETE_DOC = "delete_doc";
    /** 收集表完成事件（97835）。 */
    public static final String FORM_COMPLETE = "form_complete";
    /** 删除收集表事件（98095）。 */
    public static final String DELETE_FORM = "delete_form";
    /** 修改收集表设置事件（98096）。 */
    public static final String FORM_SETTINGS_CHANGE = "form_settings_change";
  }

  /**
   * 智能表格变更事件 ChangeType.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100987">字段变更事件</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/100986">记录变更事件</a></p>
   */
  @UtilityClass
  public static class SmartSheetChangeType {
    /** 新增字段（注意官方接口实际值拼写为 add_filed）。 */
    public static final String ADD_FIELD = "add_filed";
    /** 更新字段（注意官方接口实际值拼写为 update_filed）。 */
    public static final String UPDATE_FIELD = "update_filed";
    /** 删除字段（注意官方接口实际值拼写为 delete_filed）。 */
    public static final String DELETE_FIELD = "delete_filed";
    /** 新增记录。 */
    public static final String ADD_RECORD = "add_record";
    /** 更新记录。 */
    public static final String UPDATE_RECORD = "update_record";
    /** 删除记录。 */
    public static final String DELETE_RECORD = "delete_record";
  }

  /**
   * 微盘空间变更事件 ChangeType.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97482">微盘回调通知</a></p>
   */
  @UtilityClass
  public static class WedriveSpaceChangeType {
    /** 解散空间（97899/97901）。 */
    public static final String DISMISS_SPACE = "dismiss_space";
    /** 修改空间成员（97902）。 */
    public static final String SPACE_MEMBER_CHANGE = "space_member_change";
    /** 修改空间安全设置（97903）。 */
    public static final String SPACE_SECURITY_SETTINGS_CHANGE = "space_security_settings_change";
  }

  /**
   * 微盘文件变更事件 ChangeType.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97900">文件变更事件</a></p>
   */
  @UtilityClass
  public static class WedriveFileChangeType {
    /** 创建文件。 */
    public static final String CREATE_FILE = "create_file";
    /** 重命名文件。 */
    public static final String RENAME_FILE = "rename_file";
    /** 更新文件内容。 */
    public static final String UPDATE_FILE = "update_file";
    /** 删除文件。 */
    public static final String DELETE_FILE = "delete_file";
    /** 移动文件。 */
    public static final String MOVE_FILE = "move_file";
  }

  /**
   * 异步导入/导出任务完成通知（batch_job_result）的 JobType 取值常量.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/90973">异步任务完成通知</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/94946">自建导出任务完成通知</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/94956">第三方导出任务完成通知</a>、
   * <a href="https://developer.work.weixin.qq.com/document/path/95797">上下游异步任务完成通知</a></p>
   */
  @UtilityClass
  public static class BatchJobType {
    /** 增量更新成员。 */
    public static final String SYNC_USER = "sync_user";
    /** 全量覆盖成员。 */
    public static final String REPLACE_USER = "replace_user";
    /** 邀请成员关注。 */
    public static final String INVITE_USER = "invite_user";
    /** 全量覆盖部门。 */
    public static final String REPLACE_PARTY = "replace_party";
    /** 导入上下游联系人。 */
    public static final String IMPORT_CHAIN_CONTACT = "import_chain_contact";
    /** 导出成员详情。 */
    public static final String EXPORT_USER = "export_user";
    /** 导出成员。 */
    public static final String EXPORT_SIMPLE_USER = "export_simple_user";
    /** 导出部门。 */
    public static final String EXPORT_DEPARTMENT = "export_department";
    /** 导出标签成员（自建应用）。 */
    public static final String EXPORT_TAG = "export_tag";
    /** 导出标签成员（第三方应用）。 */
    public static final String EXPORT_TAGUSER = "export_taguser";
  }
}
