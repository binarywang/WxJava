package me.chanjar.weixin.cp.bean.message;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import me.chanjar.weixin.common.util.xml.WxXmlOmitField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.util.crypto.WxCpCryptUtil;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import me.chanjar.weixin.cp.util.xml.XStreamTransformer;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 微信推送过来的消息，也是同步回复给用户的消息，xml格式
 * 相关字段的解释看微信开发者文档：
 * https://work.weixin.qq.com/api/doc#12973
 * https://work.weixin.qq.com/api/doc#12974
 * </pre>
 *
 * @author Daniel Qian
 */
@Data
@Slf4j
@WxXmlAlias("xml")
public class WxCpXmlMessage implements Serializable {
  private static final long serialVersionUID = -1042994982179476410L;

  /**
   * 使用dom4j解析的存放所有xml属性和值的map.
   */
  private Map<String, Object> allFieldsMap;

  ///////////////////////
  // 以下都是微信推送过来的消息的xml的element所对应的属性
  ///////////////////////

  @WxXmlAlias("AgentID")
  private String agentId;

  /**
   * 生效时间戳（应用低活跃预警 low_active_alert、长期未使用应用停用预警 inactive_alert 事件）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90376">事件格式（第三方）</a> /
   * <a href="https://developer.work.weixin.qq.com/document/path/96468">事件格式（代开发）</a>
   */
  @WxXmlAlias("EffectTime")
  private Long effectTime;

  @WxXmlAlias("ToUserName")
  @WxXmlCData
  private String toUserName;

  @WxXmlAlias("FromUserName")
  @WxXmlCData
  private String fromUserName;

  /** 会议成员操作时返回的会中临时ID，系统触发时可缺省。 */
  @WxXmlAlias("FromUserTmpOpenId")
  @WxXmlCData
  private String fromUserTmpOpenId;

  /** 会议或网络研讨会ID。 */
  @WxXmlAlias("MeetingId")
  @WxXmlCData
  private String meetingId;

  /** <a href="https://developer.work.weixin.qq.com/document/path/98781">用户报名事件</a>的报名ID。 */
  @WxXmlAlias("EnrollId")
  @WxXmlCData
  private String enrollId;

  /** 会议素材是否全部上传成功，false 表示需要重新上传全部素材。 */
  @WxXmlAlias("AllUploadStatus")
  private Boolean allUploadStatus;

  /** 每个素材对应一个同级 UploadInfo 元素。 */
  @WxXmlImplicit(itemFieldName = "UploadInfo")
  private List<MeetingUploadInfo> uploadInfo;

  /** PSTN 外呼状态，例如 START_ACCEPT 表示用户接听。 */
  @WxXmlAlias("PstnStatus")
  @WxXmlCData
  private String pstnStatus;

  /** 网络研讨会的暖场素材上传结果。 */
  @WxXmlAlias("WarmUpInfo")
  private WarmUpInfo warmUpInfo;

  /** 等候室操作或角色变更的被操作者，区别于 FromUserName 标识的操作者。 */
  @WxXmlAlias("OperatedUser")
  private MeetingOperatedUser operatedUser;

  /** 会议室应答事件中的 MRA 设备，与 MeetingRoomId 二选一。 */
  @WxXmlAlias("MraAddress")
  private MraAddress mraAddress;

  /** 会议室应答结果。0 无应答，2 入会中，3 被拒绝，5 取消呼叫。 */
  @WxXmlAlias("RoomResponseStatus")
  private Integer roomResponseStatus;

  @WxXmlAlias("CreateTime")
  private Long createTime;

  /**
   * <pre>
   * 当接受用户消息时，可能会获得以下值：
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#TEXT}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#IMAGE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VOICE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VIDEO}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#LOCATION}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#LINK}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#EVENT}
   * 当发送消息的时候使用：
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#TEXT}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#IMAGE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VOICE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VIDEO}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#NEWS}
   * </pre>
   */
  @WxXmlAlias("MsgType")
  @WxXmlCData
  private String msgType;

  @WxXmlAlias("Content")
  @WxXmlCData
  private String content;

  @WxXmlAlias("MsgId")
  private String msgId;

  @WxXmlAlias("PicUrl")
  @WxXmlCData
  private String picUrl;

  @WxXmlAlias("MediaId")
  @WxXmlCData
  private String mediaId;

  @WxXmlAlias("Format")
  @WxXmlCData
  private String format;

  @WxXmlAlias("ThumbMediaId")
  @WxXmlCData
  private String thumbMediaId;

