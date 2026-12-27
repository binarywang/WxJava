package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaExpressDeliveryReturnService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressAddReturnIdRequest;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressDeliveryReturnAddRequest;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressReturnInfoResult;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Collections;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ExpressDeliveryReturn.ADD_RETURN_ID_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ExpressDeliveryReturn.GET_RETURN_ID_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ExpressDeliveryReturn.UNBIND_RETURN_ID_URL;

@RequiredArgsConstructor
public class WxMaExpressDeliveryReturnServiceImpl implements WxMaExpressDeliveryReturnService {
    private final WxMaService service;

    @Override
    public WxMaExpressReturnInfoResult addDeliveryReturn(WxMaExpressDeliveryReturnAddRequest wxMaExpressDeliveryReturnAddRequest) throws WxErrorException {
        String result = this.service.post(ADD_DELIVERY_RETURN_URL, wxMaExpressDeliveryReturnAddRequest.toJson());
        return WxMaExpressReturnInfoResult.fromJson(result);
    }

    @Override
    public WxMaExpressReturnInfoResult getDeliveryReturn(String returnId) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("return_id", returnId);
        String result = this.service.post(GET_DELIVERY_RETURN_URL, param);
        return WxMaExpressReturnInfoResult.fromJson(result);
    }

    @Override
    public WxMaExpressReturnInfoResult unbindDeliveryReturn(String returnId) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("return_id", returnId);
        String result = this.service.post(UNBIND_DELIVERY_RETURN_URL, param);
        return WxMaExpressReturnInfoResult.fromJson(result);
    }

    @Override
    public WxMaExpressReturnInfoResult addReturnId(WxMaExpressAddReturnIdRequest request) throws WxErrorException {
        return WxMaExpressApi.postReturn(this.service, ADD_RETURN_ID_URL, request);
    }

    @Override
    public WxMaExpressReturnInfoResult getReturnId(String returnId) throws WxErrorException {
        return WxMaExpressApi.postReturn(this.service, GET_RETURN_ID_URL, Collections.singletonMap("return_id", returnId));
    }

    @Override
    public WxMaBaseResponse unbindReturnId(String returnId) throws WxErrorException {
        return WxMaExpressApi.post(this.service, UNBIND_RETURN_ID_URL, Collections.singletonMap("return_id", returnId), WxMaBaseResponse.class);
    }
}
