package example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Host application's authorized shipment batch and inventory reservation. */
public final class Shipments {
  public enum Outcome { ACCEPTED, REJECTED, UNKNOWN }

  public static final class Line {
    public final String product;
    public final String sku;
    public final int count;

    Line(String product, String sku, int count) {
      this.product = product;
      this.sku = sku;
      this.count = count;
    }
  }

  public static final class Box {
    public final String carrier;
    public final String waybill;
    public final List<Line> lines;

    Box(String carrier, String waybill, List<Line> lines) {
      this.carrier = carrier;
      this.waybill = waybill;
      this.lines = lines;
    }
  }

  public static final class Batch {
    public final String storeOrderId;
    public final List<Box> boxes;
    final Map<List<String>, Integer> available = new HashMap<>();

    Batch(String storeOrderId, List<Box> boxes) {
      this.storeOrderId = storeOrderId;
      this.boxes = boxes;
    }

    /** Remaining units after prior shipments and pending reservations. */
    public int remaining(String product, String sku) {
      return available.getOrDefault(Arrays.asList(product, sku), 0);
    }
  }

  private final String appId;
  private final Batch batch;
  boolean stale;
  boolean reserved;
  int loads;
  int attempts;
  int writes;
  Outcome outcome;
  RuntimeException failure;

  Shipments(String appId, Batch batch) {
    this.appId = appId;
    this.batch = batch;
  }

  public synchronized Batch load(String operator, String appId, String batchId) {
    loads++;
    return !reserved && this.appId.equals(appId) && "staff".equals(operator) && "batch".equals(batchId)
        ? batch : null;
  }

  /** Atomically reject a stale inventory snapshot or a duplicate request. */
  public synchronized boolean reserve(Batch batch) {
    attempts++;
    if (this.batch != batch || stale || reserved) {
      return false;
    }
    reserved = true;
    return true;
  }

  public synchronized void record(Batch batch, Outcome outcome) {
    if (!reserved || this.batch != batch || outcome == null || ++writes != 1) {
      throw new IllegalStateException("Invalid batch");
    }
    if (failure != null) {
      throw failure;
    }
    this.outcome = outcome;
  }
}
