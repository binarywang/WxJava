package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentGetResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

public class WxCpWeDocDocumentGetTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void shouldParseDocumentTreeAndNestedProperties() throws Exception {
    String mockResponse = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"version\":10,"
      + "\"document\":{"
      + "  \"begin\":0,\"end\":42,\"type\":\"Document\","
      + "  \"children\":[{"
      + "    \"begin\":0,\"end\":42,\"type\":\"MainStory\","
      + "    \"children\":[{"
      + "      \"begin\":0,\"end\":20,\"type\":\"Section\","
      + "      \"property\":{\"section_property\":{\"page_size\":{\"width\":595,\"height\":842,\"orientation\":\"PAGE_ORIENTATION_PORTRAIT\"},\"page_margins\":{\"top\":72,\"right\":90,\"bottom\":72,\"left\":90}}},"
      + "      \"children\":[{"
      + "        \"begin\":0,\"end\":10,\"type\":\"Paragraph\","
      + "        \"property\":{\"paragraph_property\":{\"number_property\":{\"nesting_level\":1,\"number_id\":\"2\"},\"spacing\":{\"before\":10,\"after\":10,\"line\":12,\"line_rule\":\"LINE_SPACING_RULE_AUTO\"},\"indent\":{\"left\":10,\"left_chars\":20,\"first_line\":20,\"first_line_chars\":40},\"alignment_type\":\"ALIGNMENT_TYPE_CENTER\",\"text_direction\":\"TEXT_DIRECTION_LEFT_TO_RIGHT\"}},"
      + "        \"children\":[{"
      + "          \"begin\":0,\"end\":10,\"type\":\"Text\",\"text\":\"hello doc\","
      + "          \"property\":{\"run_property\":{\"font\":\"PingFang\",\"bold\":true,\"italics\":false,\"underline\":true,\"strike\":false,\"color\":\"0000FF\",\"spacing\":1.5,\"size\":14,\"shading\":{\"foreground_color\":\"FFFFFF\",\"background_color\":\"000000\"},\"vertical_align\":\"RUN_VERTICAL_ALIGN_BASELINE\",\"is_placeholder\":false}}"
      + "        }]"
      + "      },{"
      + "        \"begin\":10,\"end\":15,\"type\":\"Table\","
      + "        \"property\":{\"table_property\":{\"table_width\":{\"width\":400,\"type\":\"TABLE_LAYOUT_TYPE_FIXED\"},\"horizontal_alignment_type\":\"TABLE_HORIZONTAL_ALIGNMENT_TYPE_CENTER\",\"table_layout\":\"TABLE_LAYOUT_TYPE_FIXED\"}},"
      + "        \"children\":[{"
      + "          \"begin\":10,\"end\":15,\"type\":\"TableRow\","
      + "          \"property\":{\"table_row_property\":{\"is_header\":true}},"
      + "          \"children\":[{"
      + "            \"begin\":10,\"end\":15,\"type\":\"TableCell\","
      + "            \"property\":{\"table_cell_property\":{\"table_cell_borders\":{\"top\":{\"color\":\"000000\",\"width\":3}},\"vertical_alignment\":\"VERTICAL_ALIGNMENT_TOP\"}}"
      + "          }]"
      + "        }]"
      + "      },{"
      + "        \"begin\":15,\"end\":20,\"type\":\"Drawing\","
      + "        \"property\":{\"drawing_property\":{"
      + "          \"inline_keyword\":{\"picture\":{\"uri\":\"https://example.com/inline.png\",\"relative_rect\":{\"left\":75000,\"top\":0,\"right\":0,\"bottom\":0},\"shape\":{\"transform\":{\"extent\":{\"cx\":100,\"cy\":200},\"rotation\":600000}}},\"addon\":{\"addon_id\":\"ADDON_1\",\"addon_source\":\"ADDON_SOURCE_TYPE_LATEX\"}},"
      + "          \"anchor\":{\"picture\":{\"uri\":\"https://example.com/anchor.png\",\"position_horizontal\":{\"pos_offset\":10,\"relative_from\":\"RELATIVE_FROM_HORIZONTAL_MARGIN\"},\"position_vertical\":{\"pos_offset\":20,\"relative_from\":\"RELATIVE_FROM_VERTICAL_MARGIN\"},\"wrap_none\":false,\"wrap_square\":{\"wrap_text\":\"WRAP_TEXT_BOTH_SIDES\"},\"wrap_top_and_bottom\":false,\"behind_doc\":false,\"allow_overlap\":true}},"
      + "          \"is_placeholder\":false"
      + "        }}"
      + "      }]"
      + "    }]"
      + "  }]"
      + "}}";
    when(cp.post("https://api.test/cgi-bin/wedoc/document/get", "{\"docid\":\"DOCID_123\"}"))
      .thenReturn(mockResponse);

