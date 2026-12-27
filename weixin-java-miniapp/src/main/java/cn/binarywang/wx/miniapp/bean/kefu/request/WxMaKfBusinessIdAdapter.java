package cn.binarywang.wx.miniapp.bean.kefu.request;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.math.BigInteger;
import java.util.regex.Pattern;

final class WxMaKfBusinessIdAdapter extends TypeAdapter<String> {
  private static final Pattern CANONICAL_INTEGER = Pattern.compile("0|[1-9][0-9]*");

  @Override
  public void write(JsonWriter out, String id) throws IOException {
    if (CANONICAL_INTEGER.matcher(id).matches()) {
      out.value(new BigInteger(id));
    } else {
      out.value(id);
    }
  }

  @Override
  public String read(JsonReader in) throws IOException {
    return in.nextString();
  }
}
