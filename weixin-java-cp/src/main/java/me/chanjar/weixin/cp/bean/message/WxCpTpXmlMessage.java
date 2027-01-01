package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.util.crypto.WxCpTpCryptUtil;
import me.chanjar.weixin.cp.util.xml.XStreamTransformer;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * sxh 修改版本，有些参数类型错误，修正版
 * 回调推送的message
 * https://work.weixin.qq.com/api/doc#90001/90143/90612
 *
 * @author zhenjun cai
 */
@WxXmlAlias("xml")
@Slf4j
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class WxCpTpXmlMessage implements Serializable {
  private static final long serialVersionUID = 6031833682211475786L;

  /**
   * 使用dom4j解析的存放所有xml属性和值的map.
   */
  @ToString.Exclude
  private Map<String, Object> allFieldsMap;

  /**
   * The Suite id.
   */
  @WxXmlAlias("SuiteId")
  @WxXmlCData
  protected String suiteId;

  /**
   * The Info type.
   */
  @WxXmlAlias("InfoType")
  @WxXmlCData
  protected String infoType;

  /**
   * The Time stamp.
   */
  @WxXmlAlias("TimeStamp")
  @WxXmlCData
  protected String timeStamp;

  /**
   * The Suite ticket.
   */
  @ToString.Exclude
  @WxXmlAlias("SuiteTicket")
  @WxXmlCData
  protected String suiteTicket;

  /**
   * The Auth code.
   */
  @ToString.Exclude
  @WxXmlAlias("AuthCode")
  @WxXmlCData
  protected String authCode;

  /**
   * The Auth corp id.
   */
  @WxXmlAlias("AuthCorpId")
  @WxXmlCData
  protected String authCorpId;

  /**
   * The Change type.
   */
  @WxXmlAlias("ChangeType")
  @WxXmlCData
  protected String changeType;

  /**
   * The User id.
   */
  @ToString.Exclude
  @WxXmlAlias("UserID")
  @WxXmlCData
  protected String userID;

  /**
   * 变更后的新 UserID（更新成员事件）.
   */
  @ToString.Exclude
  @WxXmlAlias("NewUserID")
  @WxXmlCData
  protected String newUserID;

  /**
   * 成员全局唯一 OpenUserId.
   */
  @ToString.Exclude
  @WxXmlAlias("OpenUserId")
  @WxXmlCData
  protected String openUserId;

  /**
   * 直属上级 UserID 列表.
   */
  @ToString.Exclude
  @WxXmlAlias("DirectLeader")
  @WxXmlCData
  protected String[] directLeader;

  /**
   * 企业邮箱.
   */
  @ToString.Exclude
  @WxXmlAlias("BizMail")
  @WxXmlCData
  protected String bizMail;

  /**
   * 成员扩展属性.
   */
  @ToString.Exclude
  @WxXmlAlias("ExtAttr")
  protected ExtAttr extAttr;

  /**
   * The Department.
   */
  @WxXmlAlias("Department")
  @WxXmlCData
  protected Integer[] department;

  /**
   * The Main department.
   */
  @WxXmlAlias("MainDepartment")
  protected Integer mainDepartment;

  /**
   * The Is leader in dept.
   */
  @WxXmlAlias("IsLeaderInDept")
  @WxXmlCData
  protected Integer[] isLeaderInDept;

  /**
   * The Mobile.
   */
  @ToString.Exclude
  @WxXmlAlias("Mobile")
  @WxXmlCData
  protected String mobile;

  /**
   * The Position.
   */
  @WxXmlAlias("Position")
  @WxXmlCData
  protected String position;

  /**
   * The Gender.
   */
  @WxXmlAlias("Gender")
  protected Integer gender;

  /**
   * The Email.
   */
  @ToString.Exclude
  @WxXmlAlias("Email")
  @WxXmlCData
  protected String email;

  /**
   * The Status.
   */
  @WxXmlAlias("Status")
  @WxXmlCData
  protected String status;

  /**
   * The Avatar.
   */
  @ToString.Exclude
  @WxXmlAlias("Avatar")
  @WxXmlCData
  protected String avatar;

  /**
   * The Alias.
   */
  @ToString.Exclude
  @WxXmlAlias("Alias")
  @WxXmlCData
  protected String alias;

  /**
   * The Telephone.
   */
  @ToString.Exclude
  @WxXmlAlias("Telephone")
  @WxXmlCData
  protected String telephone;

  /**
   * The Id.
   */
  @WxXmlAlias("Id")
  @WxXmlCData
  protected String id;

  /**
   * The Name.
   */
  @ToString.Exclude
  @WxXmlAlias("Name")
  @WxXmlCData
  protected String name;

  /**
   * The Parent id.
   */
  @WxXmlAlias("ParentId")
  @WxXmlCData
  protected String parentId;

  /**
   * The Order.
   */
  @WxXmlAlias("Order")
  protected Integer order;

  /**
   * The Tag id.
   */
  @WxXmlAlias("TagId")
  protected Integer tagId;

  /**
   * The Add user items.
   */
  @ToString.Exclude
  @WxXmlAlias("AddUserItems")
  @WxXmlCData
  protected String[] addUserItems;

  /**
   * The Del user items.
   */
  @ToString.Exclude
  @WxXmlAlias("DelUserItems")
  @WxXmlCData
  protected String[] delUserItems;

  /**
   * The Add party items.
   */
  @WxXmlAlias("AddPartyItems")
  @WxXmlCData
  protected Integer[] addPartyItems;

  /**
   * The Del party items.
   */
  @WxXmlAlias("DelPartyItems")
  @WxXmlCData
  protected Integer[] delPartyItems;

  /**
   * The Service corp id.
   */
//ref: https://work.weixin.qq.com/api/doc/90001/90143/90585
  @WxXmlAlias("ServiceCorpId")
  @WxXmlCData
  protected String serviceCorpId;

  /**
   * The Register code.
   */
  @ToString.Exclude
  @WxXmlAlias("RegisterCode")
  @WxXmlCData
  protected String registerCode;

  /**
   * The Contact sync.
   */
  @ToString.Exclude
  @WxXmlAlias("ContactSync")
  protected ContactSync contactSync;

  /**
   * The Auth user info.
   */
  @ToString.Exclude
  @WxXmlAlias("AuthUserInfo")
  protected AuthUserInfo authUserInfo;

  /**
   * The Template id.
   */
  @WxXmlAlias("TemplateId")
  @WxXmlCData
  protected String templateId;

  /**
   * The Create time.
   */
  @WxXmlAlias("CreateTime")
  protected Long createTime;

  /**
   * The To user name.
   */
  @ToString.Exclude
  @WxXmlAlias("ToUserName")
  @WxXmlCData
  protected String toUserName;

  /**
   * The From user name.
   */
  @ToString.Exclude
  @WxXmlAlias("FromUserName")
  @WxXmlCData
  protected String fromUserName;

  /**
   * The Msg type.
   */
  @WxXmlAlias("MsgType")
  @WxXmlCData
  protected String msgType;

  /**
   * The Event.
   */
  @WxXmlAlias("Event")
  @WxXmlCData
  protected String event;

  /**
   * The Batch job.
   */
  @WxXmlAlias("BatchJob")
  protected BatchJob batchJob;

  /**
   * The External user id.
   */
  @ToString.Exclude
  @WxXmlAlias("ExternalUserID")
  @WxXmlCData
  protected String externalUserID;

  /**
   * The State.
   */
  @ToString.Exclude
  @WxXmlAlias("State")
  @WxXmlCData
  protected String state;

  /**
   * The Source.
   */
  @WxXmlAlias("Source")
  @WxXmlCData
  protected String source;

  /**
   * The Fail reason.
   */
  @WxXmlAlias("FailReason")
  @WxXmlCData
  protected String failReason;

  /**
   * The Chat id.
   */
  @WxXmlAlias("ChatId")
  @WxXmlCData
  protected String chatId;

  /**
   * The Update detail.
   */
  @WxXmlAlias("UpdateDetail")
  @WxXmlCData
  protected String updateDetail;

  /**
   * The Join scene.
   */
  @WxXmlAlias("JoinScene")
  protected Integer joinScene;

  /**
   * The Quit scene.
   */
  @WxXmlAlias("QuitScene")
  protected Integer quitScene;

  /**
   * The Mem change cnt.
   */
  @WxXmlAlias("MemChangeCnt")
  protected Integer memChangeCnt;

  /**
   * 变更的成员列表（多个 Item 节点以逗号分隔拼接）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92277">客户联系回调通知</a>
   */
  @ToString.Exclude
  @WxXmlAlias("MemChangeList")
  @WxXmlCData(joinItems = true)
  protected String memChangeList;

  /**
   * 成员版本号（变更前）.
   */
  @WxXmlAlias("LastMemVer")
  @WxXmlCData
  protected String lastMemVer;

  /**
   * 成员版本号（变更后）.
   */
  @WxXmlAlias("CurMemVer")
  @WxXmlCData
  protected String curMemVer;

  /**
   * The Tag type.
   */
  @WxXmlAlias("TagType")
  @WxXmlCData
  protected String tagType;

  /**
   * The Welcome code.
   */
  @ToString.Exclude
  @WxXmlAlias("WelcomeCode")
  @WxXmlCData
  protected String welcomeCode;

  /**
   * The From user.
   */
  @ToString.Exclude
  @WxXmlAlias("FromUser")
  @WxXmlCData
  protected String fromUser;

  /**
   * The Content.
   */
  @ToString.Exclude
  @WxXmlAlias("Content")
  @WxXmlCData
  protected String content;

  /**
   * The Msg id.
   */
  @WxXmlAlias("MsgId")
  protected String msgId;

  /**
   * The Agent id.
   */
  @WxXmlAlias("AgentID")
  protected Integer agentID;

  /**
   * The Pic url.
   */
  @WxXmlAlias("PicUrl")
  @WxXmlCData
  protected String picUrl;

  /**
   * The Media id.
   */
  @WxXmlAlias("MediaId")
  @WxXmlCData
  protected String mediaId;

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

  @WxXmlAlias("EventKey")
  @WxXmlCData
  private String eventKey;

  @WxXmlAlias("Latitude")
  private Double latitude;

  @WxXmlAlias("Longitude")
  private Double longitude;

  @WxXmlAlias("Precision")
  private Double precision;

  @WxXmlAlias("AppType")
  @WxXmlCData
  private String appType;

  @WxXmlAlias("ScanCodeInfo")
  private WxCpXmlMessage.ScanCodeInfo scanCodeInfo = new WxCpXmlMessage.ScanCodeInfo();

  @WxXmlAlias("SendPicsInfo")
  private WxCpXmlMessage.SendPicsInfo sendPicsInfo = new WxCpXmlMessage.SendPicsInfo();

  @WxXmlAlias("SendLocationInfo")
  private WxCpXmlMessage.SendLocationInfo sendLocationInfo = new WxCpXmlMessage.SendLocationInfo();

  @ToString.Exclude
  @WxXmlAlias("ApprovalInfo")
  private WxCpXmlApprovalInfo approvalInfo = new WxCpXmlApprovalInfo();

  @WxXmlAlias("TaskId")
  @WxXmlCData
  private String taskId;

  @ToString.Exclude
  @WxXmlAlias("PaidCorpId")
  @WxXmlCData
  private String paidCorpId;

  @ToString.Exclude
  @WxXmlAlias("OrderId")
  @WxXmlCData
  private String orderId;

  @ToString.Exclude
  @WxXmlAlias("OperatorId")
  @WxXmlCData
  private String operatorId;

  @ToString.Exclude
  @WxXmlAlias("OldOrderId")
  @WxXmlCData
  private String oldOrderId;

  @ToString.Exclude
  @WxXmlAlias("NewOrderId")
  @WxXmlCData
  private String newOrderId;

  /**
   * 权限类型（获客助手权限变更、数据权限授权/到期事件）.
   */
  @WxXmlAlias("AuthType")
  @WxXmlCData
  private String authType;

  /**
   * 授权事件额外信息（如微信客服组件授权的客服账号列表）.
   */
  @ToString.Exclude
  @WxXmlAlias("ExtraInfo")
  private ExtraInfo extraInfo;

  /**
   * 许可自动激活时机（1:企业成员主动访问应用，2:服务商调用消息推送接口，3:服务商调用互通接口）.
   */
  @WxXmlAlias("Scene")
  private Integer scene;

  /**
   * 自动激活的许可账号列表.
   */
  @ToString.Exclude
  @WxXmlImplicit(itemFieldName = "AccountList")
  private List<LicenseAccount> licenseAccountList;

  /**
   * 家校通讯录批量变更列表.
   */
  @ToString.Exclude
  @WxXmlImplicit(itemFieldName = "ChangeList")
  private List<SchoolContactChangeItem> schoolContactChangeList;

  /**
   * 智慧硬件设备 SN.
   */
  @ToString.Exclude
  @WxXmlAlias("DeviceSn")
  @WxXmlCData
  private String deviceSn;

  /**
   * 考勤打卡原始数据回调列表.
   */
  @ToString.Exclude
  @WxXmlAlias("CheckInDataList")
  private DeviceCheckInDataList deviceCheckInDataList;

  /**
   * 门禁通行原始数据回调列表.
   */
  @ToString.Exclude
  @WxXmlAlias("AccessDataList")
  private DeviceAccessDataList deviceAccessDataList;

  /**
   * 体温检测原始数据回调列表.
   */
  @ToString.Exclude
  @WxXmlAlias("TemperatureDataList")
  private DeviceTemperatureDataList deviceTemperatureDataList;

  /**
   * 数据与智能专区高级接口类型（1-会话内容数据接口，2-文件内容存档接口）.
   */
  @WxXmlAlias("AdvanceApiType")
  private Integer advanceApiType;

  /**
   * 数据与智能专区下单人 UserID.
   */
  @ToString.Exclude
  @WxXmlAlias("BuyerUserId")
  @WxXmlCData
  private String buyerUserId;

  /**
   * 订单状态（如高级接口退款结果：1-退款成功，2-退款被拒绝）.
   */
  @WxXmlAlias("OrderStatus")
  private Integer orderStatus;

  /**
   * 数据与智能专区会话内容数据接口相关信息.
   */
  @WxXmlAlias("ChatArchiveApi")
  private ChatArchiveApi chatArchiveApi;

  /**
   * 获客链接 ID.
   */
  @ToString.Exclude
  @WxXmlAlias("LinkId")
  @WxXmlCData
  private String linkId;

  /**
   * 获客额度过期时间戳.
   */
  @WxXmlAlias("ExpireTime")
  private Long expireTime;

  /**
   * 即将过期的获客额度数.
   */
  @WxXmlAlias("ExpireQuotaNum")
  private Integer expireQuotaNum;

  /**
   * 成员收到客户消息的次数.
   */
  @WxXmlAlias("ChatSeq")
  private Integer chatSeq;

  /**
   * 成员收消息的会话信息凭据.
   */
  @ToString.Exclude
  @WxXmlAlias("ChatKey")
  @WxXmlCData
  private String chatKey;

  /**
   * The type Contact sync.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "accessToken")
  @WxXmlAlias("ContactSync")
  public static class ContactSync implements Serializable {
    private static final long serialVersionUID = 6031833682211475786L;

    /**
     * The Access token.
     */
    @WxXmlAlias("AccessToken")
    @WxXmlCData
    protected String accessToken;

    /**
     * The Expires in.
     */
    @WxXmlAlias("ExpiresIn")
    protected Integer expiresIn;
  }

  /**
   * The type Auth user info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "userId")
  @WxXmlAlias("AuthUserInfo")
  public static class AuthUserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * The User id.
     */
    @WxXmlAlias("UserId")
    @WxXmlCData
    protected String userId;
  }

  /**
   * The type Batch job.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "errMsg")
  @WxXmlAlias("BatchJob")
  public static class BatchJob implements Serializable {
    private static final long serialVersionUID = 6031833682211475786L;

    /**
     * The Job id.
     */
    @WxXmlAlias("JobId")
    @WxXmlCData
    protected String JobId;

    /**
     * The Job type.
     */
    @WxXmlAlias("JobType")
    @WxXmlCData
    protected String jobType;

    /**
     * The Err code.
     */
    @WxXmlAlias("ErrCode")
    protected Integer errCode;

    /**
     * The Err msg.
     */
    @WxXmlAlias("ErrMsg")
    @WxXmlCData
    protected String errMsg;
  }

  /**
   * The type Approval info.
   * @deprecated 无法同时适配不同回调下的实体字段，使用WxCpXmlApprovalInfo可完美适配
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"applyUserName", "applyUserId", "applyUserParty", "applyUserImage", "approvalNodes", "notifyNodes"})
  @WxXmlAlias("ApprovalInfo")
  public static class ApprovalInfo implements Serializable {
    private static final long serialVersionUID = 6031833682211475786L;

    /**
     * The Third no.
     */
    @WxXmlAlias("ThirdNo")
    protected String thirdNo;

    /**
     * The Open sp name.
     */
    @WxXmlAlias("OpenSpName")
    protected String openSpName;

    /**
     * The Open template id.
     */
    @WxXmlAlias("OpenTemplateId")
    protected String openTemplateId;

    /**
     * The Open sp status.
     */
    @WxXmlAlias("OpenSpStatus")
    protected Integer openSpStatus;

    /**
     * The Apply time.
     */
    @WxXmlAlias("ApplyTime")
    protected Long applyTime;

    /**
     * The Apply user name.
     */
    @WxXmlAlias("ApplyUserName")
    protected String applyUserName;

    /**
     * The Apply user id.
     */
    @WxXmlAlias("ApplyUserId")
    protected String applyUserId;

    /**
     * The Apply user party.
     */
    @WxXmlAlias("ApplyUserParty")
    protected String applyUserParty;

    /**
     * The Apply user image.
     */
    @WxXmlAlias("ApplyUserImage")
    protected String applyUserImage;

    /**
     * The Approval nodes.
     */
    @WxXmlAlias("ApprovalNodes")
    protected List<ApprovalNode> approvalNodes;

    /**
     * The Notify nodes.
     */
    @WxXmlAlias("NotifyNodes")
    protected List<NotifyNode> notifyNodes;

    /**
     * The Approverstep.
     */
    @WxXmlAlias("approverstep")
    protected Integer approverstep;

    /**
     * The type Approval node.
     */