    WxCpDocDocumentGetResult result = new WxCpOaWeDocServiceImpl(cp).documentGet("DOCID_123");

    verify(cp).post(eq("https://api.test/cgi-bin/wedoc/document/get"), eq("{\"docid\":\"DOCID_123\"}"));
    assertTrue(result.success());
    assertEquals(result.getVersion(), Long.valueOf(10L));
    WxCpDocDocumentGetResult.Node root = result.getDocument();
    assertEquals(root.getType(), WxCpDocDocumentGetResult.Node.TYPE_DOCUMENT);

    WxCpDocDocumentGetResult.Node section = root.getChildren().get(0).getChildren().get(0);
    assertEquals(section.getProperty().getSectionProperty().getPageSize().getOrientation(),
      "PAGE_ORIENTATION_PORTRAIT");
    assertEquals(section.getProperty().getSectionProperty().getPageMargins().getLeft(), Double.valueOf(90D));

    WxCpDocDocumentGetResult.Node paragraph = section.getChildren().get(0);
    assertEquals(paragraph.getProperty().getParagraphProperty().getNumberProperty().getNumberId(), "2");
    WxCpDocDocumentGetResult.Node textNode = paragraph.getChildren().get(0);
    assertEquals(textNode.getText(), "hello doc");
    assertTrue(textNode.getProperty().getRunProperty().getBold());
    assertEquals(textNode.getProperty().getRunProperty().getShading().getForegroundColor(), "FFFFFF");

    WxCpDocDocumentGetResult.Node table = section.getChildren().get(1);
    assertEquals(table.getProperty().getTableProperty().getTableWidth().getWidth(), Double.valueOf(400D));
    WxCpDocDocumentGetResult.Node row = table.getChildren().get(0);
    assertTrue(row.getProperty().getTableRowProperty().getIsHeader());
    WxCpDocDocumentGetResult.Node cell = row.getChildren().get(0);
    assertEquals(cell.getProperty().getTableCellProperty().getTableCellBorders().getTop().getWidth(),
      Long.valueOf(3L));

    WxCpDocDocumentGetResult.Node drawing = section.getChildren().get(2);
    WxCpDocDocumentGetResult.DrawingProperty dp = drawing.getProperty().getDrawingProperty();
    assertEquals(dp.getInlineKeyword().getAddon().getAddonSource(), "ADDON_SOURCE_TYPE_LATEX");
    assertEquals(dp.getInlineKeyword().getPicture().getShape().getTransform().getExtent().getCy(),
      Integer.valueOf(200));
    assertNotNull(dp.getAnchor().getPicture().getWrapSquareObject());
    assertEquals(dp.getAnchor().getPicture().getWrapSquareObject().getWrapText(), "WRAP_TEXT_BOTH_SIDES");
    assertNull(dp.getAnchor().getPicture().getWrapSquareFlag());
  }

  @Test
  public void shouldSupportBooleanWrapSquareFromDocExample() {
    String json = "{\"errcode\":0,\"errmsg\":\"ok\",\"version\":1,\"document\":{\"type\":\"Drawing\","
      + "\"property\":{\"drawing_property\":{\"anchor\":{\"picture\":{\"wrap_square\":false,\"wrap_none\":false}}}}}}";
    WxCpDocDocumentGetResult parsed = WxCpDocDocumentGetResult.fromJson(json);
    WxCpDocDocumentGetResult.AnchorPicture pic = parsed.getDocument().getProperty().getDrawingProperty()
      .getAnchor().getPicture();
    assertNull(pic.getWrapSquareObject());
    assertFalse(pic.getWrapSquareFlag());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankDocId() throws Exception {
    new WxCpOaWeDocServiceImpl(cp).documentGet("  ");
  }
}
