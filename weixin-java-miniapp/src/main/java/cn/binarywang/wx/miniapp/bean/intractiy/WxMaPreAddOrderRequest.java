package cn.binarywang.wx.miniapp.bean.intractiy;

import java.io.Serializable;
import lombok.ToString;

@ToString(callSuper = true)
public class WxMaPreAddOrderRequest extends BasicWxMaOrder implements Serializable {
  private static final long serialVersionUID = 1L;
  private Cargo cargo;

  public Cargo getCargo() {
    return cargo;
  }

  public void setCargo(Cargo cargo) {
    this.cargo = cargo;
  }

  public static class Cargo extends BasicWxMaOrder.Cargo implements Serializable {
    private static final long serialVersionUID = 1L;
  }
}