  @WxXmlAlias("Location_X")
  private Double locationX;

  @WxXmlAlias("Location_Y")
  private Double locationY;

  @WxXmlAlias("Scale")
  private Double scale;

  @WxXmlAlias("Label")
  @WxXmlCData
  private String label;

  @WxXmlAlias("Title")
  @WxXmlCData
  private String title;

  @WxXmlAlias("Description")
  @WxXmlCData
  private String description;

  @WxXmlAlias("Url")
  @WxXmlCData
  private String url;

  @WxXmlAlias("Event")
  @WxXmlCData
  private String event;

  @WxXmlAlias("UpdateDetail")
  @WxXmlCData
  private String updateDetail;

  @WxXmlAlias("JoinScene")
  @WxXmlCData
  private String joinScene;

  @WxXmlAlias("QuitScene")
  @WxXmlCData
  private String quitScene;

  @WxXmlAlias("MemChangeCnt")
  @WxXmlCData
  private String memChangeCnt;

  @WxXmlAlias("MemChangeList")
  @WxXmlCData(joinItems = true)
  private String memChangeList;

  @WxXmlAlias("LastMemVer")
  @WxXmlCData
  private String lastMemVer;

  @WxXmlAlias("CurMemVer")
  @WxXmlCData
  private String curMemVer;

  @WxXmlAlias("Source")
  @WxXmlCData
  private String source;

  @WxXmlAlias("StrategyId")
  private String strategyId;

  @WxXmlAlias("EventKey")
  @WxXmlCData
  private String eventKey;

  @WxXmlAlias("Ticket")
  @WxXmlCData
  private String ticket;

  @WxXmlAlias("Latitude")
  private Double latitude;

  @WxXmlAlias("Longitude")
  private Double longitude;

  @WxXmlAlias("Precision")
  private Double precision;

  /**
   * 应用类型（上报地理位置 LOCATION / 位置选择 location_select / 位置消息 location 时在企业微信固定返回 wxwork）.
   * <p>文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90240">事件格式</a></p>
   */
  @WxXmlAlias("AppType")
  @WxXmlCData
  private String appType;

  @WxXmlAlias("Recognition")
  @WxXmlCData
  private String recognition;

  @WxXmlAlias("TaskId")
  @WxXmlCData
  private String taskId;

  @WxXmlAlias("CardType")
  @WxXmlCData
  private String cardType;

  @WxXmlAlias("ResponseCode")
  @WxXmlCData
  private String responseCode;

  @WxXmlAlias("SelectedItems")
  private List<SelectedItem> selectedItems;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96488#%E5%9B%9E%E8%B0%83%E5%BC%82%E6%AD%A5%E4%BB%BB%E5%8A%A1%E7%BB%93%E6%9E%9C">异步任务id</a>
   */
  @WxXmlAlias("JobId")
  @WxXmlCData
  private String jobId;

  /**
   * 微信客服
   * 调用拉取消息接口时，需要传此token，用于校验请求的合法性
   */
  @WxXmlAlias("Token")
  @WxXmlCData
  private String token;

  /**
   * 有新消息的客服账号。可通过sync_msg接口指定open_kfid获取此客服账号的消息
   */
  @WxXmlAlias("OpenKfId")
  @WxXmlCData
  private String openKfId;

  /**
   * 新增授权的客服账号（单节点文本或以逗号分隔的账号列表；向后兼容保留）.
   * <p>多个 AuthAddOpenKfId 节点场景请优先使用 {@link #getAuthAddOpenKfIds()}</p>
   */
  @WxXmlOmitField
  private String authAddOpenKfId;

  /**
   * 新增授权的客服账号列表，支持多个同级 AuthAddOpenKfId 节点.
   * <p>官方文档：<a href="https://developer.work.weixin.qq.com/document/path/97712">微信客服回调通知</a></p>
   */
  @WxXmlImplicit(itemFieldName = "AuthAddOpenKfId")
  private List<String> authAddOpenKfIds;

  /**
   * 取消授权的客服账号（单节点文本或以逗号分隔的账号列表；向后兼容保留）.
   * <p>多个 AuthDelOpenKfId 节点场景请优先使用 {@link #getAuthDelOpenKfIds()}</p>
   */
  @WxXmlOmitField
  private String authDelOpenKfId;

  /**
   * 取消授权的客服账号列表，支持多个同级 AuthDelOpenKfId 节点.
   * <p>官方文档：<a href="https://developer.work.weixin.qq.com/document/path/97712">微信客服回调通知</a></p>
   */
  @WxXmlImplicit(itemFieldName = "AuthDelOpenKfId")
  private List<String> authDelOpenKfIds;

