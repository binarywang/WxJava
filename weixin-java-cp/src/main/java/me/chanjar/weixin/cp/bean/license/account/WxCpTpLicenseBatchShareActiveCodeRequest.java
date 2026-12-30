package me.chanjar.weixin.cp.bean.license.account;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 分配激活码给下游/下级企业请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96059">分配激活码给下游/下级企业</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "shareList")
@Accessors(chain = true)
public class WxCpTpLicenseBatchShareActiveCodeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 上游/上级企业corpid.
   */
  @SerializedName("from_corpid")
  private String fromCorpId;

  /**
   * 下游/下级企业corpid.
   */
  @SerializedName("to_corpid")
  private String toCorpId;

  /**
   * 分配的接口许可列表，每次不超过1000个.
   */
  @SerializedName("share_list")
  private List<ShareItem> shareList;

  /**
   * 分配的场景，0：上下游（默认），1：企业互联.
   */
  @SerializedName("corp_link_type")
  private Integer corpLinkType;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 分配的激活码项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "activeCode")
  @Accessors(chain = true)
  public static class ShareItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 分配的激活码.
     */
    @SerializedName("active_code")
    private String activeCode;
  }
}
