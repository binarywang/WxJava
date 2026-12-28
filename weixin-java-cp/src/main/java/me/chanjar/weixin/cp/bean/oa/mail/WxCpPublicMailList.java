package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 本应用创建的公共邮箱，搜索结果仅含ID、邮箱地址和名称。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpPublicMailList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("list")
  private List<Mailbox> list;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Mailbox implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private Long id;

    @SerializedName("email")
    private String email;

    @SerializedName("name")
    private String name;

    @SerializedName("userid_list")
    private WxCpMailList<String> userIdList;

    @SerializedName("department_list")
    private WxCpMailList<Long> departmentList;

    @SerializedName("tag_list")
    private WxCpMailList<Long> tagList;

    @SerializedName("alias_list")
    private WxCpMailList<String> aliasList;
  }
}
