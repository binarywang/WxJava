package me.chanjar.weixin.open.bean.result;

import java.util.List;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.bean.ma.WxOpenMaMember;

/**
 * 微信开放平台小程序体验者列表返回.
 *
 * @author yqx
 * created on  2018/9/12
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString(exclude = {"membersList"})
public class WxOpenMaTesterListResult extends WxOpenResult {
  private static final long serialVersionUID = -613936397557067111L;

  @SerializedName("members")
  List<WxOpenMaMember> membersList;

}
