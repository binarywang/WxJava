package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaMeetingRoomService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.meetingroom.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * The type Wx cp oa meeting room service.
 *
 * @author fcat
 * @version 1.0  Create by 2022/8/12 23:49
 */
@RequiredArgsConstructor
public class WxCpOaMeetingRoomServiceImpl implements WxCpOaMeetingRoomService {
  private final WxCpService wxCpService;

  @Override
  public String addMeetingRoom(WxCpOaMeetingRoom meetingRoom) throws WxErrorException {
    if (meetingRoom == null) {
      throw new IllegalArgumentException("meetingRoom 不能为空");
    }
    return postAndSanitize(MEETINGROOM_ADD, meetingRoom);
  }

  @Override
  public List<WxCpOaMeetingRoom> listMeetingRoom(WxCpOaMeetingRoom meetingRoomRequest) throws WxErrorException {
    String response = meetingRoomRequest == null
      ? postAndSanitize(MEETINGROOM_LIST, new JsonObject())
      : postAndSanitize(MEETINGROOM_LIST, meetingRoomRequest);
    JsonObject json = GsonParser.parse(response);
    JsonElement listEl = json.get("meetingroom_list");
    if (listEl == null || listEl.isJsonNull()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(listEl,
      new TypeToken<List<WxCpOaMeetingRoom>>() {
      }.getType());
  }

  @Override
  public void editMeetingRoom(WxCpOaMeetingRoom meetingRoom) throws WxErrorException {
    if (meetingRoom == null || meetingRoom.getMeetingroomId() == null) {
      throw new IllegalArgumentException("meetingroomId 不能为空");
    }
    postAndSanitize(MEETINGROOM_EDIT, meetingRoom);
  }

  @Override
  public void deleteMeetingRoom(Integer meetingRoomId) throws WxErrorException {
    if (meetingRoomId == null) {
      throw new IllegalArgumentException("meetingRoomId 不能为空");
    }
    postAndSanitize(MEETINGROOM_DEL, GsonHelper.buildJsonObject("meetingroom_id", meetingRoomId));
  }

  @Override
  public WxCpOaMeetingRoomBookingInfoResult getMeetingRoomBookingInfo(WxCpOaMeetingRoomBookingInfoRequest wxCpOaMeetingRoomBookingInfoRequest) throws WxErrorException {
    if (wxCpOaMeetingRoomBookingInfoRequest == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    String response = postAndSanitize(MEETINGROOM_GET_BOOKING_INFO, wxCpOaMeetingRoomBookingInfoRequest);
    return WxCpOaMeetingRoomBookingInfoResult.fromJson(response);
  }

  @Override
  public WxCpOaMeetingRoomBookResult bookingMeetingRoom(WxCpOaMeetingRoomBookRequest wxCpOaMeetingRoomBookRequest) throws WxErrorException {
    if (wxCpOaMeetingRoomBookRequest == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    String response = postAndSanitize(MEETINGROOM_BOOK, wxCpOaMeetingRoomBookRequest);
    return WxCpOaMeetingRoomBookResult.fromJson(response);
  }

  @Override
  public WxCpOaMeetingRoomBookResult bookingMeetingRoomBySchedule(WxCpOaMeetingRoomBookByScheduleRequest wxCpOaMeetingRoomBookByScheduleRequest) throws WxErrorException {
    if (wxCpOaMeetingRoomBookByScheduleRequest == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    String response = postAndSanitize(MEETINGROOM_BOOK_BY_SCHEDULE, wxCpOaMeetingRoomBookByScheduleRequest);
    return WxCpOaMeetingRoomBookResult.fromJson(response);
  }

  @Override
  public WxCpOaMeetingRoomBookResult bookingMeetingRoomByMeeting(WxCpOaMeetingRoomBookByMeetingRequest wxCpOaMeetingRoomBookByMeetingRequest) throws WxErrorException {
    if (wxCpOaMeetingRoomBookByMeetingRequest == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    String response = postAndSanitize(MEETINGROOM_BOOK_BY_MEETING, wxCpOaMeetingRoomBookByMeetingRequest);
    return WxCpOaMeetingRoomBookResult.fromJson(response);
  }

  @Override
  public void cancelBookMeetingRoom(WxCpOaMeetingRoomCancelBookRequest wxCpOaMeetingRoomCancelBookRequest) throws WxErrorException {
    if (wxCpOaMeetingRoomCancelBookRequest == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    postAndSanitize(MEETINGROOM_CANCEL_BOOK, wxCpOaMeetingRoomCancelBookRequest);
  }

  @Override
  public WxCpOaMeetingRoomBookingInfoByBookingIdResult getBookingInfoByBookingId(WxCpOaMeetingRoomBookingInfoByBookingIdRequest wxCpOaMeetingRoomBookingInfoByBookingIdRequest) throws WxErrorException {
    if (wxCpOaMeetingRoomBookingInfoByBookingIdRequest == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    String response = postAndSanitize(MEETINGROOM_BOOKINFO_GET, wxCpOaMeetingRoomBookingInfoByBookingIdRequest);
    return WxCpOaMeetingRoomBookingInfoByBookingIdResult.fromJson(response);
  }

  private String postAndSanitize(String path, ToJson body) throws WxErrorException {
    try {
      String url = this.wxCpService.getWxCpConfigStorage().getApiUrl(path);
      return this.wxCpService.post(url, body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String path, JsonObject body) throws WxErrorException {
    try {
      String url = this.wxCpService.getWxCpConfigStorage().getApiUrl(path);
      return this.wxCpService.post(url, body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
