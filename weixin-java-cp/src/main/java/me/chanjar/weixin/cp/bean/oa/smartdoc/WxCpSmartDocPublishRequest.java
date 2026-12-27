package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 发布智能文档或修改可见范围。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocPublishRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("docid")
  private String docId;

  /** 1企业内，3企业内外，4指定成员。 */
  @SerializedName("publish_range")
  private Integer publishRange;

  /** 指定成员时必填。 */
  @SerializedName("auth_list")
  private List<Member> authList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1成员，2部门。 */
    @SerializedName("type")
    private Integer type;

    /** 成员ID。 */
    @SerializedName("userid")
    private String userId;

    /** 部门ID。 */
    @SerializedName("departmentid")
    private Long departmentId;
  }
}
