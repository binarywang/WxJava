package me.chanjar.weixin.cp.bean.advancedfeature;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取高级功能申请单详细信息响应（/cgi-bin/advanced_feature/get_approval_info）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99885">获取申请单详细信息</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpAdvancedFeatureApprovalInfoResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 申请单详细信息.
   */
  @SerializedName("approval_info")
  private ApprovalInfo approvalInfo;

  public static WxCpAdvancedFeatureApprovalInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpAdvancedFeatureApprovalInfoResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 高级功能申请单详情.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ApprovalInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请人 userid.
     */
    @SerializedName("applicant")
    private String applicant;

    /**
     * 创建时间戳（秒）.
     */
    @SerializedName("create_time")
    private Long createTime;

    /**
     * 申请的高级账号类型：1 邮件，2 文档，3 微盘，4 会议.
     */
    @SerializedName("business_type")
    private Integer businessType;

    /**
     * 请求/申请 ID.
     */
    @SerializedName("apply_id")
    private String applyId;

    /**
     * 自建应用中的审批 ID.
     */
    @SerializedName("approval_id")
    private String approvalId;

    /**
     * 自建应用中的审批单跳转链接.
     */
    @SerializedName("approval_url")
    private String approvalUrl;

    /**
     * 审批单状态：0 历史记录无流程信息，1 审批人审批中，2 审批人驳回，3 审批人已同意，4 管理员驳回，5 管理员已分配.
     */
    @SerializedName("approval_status")
    private Integer approvalStatus;

    /**
     * 审批类型：0 默认申请，1 自定义审批，2 企业 openapi.
     */
    @SerializedName("approval_type")
    private Integer approvalType;

    /**
     * 申请原因.
     */
    @SerializedName("request_reason")
    private String requestReason;
  }
}
