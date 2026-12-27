package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 客户联系规则组权限，未设置的字段不参与序列化。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpCustomerStrategyPrivilege implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 查看客户列表（基础权限）。 */
  @SerializedName("view_customer_list")
  private Boolean viewCustomerList;

  /** 查看客户统计（基础权限）。 */
  @SerializedName("view_customer_data")
  private Boolean viewCustomerData;

  /** 查看群聊列表（基础权限）。 */
  @SerializedName("view_room_list")
  private Boolean viewRoomList;

  /** 使用联系我（基础权限）。 */
  @SerializedName("contact_me")
  private Boolean contactMe;

  /** 加入群聊（基础权限）。 */
  @SerializedName("join_room")
  private Boolean joinRoom;

  /** 分享客户。 */
  @SerializedName("share_customer")
  private Boolean shareCustomer;

  /** 分配离职成员客户。 */
  @SerializedName("oper_resign_customer")
  private Boolean operResignCustomer;

  /** 分配离职成员客户群。 */
  @SerializedName("oper_resign_group")
  private Boolean operResignGroup;

  /** 向客户发送消息。 */
  @SerializedName("send_customer_msg")
  private Boolean sendCustomerMsg;

  /** 配置欢迎语。 */
  @SerializedName("edit_welcome_msg")
  private Boolean editWelcomeMsg;

  /** 查看成员联系客户统计。 */
  @SerializedName("view_behavior_data")
  private Boolean viewBehaviorData;

  /** 查看群聊统计。 */
  @SerializedName("view_room_data")
  private Boolean viewRoomData;

  /** 向客户群发送消息。 */
  @SerializedName("send_group_msg")
  private Boolean sendGroupMsg;

  /** 客户群去重。 */
  @SerializedName("room_deduplication")
  private Boolean roomDeduplication;

  /** 配置快捷回复。 */
  @SerializedName("rapid_reply")
  private Boolean rapidReply;

  /** 转接在职成员客户。 */
  @SerializedName("onjob_customer_transfer")
  private Boolean onjobCustomerTransfer;

  /** 编辑防骚扰规则。 */
  @SerializedName("edit_anti_spam_rule")
  private Boolean editAntiSpamRule;

  /** 导出客户列表。 */
  @SerializedName("export_customer_list")
  private Boolean exportCustomerList;

  /** 导出成员客户统计。 */
  @SerializedName("export_customer_data")
  private Boolean exportCustomerData;

  /** 导出客户群列表。 */
  @SerializedName("export_customer_group_list")
  private Boolean exportCustomerGroupList;

  /** 配置企业客户标签。 */
  @SerializedName("manage_customer_tag")
  private Boolean manageCustomerTag;
}
