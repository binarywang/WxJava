package com.binarywang.wxjava.store.api.impl;


import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Address.ADD_ADDRESS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Address.DELETE_ADDRESS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Address.GET_ADDRESS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Address.LIST_ADDRESS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Address.UPDATE_ADDRESS_URL;

import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreAddressService;
import com.binarywang.wxjava.store.bean.address.AddressAddParam;
import com.binarywang.wxjava.store.bean.address.AddressDetail;
import com.binarywang.wxjava.store.bean.address.AddressIdParam;
import com.binarywang.wxjava.store.bean.address.AddressIdResponse;
import com.binarywang.wxjava.store.bean.address.AddressInfoResponse;
import com.binarywang.wxjava.store.bean.address.AddressListParam;
import com.binarywang.wxjava.store.bean.address.AddressListResponse;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信小店 地址管理服务实现
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreAddressServiceImpl implements WxStoreAddressService {

  /** 微信商店服务 */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreAddressServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public AddressListResponse listAddress(Integer offset, Integer limit) throws WxErrorException {
    if (offset == null || offset < 0 || limit == null || limit <= 0) {
      throw new IllegalArgumentException("非负offset与正整数limit不能为空");
    }
    AddressListParam param = new AddressListParam(offset, limit);
    return shopService.postSensitive(LIST_ADDRESS_URL, JsonUtils.encode(param), AddressListResponse.class);
  }

  @Override
  public AddressInfoResponse getAddress(String addressId) throws WxErrorException {
    if (StringUtils.isBlank(addressId)) {
      throw new IllegalArgumentException("addressId不能为空");
    }
    AddressIdParam param = new AddressIdParam(addressId);
    return shopService.postSensitive(GET_ADDRESS_URL, JsonUtils.encode(param), AddressInfoResponse.class);
  }

  @Override
  public AddressIdResponse addAddress(AddressDetail addressDetail) throws WxErrorException {
    if (addressDetail == null) {
      throw new IllegalArgumentException("addressDetail不能为空");
    }
    AddressAddParam param = new AddressAddParam(addressDetail);
    return shopService.postSensitive(ADD_ADDRESS_URL, JsonUtils.encode(param), AddressIdResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateAddress(AddressDetail addressDetail) throws WxErrorException {
    if (addressDetail == null) {
      throw new IllegalArgumentException("addressDetail不能为空");
    }
    AddressAddParam param = new AddressAddParam(addressDetail);
    return shopService.postSensitive(UPDATE_ADDRESS_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse deleteAddress(String addressId) throws WxErrorException {
    if (StringUtils.isBlank(addressId)) {
      throw new IllegalArgumentException("addressId不能为空");
    }
    AddressIdParam param = new AddressIdParam(addressId);
    String resJson = shopService.post(DELETE_ADDRESS_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }
}
