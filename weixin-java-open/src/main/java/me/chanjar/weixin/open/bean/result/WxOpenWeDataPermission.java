package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** We 分析权限集。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenWeDataPermission implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 权限集ID，必填。 */
  @SerializedName("perm_id")
  private String permId;

  /** 名称。 */
  @SerializedName("name")
  private String name;

  /** 描述。 */
  @SerializedName("desc")
  private String desc;
}
