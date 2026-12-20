package fun.yinwj.www.config;

import fun.yinwj.www.utils.FileUtils;

import java.io.File;

public class C {


    public final static String rootPath;

    static {
        // * get .jar current path
        String path = FileUtils.getSrcPath();
        if (path == null || path.trim().isEmpty()) {
            path = "/t14z.github.io/tools";
        }
        rootPath = new File(path).getParent();
    }

    public final static String article = rootPath + "/article";
    public final static String css = rootPath + "/css";
    public final static String js = rootPath + "/js";
    public final static String README_MD = rootPath + "/README.md";
    public final static String INDEX_HTML = rootPath + "/index.html";
    public final static String TECH_HTML = rootPath + "/tech.html";
    public final static String RECIPES_HTML = rootPath + "/recipes.html";

    public final static String data = rootPath + "/data";

    public final static String template = rootPath + "/template";
    public final static String template_css = rootPath + "/template/css";
    public final static String template_js = rootPath + "/template/js";
    public final static String template_readme_tp_md = C.rootPath + "/template/README.tp.md";
    public final static String template_readme_item_tp_md = C.rootPath + "/template/README.item.tp.md";
    public final static String template_article_css = C.rootPath + "/template/article/css";
    public final static String template_article_js = C.rootPath + "/template/article/js";
    public final static String template_article_readme_tp_md = C.rootPath + "/template/article/readme.tp.md";
    public final static String template_article_index_tp_html = C.rootPath + "/template/article/index.tp.html";
    public final static String template_index_tp_html = C.rootPath + "/template/index.tp.html";
    public final static String template_index_item_tp_html = C.rootPath + "/template/index.item.tp.html";
    /** 公共导航栏模板：由 NavGenerator 按页面层级替换 {base} 后注入各页面 */
    public final static String template_nav_tp_html = C.rootPath + "/template/nav.tp.html";
    /** 首页模板（Mundana 风格图文推荐页） */
    public final static String template_home_tp_html = C.rootPath + "/template/home.tp.html";
    /** 首页推荐 Item 模板 */
    public final static String template_home_item_tp_html = C.rootPath + "/template/home.item.tp.html";
    /** 技术工作页模板 */
    public final static String template_tech_tp_html = C.rootPath + "/template/tech.tp.html";
    /** 家常菜谱页模板 */
    public final static String template_recipes_tp_html = C.rootPath + "/template/recipes.tp.html";


}

