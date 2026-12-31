package me.chanjar.weixin.cp.bean.license.account;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseTransfer;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 基础结果返回信息
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97192">账号继承</a>
 *
 * @author Totoro  created on  2022/6/27 15:49
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "transferResult")
public class WxCpTpLicenseBatchTransferResp extends WxCpBaseResp {
  private static final long serialVersionUID = 5443977430756597486L;

  @SerializedName("transfer_result")
  private List<WxCpTpLicenseTransfer> transferResult;

  /**
   * From json wx cp tp license batch transfer resp.
   *
   * @param json the json
   * @return the wx cp tp license batch transfer resp
   */
  public static WxCpTpLicenseBatchTransferResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseBatchTransferResp.class);
  }


}
