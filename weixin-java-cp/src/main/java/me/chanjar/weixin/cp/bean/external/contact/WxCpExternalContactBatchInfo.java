package me.chanjar.weixin.cp.bean.external.contact;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 批量获取客户详情
 * 参考文档：https://developer.work.weixin.qq.com/document/path/92994
 * </pre>
 *
 * @author <a href="https://github.com/alucardxh">alucardxh</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"externalContactList", "failInfo"})
public class WxCpExternalContactBatchInfo extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = -5166048319463473186L;

  @SerializedName("external_contact_list")
  private List<ExternalContactInfo> externalContactList;

  @SerializedName("next_cursor")
  private String nextCursor;

  /**
   * 失败信息（部分 userid 无有效互通许可时返回）.
   */
  @SerializedName("fail_info")
  private FailInfo failInfo;

  /**
   * The type External contact info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"externalContact", "followInfo"})
  public static class ExternalContactInfo implements Serializable {
    private static final long serialVersionUID = 4723983768235723206L;

    @SerializedName("external_contact")
    private ExternalContact externalContact;

    @SerializedName("follow_info")
    private FollowedUser followInfo;
  }

  /**
   * 无有效互通许可的失败信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "unlicensedUserIdList")
  public static class FailInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 无有效互通许可的 userid 列表.
     */
    @SerializedName("unlicensed_userid_list")
    private List<String> unlicensedUserIdList;
  }


  /**
   * From json wx cp external contact batch info.
   *
   * @param json the json
   * @return the wx cp external contact batch info
   */
  public static WxCpExternalContactBatchInfo fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpExternalContactBatchInfo.class);
  }

}