  /**
   * 获取新增授权的客服账号（多节点时返回逗号分隔字符串以兼容历史调用）.
   *
   * @return 新增授权客服账号
   */
  public String getAuthAddOpenKfId() {
    if (this.authAddOpenKfId == null && this.authAddOpenKfIds != null && !this.authAddOpenKfIds.isEmpty()) {
      return String.join(",", this.authAddOpenKfIds);
    }
    return this.authAddOpenKfId;
  }

  /**
   * 获取取消授权的客服账号（多节点时返回逗号分隔字符串以兼容历史调用）.
   *
   * @return 取消授权客服账号
   */
  public String getAuthDelOpenKfId() {
    if (this.authDelOpenKfId == null && this.authDelOpenKfIds != null && !this.authDelOpenKfIds.isEmpty()) {
      return String.join(",", this.authDelOpenKfIds);
    }
    return this.authDelOpenKfId;
  }

  /**
   * 获客助手事件关联的获客链接ID
   */
  @WxXmlAlias("LinkId")
  @WxXmlCData
  private String linkId;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97299">获客助手成员多次收消息事件</a>
   * 的查询凭据，回调后30分钟内有效。通过获客助手查询详情获取成员、客户和收消息次数。
   */
  @WxXmlAlias("ChatKey")
  @WxXmlCData
  private String chatKey;

  /** 获客额度过期时间戳。 */
  @WxXmlAlias("ExpireTime")
  private Long expireTime;

  /** 即将过期的获客额度数。 */
  @WxXmlAlias("ExpireQuotaNum")
  private Long expireQuotaNum;

  /**
   * 智能机器人ID
   * 接收智能机器人消息时使用
   * https://developer.work.weixin.qq.com/document/path/100719
   */
  @WxXmlAlias("RobotId")
  @WxXmlCData
  private String robotId;

  /**
   * 智能机器人会话ID
   * 接收智能机器人消息时使用，用于保持会话连续性
   * https://developer.work.weixin.qq.com/document/path/100719
   */
  @WxXmlAlias("SessionId")
  @WxXmlCData
  private String sessionId;

  /**
   * 上下游 ID（上下游变更回调事件）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/95796">上下游变更回调</a></p>
   */
  @WxXmlAlias("ChainId")
  @WxXmlCData
  private String chainId;

  /**
   * 上下游分组 ID 列表（新增/更新/删除上下游分组事件）.
   */
  @WxXmlAlias(value = "GroupIds", item = "GroupId")
  private List<Long> groupIds;

  /**
   * 上下游企业 ID 列表（企业加入/更新/移除上下游事件）.
   */
  @WxXmlAlias(value = "CorpIds", item = "CorpId")
  private List<String> corpIds;

  /**
   * 数据与智能专区通知 ID（program_notify 事件）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99998">应用接收专区通知</a></p>
   */
  @WxXmlAlias("NotifyId")
  @WxXmlCData
  private String notifyId;

  /**
   * 数据与智能专区通知场景值（program_notify 事件）.
   */
  @WxXmlAlias("NotifyScene")
  private Integer notifyScene;

  /**
   * 文档 ID 列表（文档/智能表格变更回调事件，支持多个同级 DocId 节点）.
   */
  @WxXmlImplicit(itemFieldName = "DocId")
  private List<String> docIds;

  /**
   * 收集表 ID 列表（收集表变更回调事件，支持多个同级 FormId 节点）.
   */
  @WxXmlImplicit(itemFieldName = "FormId")
  private List<String> formIds;

  /**
   * 智能表格子表 ID（智能表格变更回调事件）.
   */
  @WxXmlAlias("SheetId")
  @WxXmlCData
  private String sheetId;

  /**
   * 智能表格字段 ID 列表（字段变更回调事件，支持多个同级 FieldId 节点）.
   */
  @WxXmlImplicit(itemFieldName = "FieldId")
  private List<String> fieldIds;

  /**
   * 智能表格记录 ID 列表（记录变更回调事件，支持多个同级 RecordId 节点）.
   */
  @WxXmlImplicit(itemFieldName = "RecordId")
  private List<String> recordIds;

  /**
   * 高级功能成员申请原因（submit_vip_account_approval 事件）.
   */
  @WxXmlAlias("ApplyReason")
  @WxXmlCData
  private String applyReason;

