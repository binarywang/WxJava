package me.chanjar.weixin.open.bean.message;

import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.bean.WxMaPunishDetail;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import me.chanjar.weixin.open.bean.result.WxOpenMaAppealRecordsResult;
import me.chanjar.weixin.open.util.WxOpenCryptUtil;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import me.chanjar.weixin.open.util.xml.XStreamTransformer;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author <a href="https://github.com/007gzs">007</a>
 */
@Data
@Slf4j
@WxXmlAlias("xml")
public class WxOpenXmlMessage implements Serializable {
  private static final long serialVersionUID = -5641769554709507771L;

  /**
   * 授权用户资料变更事件.
   */
  public static final String EVENT_USER_INFO_MODIFIED = WxConsts.EventType.USER_INFO_MODIFIED;

  /**
   * 授权用户撤回授权事件.
   */
  public static final String EVENT_USER_AUTHORIZATION_REVOKE = WxConsts.EventType.USER_AUTHORIZATION_REVOKE;

  /**
   * 授权用户完成注销事件.
   */
  public static final String EVENT_USER_AUTHORIZATION_CANCELLATION =
    WxMaConstants.EventType.USER_AUTHORIZATION_CANCELLATION;

  /**
   * 服务商代接收小程序违规处罚信息事件.
   */
  public static final String EVENT_WXA_PUNISH_EVENT = WxMaConstants.EventType.WXA_PUNISH_EVENT;

  /**
   * 第三方平台的APPID
   */
  @WxXmlAlias("AppId")
  @WxXmlCData
  private String appId;

  /**
   * 移动/网站应用的 AppID（授权用户信息变更事件）.
   */
  @WxXmlAlias("AppID")
  @SerializedName("AppID")
  @WxXmlCData
  private String eventAppId;

  @WxXmlAlias("CreateTime")
  @SerializedName("CreateTime")
  private Long createTime;

  @WxXmlAlias("ToUserName")
  @SerializedName("ToUserName")
  @ToString.Exclude
  private String toUser;

  @WxXmlAlias("FromUserName")
  @SerializedName("FromUserName")
  @ToString.Exclude
  private String fromUser;

  @WxXmlAlias("MsgType")
  @SerializedName("MsgType")
  private String msgType;

  @WxXmlAlias("Event")
  @SerializedName("Event")
  private String event;

  /**
   * 授权用户 OpenID（移动/网站应用授权用户信息变更事件）.
   */
  @WxXmlAlias("OpenID")
  @SerializedName("OpenID")
  @WxXmlCData
  @ToString.Exclude
  private String openId;

  /**
   * 授权用户 UnionID（移动/网站应用授权用户信息变更事件）.
   */
  @WxXmlAlias("UnionID")
  @SerializedName("UnionID")
  @WxXmlCData
  @ToString.Exclude
  private String unionId;

  /**
   * 用户撤回的授权信息（例如 {@code 301} 表示用户撤回所有授权信息）.
   */
  @WxXmlAlias("RevokeInfo")
  @SerializedName("RevokeInfo")
  @WxXmlCData
  private String revokeInfo;

  /** 试用小程序转正通知，事件名 betaapp_personal_authorization_apply_event。 */
  @WxXmlAlias("ApplyPersonalAuthorizationInfoNotify")
  @ToString.Exclude
  private PersonalAuthorizationNotify personalAuthorizationNotify;

  @Data
  public static class PersonalAuthorizationNotify implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("appid")
    @ToString.Exclude
    private String appId;

    /** 通知状态，0 成功，-1 系统错误，其余失败原因见转正接口文档。 */
    @WxXmlAlias("status")
    private Integer status;

    @WxXmlAlias("msg")
    @ToString.Exclude
    private String msg;

