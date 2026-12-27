package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class ProductCouponMediaServiceTest {

  @Test
  public void submitImageTask() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"task_id\":\"task\"}");
    SubmitImageTaskRequest request = new SubmitImageTaskRequest()
      .setBrandId("brand")
      .setTaskId("task")
      .setImageGenerationType("CUT_OUT")
      .setCutOut(new CutOut()
        .setImageUrl("src"));
    SubmitImageTaskResult result = client.getProductCouponService().submitImageTask(request);
    client.check("POST", "/v3/marketing/partner/product-coupon/image-generation-tasks",
      "{\"brand_id\":\"brand\",\"task_id\":\"task\",\"image_generation_type\":\"CUT_OUT\","
      + "\"cut_out\":{\"image_url\":\"src\"}}");
    assertEquals(result.getTaskId(), "task");
  }

  @Test
  public void getImageTask() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"cut_out_result\":{\"image_url\":\"url\"}}");
    GetImageTaskRequest request = new GetImageTaskRequest()
      .setBrandId("brand")
      .setImageGenerationType("CUT_OUT");
    ImageTaskResult result = client.getProductCouponService().getImageTask("task_id /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/image-generation-tasks/task_id%20%2F%2B?brand_id"
      + "=brand&image_generation_type=CUT_OUT",
      null);
    assertEquals(result.getCutOutResult().getImageUrl(), "url");
  }

  @Test
  public void uploadImage() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"image_url\":\"url\"}");
    Path file = Files.createTempFile("coupon", ".jpg");
    try {
      Files.write(file, "abc".getBytes(StandardCharsets.UTF_8));
      assertEquals(client.getProductCouponService().uploadImage(file.toFile()).getImageUrl(), "url");
      client.check("POST", "/v3/marketing/partner/product-coupon/media/upload-image", null);
      WechatPayUploadHttpPost upload = (WechatPayUploadHttpPost) client.upload;
      String meta = upload.getMeta();
      assertTrue(meta.contains(file.getFileName().toString()));
      assertTrue(meta.contains("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"));
      String multipart = client.multipart;
      assertTrue(multipart.contains(meta));
      assertTrue(multipart.contains("abc"));
    } finally {
      Files.deleteIfExists(file);
    }
  }
}
