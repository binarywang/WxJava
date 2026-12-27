package me.chanjar.weixin.channel.api;

import me.chanjar.weixin.channel.bean.voucher.*;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/** 视频号本地生活团购优惠。 */
public interface WxChannelVoucherService {

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/shop/api_addlocalproduct.html">添加团购优惠</a>。
   * 创建后可另行设置库存。
   *
   * @param param 商品、售卖单元和可选资质，资质 ID 使用数值
   * @return 平台商品 ID 和按请求顺序返回的 SKU ID
   * @throws WxErrorException 微信接口调用失败
   */
  default LocalProductCreateResponse addLocalProduct(LocalProductWriteParam<Long> param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/shop/api_getlocalproductlist.html">查询团购优惠列表</a>。
   *
   * @param param 状态和分页条件，使用空参数对象可查询默认首页
   * @return 商品 ID 列表、总数和分页上下文
   * @throws WxErrorException 微信接口调用失败
   */
  default LocalProductListResponse getLocalProductList(LocalProductListParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/shop/api_getlocalproduct.html">查询团购优惠详情</a>。
   *
   * @param param 商品 ID 和查询线上或草稿数据的选项
   * @return 请求范围内的商品详情；线上详情只在商品曾经上架时返回
   * @throws WxErrorException 微信接口调用失败
   */
  default LocalProductDetailResponse getLocalProduct(LocalProductDetailParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/shop/api_updatelocalauditfree.html">免审更新团购优惠</a>。
   * 适用于已上线商品的售价更新。
   *
   * @param param 商品 ID 和待修改的 SKU ID、售价
   * @return 微信返回的操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxChannelBaseResponse updateLocalProductAuditFree(LocalProductAuditFreeParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/shop/api_updatelocalproduct.html">更新团购优惠</a>。
   * 售卖单元须提供原 SKU ID，券类型和券码来源不能修改。
   *
   * @param param 平台商品 ID 和更新后的商品数据，资质 ID 使用字符串
   * @return 微信返回的操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxChannelBaseResponse updateLocalProduct(LocalProductUpdateParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/voucher/api_uploadvouchercode.html">上传商家预存券码</a>。
   *
   * @param param 商品、SKU 和券码列表
   * @return 上传结果，部分成功时错误码为 10001，请检查失败明细
   * @throws WxErrorException 微信接口调用失败
   */
  VoucherUploadResponse uploadVoucherCode(VoucherUploadParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/useing/api_getvoucher.html">查询用户的团购优惠详情</a>。
   *
   * @param param 明文券码与 SKU ID，或已 URL 解码的加密券码
   * @return 用户券详情
   * @throws WxErrorException 微信接口调用失败
   */
  VoucherDetailResponse getVoucher(VoucherCode param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/useing/api_findvoucher.html">分页查询用户的团购优惠</a>。
   *
   * @param param 用户和分页条件
   * @return 券列表和翻页上下文
   * @throws WxErrorException 微信接口调用失败
   */
  VoucherListResponse getVoucherList(VoucherListParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/useing/api_consumevoucher.html">核销用户的团购优惠</a>。
   *
   * @param param 核销单号、渠道和最多 10 张券，次卡按次数重复传码
   * @return 核销结果，错误码 10027061 时请检查失败券明细
   * @throws WxErrorException 微信接口调用失败
   */
  VoucherOperationResponse consumeVoucher(VoucherConsumeParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/cancel/api_withdrawconsume.html">撤销已核销的团购优惠</a>。
   *
   * @param param 撤销单号及同一订单的券，次卡需提供原核销单号
   * @return 撤销结果，错误码 10027061 时请检查失败券明细
   * @throws WxErrorException 微信接口调用失败
   */
  VoucherOperationResponse revokeVoucher(VoucherRevokeParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/channels/api/locallife/funds/api_getvoucherbilllist.html">按核销日期查询券账单</a>。
   *
   * @param param 商品、日期和分页条件
   * @return 账单和翻页上下文
   * @throws WxErrorException 微信接口调用失败
   */
  VoucherBillListResponse getVoucherBillList(VoucherBillListParam param) throws WxErrorException;
}
