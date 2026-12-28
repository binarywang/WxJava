package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 居民联系网格信息，同级网格名称不得重复，网格结构最多10层。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 网格名称，最多30个字。 */
  @SerializedName("grid_name")
  private String gridName;

  /** 父网格ID。 */
  @SerializedName("grid_parent_id")
  private String gridParentId;

  /** 负责人userid列表，1至20人。 */
  @SerializedName("grid_admin")
  private List<String> gridAdmin;

  /** 成员userid列表，最多100人，更新时传空列表清空所有成员。 */
  @SerializedName("grid_member")
  private List<String> gridMember;
}
