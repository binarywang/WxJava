package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 邮件群组搜索结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailGroupSearch extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("count")
  private Long count;

  @SerializedName("groups")
  private List<Group> groups;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Group implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("groupid")
    private String groupId;

    @SerializedName("groupname")
    private String groupName;
  }
}
