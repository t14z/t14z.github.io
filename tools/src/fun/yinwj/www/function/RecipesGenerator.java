package fun.yinwj.www.function;

import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.FileUtils;
import fun.yinwj.www.utils.JspTemplate;

/**
 * 生成家常菜谱页 recipes.html。
 *
 * <p>读取 template/recipes.jsp，注入公共导航栏（食谱页位于站点根目录，
 * base 为空），输出到站点根目录。这样导航栏只在 nav.jsp 维护一份。</p>
 */
public class RecipesGenerator {

    public void action() throws Exception {
        String pageTemplate = JspTemplate.read(C.template_recipes_jsp);
        String html = NavGenerator.inject(pageTemplate, "");
        FileUtils.writeFile(C.RECIPES_HTML, html);
    }
}
