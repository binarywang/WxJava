package com.binarywang.wxjava.store.bean.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 属性
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AttrInfo implements Serializable {

  private static final long serialVersionUID = -790859309885311785L;

  /** 销售属性key（自定义），字符类型，最长不超过40 */
  @JsonProperty("attr_key")
  private String key;

  /** 销售属性value（自定义），字符类型，最长不超过40，相同key下不能超过100个不同value */
  @JsonProperty("attr_value")
  private String value;

  /** 属性 ID。非 0 时按属性库 ID 写入 */
  @JsonProperty("attr_id")
  private Long attrId;

  /** 属性值 ID 数组 */
  @JsonProperty("attr_value_id_list")
  private List<Long> attrValueIdList;

  /** 组合输入明细 */
  @JsonProperty("value_detail_list")
  private List<AttrValueDetail> valueDetailList;

  /** 仅出参，0-默认，1-组合输入带占比 */
  @JsonProperty("input_form")
  private Integer inputForm;

  /**
   * 构造基础键值对属性（保留原 2 参构造器兼容）.
   */
  public AttrInfo(String key, String value) {
    this(key, value, null, null, null, null);
  }

  /**
   * 属性组合输入明细.
   */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class AttrValueDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 预设值 ID，为 0 表示自定义成分 */
    @JsonProperty("attr_value_id")
    private Long attrValueId;

    /** 属性值名称 */
    @JsonProperty("attr_value_name")
    private String attrValueName;

    /** 占比文本，如 "60"、"60.5" */
    @JsonProperty("percent")
    private String percent;
  }
}
