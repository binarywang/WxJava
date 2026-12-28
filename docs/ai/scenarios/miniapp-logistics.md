# 小程序物流助手查轨迹

[场景索引](../business.md) · [依赖与配置](../configuration.md#miniapp) · `WxMaService`

适用于已用物流助手创建运单并绑定买家 OpenID 的订单。先按当前小程序 AppID、业务会话、本地订单号和包裹编号查验归属。查不到或记录缺少必要字段时停止查询。以下方法只接收查到的服务端记录，`orderId` 使用创建运单时传给物流助手的订单号。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressGetOrderRequest;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.ArrayList;
import java.util.List;

class MiniappLogistics {
  static class Event {
    public final long time;
    public final int type;

    Event(long time, int type) {
      this.time = time;
      this.type = type;
    }
  }

  static List<Event> track(WxMaService ma, String orderId, String openid,
      String deliveryId, String waybillId) throws WxErrorException {
    WxMaExpressGetOrderRequest request = WxMaExpressGetOrderRequest.builder()
        .orderId(orderId).openid(openid).deliveryId(deliveryId).waybillId(waybillId).build();
    WxMaExpressPath path = ma.getExpressService().getPath(request);
    if (path == null || !openid.equals(path.getOpenid()) || !deliveryId.equals(path.getDeliveryId())
        || !waybillId.equals(path.getWaybillId())) {
      throw new IllegalStateException("运单信息不匹配");
    }
    List<Event> events = new ArrayList<>();
    if (path.getPathItemList() != null) {
      for (WxMaExpressPath.PathItem item : path.getPathItemList()) {
        if (item == null || item.getActionTime() == null || item.getActionType() == null) {
          throw new IllegalStateException("轨迹节点不完整");
        }
        events.add(new Event(item.getActionTime(), item.getActionType()));
      }
    }
    return events;
  }
}
```

`deliveryId` 标识快递公司，`waybillId` 标识运单。拆包订单按包裹查询。轨迹详情 `action_msg` 可能包含联系方式，示例只展示时间和类型。空节点列表表示暂无轨迹，保留原发货状态。运单不匹配或 SDK 抛出异常时停止展示。

按[请求对象说明](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/bean/express/request/WxMaExpressGetOrderRequest.java)，`add_source=2` 时可以不传 OpenID。这类运单需要单独核对本地买家授权和运单归属，不能直接套用示例中的 OpenID 比较。

## 验收

用[物流助手离线评测](../evaluation.md#小程序物流助手查轨迹)检查同一订单的两个包裹、非买家查询、空轨迹、返回信息不符和超时。联调时逐包核对实际轨迹和页面展示。
