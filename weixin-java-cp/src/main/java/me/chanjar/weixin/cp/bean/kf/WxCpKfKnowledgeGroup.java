package me.chanjar.weixin.cp.bean.kf;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信客服知识库分组。
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "name")
public class WxCpKfKnowledgeGroup implements Serializable {
  private static final long serialVersionUID = -170690715179803477L;

  @SerializedName("group_id")
  private String groupId;

  private String name;

  @SerializedName("is_default")
  private Integer isDefault;
}