  /**
   * 高级账号业务类型：1-邮件 2-文档 3-微盘 4-会议（submit_vip_account_approval 事件）.
   */
  @WxXmlAlias("BusinessType")
  private Integer businessType;

  /**
   * 高级功能申请 ID（成员申请提交/终止回调事件）.
   */
  @WxXmlAlias("ApplyId")
  @WxXmlCData
  private String applyId;

  /**
   * 高级功能申请终止类型：1-管理员驳回 2-高级账号分配 3-成员删除申请（finish_vip_account_approval 事件）.
   */
  @WxXmlAlias("FinishType")
  private Integer finishType;

  /**
   * 微盘变更空间 ID 列表（支持多个同级 SpaceId 节点）.
   */
  @WxXmlImplicit(itemFieldName = "SpaceId")
  private List<String> spaceIds;

  /**
   * 微盘变更文件 ID 列表（支持多个同级 FileId 节点）.
   */
  @WxXmlImplicit(itemFieldName = "FileId")
  private List<String> fileIds;

  /**
   * 通讯录变更事件.
   * 请参考常量 me.chanjar.weixin.cp.constant.WxCpConsts.ContactChangeType
   */
  @WxXmlAlias("ChangeType")
  @WxXmlCData
  private String changeType;

  /**
   * 变更信息的成员UserID.
   */
  @WxXmlAlias("UserID")
  @WxXmlCData
  private String userId;

  /**
   * 变更信息的外部联系人的userid，注意不是企业成员的帐号.
   */
  @WxXmlAlias("ExternalUserID")
  @WxXmlCData
  private String externalUserId;

  /**
   * 添加此用户的「联系我」方式配置的state参数，可用于识别添加此用户的渠道.
   */
  @WxXmlAlias("State")
  @WxXmlCData
  private String state;

  /**
   * 欢迎语code，可用于发送欢迎语.
   */
  @WxXmlAlias("WelcomeCode")
  @WxXmlCData
  private String welcomeCode;

  /**
   * 新的UserID，变更时推送（userid由系统生成时可更改一次）.
   */
  @WxXmlAlias("NewUserID")
  @WxXmlCData
  private String newUserId;

  /**
   * 成员名称.
   * 或者部门名称
   */
  @WxXmlAlias("Name")
  @WxXmlCData
  private String name;

  /**
   * 成员部门列表，变更时推送，仅返回该应用有查看权限的部门id.
   */
  @WxXmlAlias("Department")
  @WxXmlCData
  private Long[] departments;

  /**
   * 主部门
   */
  @WxXmlAlias("MainDepartment")
  private Long mainDepartment;

  /**
   * 手机号码.
   */
  @WxXmlAlias("Mobile")
  @WxXmlCData
  private String mobile;

  /**
   * 职位信息。长度为0~64个字节.
   */
  @WxXmlAlias("Position")
  @WxXmlCData
  private String position;

  /**
   * 群ID.
   */
  @WxXmlAlias("ChatId")
  @WxXmlCData
  private String chatId;

  /**
   * 性别，1表示男性，2表示女性.
   */
  @WxXmlAlias("Gender")
  private Integer gender;

  /**
   * 邮箱.
   */
  @WxXmlAlias("Email")
  @WxXmlCData
  private String email;

  /**
   * 企业邮箱;代开发自建应用不返回该字段。
   * ISSUE#2584
   *
   * @see <a href="https://developer.work.weixin.qq.com/document/path/90970">Link</a>
   */
  @WxXmlAlias("BizMail")
  @WxXmlCData
  private String bizMail;

  /**
   * 头像url。注：如果要获取小图将url最后的”/0”改成”/100”即可.
   */
  @WxXmlAlias("Avatar")
  @WxXmlCData
  private String avatar;

  /**
   * 英文名.
   */
  @WxXmlAlias("EnglishName")
  @WxXmlCData
  private String englishName;

  /**
   * 上级字段，标识是否为上级。0表示普通成员，1表示上级.
   */
  @WxXmlAlias("IsLeader")
  private Integer isLeader;

  /**
   * 表示所在部门是否为上级，0-否，1-是，顺序与Department字段的部门逐一对应.
   */
  @WxXmlAlias("IsLeaderInDept")
  @WxXmlCData
  private Integer[] isLeaderInDept;

  /**
   * 座机.
   */
  @WxXmlAlias("Telephone")
  @WxXmlCData
  private String telephone;

  /**
   * 地址.
   */
  @WxXmlAlias("Address")
  @WxXmlCData
  private String address;

