package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreSubsidyService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyInvoicingInfoResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyUploadInvoiceFileResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyUploadInvoiceInfoRequest;
import com.binarywang.wxjava.store.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Subsidy.QUERY_INVOICING_INFO_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Subsidy.UPLOAD_INVOICE_FILE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Subsidy.UPLOAD_INVOICE_INFO_URL;

/**
 * 微信小店国补管理服务实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxStoreSubsidyServiceImpl implements WxStoreSubsidyService {
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  @Override
  public SubsidyInvoicingInfoResponse queryInvoicingInfo(String orderId) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId不能为空");
    }
    String body = JsonUtils.encode(Collections.singletonMap("order_id", orderId));
    return shopService.postSensitive(QUERY_INVOICING_INFO_URL, body, SubsidyInvoicingInfoResponse.class);
  }

  @Override
  public WxStoreBaseResponse uploadInvoiceInfo(SubsidyUploadInvoiceInfoRequest req) throws WxErrorException {
    if (req == null || StringUtils.isBlank(req.getOrderId())
      || StringUtils.isBlank(req.getInvoiceNo())
      || req.getInvoiceDate() == null || req.getInvoiceDate() <= 0L
      || StringUtils.isBlank(req.getInvoiceMediaId())
      || StringUtils.isBlank(req.getInvoiceType())
      || req.getInvoiceTotalAmount() == null || req.getInvoiceTotalAmount() <= 0L
      || req.getInvoiceTaxAmount() == null || req.getInvoiceTaxAmount() < 0L
      || StringUtils.isBlank(req.getSalesEnterpriseName())
      || StringUtils.isBlank(req.getTaxPayer())
      || req.getNum() == null || req.getNum() <= 0
      || StringUtils.isBlank(req.getServiceName())
      || StringUtils.isBlank(req.getInvoiceGoodsModel())) {
      throw new IllegalArgumentException("上传国补发票信息必填字段不能为空且金额、数量与开票时间必须合法");
    }
    String type = req.getInvoiceType();
    if (!"90".equals(type) && StringUtils.isBlank(req.getInvoiceCode())) {
      throw new IllegalArgumentException("非数电普票(90)时invoiceCode不能为空");
    }
    if (("10".equals(type) || "04".equals(type)) && StringUtils.isBlank(req.getInvoiceCheckCode())) {
      throw new IllegalArgumentException("发票类型为10或04时invoiceCheckCode不能为空");
    }
    return shopService.postSensitive(UPLOAD_INVOICE_INFO_URL, JsonUtils.encode(req), WxStoreBaseResponse.class);
  }

  @Override
  public SubsidyUploadInvoiceFileResponse uploadInvoiceFile(String fileLink) throws WxErrorException {
    if (StringUtils.isBlank(fileLink)) {
      throw new IllegalArgumentException("fileLink不能为空");
    }
    String body = JsonUtils.encode(Collections.singletonMap("file_link", fileLink));
    return shopService.postSensitive(UPLOAD_INVOICE_FILE_URL, body, SubsidyUploadInvoiceFileResponse.class);
  }
}
