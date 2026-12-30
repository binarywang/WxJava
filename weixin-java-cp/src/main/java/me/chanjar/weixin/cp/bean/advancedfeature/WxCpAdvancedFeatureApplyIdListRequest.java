package me.chanjar.weixin.cp.bean.advancedfeature;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 批量获取高级功能申请单 ID 请求（/cgi-bin/advanced_feature/get_apply_id_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99883">批量获取申请单ID</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpAdvancedFeatureApplyIdListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 申请的高级账号类型：1 邮件，2 文档，3 微盘，4 会议，必填.
   */
  @SerializedName("business_type")
  private Integer businessType;

  /**
   * 申请的成员 userid，必填.
   */
  @SerializedName("userid")
  private String userid;

  /**
   * 分页查询的数据上限，默认 100，最大 200，选填.
   */
  @SerializedName("limit")
  private Integer limit;

  /**
   * 分页查询游标，选填.
   */
  @SerializedName("cursor")
  private String cursor;

  /**
   * 申请单类型过滤：0 所有（默认），1 仅 API 单，2 非 API 申请单，选填.
   */
  @SerializedName("req_type")
  private Integer reqType;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
