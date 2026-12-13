package fun.yinwj.www.function;

import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.FileUtils;

/**
 * 生成家常菜谱页 recipes.html。
 *
 * <p>读取 template/recipes.tp.html，注入公共导航栏（食谱页位于站点根目录，
 * base 为空），输出到站点根目录。这样导航栏只在 nav.tp.html 维护一份。</p>
 */
public class RecipesGenerator {

    public void action() throws Exception {
        String pageTemplate = FileUtils.readFile(C.template_recipes_tp_html);
        String html = NavGenerator.inject(pageTemplate, "");
        FileUtils.writeFile(C.RECIPES_HTML, html);
    }
}
