package com.binarywang.wxjava.store.api;

import java.util.List;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.ewaybill.AccountInfoResponse;
import com.binarywang.wxjava.store.bean.ewaybill.AddSubOrderRequest;
import com.binarywang.wxjava.store.bean.ewaybill.CreateOrderRequest;
import com.binarywang.wxjava.store.bean.ewaybill.CreateOrderResponse;
import com.binarywang.wxjava.store.bean.ewaybill.DeliveryListResponse;
import com.binarywang.wxjava.store.bean.ewaybill.EwaybillServiceResultParam;
import com.binarywang.wxjava.store.bean.ewaybill.EwaybillServiceResultResponse;
import com.binarywang.wxjava.store.bean.ewaybill.EwaybillUpdateCollectionInfoRequest;
import com.binarywang.wxjava.store.bean.ewaybill.PrintOrderRequest;
import com.binarywang.wxjava.store.bean.ewaybill.BatchPrintOrderRequest;
import com.binarywang.wxjava.store.bean.ewaybill.OrderDetailResponse;
import com.binarywang.wxjava.store.bean.ewaybill.PreCreateRequest;
import com.binarywang.wxjava.store.bean.ewaybill.PreCreateResponse;
import com.binarywang.wxjava.store.bean.ewaybill.PrintContentResponse;
import com.binarywang.wxjava.store.bean.ewaybill.TemplateConfigResponse;
import com.binarywang.wxjava.store.bean.ewaybill.TemplateCreateRequest;
import com.binarywang.wxjava.store.bean.ewaybill.TemplateIdResponse;
import com.binarywang.wxjava.store.bean.ewaybill.TemplateInfoResponse;
import com.binarywang.wxjava.store.bean.ewaybill.TemplateUpdateRequest;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店电子面单服务接口
 *
 * @author GitHub Copilot
 */
public interface WxStoreEwaybillService {

  /** 获取可用的标准面单模板。 @return 模板配置 @throws WxErrorException 微信接口调用失败 */
  TemplateConfigResponse getTemplateConfig() throws WxErrorException;

  /** 创建商家面单模板。 @param req 官方模板创建字段 @return 新模板 ID @throws WxErrorException 调用失败 */
  TemplateIdResponse createTemplate(TemplateCreateRequest req) throws WxErrorException;

  /** 删除商家面单模板。 @param templateId 模板 ID @return 操作结果 @throws WxErrorException 调用失败 */
  WxStoreBaseResponse deleteTemplate(String templateId) throws WxErrorException;

  /** 更新商家面单模板。 @param req 官方模板更新字段 @return 操作结果 @throws WxErrorException 调用失败 */
  WxStoreBaseResponse updateTemplate(TemplateUpdateRequest req) throws WxErrorException;

  /** 查询标准模板信息。 @param templateCode 标准模板编码 @return 模板详情 @throws WxErrorException 调用失败 */
  TemplateInfoResponse getTemplate(String templateCode) throws WxErrorException;

  /** 按模板 ID 查询商家模板。 @param templateId 模板 ID @return 模板详情 @throws WxErrorException 调用失败 */
  TemplateInfoResponse getTemplateById(String templateId) throws WxErrorException;

  /** 查询已开通电子面单的网点和账号。 @return 账号信息 @throws WxErrorException 调用失败 */
  AccountInfoResponse getAccount() throws WxErrorException;

  /** 查询已开通电子面单的快递公司。 @return 快递公司列表 @throws WxErrorException 调用失败 */
  DeliveryListResponse getDeliveryList() throws WxErrorException;

  /** 预取电子面单号。 @param req 官方预取号字段 @return 预取号结果 @throws WxErrorException 调用失败 */
  PreCreateResponse preCreateOrder(PreCreateRequest req) throws WxErrorException;

  /** 获取电子面单号。 @param req 官方取号字段，含收寄件信息 @return 面单号结果 @throws WxErrorException 调用失败 */
  CreateOrderResponse createOrder(CreateOrderRequest req) throws WxErrorException;

  /** 追加电子面单子件。 @param req 官方子件字段 @return 操作结果 @throws WxErrorException 调用失败 */
  WxStoreBaseResponse addSubOrder(AddSubOrderRequest req) throws WxErrorException;

  /** 取消电子面单下单。 @param waybillId 运单 ID @return 操作结果 @throws WxErrorException 调用失败 */
  WxStoreBaseResponse cancelOrder(PrintOrderRequest req) throws WxErrorException;

  /** 查询电子面单详情。 @param waybillId 运单 ID @return 面单详情 @throws WxErrorException 调用失败 */
  OrderDetailResponse getOrder(String ewaybillOrderId) throws WxErrorException;

  /** 获取打印报文。 @param waybillIds 运单 ID 列表 @param templateId 可选模板 ID @return 打印内容 @throws WxErrorException 调用失败 */
  PrintContentResponse getPrintContent(String ewaybillOrderId, String templateId)
      throws WxErrorException;

  /** 通知单个运单打印成功。 @param waybillId 运单 ID @return 操作结果 @throws WxErrorException 调用失败 */
  WxStoreBaseResponse printOrder(PrintOrderRequest req) throws WxErrorException;

  /** 批量通知运单打印成功。 @param waybillIds 运单 ID 列表 @return 操作结果 @throws WxErrorException 调用失败 */
  WxStoreBaseResponse batchPrintOrder(BatchPrintOrderRequest req) throws WxErrorException;

  /**
   * 查询电子面单使用的物流服务.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_getserviceresult.html">查询电子面单使用的物流服务</a>
   * </p>
   *
   * @param param 查询参数
   * @return 电子面单物流服务结果
   * @throws WxErrorException 调用失败
   */
  default EwaybillServiceResultResponse getServiceResult(EwaybillServiceResultParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getServiceResult is not implemented");
  }

  /**
   * 查询电子面单使用的物流服务.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_getserviceresult.html">查询电子面单使用的物流服务</a>
   * </p>
   *
   * @param waybillId  运单号（必填）
   * @param deliveryId 快递公司 ID（选填）
   * @return 电子面单物流服务结果
   * @throws WxErrorException 调用失败
   */
  default EwaybillServiceResultResponse getServiceResult(String waybillId, String deliveryId) throws WxErrorException {
    EwaybillServiceResultParam param = new EwaybillServiceResultParam();
    param.setWaybillId(waybillId);
    param.setDeliveryId(deliveryId);
    return getServiceResult(param);
  }

  /**
   * 修改当面激活服务核验码.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_ewaybill_update_collection_info.html">修改当面激活服务核验码</a>
   * </p>
   *
   * @param req 更新核验码请求参数
   * @return 操作结果
   * @throws WxErrorException 调用失败
   */
  default WxStoreBaseResponse updateCollectionInfo(EwaybillUpdateCollectionInfoRequest req) throws WxErrorException {
    throw new UnsupportedOperationException("updateCollectionInfo is not implemented");
  }
}
