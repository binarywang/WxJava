package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaLiveGoodsService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveGoodInfo;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveResult;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.json.GsonParser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Broadcast.Goods.*;

/**
 * <pre>
 *  Created by lipengjun on 2020/6/29.
 * </pre>
 *
 * @author <a href="https://github.com/lipengjun92">lipengjun (939961241@qq.com)</a>
 */
@RequiredArgsConstructor
public class WxMaLiveGoodsServiceImpl implements WxMaLiveGoodsService {
  private final WxMaService wxMaService;

  @Override
  public WxMaLiveResult addGoods(WxMaLiveGoodInfo goods) throws WxErrorException {
    if (goods == null) {
      throw new WxErrorException("goods cannot be null");
    }
    try {
      return WxMaLiveResult.fromJson(this.wxMaService.post(ADD_GOODS,
        GsonHelper.buildJsonObject("goodsInfo", goods)));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean resetAudit(Integer auditId, Integer goodsId) throws WxErrorException {
    if (auditId == null || goodsId == null) {
      throw new WxErrorException("auditId and goodsId cannot be null");
    }
    try {
      this.wxMaService.post(RESET_AUDIT_GOODS,
        GsonHelper.buildJsonObject("auditId", auditId, "goodsId", goodsId));
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String auditGoods(Integer goodsId) throws WxErrorException {
    if (goodsId == null) {
      throw new WxErrorException("goodsId cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(AUDIT_GOODS,
        GsonHelper.buildJsonObject("goodsId", goodsId));
      JsonObject jsonObject = GsonParser.parse(responseContent);
      return jsonObject.has("auditId") && !jsonObject.get("auditId").isJsonNull()
        ? jsonObject.get("auditId").getAsString() : null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean deleteGoods(Integer goodsId) throws WxErrorException {
    if (goodsId == null) {
      throw new WxErrorException("goodsId cannot be null");
    }
    try {
      this.wxMaService.post(DELETE_GOODS, GsonHelper.buildJsonObject("goodsId", goodsId));
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean updateGoods(WxMaLiveGoodInfo goods) throws WxErrorException {
    if (goods == null) {
      throw new WxErrorException("goods cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put("goodsInfo", goods);
    try {
      this.wxMaService.post(UPDATE_GOODS, WxMaGsonBuilder.create().toJson(map));
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaLiveResult getGoodsWareHouse(List<Integer> goodsIds) throws WxErrorException {
    if (goodsIds == null) {
      throw new WxErrorException("goodsIds cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put("goods_ids", goodsIds);
    try {
      String responseContent = this.wxMaService.post(GET_GOODS_WARE_HOUSE, WxMaGsonBuilder.create().toJson(map));
      return WxMaLiveResult.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaLiveResult getApprovedGoods(Integer offset, Integer limit, Integer status) throws WxErrorException {
    StringBuilder query = new StringBuilder();
    appendParam(query, "status", status);
    appendParam(query, "offset", offset);
    appendParam(query, "limit", limit);
    try {
      String responseContent = wxMaService.get(GET_APPROVED_GOODS, query.length() == 0 ? null : query.toString());
      JsonObject jsonObject = GsonParser.parse(responseContent);
      if (jsonObject.has("goods") && jsonObject.get("goods").isJsonArray()) {
        JsonArray goodsArr = jsonObject.getAsJsonArray("goods");
        for (int i = 0; i < goodsArr.size(); i++) {
          // 接口返回key是驼峰
          JsonObject goods = goodsArr.get(i).getAsJsonObject();
          if (goods.has("goodsId") && !goods.get("goodsId").isJsonNull()) {
            goods.addProperty("goods_id", goods.get("goodsId").getAsInt());
          }
          if (goods.has("coverImgUrl") && !goods.get("coverImgUrl").isJsonNull()) {
            goods.addProperty("cover_img_url", goods.get("coverImgUrl").getAsString());
          }
          if (goods.has("priceType") && !goods.get("priceType").isJsonNull()) {
            goods.addProperty("price_type", goods.get("priceType").getAsInt());
          }
          if (goods.has("thirdPartyTag") && !goods.get("thirdPartyTag").isJsonNull()) {
            goods.addProperty("third_party_tag", goods.get("thirdPartyTag").getAsInt());
          }
          if (status != null) {
            goods.addProperty("audit_status", status);
          }
        }
      }
      return WxMaLiveResult.fromJson(jsonObject.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean setKey(List<String> goodsKey) throws WxErrorException {
    if (goodsKey == null) {
      throw new WxErrorException("goodsKey cannot be null");
    }
    Map<String, Object> map = new HashMap<>(1);
    map.put("goodsKey", goodsKey);
    try {
      this.wxMaService.post(SET_KEY, WxMaGsonBuilder.create().toJson(map));
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public List<String> getKey() throws WxErrorException {
    try {
      String responseContent = this.wxMaService.get(GET_KEY, null);
      JsonObject jsonObject = GsonParser.parse(responseContent);
      boolean vendorGoodsKey = jsonObject.has("vendorGoodsKey") && jsonObject.get("vendorGoodsKey").isJsonArray();
      if (vendorGoodsKey) {
        return WxMaGsonBuilder.create().fromJson(jsonObject.getAsJsonArray("vendorGoodsKey"),
          new TypeToken<List<String>>() {
          }.getType());
      } else {
        return null;
      }
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void appendParam(StringBuilder query, String name, Integer value) {
    if (value == null) {
      return;
    }
    if (query.length() > 0) {
      query.append('&');
    }
    query.append(name).append('=').append(value);
  }

}
