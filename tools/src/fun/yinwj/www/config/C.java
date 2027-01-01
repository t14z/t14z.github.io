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
    public final static String template_article_index_jsp = C.rootPath + "/template/article/index.jsp";
    public final static String template_index_jsp = C.rootPath + "/template/index.jsp";
    public final static String template_index_item_jsp = C.rootPath + "/template/index.item.jsp";
    /** 公共导航栏模板：由 NavGenerator 按页面层级替换 ${base}、按 data/nav.json 渲染 ${navItems} 后注入各页面 */
    public final static String template_nav_jsp = C.rootPath + "/template/nav.jsp";
    /** 公共导航项模板（单个 <li>）：后台 NavService 与生成器共用同一份，占位符 ${base} ${url} ${title} */
    public final static String template_nav_item_jsp = C.rootPath + "/template/nav-item.jsp";
    /** 导航数据文件：与后台管理共用一份 JSON */
    public final static String nav_json = C.data + "/nav.json";
    /** 首页模板（Mundana 风格图文推荐页） */
    public final static String template_home_jsp = C.rootPath + "/template/home.jsp";
    /** 首页推荐 Item 模板 */
    public final static String template_home_item_jsp = C.rootPath + "/template/home.item.jsp";
    /** 技术工作页模板 */
    public final static String template_tech_jsp = C.rootPath + "/template/tech.jsp";
    /** 家常菜谱页模板 */
    public final static String template_recipes_jsp = C.rootPath + "/template/recipes.jsp";


}

