package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaLiveService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.live.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Broadcast.Room;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Broadcast.Subscribe;
import static me.chanjar.weixin.common.api.WxConsts.ERR_CODE;

/**
 * <pre>
 *  Created by yjwang on 2020/4/5.
 * </pre>
 *
 * @author <a href="https://github.com/yjwang3300300">yjwang</a>
 */
@Slf4j
@RequiredArgsConstructor
public class WxMaLiveServiceImpl implements WxMaLiveService {
  private static final String ROOM_ID = "roomId";
  private final WxMaService wxMaService;

  @Override
  public WxMaCreateRoomResult createRoom(WxMaLiveRoomInfo roomInfo) throws WxErrorException {
    if (roomInfo == null) {
      throw new WxErrorException("roomInfo cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(Room.CREATE_ROOM, WxMaGsonBuilder.create().toJson(roomInfo));
      JsonObject jsonObject = parseChecked(responseContent);
      return WxMaGsonBuilder.create().fromJson(jsonObject.toString(), WxMaCreateRoomResult.class);
    } catch (WxErrorException e) {
      if (e.getError() != null && e.getError().getErrorCode() == 300036 && e.getError().getJson() != null) {
        return WxMaGsonBuilder.create().fromJson(e.getError().getJson(), WxMaCreateRoomResult.class);
      }
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean deleteRoom(Integer roomId) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put("id", roomId);
    postLiveChecked(Room.DELETE_ROOM, map);
    return true;
  }

  @Override
  public boolean editRoom(WxMaLiveRoomInfo roomInfo) throws WxErrorException {
    if (roomInfo == null) {
      throw new WxErrorException("roomInfo cannot be null");
    }
    postLiveChecked(Room.EDIT_ROOM, roomInfo);
    return true;
  }

  @Override
  public String getPushUrl(Integer roomId) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    JsonObject jsonObject = getLiveChecked(Room.GET_PUSH_URL, ROOM_ID + "=" + roomId);
    return jsonObject.has("pushAddr") && !jsonObject.get("pushAddr").isJsonNull()
      ? jsonObject.get("pushAddr").getAsString() : null;
  }

  @Override
  public WxMaLiveSharedCode getSharedCode(Integer roomId, String params) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    String query = ROOM_ID + "=" + roomId;
    if (StringUtils.isNotBlank(params)) {
      query += "&params=" + SensitiveRequestUtils.encodeQueryValue(params);
    }
    JsonObject jsonObject = getLiveChecked(Room.GET_SHARED_CODE, query);
    return WxMaGsonBuilder.create().fromJson(jsonObject.toString(), WxMaLiveSharedCode.class);
  }

  @Override
  public List<WxMaLiveResult.RoomInfo> getLiveInfos() throws WxErrorException {
    List<WxMaLiveResult.RoomInfo> results = new ArrayList<>();
    int start = 0;
    Integer limit = 80;
    Integer total = 0;
    WxMaLiveResult liveInfo;
    do {
      if (total != 0 && total <= start) {
        break;
      }
      liveInfo = getLiveInfo(start, limit);
      if (liveInfo == null) {
        return null;
      }
      results.addAll(liveInfo.getRoomInfos());
      total = liveInfo.getTotal();
      start = results.size();
      try {
        Thread.sleep(100);
      } catch (InterruptedException e) {
        log.error("InterruptedException", e);
      }
    } while (results.size() <= total);

    return results;
  }

  @Override
  public WxMaLiveResult getLiveInfo(Integer start, Integer limit) throws WxErrorException {
    JsonObject jsonObject = getLiveInfo(start, limit, null);
    return WxMaLiveResult.fromJson(jsonObject.toString());
  }


  @Override
  public WxMaLiveResult getLiveReplay(String action, Integer roomId, Integer start, Integer limit) throws WxErrorException {
    Map<String, Object> map = new HashMap<>(4);
    map.put("action", action);
    map.put("room_id", roomId);
    JsonObject jsonObject = getLiveInfo(start, limit, map);
    return WxMaLiveResult.fromJson(jsonObject.toString());
  }

