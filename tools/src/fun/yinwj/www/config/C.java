package fun.yinwj.www.config;

import fun.yinwj.www.utils.FileUtils;

import java.io.File;

public class C {


    public final static String rootPath;

    static {
        // * get .jar current path
        String path = FileUtils.getSrcPath();
        if (path == null || path.trim().isEmpty()) {
            path = "/Users/faddenyin/Run/t14z.github.io/tools";
        }
        rootPath = new File(path).getParent();
    }

    public final static String article = rootPath + "/article";
    public final static String css = rootPath + "/css";
    public final static String js = rootPath + "/js";
    public final static String README_MD = rootPath + "/README.md";
    public final static String INDEX_HTML = rootPath + "/index.html";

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


}

