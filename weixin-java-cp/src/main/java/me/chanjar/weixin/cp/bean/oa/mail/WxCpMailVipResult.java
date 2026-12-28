package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 邮箱高级功能批处理结果，接口成功时仍应检查逐个成员的处理结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailVipResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 成功的成员，分配时含先前已分配的成员。 */
  @SerializedName("succ_userid_list")
  private List<String> succUserIdList;

  /** 失败的成员。 */
  @SerializedName("fail_userid_list")
  private List<String> failUserIdList;
}