  /**
   * 日程ID.
   */
  @WxXmlAlias("ScheduleId")
  @WxXmlCData
  private String scheduleId;

  /**
   * 日历ID.
   */
  @WxXmlAlias("CalId")
  @WxXmlCData
  private String calId;

  /**
   * 会议室ID.
   */
  @WxXmlAlias("MeetingRoomId")
  private String meetingRoomId;

  /**
   * 会议室预定id，可根据该ID查询具体的会议预定情况
   */
  @WxXmlAlias("BookingId")
  @WxXmlCData
  private String bookingId;

  /**
   * 扩展属性.
   */
  @ToString.Exclude
  @WxXmlAlias("ExtAttr")
  private ExtAttr extAttrs = new ExtAttr();

  /**
   * 成员别名（通讯录成员变更事件）.
   */
  @ToString.Exclude
  @WxXmlAlias("Alias")
  @WxXmlCData
  private String alias;

  /**
   * 直属上级 UserID 列表，逗号分隔（通讯录成员变更事件）.
   */
  @ToString.Exclude
  @WxXmlAlias("DirectLeader")
  @WxXmlCData
  private String directLeader;

  /**
   * 异步导入/导出任务完成通知结果（batch_job_result 事件）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96298">导出任务完成通知</a> /
   * <a href="https://developer.work.weixin.qq.com/document/path/96305">异步任务完成通知</a>
   */
  @WxXmlAlias("BatchJob")
  private BatchJob batchJob;

  /**
   * 部门Id.
   * 或者客户联系回调标签/标签组id、公共邮箱收信事件中的邮箱id
   */
  @WxXmlAlias("Id")
  @WxXmlCData
  private String id;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100180">公共邮箱收信事件</a>或应用邮箱收信事件中的当前新邮件数。
   */
  @WxXmlAlias("Amount")
  private Long amount;

  /**
   * 父部门id.
   */
  @WxXmlAlias("ParentId")
  @WxXmlCData
  private String parentId;

  /**
   * 部门排序.
   */
  @WxXmlAlias("Order")
  @WxXmlCData
  private String order;

  /**
   * 标签Id.
   */
  @WxXmlAlias("TagId")
  @WxXmlCData
  private String tagId;

  /**
   * 标签中新增的成员userid列表，用逗号分隔.
   */
  @WxXmlAlias("AddUserItems")
  @WxXmlCData
  private String addUserItems;

  /**
   * 标签中删除的成员userid列表，用逗号分隔.
   */
  @WxXmlAlias("DelUserItems")
  @WxXmlCData
  private String delUserItems;

  /**
   * 标签中新增的部门id列表，用逗号分隔.
   */
  @WxXmlAlias("AddPartyItems")
  @WxXmlCData
  private String addPartyItems;

  /**
   * 标签中删除的部门id列表，用逗号分隔.
   */
  @WxXmlAlias("DelPartyItems")
  @WxXmlCData
  private String delPartyItems;

  /**
   * 客户联系回调: 客户接替失败的原因
   */
  @WxXmlAlias("FailReason")
  @WxXmlCData
  private String failReason;

  /**
   * 客户联系回调: 标签类型
   */
  @WxXmlAlias("TagType")
  @WxXmlCData
  private String tagType;


  ///////////////////////////////////////
  // 群发消息返回的结果
  ///////////////////////////////////////
  /**
   * 多个时间共用字段.
   * 1. 群发的结果.
   * 2. 通讯录变更事件
   * 激活状态：1=已激活 2=已禁用 4=未激活 已激活代表已激活企业微信或已关注微工作台（原企业号）.
   * 3. 直播回调事件
   * 直播状态 ，0：预约中，1：直播中，2：已结束，4：已取消 （已过期状态目前没有回调）
   * 5. 会议发起事件，1发起成功、2发起失败。
   */
  @WxXmlAlias("Status")
  @WxXmlCData
  private String status;

  /**
   * 直播ID
   */
  @WxXmlAlias("LivingId")
  @WxXmlCData
  private String livingId;

  /**
   * group_id下粉丝数；或者openid_list中的粉丝数.
   */
  @WxXmlAlias("TotalCount")
  private Integer totalCount;

  /**
   * 过滤.
   * （过滤是指特定地区、性别的过滤、用户设置拒收的过滤，用户接收已超4条的过滤）后，准备发送的粉丝数，原则上，filterCount = sentCount + errorCount
   */
  @WxXmlAlias("FilterCount")
  private Integer filterCount;

