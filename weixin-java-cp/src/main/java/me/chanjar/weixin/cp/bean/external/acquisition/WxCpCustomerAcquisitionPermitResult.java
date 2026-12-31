package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 获取客户可建联成员响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101146">获取客户可建联成员</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "userList")
public class WxCpCustomerAcquisitionPermitResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("user_list")
  private List<String> userList;

  @SerializedName("department_list")
  private List<Long> departmentList;

  @SerializedName("tag_list")
  private List<Long> tagList;

  public static WxCpCustomerAcquisitionPermitResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCustomerAcquisitionPermitResult.class);
  }
}
