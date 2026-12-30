package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 上下游异步任务结果响应（/cgi-bin/corpgroup/getresult）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/95823">获取异步任务结果</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "result")
@EqualsAndHashCode(callSuper = true)
public class WxCpChainTaskResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 任务状态：1-任务开始，2-任务进行中，3-任务已完成.
   */
  @SerializedName("status")
  private Integer status;

  /**
   * 详细的处理结果（当任务完成后此字段有效）.
   */
  @SerializedName("result")
  private TaskResult result;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpChainTaskResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChainTaskResult.class);
  }

  /**
   * 异步导入处理结果详情.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "failList")
  @EqualsAndHashCode
  public static class TaskResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 上下游 id.
     */
    @SerializedName("chain_id")
    private String chainId;

    /**
     * 导入状态：1-全部企业导入成功，2-部分企业导入成功，3-全部企业导入失败.
     */
    @SerializedName("import_status")
    private Integer importStatus;

    /**
     * 导入失败结果列表.
     */
    @SerializedName("fail_list")
    private List<FailCorpItem> failList;
  }

  /**
   * 导入失败企业详情.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "contactInfoList")
  @EqualsAndHashCode
  public static class FailCorpItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 企业名称.
     */
    @SerializedName("corp_name")
    private String corpName;

    /**
     * 自定义企业 id.
     */
    @SerializedName("custom_id")
    private String customId;

    /**
     * 错误码.
     */
    @SerializedName("errcode")
    private Integer errCode;

    /**
     * 错误码描述.
     */
    @SerializedName("errmsg")
    private String errMsg;

    /**
     * 导入失败的联系人结果列表.
     */
    @SerializedName("contact_info_list")
    private List<FailContactItem> contactInfoList;
  }

  /**
   * 导入失败联系人详情.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = {"mobile", "userMobile"})
  @EqualsAndHashCode
  public static class FailContactItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 联系人手机号（官方返回示例字段名）.
     */
    @SerializedName("mobile")
    private String mobile;

    /**
     * 联系人手机号（官方字段表说明字段名）.
     */
    @SerializedName("user_mobile")
    private String userMobile;

    /**
     * 错误码.
     */
    @SerializedName("errcode")
    private Integer errCode;

    /**
     * 错误码描述.
     */
    @SerializedName("errmsg")
    private String errMsg;
  }
}