  /**
   * 发送成功的粉丝数.
   */
  @WxXmlAlias("SentCount")
  private Integer sentCount;

  /**
   * 发送失败的粉丝数.
   */
  @WxXmlAlias("ErrorCount")
  private Integer errorCount;

  @WxXmlAlias("ScanCodeInfo")
  private ScanCodeInfo scanCodeInfo = new ScanCodeInfo();

  @WxXmlAlias("SendPicsInfo")
  private SendPicsInfo sendPicsInfo = new SendPicsInfo();

  @WxXmlAlias("SendLocationInfo")
  private SendLocationInfo sendLocationInfo = new SendLocationInfo();


  /**
   * 审批消息
   * <p>
   * 审批申请状态变化回调通知
   * https://developer.work.weixin.qq.com/document/path/91815
   * <p>
   * 自建应用审批状态变化通知回调
   * https://developer.work.weixin.qq.com/document/path/90269
   */
  @WxXmlAlias("ApprovalInfo")
  private WxCpXmlApprovalInfo approvalInfo = new WxCpXmlApprovalInfo();


  /**
   * From xml wx cp xml message.
   *
   * @param xml the xml
   * @return the wx cp xml message
   */
  protected static WxCpXmlMessage fromXml(String xml) {
    //修改微信变态的消息内容格式，方便解析
    xml = xml.replace("</PicList><PicList>", "");
    final WxCpXmlMessage xmlMessage = XStreamTransformer.fromXml(WxCpXmlMessage.class, xml);
    xmlMessage.setAllFieldsMap(XmlUtils.xml2Map(xml));
    return xmlMessage;
  }

  /**
   * From xml wx cp xml message.
   *
   * @param xml     the xml
   * @param agentId the agent id
   * @return the wx cp xml message
   */
  public static WxCpXmlMessage fromXml(String xml, String agentId) {
    //修改微信变态的消息内容格式，方便解析
    xml = xml.replace("</PicList><PicList>", "");
    final WxCpXmlMessage xmlMessage = fromXml(xml);
    xmlMessage.setAgentId(agentId);
    return xmlMessage;
  }

  /**
   * From xml wx cp xml message.
   *
   * @param is the is
   * @return the wx cp xml message
   */
  protected static WxCpXmlMessage fromXml(InputStream is) {
    return XStreamTransformer.fromXml(WxCpXmlMessage.class, is);
  }

  /**
   * 从加密字符串转换.
   *
   * @param encryptedXml      the encrypted xml
   * @param wxCpConfigStorage the wx cp config storage
   * @param timestamp         the timestamp
   * @param nonce             the nonce
   * @param msgSignature      the msg signature
   * @return the wx cp xml message
   */
  public static WxCpXmlMessage fromEncryptedXml(String encryptedXml, WxCpConfigStorage wxCpConfigStorage,
                                                String timestamp, String nonce, String msgSignature) {
    WxCpCryptUtil cryptUtil = new WxCpCryptUtil(wxCpConfigStorage);
    WxCpXmlMessage wxCpXmlMessage = fromXml(encryptedXml);
    String plainText = cryptUtil.decrypt(msgSignature, timestamp, nonce, encryptedXml);
    log.debug("解密后的原始xml消息内容：{}", plainText);
    if (StringUtils.isNotEmpty(wxCpXmlMessage.getAgentId())) {
      return fromXml(plainText, wxCpXmlMessage.getAgentId());
    } else {
      return fromXml(plainText);
    }

  }

  /**
   * From encrypted xml wx cp xml message.
   *
   * @param is                the is
   * @param wxCpConfigStorage the wx cp config storage
   * @param timestamp         the timestamp
   * @param nonce             the nonce
   * @param msgSignature      the msg signature
   * @return the wx cp xml message
   */
  public static WxCpXmlMessage fromEncryptedXml(InputStream is, WxCpConfigStorage wxCpConfigStorage,
                                                String timestamp, String nonce, String msgSignature) {
    try {
      return fromEncryptedXml(IOUtils.toString(is, StandardCharsets.UTF_8), wxCpConfigStorage, timestamp, nonce,
        msgSignature);
    } catch (IOException e) {
      throw new WxRuntimeException(e);
    }
  }