  private JsonObject getLiveInfo(Integer start, Integer limit, Map<String, Object> map) throws WxErrorException {
    if (map == null) {
      map = new HashMap<>(2);
    }
    map.put("start", start);
    map.put("limit", limit);
    return postLiveChecked(Room.GET_LIVE_INFO, map);
  }

  @Override
  public WxMaLiveResult getLiveReplay(Integer roomId, Integer start, Integer limit) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    return getLiveReplay("get_replay", roomId, start, limit);
  }

  @Override
  public boolean addGoodsToRoom(Integer roomId, List<Integer> goodsIds) throws WxErrorException {
    if (roomId == null || goodsIds == null) {
      throw new WxErrorException("roomId and goodsIds cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("ids", goodsIds);
    postLiveChecked(Room.ADD_GOODS, map);
    return true;
  }

  @Override
  public boolean addAssistant(Integer roomId, List<WxMaLiveAssistantInfo> users) throws WxErrorException {
    if (roomId == null || users == null) {
      throw new WxErrorException("roomId and users cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("users", users);
    postLiveChecked(Room.ADD_ASSISTANT, map);
    return true;
  }

  @Override
  public boolean modifyAssistant(Integer roomId, String username, String nickname) throws WxErrorException {
    if (roomId == null || StringUtils.isAnyBlank(username, nickname)) {
      throw new WxErrorException("roomId, username and nickname cannot be null or blank");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("username", username);
    map.put("nickname", nickname);
    postLiveChecked(Room.MODIFY_ASSISTANT, map);
    return true;
  }

  @Override
  public boolean removeAssistant(Integer roomId, String username) throws WxErrorException {
    if (roomId == null || StringUtils.isBlank(username)) {
      throw new WxErrorException("roomId and username cannot be null or blank");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("username", username);
    postLiveChecked(Room.REMOVE_ASSISTANT, map);
    return true;
  }

  @Override
  public List<WxMaAssistantResult.Assistant> getAssistantList(Integer roomId) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    JsonObject jsonObject = getLiveChecked(Room.GET_ASSISTANT_LIST, ROOM_ID + "=" + roomId);
    return WxMaAssistantResult.fromJson(jsonObject.toString()).getList();
  }

  @Override
  public boolean addSubanchor(Integer roomId, String username) throws WxErrorException {
    if (roomId == null || StringUtils.isBlank(username)) {
      throw new WxErrorException("roomId and username cannot be null or blank");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("username", username);
    postLiveChecked(Room.ADD_SUBANCHOR, map);
    return true;
  }

  @Override
  public boolean modifySubanchor(Integer roomId, String username) throws WxErrorException {
    if (roomId == null || StringUtils.isBlank(username)) {
      throw new WxErrorException("roomId and username cannot be null or blank");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("username", username);
    postLiveChecked(Room.MODIFY_SUBANCHOR, map);
    return true;
  }

  @Override
  public boolean deleteSubanchor(Integer roomId) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    Map<String, Object> map = new HashMap<>(1);
    map.put(ROOM_ID, roomId);
    postLiveChecked(Room.DELETE_SUBANCHOR, map);
    return true;
  }

  @Override
  public String getSubanchor(Integer roomId) throws WxErrorException {
    if (roomId == null) {
      throw new WxErrorException("roomId cannot be null");
    }
    JsonObject jsonObject = getLiveChecked(Room.GET_SUBANCHOR, ROOM_ID + "=" + roomId);
    return jsonObject.has("username") && !jsonObject.get("username").isJsonNull()
      ? jsonObject.get("username").getAsString() : null;
  }

  @Override
  public boolean updatefeedpublic(Integer roomId, Integer isFeedsPublic) throws WxErrorException {
    if (roomId == null || isFeedsPublic == null) {
      throw new WxErrorException("roomId and isFeedsPublic cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("isFeedsPublic", isFeedsPublic);
    postLiveChecked(Room.UPDATE_FEED_PUBLIC, map);
    return true;
  }

  @Override
  public boolean updatereplay(Integer roomId, Integer closeReplay) throws WxErrorException {
    if (roomId == null || closeReplay == null) {
      throw new WxErrorException("roomId and closeReplay cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("closeReplay", closeReplay);
    postLiveChecked(Room.UPDATE_REPLAY, map);
    return true;
  }

  @Override
  public boolean updatekf(Integer roomId, Integer closeKf) throws WxErrorException {
    if (roomId == null || closeKf == null) {
      throw new WxErrorException("roomId and closeKf cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("closeKf", closeKf);
    postLiveChecked(Room.UPDATE_KF, map);
    return true;
  }

  @Override
  public boolean updatecomment(Integer roomId, Integer banComment) throws WxErrorException {
    if (roomId == null || banComment == null) {
      throw new WxErrorException("roomId and banComment cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("banComment", banComment);
    postLiveChecked(Room.UPDATE_COMMENT, map);
    return true;
  }

  @Override
  public boolean onsale(Integer roomId, Integer goodsId, Integer onSale) throws WxErrorException {
    if (roomId == null || goodsId == null || onSale == null) {
      throw new WxErrorException("roomId, goodsId and onSale cannot be null");
    }
    Map<String, Object> map = new HashMap<>(3);
    map.put(ROOM_ID, roomId);
    map.put("goodsId", goodsId);
    map.put("onSale", onSale);
    postLiveChecked(Room.ONSALE, map);
    return true;
  }

  @Override
  public boolean deleteInRoom(Integer roomId, Integer goodsId) throws WxErrorException {
    if (roomId == null || goodsId == null) {
      throw new WxErrorException("roomId and goodsId cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("goodsId", goodsId);
    postLiveChecked(Room.DELETE_IN_ROOM, map);
    return true;
  }

  @Override
  public boolean push(Integer roomId, Integer goodsId) throws WxErrorException {
    if (roomId == null || goodsId == null) {
      throw new WxErrorException("roomId and goodsId cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("goodsId", goodsId);
    postLiveChecked(Room.PUSH, map);
    return true;
  }

  @Override
  public boolean sort(Integer roomId, List<Map<String, String>> goods) throws WxErrorException {
    if (roomId == null || goods == null) {
      throw new WxErrorException("roomId and goods cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("goods", goods);
    postLiveChecked(Room.SORT, map);
    return true;
  }

  @Override
  public String getVideo(Integer roomId, Integer goodsId) throws WxErrorException {
    if (roomId == null || goodsId == null) {
      throw new WxErrorException("roomId and goodsId cannot be null");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put(ROOM_ID, roomId);
    map.put("goodsId", goodsId);
    JsonObject jsonObject = postLiveChecked(Room.GET_VIDEO, map);
    return jsonObject.has("url") && !jsonObject.get("url").isJsonNull()
      ? jsonObject.get("url").getAsString() : null;
  }

  private JsonObject postLiveChecked(String url, Object body) throws WxErrorException {
    try {
      String responseContent = this.wxMaService.post(url, WxMaGsonBuilder.create().toJson(body));
      return parseChecked(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private JsonObject getLiveChecked(String url, String query) throws WxErrorException {
    try {
      String responseContent = this.wxMaService.get(url, query);
      return parseChecked(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private JsonObject parseChecked(String responseContent) throws WxErrorException {
    JsonObject jsonObject = GsonParser.parse(responseContent);
    if (jsonObject.has(ERR_CODE) && !jsonObject.get(ERR_CODE).isJsonNull()
      && jsonObject.get(ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
    }
    return jsonObject;
  }

  @Override
  public WxMaLivePushMessageResult pushMessage(Integer roomId, List<String> userOpenId)
      throws WxErrorException {
    Map<String, Object> body = new HashMap<>(4);
    body.put("room_id", roomId);
    body.put("user_openid", userOpenId);
    return WxMaSensitiveRequest.post(
        this.wxMaService, Subscribe.PUSH_MESSAGE, body, WxMaLivePushMessageResult.class);
  }

  @Override
  public WxMaLiveFollowersResult getFollowers(Integer limit, Long pageBreak)
      throws WxErrorException {
    Map<String, Object> body = new HashMap<>(4);
    if (limit != null) {
      body.put("limit", limit);
    }
    if (pageBreak != null) {
      body.put("page_break", pageBreak);
    }
    return WxMaSensitiveRequest.post(
        this.wxMaService, Subscribe.GET_WXA_FOLLOWERS, body, WxMaLiveFollowersResult.class);
  }
}
