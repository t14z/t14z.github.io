package fun.yinwj.www.function;

import fun.yinwj.www.config.C;

/**
 * 生成技术工作页 tech.html（技术文章归档）。
 *
 * <p>内容与首页文章列表一致，复用 IndexGenerator 的文章扫描、排序、列表项渲染
 * 与导航栏注入逻辑，仅页面模板与输出路径不同。这样导航栏的"技术工作"不再
 * 指向首页，而是有自己独立的落地页。</p>
 */
public class TechGenerator {

    public void action() throws Exception {
        new IndexGenerator().generate(C.template_tech_jsp, C.TECH_HTML, "tech");
    }
}