  private static final String[] SENSITIVE_JSON_FIELDS = new String[]{
    "userId", "newUserId", "externalUserId", "name", "mobile", "email", "bizMail",
    "telephone", "address", "avatar", "welcomeCode", "content", "token", "openKfId",
    "authAddOpenKfId", "authAddOpenKfIds", "authDelOpenKfId", "authDelOpenKfIds",
    "addUserItems", "delUserItems", "memChangeList", "linkId", "fromUserName",
    "toUserName", "fromUserTmpOpenId", "approvalInfo", "scanCodeInfo",
    "sendLocationInfo", "operatedUser", "chatKey", "applyReason", "alias",
    "directLeader", "extAttrs"
  };

  private static final String[] SENSITIVE_ALL_FIELDS_KEYS = new String[]{
    "UserID", "NewUserID", "ExternalUserID", "Name", "Mobile", "Email", "BizMail",
    "Telephone", "Address", "Avatar", "WelcomeCode", "Content", "Token", "OpenKfId",
    "AuthAddOpenKfId", "AuthDelOpenKfId", "AddUserItems", "DelUserItems",
    "MemChangeList", "LinkId", "FromUserName", "ToUserName", "FromUserTmpOpenId",
    "ApprovalInfo", "ScanCodeInfo", "SendLocationInfo", "OperatedUser",
    "ChatKey", "ApplyReason", "Alias", "DirectLeader", "ExtAttr"
  };

  private static final String[] SENSITIVE_NESTED_KEYS = new String[]{
    "errMsg", "dialString", "errorMsg", "ErrMsg", "DialString", "ErrorMsg"
  };

  @Override
  public String toString() {
    JsonObject copy = WxCpGsonBuilder.create().toJsonTree(this).getAsJsonObject();
    for (String field : SENSITIVE_JSON_FIELDS) {
      copy.remove(field);
    }
    if (copy.has("allFieldsMap") && copy.get("allFieldsMap").isJsonObject()) {
      JsonObject allFields = copy.getAsJsonObject("allFieldsMap");
      for (String key : SENSITIVE_ALL_FIELDS_KEYS) {
        allFields.remove(key);
      }
    }
    redactNestedKeys(copy);
    return copy.toString();
  }

