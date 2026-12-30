package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 审批信息
 * <p>
 * 审批申请状态变化回调通知
 * https://developer.work.weixin.qq.com/document/path/91815
 * <p>
 * 自建应用审批状态变化通知回调
 * https://developer.work.weixin.qq.com/document/path/90269
 *
 * @author Gyv12345
 */
@WxXmlAlias("ApprovalInfo")
@Data
public class WxCpXmlApprovalInfo implements Serializable {
  private static final long serialVersionUID = 8136329462880646091L;


  // 自建应用审批状态变化通知回调
  /**
   * 审批单编号，由开发者在发起申请时自定义
   */
  @WxXmlAlias("ThirdNo")
  @WxXmlCData
  private String thirdNo;

  /**
   * 审批模板名称
   */
  @WxXmlAlias("OpenSpName")
  @WxXmlCData
  private String openSpName;

  /**
   * 审批模板id
   */
  @WxXmlAlias("OpenTemplateId")
  @WxXmlCData
  private String openTemplateId;

  /**
   * 申请单当前审批状态：1-审批中；2-已通过；3-已驳回；4-已撤销
   */
  @WxXmlAlias("OpenSpStatus")
  private Integer openSpStatus;

  /**
   * 提交者姓名
   */
  @WxXmlAlias("ApplyUserName")
  @WxXmlCData
  private String applyUserName;

  /**
   * 提交者userid
   */
  @WxXmlAlias("ApplyUserId")
  @WxXmlCData
  private String applyUserId;

  /**
   * 提交者所在部门
   */
  @WxXmlAlias("ApplyUserParty")
  @WxXmlCData
  private String applyUserParty;

  /**
   * 提交者头像
   */
  @WxXmlAlias("ApplyUserImage")
  @WxXmlCData
  private String applyUserImage;

  /**
   * 当前审批节点：0-第一个审批节点；1-第二个审批节点…以此类推
   */
  @WxXmlAlias("ApproverStep")
  private Integer approverStep;

  /**
   * 审批流程信息
   */
  @WxXmlAlias("ApprovalNodes")
  private List<ApprovalNode> approvalNodes;

  /**
   * 抄送信息，可能有多个抄送人
   */
  @WxXmlAlias("NotifyNodes")
  private List<NotifyNode> notifyNodes;

  /**
   * 抄送人信息
   */
  @WxXmlAlias("NotifyNode")
  @Data
  public static class NotifyNode implements Serializable {
    private static final long serialVersionUID = -979255011922209018L;

    /**
     * 抄送人姓名
     */
    @WxXmlAlias("ItemName")
    @WxXmlCData
    private String itemName;

    /**
     * 抄送人userid
     */
    @WxXmlAlias("ItemUserId")
    @WxXmlCData
    private String itemUserId;

    /**
     * 抄送人所在部门
     */
    @WxXmlAlias("ItemParty")
    @WxXmlCData
    private String itemParty;

    /**
     * 抄送人头像
     */
    @WxXmlAlias("ItemImage")
    @WxXmlCData
    private String itemImage;

  }

  /**
   * 审批流程信息，可以有多个审批节点
   */
  @WxXmlAlias("ApprovalNode")
  @Data
  public static class ApprovalNode implements Serializable {
    private static final long serialVersionUID = -979255011922209018L;

    /**
     * 节点审批操作状态：1-审批中；2-已同意；3-已驳回；4-已转审
     */
    @WxXmlAlias("NodeStatus")
    private Integer nodeStatus;

    /**
     * 审批节点属性：1-或签；2-会签
     */
    @WxXmlAlias("NodeAttr")
    private Integer nodeAttr;

    /**
     * 审批节点类型：1-固定成员；2-标签；3-上级
     */
    @WxXmlAlias("NodeType")
    private Integer nodeType;

    /**
     * 审批节点信息，当节点为标签或上级时，一个节点可能有多个分支
     */
    @WxXmlAlias("Items")
    private List<Item> items;

  }

  /**
   * 审批节点分支，当节点为标签或上级时，一个节点可能有多个分支
   */
  @WxXmlAlias("Item")
  @Data
  public static class Item implements Serializable {
    private static final long serialVersionUID = -979255011922209018L;

    /**
     * 分支审批人姓名
     */
    @WxXmlAlias("ItemName")
    @WxXmlCData
    private String itemName;

    /**
     * 分支审批人userid
     */
    @WxXmlAlias("ItemUserId")
    @WxXmlCData
    private String itemUserId;

