# 小程序物流助手查轨迹

[场景索引](../business.md) · [依赖与配置](../configuration.md#miniapp) · `WxMaService`

适用于已经使用物流助手创建运单的订单。先验证买家归属，从服务端运单记录读取参数。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressGetOrderRequest;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappLogistics {
  static WxMaExpressPath track(WxMaService ma, String orderId, String openid,
      String deliveryId, String waybillId) throws WxErrorException {
    WxMaExpressGetOrderRequest request = WxMaExpressGetOrderRequest.builder()
        .orderId(orderId).openid(openid).deliveryId(deliveryId).waybillId(waybillId).build();
    return ma.getExpressService().getPath(request);
  }
}
```

deliveryId 标识快递公司，waybillId 标识运单。拆包订单按包裹查询，展示前过滤不需要的联系信息。

## 验收

模拟一个订单两个包裹，确认参数不串用。无轨迹时保留原发货状态，非订单所有者无法查询。
