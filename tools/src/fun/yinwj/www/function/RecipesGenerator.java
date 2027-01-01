package fun.yinwj.www.function;

import fun.yinwj.www.config.C;

/**
 * 生成家常便饭页 recipes.html（菜谱文章归档）。
 *
 * <p>复用 IndexGenerator 的文章扫描、按分类循环、排序、列表项渲染与导航栏注入逻辑，
 * 只列出 info.json 中 category=recipes 的文章，填充到 template/recipes.jsp 的
 * ${content} 标记位。这样在后台新增「家常便饭」分类的文章并重新生成静态网站后，
 * 该页面会自动出现新文章，不再是写死的占位内容。</p>
 */
public class RecipesGenerator {

    public void action() throws Exception {
        new IndexGenerator().generate(C.template_recipes_jsp, C.RECIPES_HTML, "recipes");
    }
}
