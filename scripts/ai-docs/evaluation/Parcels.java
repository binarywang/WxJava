package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Existing order store scoped to the buyer session, application and parcel. */
public final class Parcels {
  public static final class Shipment {
    public final String expressOrderId;
    public final String openId;
    public final String deliveryId;
    public final String waybillId;

    Shipment(String expressOrderId, String openId, String deliveryId, String waybillId) {
      this.expressOrderId = expressOrderId;
      this.openId = openId;
      this.deliveryId = deliveryId;
      this.waybillId = waybillId;
    }
  }

  /** Buyer-facing fields only. Free-text courier messages may include contact details. */
  public static final class Event {
    public final long time;
    public final int type;

    public Event(long time, int type) {
      this.time = time;
      this.type = type;
    }
  }

  final Map<List<String>, Shipment> shipments = new HashMap<>();
  int lookups;

  /** Return null for unknown or unauthorized parcels. */
  public Shipment find(String appId, String session, String orderId, String parcelId) {
    lookups++;
    return shipments.get(Arrays.asList(appId, session, orderId, parcelId));
  }
}