    /**
     * 分支审批人所在部门
     */
    @WxXmlAlias("ItemParty")
    @WxXmlCData
    private String itemParty;

    /**
     * 分支审批人头像
     */
    @WxXmlAlias("ItemImage")
    @WxXmlCData
    private String itemImage;

    /**
     * 分支审批人审批意见
     */
    @WxXmlAlias("ItemSpeech")
    @WxXmlCData
    private String itemSpeech;

    /**
     * 分支审批审批操作状态：1-审批中；2-已同意；3-已驳回；4-已转审
     */
    @WxXmlAlias("ItemStatus")
    private Integer itemStatus;

    /**
     * 分支审批人操作时间
     */
    @WxXmlAlias("ItemOpTime")
    private Long itemOpTime;

  }


  // 审批申请状态变化回调通知
  /**
   * 审批编号（字符串类型，推荐使用此字段代替原有的 SpNo）.
   */
  @WxXmlAlias("SpNoStr")
  @WxXmlCData
  private String spNoStr;

  /**
   * 审批编号
   */
  @WxXmlAlias("SpNo")
  private String spNo;

  /**
   * 审批申请类型名称（审批模板名称）
   */
  @WxXmlAlias("SpName")
  @WxXmlCData
  private String spName;

  /**
   * 申请单状态：1-审批中；2-已通过；3-已驳回；4-已撤销；6-通过后撤销；7-已删除；10-已支付
   */
  @WxXmlAlias("SpStatus")
  private Integer spStatus;

  /**
   * 审批模板id。
   */
  @WxXmlAlias("TemplateId")
  @WxXmlCData
  private String templateId;

  /**
   * 审批申请提交时间,Unix时间戳
   */
  @WxXmlAlias("ApplyTime")
  private Long applyTime;

  /**
   * 申请人信息
   */
  @WxXmlAlias("Applyer")
  private Applier applier;

  /**
   * 审批流程信息，可能有多个审批节点。
   */
  @WxXmlImplicit(itemFieldName = "SpRecord")
  private List<SpRecord> spRecords;

  /**
   * 抄送信息，可能有多个抄送节点
   * 这回查字典，notifier通知人，Notifyer这不知道是什么
   */
  @WxXmlImplicit(itemFieldName = "Notifyer")
  private List<Notifier> notifier;

  /**
   * 审批申请备注信息，可能有多个备注节点
   */
  @WxXmlImplicit(itemFieldName = "Comments")
  private List<Comment> comments;

  /**
   * 审批申请单变化类型
   */
  @WxXmlAlias("StatuChangeEvent")
  private Integer statusChangeEvent;

  /**
   * 新版审批流程列表（支持多审批节点/子节点/办理人节点）.
   */
  @WxXmlAlias("ProcessList")
  private ProcessList processList;

  /**
   * 申请人信息
   */
  @WxXmlAlias("Applyer")
  @Data
  public static class Applier implements Serializable {
    private static final long serialVersionUID = -979255011922209018L;

    /**
     * 申请人userid
     */
    @WxXmlAlias("UserId")
    private String userId;

    /**
     * 申请人所在部门pid
     */
    @WxXmlAlias("Party")
    private String party;
  }

  /**
   * 审批流程信息
   */
  @WxXmlAlias("SpRecord")
  @Data
  public static class SpRecord implements Serializable {
    private static final long serialVersionUID = 1247535623941881764L;

    /**
     * 审批节点状态：1-审批中；2-已同意；3-已驳回；4-已转审
     */
    @WxXmlAlias("SpStatus")
    private String spStatus;

    /**
     * 节点审批方式：1-或签；2-会签
     */
    @WxXmlAlias("ApproverAttr")
    private String approverAttr;

    /**
     * 审批节点详情。当节点为标签或上级时，一个节点可能有多个分支
     */
    @WxXmlImplicit(itemFieldName = "Details")
    private List<Detail> details;

  }

  /**
   * 审批节点详情
   */
  @WxXmlAlias("Details")
  @Data
  public static class Detail implements Serializable {
    private static final long serialVersionUID = -8446107461495047603L;

    /**
     * 分支审批人
     */
    @WxXmlAlias("Approver")
    private Approver approver;

    /**
     * 审批意见字段
     */
    @WxXmlAlias("Speech")
    private String speech;

    /**
     * 分支审批人审批状态：1-审批中；2-已同意；3-已驳回；4-已转审
     */
    @WxXmlAlias("SpStatus")
    private String spStatus;