  private static void redactNestedKeys(JsonElement element) {
    if (element == null || element.isJsonNull()) {
      return;
    }
    if (element.isJsonObject()) {
      JsonObject obj = element.getAsJsonObject();
      for (String key : SENSITIVE_NESTED_KEYS) {
        obj.remove(key);
      }
      for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
        redactNestedKeys(entry.getValue());
      }
    } else if (element.isJsonArray()) {
      JsonArray array = element.getAsJsonArray();
      for (JsonElement item : array) {
        redactNestedKeys(item);
      }
    }
  }

  /**
   * The type Scan code info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "scanResult")
  @WxXmlAlias("ScanCodeInfo")
  public static class ScanCodeInfo implements Serializable {
    private static final long serialVersionUID = 7420078330239763395L;

    /**
     * 扫描类型，一般是qrcode.
     */
    @WxXmlAlias("ScanType")
    @WxXmlCData
    private String scanType;

    /**
     * 扫描结果，即二维码对应的字符串信息.
     */
    @WxXmlAlias("ScanResult")
    @WxXmlCData
    private String scanResult;
  }

  /**
   * The type Ext attr.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  public static class ExtAttr implements Serializable {
    private static final long serialVersionUID = -3418685294606228837L;

    /**
     * The Items.
     */
    @WxXmlImplicit(itemFieldName = "Item")
    protected final List<Item> items = new ArrayList<>();

    /**
     * The type Item.
     */
    @WxXmlAlias("Item")
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString(exclude = {"value", "text", "web"})
    public static class Item implements Serializable {
      private static final long serialVersionUID = -3418685294606228837L;

      @WxXmlAlias("Name")
      @WxXmlCData
      private String name;

      @WxXmlAlias("Value")
      @WxXmlCData
      private String value;

      /**
       * 扩展属性类型（0-文本，1-网页）.
       */
      @WxXmlAlias("Type")
      private Integer type;

      /**
       * 文本类型扩展属性.
       */
      @WxXmlAlias("Text")
      private Text text;

      /**
       * 网页类型扩展属性.
       */
      @WxXmlAlias("Web")
      private Web web;
    }

    /**
     * 文本类型扩展属性.
     */
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString(exclude = "value")
    @WxXmlAlias("Text")
    public static class Text implements Serializable {
      private static final long serialVersionUID = 1L;

      @WxXmlAlias("Value")
      @WxXmlCData
      private String value;
    }

    /**
     * 网页类型扩展属性.
     */
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString
    @WxXmlAlias("Web")
    public static class Web implements Serializable {
      private static final long serialVersionUID = 1L;

      @WxXmlAlias("Title")
      @WxXmlCData
      private String title;

      @WxXmlAlias("Url")
      @WxXmlCData
      private String url;
    }
  }

  /**
   * 异步导入/导出任务执行结果.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "errMsg")
  @WxXmlAlias("BatchJob")
  public static class BatchJob implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 异步任务 id，最大长度为 64 字符.
     */
    @WxXmlAlias("JobId")
    @WxXmlCData
    private String jobId;

    /**
     * 操作类型（如 export_user、export_simple_user、export_department、export_tag、sync_user、replace_user 等）.
     */
    @WxXmlAlias("JobType")
    @WxXmlCData
    private String jobType;

    /**
     * 返回码.
     */
    @WxXmlAlias("ErrCode")
    private Integer errCode;

    /**
     * 对返回码的文本描述内容.
     */
    @WxXmlAlias("ErrMsg")
    @WxXmlCData
    private String errMsg;
  }

  /**
   * The type Send pics info.
   */
  @Data
  @WxXmlAlias("SendPicsInfo")
  public static class SendPicsInfo implements Serializable {
    private static final long serialVersionUID = -6549728838848064881L;

    /**
     * The Pic list.
     */
    @WxXmlAlias("PicList")
    protected final List<Item> picList = new ArrayList<>();

    @WxXmlAlias("Count")
    private Long count;

    /**
     * The type Item.
     */
    @WxXmlAlias("item")
    @Data
    public static class Item implements Serializable {
      private static final long serialVersionUID = -6549728838848064881L;

      @WxXmlAlias("PicMd5Sum")
      @WxXmlCData
      private String picMd5Sum;
    }
  }

  /**
   * The type Send location info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"locationX", "locationY", "label", "poiName"})
  @WxXmlAlias("SendLocationInfo")
  public static class SendLocationInfo implements Serializable {
    private static final long serialVersionUID = 6319921071637597406L;

    @WxXmlAlias("Location_X")
    @WxXmlCData
    private String locationX;

    @WxXmlAlias("Location_Y")
    @WxXmlCData
    private String locationY;

    @WxXmlAlias("Scale")
    @WxXmlCData
    private String scale;

    @WxXmlAlias("Label")
    @WxXmlCData
    private String label;

    @WxXmlAlias("Poiname")
    @WxXmlCData
    private String poiName;

  }


  /**
   * The type selected Items.
   */
  @Data
  @WxXmlAlias("SelectedItem")
  public static class SelectedItem implements Serializable {
    private static final long serialVersionUID = 6319921121637597406L;

    @WxXmlAlias("QuestionKey")
    @WxXmlCData
    private String questionKey;

    @WxXmlAlias(value = "OptionIds", item = "OptionId")
    private List<String> optionIds;
  }

  /** 会议室连接器设备的信令地址。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "dialString")
  public static class MraAddress implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1 为 SIP，2 为 H.323。 */
    @WxXmlAlias("Protocol")
    private Integer protocol;

    @WxXmlAlias("DialString")
    @WxXmlCData
    private String dialString;
  }

  /** 会议中的被操作成员。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"userId", "tmpOpenId"})
  public static class MeetingOperatedUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 仅企业成员有值。 */
    @WxXmlAlias("UserId")
    @WxXmlCData
    private String userId;

    @WxXmlAlias("TmpOpenId")
    @WxXmlCData
    private String tmpOpenId;

    /** 角色变更事件中的新角色。普通成员为 0，等候室操作可缺省。 */
    @WxXmlAlias("UserRole")
    private Integer userRole;
  }

  /** 网络研讨会暖场图片和视频信息。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "errorMsg")
  public static class WarmUpInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("WarmUpPicture")
    private String warmUpPicture;

    @WxXmlAlias("WarmUpVideo")
    private String warmUpVideo;

    /** 1 成功，0 失败。 */
    @WxXmlAlias("UploadStatus")
    private Integer uploadStatus;

    @WxXmlAlias("ErrorMsg")
    private String errorMsg;
  }

  /** 单项会议素材的上传结果。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "errorMsg")
  public static class MeetingUploadInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("MediumUrl")
    private String mediumUrl;

    /** 1 视频，2 图片，3 文件。 */
    @WxXmlAlias("MediumType")
    private Integer mediumType;

    @WxXmlAlias("UploadStatus")
    private Integer uploadStatus;

    @WxXmlAlias("ErrorMsg")
    private String errorMsg;
  }
}
