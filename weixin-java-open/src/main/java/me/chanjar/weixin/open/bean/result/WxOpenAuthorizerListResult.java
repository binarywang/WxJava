package me.chanjar.weixin.open.bean.result;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author robgao
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"list"})
public class WxOpenAuthorizerListResult implements Serializable {
  private static final long serialVersionUID = -3560198247510293841L;

  private int totalCount;
  private List<Map<String, String>> list;
}
