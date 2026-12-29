package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台获取微信云托管环境信息返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenCloudRunEnvsResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 环境列表.
   */
  @SerializedName("env_list")
  private List<EnvInfo> envList;

  @Data
  public static class EnvInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("env_id")
    private String envId;

    @SerializedName("source")
    private String source;

    @SerializedName("alias")
    private String alias;

    @SerializedName("create_time")
    private String createTime;

    @SerializedName("update_time")
    private String updateTime;

    @SerializedName("status")
    private String status;

    @SerializedName("databases")
    private List<DatabaseInfo> databases;

    @SerializedName("storages")
    private List<StorageInfo> storages;

    @SerializedName("functions")
    private List<FunctionInfo> functions;

    @SerializedName("package_id")
    private String packageId;

    @SerializedName("package_name")
    private String packageName;

    @SerializedName("log_services")
    private List<LogServiceInfo> logServices;

    @SerializedName("static_storages")
    private List<StaticStorageInfo> staticStorages;

    @SerializedName("is_auto_degrade")
    private Boolean isAutoDegrade;

    @SerializedName("env_channel")
    private String envChannel;

    @SerializedName("pay_mode")
    private String payMode;

    @SerializedName("is_default")
    private Boolean isDefault;

    @SerializedName("region")
    private String region;

    @SerializedName("tags")
    private List<TagInfo> tags;

    @SerializedName("custom_log_services")
    private List<CustomLogServiceInfo> customLogServices;
  }

  @Data
  public static class DatabaseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("instance_id")
    private String instanceId;

    @SerializedName("status")
    private String status;

    @SerializedName("region")
    private String region;
  }

  @Data
  public static class StorageInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("region")
    private String region;

    @SerializedName("bucket")
    private String bucket;

    @SerializedName("cdn_domain")
    private String cdnDomain;

    @SerializedName("app_id")
    private String appId;
  }

  @Data
  public static class FunctionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("namespace")
    private String namespace;

    @SerializedName("region")
    private String region;
  }

  @Data
  public static class LogServiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("logset_name")
    private String logsetName;

    @SerializedName("logset_id")
    private String logsetId;

    @SerializedName("topic_name")
    private String topicName;

    @SerializedName("topic_id")
    private String topicId;

    @SerializedName("region")
    private String region;
  }

  @Data
  public static class StaticStorageInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("static_domain")
    private String staticDomain;

    @SerializedName("default_dir_name")
    private String defaultDirName;

    @SerializedName("status")
    private String status;

    @SerializedName("region")
    private String region;

    @SerializedName("bucket")
    private String bucket;
  }

  @Data
  public static class TagInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("key")
    private String key;

    @SerializedName("value")
    private String value;
  }

  @Data
  public static class CustomLogServiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("cls_region")
    private String clsRegion;

    @SerializedName("cls_logset_id")
    private String clsLogsetId;

    @SerializedName("cls_topic_id")
    private String clsTopicId;

    @SerializedName("create_time")
    private String createTime;
  }
}
