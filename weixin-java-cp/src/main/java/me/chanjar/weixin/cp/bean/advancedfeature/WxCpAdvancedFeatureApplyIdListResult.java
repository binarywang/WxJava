package me.chanjar.weixin.cp.bean.advancedfeature;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 批量获取高级功能申请单 ID 响应（/cgi-bin/advanced_feature/get_apply_id_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99883">批量获取申请单ID</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpAdvancedFeatureApplyIdListResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 分页请求的下一页游标.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  /**
   * 申请 ID 列表.
   */
  @SerializedName("apply_id_list")
  private List<String> applyIdList;

  /**
   * 是否还有下一页数据.
   */
  @SerializedName("has_more")
  private Boolean hasMore;

  public static WxCpAdvancedFeatureApplyIdListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpAdvancedFeatureApplyIdListResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
