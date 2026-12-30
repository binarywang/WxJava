package com.github.binarywang.wxpay.bean.productcoupon;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 品牌经营商品券 - 图片生成回调通知结果（PRODUCT_COUPON_SP.IMAGE_GENERATION）.
 * <p>
 * 官方文档：
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327744">商品券（单券）图片生成回调通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327759">商品券（多次优惠）图片生成回调通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class ProductCouponImageNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<ProductCouponImageNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的图片生成任务回调业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的图片生成任务详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"combineImageResult", "cutOutResult"})
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 图片生成的任务 ID
     */
    @SerializedName("task_id")
    private String taskId;

    /**
     * 品牌 ID
     */
    @SerializedName("brand_id")
    private String brandId;

    /**
     * 图片生成类型（COMBINE_IMAGE / CUT_OUT）
     */
    @SerializedName("image_generation_type")
    private String imageGenerationType;

    /**
     * 任务状态（SUCCESS / FAIL / PROCESSING）
     */
    @SerializedName("task_state")
    private String taskState;

    /**
     * 拼图结果（image_generation_type 为 COMBINE_IMAGE 且任务状态为 SUCCESS 时有效）
     */
    @SerializedName("combine_image_result")
    private ImageResult combineImageResult;

    /**
     * 抠图结果（image_generation_type 为 CUT_OUT 且任务状态为 SUCCESS 时有效）
     */
    @SerializedName("cut_out_result")
    private ImageResult cutOutResult;
  }

  /**
   * 图片生成结果 URL 对象.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"imageUrl"})
  @NoArgsConstructor
  public static class ImageResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 生成的图片 URL（不在 toString() 输出）
     */
    @SerializedName("image_url")
    private String imageUrl;
  }
}
