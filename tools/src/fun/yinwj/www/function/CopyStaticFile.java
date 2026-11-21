package fun.yinwj.www.function;

import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.FileUtils;

public class CopyStaticFile {
    public void action() throws Exception {
        FileUtils.copyDir(C.template_css, C.css);
        FileUtils.copyDir(C.template_js, C.js);
        // 文章页的样式/脚本（模板引用 ../css/index.css），DeleteOut 会删掉 article 目录，需重新复制
        FileUtils.copyDir(C.template_article_css, C.article + "/css");
        FileUtils.copyDir(C.template_article_js, C.article + "/js");

    }

}
