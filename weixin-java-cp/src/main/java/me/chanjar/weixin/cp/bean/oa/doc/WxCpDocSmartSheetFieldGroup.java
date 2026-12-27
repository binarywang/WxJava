package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 智能表格字段编组。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetFieldGroup implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("field_group_id")
  private String fieldGroupId;

  @SerializedName("name")
  private String name;

  @SerializedName("children")
  private List<Child> children;

  /** 编组内的字段引用，同一字段只能属于一个编组。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Child implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("field_id")
    private String fieldId;
  }
}