    @WxXmlAlias("operation_time")
    private Long operationTime;
  }

  /** 小程序申诉状态通知 wxa_appeal_record 的申诉单 ID，小程序 AppID 通过 getSubAppId() 获取。 */
  @WxXmlAlias("appeal_record_id")
  private Long appealRecordId;

  @WxXmlAlias("appeal_time")
  private Long appealTime;

  @WxXmlAlias("appeal_count")
  private Integer appealCount;

  @WxXmlAlias("appeal_from")
  private Integer appealFrom;

  /** 1 处理中，2 不通过，3 通过，4 撤销。 */
  @WxXmlAlias("appeal_status")
  private Integer appealStatus;

  @WxXmlAlias("audit_time")
  private Long auditTime;

  @WxXmlAlias("audit_reason")
  @ToString.Exclude
  private String auditReason;

  @WxXmlAlias("punish_description")
  @ToString.Exclude
  private String punishDescription;

  @WxXmlImplicit(itemFieldName = "material")
  @ToString.Exclude
  private List<WxOpenMaAppealRecordsResult.Material> appealMaterials;

  // 以下为服务商代接收小程序违规处罚信息通知 wxa_punish_event 字段

  /**
   * 违规处罚事件类型（1：警告，2：功能封禁，3：下架，4：账号封禁，10：页面封禁）.
   */
  @WxXmlAlias("event_type")
  @SerializedName("event_type")
  private Integer eventType;

  /**
   * 违规处罚 ID，用于唯一标识每次违规.
   */
  @WxXmlAlias("punish_id")
  @SerializedName("punish_id")
  @WxXmlCData
  private String punishId;

  /**
   * 违规时间（UNIX 时间戳）.
   */
  @WxXmlAlias("punish_time")
  @SerializedName("punish_time")
  private Long punishTime;

  /**
   * 违规原因.
   */
  @WxXmlAlias("illegal_reason")
  @SerializedName("illegal_reason")
  @WxXmlCData
  @ToString.Exclude
  private String illegalReason;

  /**
   * 违规内容列表（兼容单字符串或字符串数组）.
   */
  @WxXmlAlias("illegal_content")
  @SerializedName("illegal_content")
  @WxXmlImplicit
  @JsonAdapter(WxMaMessage.FlexibleStringListAdapter.class)
  @ToString.Exclude
  private List<String> illegalContent;

  /**
   * 违反规则名称.
   */
  @WxXmlAlias("rule_name")
  @SerializedName("rule_name")
  @WxXmlCData
  private String ruleName;

  /**
   * 违反规则链接.
   */
  @WxXmlAlias("rule_url")
  @SerializedName("rule_url")
  @WxXmlCData
  private String ruleUrl;

  /**
   * 违规申诉及整改指引链接.
   */
  @WxXmlAlias("adjust_guide_url")
  @SerializedName("adjust_guide_url")
  @WxXmlCData
  private String adjustGuideUrl;

  /**
   * 违规处罚详情原始 JSON 字符串.
   */
  @WxXmlAlias("detail")
  @SerializedName("detail")
  @WxXmlCData
  @ToString.Exclude
  private String punishDetailJson;

  /**
   * 违规处罚详情结构化对象（{@code wxa_punish_event}）.
   */
  @ToString.Exclude
  private transient WxMaPunishDetail punishDetail;

  @WxXmlAlias("InfoType")
  @WxXmlCData
  private String infoType;

  @WxXmlAlias("ComponentVerifyTicket")
  @WxXmlCData
  private String componentVerifyTicket;

  @WxXmlAlias("AuthorizerAppid")
  @WxXmlCData
  private String authorizerAppid;

  @WxXmlAlias("AuthorizationCode")
  @WxXmlCData
  private String authorizationCode;

  @WxXmlAlias("AuthorizationCodeExpiredTime")
  private Long authorizationCodeExpiredTime;

  @WxXmlAlias("PreAuthCode")
  @WxXmlCData
  private String preAuthCode;

  /**
   * 子平台APPID(公众号/小程序的APPID) 快速创建小程序、小程序认证、违规处罚通知中
   */
  @WxXmlAlias("appid")
  @SerializedName("appid")
  private String subAppId;

  // 以下为快速创建小程序接口推送的的信息

  @WxXmlAlias("status")
  private int status;

  @WxXmlAlias("auth_code")
  @ToString.Exclude
  private String authCode;

  @WxXmlAlias("msg")
  @WxXmlCData
  private String msg;

  @WxXmlAlias("info")
  private Info info = new Info();

  // 以下为小程序认证（年审）申请审核流程 推送的消息 infoType=notify_3rd_wxa_auth
  /**
   * 任务ID
   */
  @WxXmlAlias("taskid")
  @WxXmlCData
  private String taskId;

  /**
   * 认证任务状态 0初始 1超24小时 2用户拒绝 3用户同意 4发起人脸 5人脸失败 6人脸ok 7人脸认证后手机验证码 8手机验证失败 9手机验证成功 11创建审核单失败 12创建审核单成功 14验证失败 15等待支付
   */
  @WxXmlAlias("task_status")
  private Integer taskStatus;

  /**
   * 审核单状态，创建审核单成功后有效 0审核单不存在 1待支付 2审核中 3打回重填 4认证通过 5认证最终失败（不能再修改）
   */
  @WxXmlAlias("apply_status")
  private Integer applyStatus;

  /**
   * 审核消息或失败原因
   */
  @WxXmlAlias("message")
  @WxXmlCData
  private String message;


  /**
   * 审核提供商分配信息
   */
  @WxXmlAlias("dispatch_info")
  private DispatchInfo dispatchInfo;


  // 以下为小程序认证（年审）即将到期通知(过期当天&过期30天&过期60) infoType=notify_3rd_wxa_wxverify，并会附带message
  /**
   * 过期时间戳（秒数）
   */
  @WxXmlAlias("expired")
  private Long expired;

  //region 以下为小程序管理员人脸核身完成事件 推送的消息 infoType=notify_icpfiling_verify_result

  /**
   * 人脸核验任务id
   */
  @WxXmlAlias("task_id")
  private String IcpVerifyTaskId;
  /**
   * 小程序唯一id
   */
  @WxXmlAlias("verify_appid")
  private String verifyAppId;
  /**
   * 人脸核验结果： 2-核验失败；3-核验成功
   */
  @WxXmlAlias("result")
  private Integer result;
  /**
   * 发起时 along_with_auth 填 true 时有效：9. 认证短信核验通过。
   */
  @WxXmlAlias("along_with_auth_result")
  private Integer alongWithAuthResult;
  //endregion

  //region 当备案审核被驳回或通过时会推送该事件 推送的消息 infoType=notify_apply_icpfiling_result
  /**
   * 小程序唯一id
   */
  @WxXmlAlias("authorizer_appid")
  private String beianAuthorizerAppId;
  /**
   * 备案状态，参考“获取小程序备案状态及驳回原因”接口的备案状态枚举¬
   */
  @WxXmlAlias("beian_status")
  private Integer beianStatus;
  //endregion

  //region 认证及备案流程的主要节点均有事件推送到第三方平台的授权事件接收接口，包括支付完成、派单给审核机构、审核打回、审核通过、审核失败等。消息类型，固定为 notify_3rd_wxa_auth_and_icp

  /**
   * 小程序认证及备案任务流程id
   */
  @WxXmlAlias("procedure_id")
  private String procedureId;

  /**
   * 任务流程状态
   * 9	手机验证成功
   * 15	等待支付认证审核费用
   * 16	认证审核费用支付成功
   * 17	认证审核中
   * 18	认证审核驳回
   * 19	认证审核通过
   * 20	认证审核最终失败（不能再修改）
   * 21	创建备案审核单失败
   * 22	备案平台审核中
   * 23	备案平台审核驳回
   * 24	备案管局审核中
   * 25	管局审核驳回
   * 26	认证及备案完成
   * 27	流程已过期
   * 28	流程已终止
   * 29	备案已撤回
   */
  @WxXmlAlias("procedure_status")
  private Integer procedureStatus;

  //endregion

  /**
   * 原始通知内容
   */
  @ToString.Exclude
  private String context;

  //endregion

  /**
   * 快速创建的小程序appId，已弃用，未来将删除
   *
   * @see #getSubAppId() 应使用此方法
   */
  @Deprecated
  public String getRegistAppId() {
    return subAppId;
  }

  /**
   * 快速创建的小程序appId，已弃用，未来将删除
   *
   * @see #setSubAppId(String) 应使用此方法
   */
  @Deprecated
  public void setRegistAppId(String value) {
    subAppId = value;
  }


  @WxXmlAlias("info")
  @Data
  public static class Info implements Serializable {
    private static final long serialVersionUID = 7706235740094081194L;

    @WxXmlAlias("name")
    @WxXmlCData
    private String name;

    @WxXmlAlias("code")
    @WxXmlCData
    private String code;

    @WxXmlAlias("code_type")
    private int codeType;

    @WxXmlAlias("legal_persona_wechat")
    @WxXmlCData
    private String legalPersonaWechat;

    @WxXmlAlias("legal_persona_name")
    @WxXmlCData
    private String legalPersonaName;

    @WxXmlAlias("component_phone")
    @WxXmlCData
    private String componentPhone;

    // 创建个人小程序审核通知数据
    @WxXmlAlias("wxuser")
    @WxXmlCData
    private String wxuser;

    @WxXmlAlias("idname")
    @WxXmlCData
    private String idname;

    // 创建试用小程序成功/失败的通知数据
    @WxXmlAlias("unique_id")
    @WxXmlCData
    private String uniqueId;

    /** 快速注册个人升级版小程序接口返回的任务 ID。 */
    @WxXmlAlias("taskid")
    @WxXmlCData
    @ToString.Exclude
    private String taskId;

  }

  /**
   * 审核提供商分配信息
   */
  @Data
  public static class DispatchInfo {

    /**
     * 提供商，如：上海倍通企业信用征信有限公司
     */
    @WxXmlCData
    @WxXmlAlias("provider")
    private String provider;

    /**
     * 联系方式，如：咨询电话：0411-84947888，咨询时间：周一至周五（工作日）8：30-17：30
     */
    @WxXmlCData
    @WxXmlAlias("contact")
    private String contact;

    /**
     * 派遣时间戳(秒)，如：1704952913
     */
    @WxXmlAlias("dispatch_time")
    private Long dispatchTime;
  }

  public static String wxMpOutXmlMessageToEncryptedXml(WxMpXmlOutMessage message, WxOpenConfigStorage wxOpenConfigStorage) {
    String plainXml = message.toXml();
    WxOpenCryptUtil pc = new WxOpenCryptUtil(wxOpenConfigStorage);
    return pc.encrypt(plainXml);
  }

  public static WxOpenXmlMessage fromXml(String xml) {
    //修改微信变态的消息内容格式，方便解析
    if (xml != null) {
      xml = xml.replace("</PicList><PicList>", "");
    }
    WxOpenXmlMessage message = XStreamTransformer.fromXml(WxOpenXmlMessage.class, xml);
    populatePunishDetail(message);
    return message;
  }

  public static WxOpenXmlMessage fromXml(InputStream is) {
    WxOpenXmlMessage message = XStreamTransformer.fromXml(WxOpenXmlMessage.class, is);
    populatePunishDetail(message);
    return message;
  }

  /**
   * 从 JSON 字符串反序列化开放平台消息或事件推送.
   * <p>适用于移动应用/网站应用授权用户信息变更事件、服务商代接收小程序违规处罚信息等 JSON 格式推送。</p>
   *
   * @param json JSON 格式通知正文
   * @return 解析后的 {@link WxOpenXmlMessage}
   */
  public static WxOpenXmlMessage fromJson(String json) {
    WxOpenXmlMessage message = WxOpenGsonBuilder.create().fromJson(json, WxOpenXmlMessage.class);
    populatePunishDetail(message);
    if (message != null) {
      message.setContext(json);
    }
    return message;
  }

  private static void populatePunishDetail(WxOpenXmlMessage message) {
    if (message != null && StringUtils.isNotBlank(message.getPunishDetailJson())) {
      message.setPunishDetail(WxMaPunishDetail.fromJson(message.getPunishDetailJson()));
    }
  }

  /**
   * 从加密字符串转换
   *
   * @param encryptedXml        密文
   * @param wxOpenConfigStorage 配置存储器对象
   * @param timestamp           时间戳
   * @param nonce               随机串
   * @param msgSignature        签名串
   */
  public static WxOpenXmlMessage fromEncryptedXml(String encryptedXml, WxOpenConfigStorage wxOpenConfigStorage,
                                                  String timestamp, String nonce, String msgSignature) {
    WxOpenCryptUtil cryptUtil = new WxOpenCryptUtil(wxOpenConfigStorage);
    String plainText = cryptUtil.decryptXml(msgSignature, timestamp, nonce, encryptedXml);

    if (plainText == null || plainText.trim().isEmpty()) {
      throw new WxRuntimeException("解密后的xml消息内容为空，请检查加密参数是否正确");
    }

    WxOpenXmlMessage wxOpenXmlMessage = plainText.trim().startsWith("{") ? fromJson(plainText) : fromXml(plainText);
    if ("notify_third_fasteregister".equalsIgnoreCase(wxOpenXmlMessage.getInfoType())) {
      log.debug("收到快速注册小程序通知，状态：{}", wxOpenXmlMessage.getStatus());
    } else if (wxOpenXmlMessage.getPersonalAuthorizationNotify() != null
      || "betaapp_personal_authorization_apply_event".equals(wxOpenXmlMessage.getEvent())) {
      log.debug("收到试用小程序个人转正通知");
    } else if ("wxa_appeal_record".equals(wxOpenXmlMessage.getEvent()) || wxOpenXmlMessage.getAppealRecordId() != null) {
      log.debug("收到小程序申诉通知，状态：{}", wxOpenXmlMessage.getAppealStatus());
    } else if (EVENT_WXA_PUNISH_EVENT.equals(wxOpenXmlMessage.getEvent()) || wxOpenXmlMessage.getPunishId() != null) {
      log.debug("收到小程序违规处罚通知，事件类型：{}", wxOpenXmlMessage.getEventType());
    } else if (EVENT_USER_INFO_MODIFIED.equals(wxOpenXmlMessage.getEvent())
      || EVENT_USER_AUTHORIZATION_REVOKE.equals(wxOpenXmlMessage.getEvent())
      || EVENT_USER_AUTHORIZATION_CANCELLATION.equals(wxOpenXmlMessage.getEvent())) {
      log.debug("收到授权用户信息变更通知，事件：{}", wxOpenXmlMessage.getEvent());
    } else {
      log.debug("解密后的原始xml消息内容：{}", plainText);
    }
    wxOpenXmlMessage.setContext(plainText);
    return wxOpenXmlMessage;
  }

  public static WxMpXmlMessage fromEncryptedMpXml(String encryptedXml, WxOpenConfigStorage wxOpenConfigStorage,
                                                  String timestamp, String nonce, String msgSignature) {
    WxOpenCryptUtil cryptUtil = new WxOpenCryptUtil(wxOpenConfigStorage);
    String plainText = cryptUtil.decryptXml(msgSignature, timestamp, nonce, encryptedXml);
    return WxMpXmlMessage.fromXml(plainText);
  }

  /**
   * 解密第三方平台代小程序接收的消息与事件并转换为 {@link WxMaMessage}（兼容 XML 与 JSON 明文格式）.
   *
   * @param encryptedXml        密文 XML
   * @param wxOpenConfigStorage 开放平台配置存储器
   * @param timestamp           时间戳
   * @param nonce               随机串
   * @param msgSignature        签名串
   * @return 解析后的 {@link WxMaMessage}
   */
  public static WxMaMessage fromEncryptedMaXml(String encryptedXml, WxOpenConfigStorage wxOpenConfigStorage,
                                               String timestamp, String nonce, String msgSignature) {
    WxOpenCryptUtil cryptUtil = new WxOpenCryptUtil(wxOpenConfigStorage);
    String plainText = cryptUtil.decryptXml(msgSignature, timestamp, nonce, encryptedXml);
    if (plainText == null || plainText.trim().isEmpty()) {
      throw new WxRuntimeException("解密后的小程序消息内容为空，请检查加密参数是否正确");
    }
    return plainText.trim().startsWith("{") ? WxMaMessage.fromJson(plainText) : WxMaMessage.fromXml(plainText);
  }

  public static WxOpenXmlMessage fromEncryptedXml(InputStream is, WxOpenConfigStorage wxOpenConfigStorage,
                                                  String timestamp, String nonce, String msgSignature) {
    try {
      return fromEncryptedXml(IOUtils.toString(is, StandardCharsets.UTF_8),
        wxOpenConfigStorage, timestamp, nonce, msgSignature);
    } catch (IOException e) {
      throw new WxRuntimeException(e);
    }
  }
}
