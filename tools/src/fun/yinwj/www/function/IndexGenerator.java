package fun.yinwj.www.function;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fun.yinwj.www.bean.Article;
import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.DateUtils;
import fun.yinwj.www.utils.FileUtils;
import fun.yinwj.www.utils.JspTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 生成博客首页 index.html（文章列表页）。
 *
 * <p>扫描 data 目录下每篇文章的 info.json，按目录编号排序后，用
 * template/index.item.jsp 生成列表项，再填充到 template/index.jsp
 * 的 ${content} 标记位，输出到站点根目录 index.html。</p>
 *
 * <p>列表项链接为 article/{id}/index.html，与 ArticleHtmlGenerator 生成的
 * 文章页一一对应；过滤规则也与其保持一致（跳过 ignore 目录）。</p>
 */
public class IndexGenerator {

    private final List<Article> articles = new ArrayList<>();
    private final Gson gson = new GsonBuilder().setDateFormat(DateUtils.dateStringType2).create();

    private String pageTemplate;
    private String itemTemplate;

    public void action() throws Exception {
        generate(C.template_index_jsp, C.INDEX_HTML);
    }

    /**
     * 生成文章列表页。
     *
     * @param pageTemplatePath 页面模板路径
     * @param outputPath       输出文件路径
     */
    public void generate(String pageTemplatePath, String outputPath) throws Exception {
        generate(pageTemplatePath, outputPath, null);
    }

    /**
     * 生成文章列表页，可按分类循环筛选。
     *
     * @param pageTemplatePath 页面模板路径
     * @param outputPath       输出文件路径
     * @param category         只列出该分类的文章；为 null 时列出全部（首页/全站归档）
     */
    public void generate(String pageTemplatePath, String outputPath, String category) throws Exception {
        pageTemplate = JspTemplate.read(pageTemplatePath);
        itemTemplate = JspTemplate.read(C.template_index_item_jsp);

        File dataDir = new File(C.data);
        File[] list = dataDir.listFiles();
        if (list != null) {
            scanDirectory(list, category);
        }

        Collections.sort(articles, new ArticleComparator());

        StringBuilder sb = new StringBuilder();
        for (Article a : articles) {
            String datetime = a.datetime == null ? "" : DateUtils.dateToString(a.datetime, DateUtils.dateStringType2);
            sb.append(itemTemplate
                    .replace("${title}", a.title)
                    .replace("${id}", a.id)
                    .replace("${datetime}", datetime));
        }

        // 分类页暂无文章时给出明确空态提示，避免页面一片空白像是没生成
        if (sb.length() == 0 && category != null) {
            String label = "recipes".equalsIgnoreCase(category) ? "家常便饭" : "技术工作";
            sb.append("<div class=\"row\"><div class=\"col-md-12\">")
                    .append("<div class=\"alert alert-info\" style=\"margin-bottom: 0;\">")
                    .append("<strong>").append(label).append("</strong>　暂无文章，欢迎稍后回来看看。")
                    .append("</div></div></div>");
        }

        // 注入公共导航栏：页面位于站点根目录，链接前缀为空
        String html = NavGenerator.inject(pageTemplate, "");
        FileUtils.writeFile(outputPath, html.replace("${content}", sb.toString()));
    }

    /** 递归扫描 data 目录，过滤规则与 ArticleHtmlGenerator 一致；category 非空时只收录该分类 */
    private void scanDirectory(File[] list, String category) throws Exception {
        for (File f : list) {
            if (!f.isDirectory()) {
                continue;
            }
            String[] parts = f.getName().split("_");
            File[] sub = f.listFiles();

            if (parts.length <= 1) {
                if (sub != null) {
                    scanDirectory(sub, category);
                }
                continue;
            }
            if (parts.length > 2 && "ignore".equals(parts[2])) {
                continue;
            }

            File infoFile = new File(f, "info.json");
            if (!infoFile.exists()) {
                if (sub != null) {
                    scanDirectory(sub, category);
                }
                continue;
            }

            Article article = gson.fromJson(FileUtils.readFile(infoFile), Article.class);
            String articleCategory = article.category == null || article.category.isBlank()
                    ? "tech" : article.category.trim();
            if (category == null || category.equalsIgnoreCase(articleCategory)) {
                article.number = parts[0];
                article.title = parts[1];
                articles.add(article);
            }

            if (sub != null) {
                scanDirectory(sub, category);
            }
        }
    }

    /** 按目录编号数值升序排序，与 ReadmeGenerator 保持一致 */
    private static class ArticleComparator implements Comparator<Article> {
        @Override
        public int compare(Article a1, Article a2) {
            try {
                return Long.compare(Long.parseLong(a1.number), Long.parseLong(a2.number));
            } catch (NumberFormatException e) {
                return a1.number.compareTo(a2.number);
            }
        }
    }
}
