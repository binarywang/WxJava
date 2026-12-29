package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 智能表格工作表 Webhook 添加/更新记录响应（/cgi-bin/wedoc/smartsheet/webhook）.
 * 官方文档: https://developer.work.weixin.qq.com/document/path/101240, https://developer.work.weixin.qq.com/document/path/101241
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetWebhookResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 添加成功的记录详情列表.
   */
  @SerializedName("add_records")
  private List<CommonRecord> addRecords;

  /**
   * 更新成功的记录详情列表.
   */
  @SerializedName("update_records")
  private List<CommonRecord> updateRecords;

  public static WxCpDocSmartSheetWebhookResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocSmartSheetWebhookResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 添加成功的通用记录结构.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CommonRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 记录 ID.
     */
    @SerializedName("record_id")
    private String recordId;

    /**
     * 记录的具体内容，key 为字段标题或字段 ID，value 为单元格返回 JSON 结构.
     */
    @SerializedName("values")
    private Map<String, JsonElement> values;
  }
}
