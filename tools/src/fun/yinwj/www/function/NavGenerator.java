package fun.yinwj.www.function;

import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.FileUtils;

/**
 * 公共导航栏渲染器。
 *
 * <p>导航栏 HTML 只维护在 template/nav.tp.html 一份，页面模板中用 {navbar}
 * 占位符引用。不同层级的页面传入不同的 {base} 前缀即可：
 * 首页在站点根目录，base 为空；文章页在 article/{id}/ 下，base 为 "../../"。</p>
 */
public final class NavGenerator {

    private NavGenerator() {
    }

    /**
     * @param base 链接相对路径前缀，如 ""（首页）或 "../../"（文章页）
     * @return 渲染后的导航栏 HTML
     */
    public static String render(String base) throws Exception {
        String nav = FileUtils.readFile(C.template_nav_tp_html);
        if (base == null) {
            base = "";
        }
        return nav.replace("{base}", base);
    }

    /**
     * 把页面模板中的 {navbar} 占位符替换为对应层级的导航栏。
     */
    public static String inject(String pageTemplate, String base) throws Exception {
        return pageTemplate.replace("{navbar}", render(base));
    }
}
