package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyInvoicingInfoResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyUploadInvoiceFileResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyUploadInvoiceInfoRequest;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店国补管理服务接口.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxStoreSubsidyService {

  /**
   * 获取国补订单开票信息.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/subsidy/invoicing/api_query_invoicing_info.html">获取国补订单开票信息</a>
   * </p>
   *
   * @param orderId 使用了国补的订单 id（必填）
   * @return 国补订单开票信息响应
   * @throws IllegalArgumentException orderId为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  SubsidyInvoicingInfoResponse queryInvoicingInfo(String orderId) throws WxErrorException;

  /**
   * 上传国补订单发票信息.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/subsidy/invoicing/api_upload_invoice_info.html">上传国补订单发票信息</a>
   * </p>
   *
   * @param req 上传国补订单发票信息请求参数
   * @return 操作结果
   * @throws IllegalArgumentException 请求参数缺失、金额/数量非法或对应发票类型的发票代码/校验码缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxStoreBaseResponse uploadInvoiceInfo(SubsidyUploadInvoiceInfoRequest req) throws WxErrorException {
    throw new UnsupportedOperationException("uploadInvoiceInfo is not implemented");
  }

  /**
   * 上传国补订单发票文件（目前支持 .jpg/.png，文件大小不超过 1MB）.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/subsidy/invoicing/api_upload_invoice_file.html">上传国补订单发票文件</a>
   * </p>
   *
   * @param fileLink 公网可访问的发票文件链接（必填）
   * @return 包含发票文件 media_id 的响应
   * @throws IllegalArgumentException fileLink为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default SubsidyUploadInvoiceFileResponse uploadInvoiceFile(String fileLink) throws WxErrorException {
    throw new UnsupportedOperationException("uploadInvoiceFile is not implemented");
  }
}
