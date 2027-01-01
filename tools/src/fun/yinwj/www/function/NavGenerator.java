package fun.yinwj.www.function;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.FileUtils;
import fun.yinwj.www.utils.JspTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 公共导航栏渲染器。
 *
 * <p>导航栏骨架只维护在 template/nav.jsp 一份，导航项只维护在 template/nav-item.jsp 一份，
 * 导航数据只维护在 data/nav.json 一份；后台管理（NavService）也读取同一份 nav-item.jsp 模板。
 * 页面模板中用 JSP EL 标记位 ${navbar} 引用。不同层级的页面传入不同的 ${base} 前缀即可：
 * 首页在站点根目录，base 为空；文章页在 article/{id}/ 下，base 为 "../../"。</p>
 */
public final class NavGenerator {

    private static final String ITEM_INDENT = "                    ";
    private static final String DEFAULT_ITEM_TEMPLATE = "<li><a href=\"${base}${url}\">${title}</a></li>";

    private NavGenerator() {
    }

    /**
     * @param base 链接相对路径前缀，如 ""（首页）或 "../../"（文章页）
     * @return 渲染后的导航栏 HTML
     */
    public static String render(String base) throws Exception {
        String nav = JspTemplate.read(C.template_nav_jsp);
        if (base == null) {
            base = "";
        }
        if (nav.contains("${navItems}")) {
            nav = nav.replace("${navItems}", renderItems(base));
        }
        return nav.replace("${base}", base);
    }

    /** 按 data/nav.json 的数据、用 template/nav-item.jsp 渲染所有可见导航项 */
    public static String renderItems(String base) throws Exception {
        List<JsonObject> items = readItems();
        if (items == null) {
            // nav.json 不存在时回退到默认项，与后台 NavService.defaults() 保持一致
            items = new ArrayList<>();
            items.add(defaultItem("tech", "技术工作", "tech.html"));
            items.add(defaultItem("recipes", "家常便饭", "recipes.html"));
            items.add(defaultItem("about", "关于我", "about.html"));
        }
        String tpl = readItemTemplate();
        StringBuilder sb = new StringBuilder();
        for (JsonObject o : items) {
            if (o.has("visible") && !o.get("visible").isJsonNull() && !o.get("visible").getAsBoolean()) {
                continue;
            }
            String key = str(o, "key");
            String title = str(o, "title");
            if (title.isEmpty()) title = key;
            String url = str(o, "url");
            if (url.isEmpty()) url = key + ".html";
            if (title.isEmpty() || url.isEmpty()) continue;
            String line = tpl.replace("${base}", base == null ? "" : base)
                    .replace("${url}", escapeHtml(url))
                    .replace("${title}", escapeHtml(title));
            sb.append(ITEM_INDENT).append(line.trim()).append('\n');
        }
        return sb.toString();
    }

    /** 把页面模板中的 ${navbar} 标记位替换为对应层级的导航栏。 */
    public static String inject(String pageTemplate, String base) throws Exception {
        return pageTemplate.replace("${navbar}", render(base));
    }

    /** 读取 data/nav.json 的 items；文件不存在或解析失败返回 null（调用方回退默认值） */
    private static List<JsonObject> readItems() {
        try {
            File f = new File(C.nav_json);
            if (!f.isFile()) return null;
            String json = FileUtils.readFile(f.getAbsolutePath());
            if (json == null || json.trim().isEmpty()) return null;
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) return null;
            JsonObject obj = root.getAsJsonObject();
            if (!obj.has("items") || !obj.get("items").isJsonArray()) return null;
            JsonArray arr = obj.getAsJsonArray("items");
            List<JsonObject> list = new ArrayList<>();
            for (JsonElement el : arr) {
                if (el != null && el.isJsonObject()) list.add(el.getAsJsonObject());
            }
            return list;
        } catch (Exception e) {
            return null;
        }
    }

    /** 单项模板：优先读取 template/nav-item.jsp，缺失时用内置默认行 */
    private static String readItemTemplate() {
        try {
            File f = new File(C.template_nav_item_jsp);
            if (f.isFile()) {
                String s = JspTemplate.read(f.getAbsolutePath());
                if (s != null && !s.trim().isEmpty()) return s.trim();
            }
        } catch (Exception ignored) {
        }
        return DEFAULT_ITEM_TEMPLATE;
    }

    private static JsonObject defaultItem(String key, String title, String url) {
        JsonObject o = new JsonObject();
        o.addProperty("key", key);
        o.addProperty("title", title);
        o.addProperty("url", url);
        o.addProperty("visible", true);
        return o;
    }

    private static String str(JsonObject o, String key) {
        if (!o.has(key) || o.get(key).isJsonNull()) return "";
        try {
            return o.get(key).getAsString().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
