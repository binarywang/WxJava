package me.chanjar.weixin.channel.api;

import me.chanjar.weixin.channel.bean.voucher.*;
import me.chanjar.weixin.common.error.WxErrorException;

/** 视频号本地生活团购优惠。 */
public interface WxChannelVoucherService {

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
