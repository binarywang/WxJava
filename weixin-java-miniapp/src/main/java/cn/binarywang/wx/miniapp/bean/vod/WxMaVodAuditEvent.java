package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;

/**
 * 短剧媒资审核状态事件 audit_event 节点（secvod_audit_event）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/mini_drama/drama_review_status_event.html">审核状态事件</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaVodAuditEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 剧目 id. */
  @SerializedName("drama_id")
  @WxXmlAlias("drama_id")
  private Long dramaId;

  /** 剧目审核结果. */
  @SerializedName("audit_detail")
  @WxXmlAlias("audit_detail")
  private AuditDetail auditDetail;

  /** 剧目审核详情. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  @Accessors(chain = true)
  public static class AuditDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 审核状态：0-无效值，1-审核中，2-最终失败，3-审核通过，4-驳回重填. */
    @SerializedName("status")
    @WxXmlAlias("status")
    private Integer status;

    /** 审核类型：0-首次提审，1-再次提审，2-替换剧集提审，3-修改剧目基本信息审核. */
    @SerializedName("audit_type")
    @WxXmlAlias("audit_type")
    private Integer auditType;

    /** 提审时间戳. */
    @SerializedName("create_time")
    @WxXmlAlias("create_time")
    private Long createTime;

    /** 审核时间戳. */
    @SerializedName("audit_time")
    @WxXmlAlias("audit_time")
    private Long auditTime;
  }
}
