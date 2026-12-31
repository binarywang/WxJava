package com.github.binarywang.wxpay.bean.payscore;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 设备信息
 **/
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"startDeviceId", "endDeviceId"})
@NoArgsConstructor
@AllArgsConstructor
public class Device implements Serializable {

  private static final long serialVersionUID = -4510224826631515321L;


  /**
   * 服务开始的设备ID
   */
  @SerializedName("start_device_id")
  private String startDeviceId;

  /**
   * 服务结束的设备ID
   */
  @SerializedName("end_device_id")
  private String endDeviceId;

  /**
   * 物料编码
   */
  @SerializedName("materiel_no")
  private String materielNo;
}