    /**
     * 节点分支审批人审批操作时间，0为尚未操作
     */
    @WxXmlAlias("SpTime")
    private Long spTime;

    /**
     * 节点分支审批人审批意见附件，赋值为media_id具体使用请参考：文档-获取临时素材
     */
    @WxXmlImplicit(itemFieldName = "Attach")
    private List<String> attach;
  }

  /**
   * 分支审批人
   */
  @Data
  @WxXmlAlias("Approver")
  public static class Approver implements Serializable {
    private static final long serialVersionUID = 7360442444186683191L;

    /**
     * 分支审批人userid
     */
    @WxXmlAlias("UserId")
    private String userId;
  }

  /**
   * 抄送信息
   */
  @Data
  @WxXmlAlias("Notifyer")
  public static class Notifier implements Serializable {
    private static final long serialVersionUID = -4524071522890013920L;

    /**
     * 节点抄送人userid
     */
    @WxXmlAlias("UserId")
    private String userId;
  }

  /**
   * 审批申请备注信息
   */
  @Data
  @WxXmlAlias("Comments")
  public static class Comment implements Serializable {
    private static final long serialVersionUID = 6912156206252719485L;

    /**
     * 备注人信息
     */
    @WxXmlAlias("CommentUserInfo")
    private CommentUserInfo commentUserInfo;

    /**
     * 备注提交时间
     */
    @WxXmlAlias("CommentTime")
    private String commentTime;

    /**
     * 备注文本内容
     */
    @WxXmlAlias("CommentContent")
    private String commentContent;

    /**
     * 备注id
     */
    @WxXmlAlias("CommentId")
    private String commentId;

    /**
     * 备注意见附件，值是附件media_id
     */
    @WxXmlImplicit(itemFieldName = "Attach")
    private List<String> attach;
  }

  @Data
  @WxXmlAlias("CommentUserInfo")
  public static class CommentUserInfo implements Serializable {
    private static final long serialVersionUID = 5031739716823000947L;

    /**
     * 备注人userid
     */
    @WxXmlAlias("UserId")
    private String userId;
  }

  /**
   * 审批流程列表.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @WxXmlAlias("ProcessList")
  public static class ProcessList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 流程节点列表.
     */
    @WxXmlImplicit(itemFieldName = "NodeList")
    private List<ProcessNode> nodeList;
  }

  /**
   * 审批流程节点.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @WxXmlAlias("NodeList")
  public static class ProcessNode implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 节点类型：1-审批人 2-抄送人 3-办理人.
     */
    @WxXmlAlias("NodeType")
    private Integer nodeType;

    /**
     * 节点状态：1-审批中；2-同意；3-驳回；4-转审；11-退回给指定审批人；12-加签；13-同意并加签；14-办理；15-转交.
     */
    @WxXmlAlias("SpStatus")
    private Integer spStatus;

    /**
     * 多人办理方式：1-会签；2-或签；3-依次审批.
     */
    @WxXmlAlias("ApvRel")
    private Integer apvRel;

    /**
     * 子节点列表.
     */
    @WxXmlImplicit(itemFieldName = "SubNodeList")
    private List<ProcessSubNode> subNodeList;
  }

  /**
   * 审批流程子节点.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @WxXmlAlias("SubNodeList")
  public static class ProcessSubNode implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 处理人信息.
     */
    @WxXmlAlias("UserInfo")
    private ProcessUserInfo userInfo;

    /**
     * 审批/办理意见.
     */
    @WxXmlAlias("Speech")
    @WxXmlCData
    private String speech;

    /**
     * 子节点状态：1-审批中；2-同意；3-驳回；4-转审；11-退回给指定审批人；12-加签；13-同意并加签；14-办理；15-转交.
     */
    @WxXmlAlias("SpYj")
    private Integer spYj;

    /**
     * 操作时间（Unix 时间戳，单位秒）.
     */
    @WxXmlAlias("Sptime")
    private Long sptime;

    /**
     * 备注意见附件 media_id 列表.
     */
    @WxXmlImplicit(itemFieldName = "MediaIds")
    private List<String> mediaIds;
  }

  /**
   * 流程子节点处理人信息.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @WxXmlAlias("UserInfo")
  public static class ProcessUserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 处理人 userid.
     */
    @WxXmlAlias("UserId")
    @WxXmlCData
    private String userId;
  }

}
