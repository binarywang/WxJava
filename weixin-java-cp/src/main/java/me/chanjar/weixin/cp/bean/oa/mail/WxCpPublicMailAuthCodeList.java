package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 公共邮箱客户端专用密码元数据，不含密码原文。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpPublicMailAuthCodeList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("auth_code_list")
  private List<Entry> authCodeList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("auth_code_id")
    private Long authCodeId;

    /** 创建时间戳。 */
    @SerializedName("create_time")
    private Long createTime;

    /** 最后使用时间戳，未使用时为0。 */
    @SerializedName("last_use_time")
    private Long lastUseTime;

    @SerializedName("remark")
    private String remark;
  }
}