//自建/第三方应用调用审批流程引擎，状态通知
    //ref: https://work.weixin.qq.com/api/doc/90001/90143/90376#审批状态通知事件
    //1.自建/第三方应用调用审批流程引擎发起申请之后，审批状态发生变化时
    //2.自建/第三方应用调用审批流程引擎发起申请之后，在“审批中”状态，有任意审批人进行审批操作时
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString(exclude = "items")
    @WxXmlAlias("ApprovalNode")
    public static class ApprovalNode implements Serializable {
      private static final long serialVersionUID = 6031833682211475786L;

      /**
       * The Node status.
       */
      @WxXmlAlias("NodeStatus")
      protected Integer nodeStatus;

      /**
       * The Node attr.
       */
      @WxXmlAlias("NodeAttr")
      protected Integer nodeAttr;

      /**
       * The Node type.
       */
      @WxXmlAlias("NodeType")
      protected Integer nodeType;

      /**
       * The Items.
       */
      @WxXmlAlias("Items")
      protected List<Item> items;

      /**
       * The type Item.
       */
      @Getter
      @Setter
      @EqualsAndHashCode
      @ToString(exclude = {"itemName", "itemUserId", "itemImage", "itemSpeech"})
      @WxXmlAlias("Item")
      public static class Item implements Serializable {
        private static final long serialVersionUID = 6031833682211475786L;

        /**
         * The Item name.
         */
        @WxXmlAlias("ItemName")
        protected String itemName;
        /**
         * The Item user id.
         */
        @WxXmlAlias("ItemUserId")
        protected String itemUserId;
        /**
         * The Item image.
         */
        @WxXmlAlias("ItemImage")
        protected String itemImage;
        /**
         * The Item status.
         */
        @WxXmlAlias("ItemStatus")
        protected Integer itemStatus;
        /**
         * The Item speech.
         */
        @WxXmlAlias("ItemSpeech")
        protected String itemSpeech;
        /**
         * The Item op time.
         */
        @WxXmlAlias("ItemOpTime")
        protected Long itemOpTime;
      }
    }

    /**
     * The type Notify node.
     */
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString(exclude = {"itemName", "itemUserId", "itemImage"})
    @WxXmlAlias("NotifyNode")
    public static class NotifyNode implements Serializable {
      private static final long serialVersionUID = 6031833682211475786L;

      /**
       * The Item name.
       */
      @WxXmlAlias("ItemName")
      protected String itemName;
      /**
       * The Item user id.
       */
      @WxXmlAlias("ItemUserId")
      protected String itemUserId;
      /**
       * The Item image.
       */
      @WxXmlAlias("ItemImage")
      protected String itemImage;
    }
  }

  /**
   * 成员通知事件扩展属性.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @WxXmlAlias("ExtAttr")
  public static class ExtAttr implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 扩展属性项列表.
     */
    @WxXmlImplicit(itemFieldName = "Item")
    private List<Item> items;

    /**
     * 扩展属性项.
     */
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString(exclude = {"text", "web"})
    @WxXmlAlias("Item")
    public static class Item implements Serializable {
      private static final long serialVersionUID = 1L;

      @WxXmlAlias("Name")
      @WxXmlCData
      private String name;

      @WxXmlAlias("Type")
      private Integer type;

      @WxXmlAlias("Text")
      private Text text;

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
   * 授权通知事件额外信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "authOpenKfIdList")
  @WxXmlAlias("ExtraInfo")
  public static class ExtraInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 微信客服组件本次授权的客服账号列表.
     */
    @WxXmlAlias("AuthOpenKfIdList")
    private AuthOpenKfIdList authOpenKfIdList;
  }

  /**
   * 授权的客服账号列表.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "openKfIdList")
  @WxXmlAlias("AuthOpenKfIdList")
  public static class AuthOpenKfIdList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 客服账号 OpenKfId 列表.
     */
    @WxXmlImplicit(itemFieldName = "OpenKfId")
    private List<String> openKfIdList;
  }

  /**
   * 接口许可自动激活账号信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"activeCode", "previousActiveCode"})
  @WxXmlAlias("AccountList")
  public static class LicenseAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 自动激活的许可账号激活码.
     */
    @WxXmlAlias("ActiveCode")
    @WxXmlCData
    private String activeCode;

    /**
     * 自动激活的许可类型（1:基础许可，2:互通许可）.
     */
    @WxXmlAlias("Type")
    private Integer type;

    /**
     * 自动激活后许可到期时间.
     */
    @WxXmlAlias("ExpireTime")
    private Long expireTime;

    /**
     * 许可自动激活的成员 UserID.
     */
    @WxXmlAlias("UserId")
    @WxXmlCData
    private String userId;

    /**
     * 自动激活前的许可状态（1:未激活，2:已激活未过期，3:已激活已过期）.
     */
    @WxXmlAlias("PreviousStatus")
    private Integer previousStatus;

    /**
     * 已激活成员自动激活前的旧激活码.
     */
    @WxXmlAlias("PreviousActiveCode")
    @WxXmlCData
    private String previousActiveCode;
  }

  /**
   * 家校通讯录批量变更项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"id", "newId"})
  @WxXmlAlias("ChangeList")
  public static class SchoolContactChangeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 产生变更的时间戳.
     */
    @WxXmlAlias("TimeStamp")
    private Long timeStamp;

    /**
     * 变更类型（create_student/update_student/delete_student/create_parent等）.
     */
    @WxXmlAlias("ChangeType")
    @WxXmlCData
    private String changeType;

    /**
     * 学生userid、家长id或家校通讯录部门id.
     */
    @WxXmlAlias("Id")
    @WxXmlCData
    private String id;

    /**
     * 变更后的新userid/家长id（update_student或update_parent时返回）.
     */
    @WxXmlAlias("NewId")
    @WxXmlCData
    private String newId;
  }

  /**
   * 考勤打卡原始数据回调列表容器.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  @WxXmlAlias("CheckInDataList")
  public static class DeviceCheckInDataList implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlImplicit(itemFieldName = "Item")
    private List<DeviceCheckInDataItem> items;
  }

  /**
   * 考勤打卡原始数据回调项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "openUserId")
  @WxXmlAlias("Item")
  public static class DeviceCheckInDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("OpenUserId")
    @WxXmlCData
    private String openUserId;

    @WxXmlAlias("UserType")
    private Integer userType;

    @WxXmlAlias("CheckinTime")
    private Long checkinTime;
  }

  /**
   * 门禁通行原始数据回调列表容器.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  @WxXmlAlias("AccessDataList")
  public static class DeviceAccessDataList implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlImplicit(itemFieldName = "Item")
    private List<DeviceAccessDataItem> items;
  }

  /**
   * 门禁通行原始数据回调项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "openUserId")
  @WxXmlAlias("Item")
  public static class DeviceAccessDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("OpenUserId")
    @WxXmlCData
    private String openUserId;

    @WxXmlAlias("UserType")
    private Integer userType;

    @WxXmlAlias("TimeStamp")
    private Long timeStamp;

    @WxXmlAlias("PassType")
    private Integer passType;

    @WxXmlAlias("PassMethod")
    private Integer passMethod;
  }

  /**
   * 体温检测原始数据回调列表容器.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  @WxXmlAlias("TemperatureDataList")
  public static class DeviceTemperatureDataList implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlImplicit(itemFieldName = "Item")
    private List<DeviceTemperatureDataItem> items;
  }

  /**
   * 体温检测原始数据回调项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"openUserId", "temperature"})
  @WxXmlAlias("Item")
  public static class DeviceTemperatureDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("OpenUserId")
    @WxXmlCData
    private String openUserId;

    @WxXmlAlias("UserType")
    private Integer userType;

    @WxXmlAlias("TimeStamp")
    private Long timeStamp;

    @WxXmlAlias("Temperature")
    @WxXmlCData
    private String temperature;

    @WxXmlAlias("Status")
    private Integer status;
  }

  /**
   * 数据与智能专区会话内容数据接口回调详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @WxXmlAlias("ChatArchiveApi")
  public static class ChatArchiveApi implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("Edition")
    private Integer edition;
  }


  /**
   * From xml wx cp tp xml message.
   *
   * @param xml the xml
   * @return the wx cp tp xml message
   */
  public static WxCpTpXmlMessage fromXml(String xml) {
    //修改微信变态的消息内容格式，方便解析
    //xml = xml.replace("</PicList><PicList>", "");
    final WxCpTpXmlMessage xmlPackage = XStreamTransformer.fromXml(WxCpTpXmlMessage.class, xml);
    xmlPackage.setAllFieldsMap(XmlUtils.xml2Map(xml));
    return xmlPackage;
  }

  /**
   *
   * @param encryptedXml         the encrypted xml
   * @param wxCpTpConfigStorage  the wx cp config storage
   * @param timestamp            the timestamp
   * @param nonce                the nonce
   * @param msgSignature         the msg signature
   * @return                     the wx cp tp xml message
   */
  public static WxCpTpXmlMessage fromEncryptedXml(String encryptedXml, WxCpTpConfigStorage wxCpTpConfigStorage,
                                                  String timestamp, String nonce, String msgSignature) {
    WxCpTpCryptUtil cryptUtil = new WxCpTpCryptUtil(wxCpTpConfigStorage);
    String plainText = cryptUtil.decrypt(msgSignature, timestamp, nonce, encryptedXml);
    log.debug("已完成第三方回调加密消息解密");
    return fromXml(plainText);
  }


}
