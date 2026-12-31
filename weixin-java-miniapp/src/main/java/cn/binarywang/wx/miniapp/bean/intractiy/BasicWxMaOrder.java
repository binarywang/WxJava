package cn.binarywang.wx.miniapp.bean.intractiy;

import java.io.Serializable;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ToString(exclude = {"userName", "userPhone", "userLng", "userLat", "userAddress"})
class BasicWxMaOrder implements Serializable {
  private static final long serialVersionUID = 1L;
  private String wxStoreId;
  private String userName;
  private String userPhone;
  private double userLng;
  private double userLat;
  private String userAddress;

  /** 如果不用沙盒测试环境，传NULL（不是0），用沙盒传1 */
  private Integer useSandbox;

  public String getWxStoreId() {
    return wxStoreId;
  }

  public void setWxStoreId(String wxStoreId) {
    this.wxStoreId = wxStoreId;
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public String getUserPhone() {
    return userPhone;
  }

  public void setUserPhone(String userPhone) {
    this.userPhone = userPhone;
  }

  public double getUserLng() {
    return userLng;
  }

  public void setUserLng(double userLng) {
    this.userLng = userLng;
  }

  public double getUserLat() {
    return userLat;
  }

  public void setUserLat(double userLat) {
    this.userLat = userLat;
  }

  public String getUserAddress() {
    return userAddress;
  }

  public void setUserAddress(String userAddress) {
    this.userAddress = userAddress;
  }

  public Integer getUseSandbox() {
    return useSandbox;
  }

  public void setUseSandbox(Integer useSandbox) {
    if (useSandbox != null && useSandbox != 1) {
      log.warn(
          "目前(2024.11)useSandbox只有2个合法值：" + " 1:使用沙盒环境； null：不使用沙盒环境。建议查询微信文档确认下值「{}」是否合法。",
          useSandbox);
    }
    this.useSandbox = useSandbox;
  }

  static class Cargo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String cargoName;
    private int cargoWeight;
    private int cargoType;
    private int cargoNum;
    private int cargoPrice;

    public String getCargoName() {
      return cargoName;
    }

    public void setCargoName(String cargoName) {
      this.cargoName = cargoName;
    }

    public int getCargoWeight() {
      return cargoWeight;
    }

    public void setCargoWeight(int cargoWeight) {
      this.cargoWeight = cargoWeight;
    }

    public int getCargoType() {
      return cargoType;
    }

    public void setCargoType(int cargoType) {
      this.cargoType = cargoType;
    }

    public int getCargoNum() {
      return cargoNum;
    }

    public void setCargoNum(int cargoNum) {
      this.cargoNum = cargoNum;
    }

    public int getCargoPrice() {
      return cargoPrice;
    }

    public void setCargoPrice(int cargoPrice) {
      this.cargoPrice = cargoPrice;
    }
  }
}
