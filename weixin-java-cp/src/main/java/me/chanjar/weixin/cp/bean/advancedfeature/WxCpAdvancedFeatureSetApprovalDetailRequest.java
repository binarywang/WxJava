package me.chanjar.weixin.cp.bean.advancedfeature;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 高级功能设置审批单审批信息请求（/cgi-bin/advanced_feature/set_approval_detail）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99880">设置审批单审批信息</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpAdvancedFeatureSetApprovalDetailRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  public static final int APPROVAL_STATUS_APPROVING = 1;
  public static final int APPROVAL_STATUS_REJECTED = 2;
  public static final int APPROVAL_STATUS_APPROVED = 3;
  public static final int APPROVAL_STATUS_REVOKED = 101;

  public static final int NODE_STATUS_APPROVING = 1;
  public static final int NODE_STATUS_REJECTED = 2;
  public static final int NODE_STATUS_APPROVED = 3;
  public static final int NODE_STATUS_REVOKED = 101;
  public static final int NODE_STATUS_NOT_REACHED = 102;

  public static final int NODE_REL_COUNTERSIGN = 1;
  public static final int NODE_REL_OR_SIGN = 2;
  public static final int NODE_REL_SEQUENTIAL = 3;

  /**
   * 申请 ID，必填.
   */
  @SerializedName("apply_id")
  private String applyId;

  /**
   * 审批 ID（与申请 ID 一一对应，不可改变），必填.
   */
  @SerializedName("approval_id")
  private String approvalId;

  /**
   * 审批单状态：1 审批中；2 已驳回；3 已同意；101 已撤销，必填.
   */
  @SerializedName("approval_status")
  private Integer approvalStatus;

  /**
   * 审批单跳转链接（须以 http:// 或 https:// 开头），必填.
   */
  @SerializedName("approval_url")
  private String approvalUrl;

  /**
   * 审批单流程节点信息，必填.
   */
  @SerializedName("process_list")
  private ProcessList processList;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 审批流程列表.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ProcessList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 审批单审批节点列表（变更时需全量传入），必填.
     */
    @SerializedName("node_list")
    private List<ApprovalNode> nodeList;
  }

  /**
   * 审批节点详情.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ApprovalNode implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当前审批节点待处理人列表，最多 100 个，与已处理人列表不可同时为空.
     */
    @SerializedName("current_approvers")
    private List<String> currentApprovers;

    /**
     * 当前审批节点已处理人列表，最多 100 个，与待处理人列表不可同时为空.
     */
    @SerializedName("completed_approvers")
    private List<String> completedApprovers;

    /**
     * 审批节点状态：1 审批中；2 已驳回；3 已同意；101 已撤销；102 未到流程，必填.
     */
    @SerializedName("node_apv_status")
    private Integer nodeApvStatus;

    /**
     * 审批节点多人审批方式：1 会签；2 或签；3 依次审批，必填.
     */
    @SerializedName("node_apv_rel")
    private Integer nodeApvRel;

    /**
     * 审批节点更新时间，选填.
     */
    @SerializedName("apv_update_time")
    private Long apvUpdateTime;
  }
}
