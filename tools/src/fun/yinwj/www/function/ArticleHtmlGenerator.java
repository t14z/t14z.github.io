package fun.yinwj.www.function;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.options.MutableDataSet;
import fun.yinwj.www.bean.Article;
import fun.yinwj.www.config.C;
import fun.yinwj.www.utils.DateUtils;
import fun.yinwj.www.utils.FileUtils;
import fun.yinwj.www.utils.JspTemplate;

import java.io.File;
import java.util.Arrays;

/**
 * 根据 data 目录下的 Markdown 文章生成静态 HTML 页面。
 *
 * <p>取代旧的 CopyArticle：不再把 markdown 原文塞进模板，而是用 flexmark 的
 * GFM 扩展（表格、删除线、自动链接）把 markdown 真正渲染为 HTML，再套用
 * template/article/index.jsp 页面模板（JSP EL 标记位），输出 index.html。</p>
 */
public class ArticleHtmlGenerator {

    private final Gson gson = new GsonBuilder().setDateFormat(DateUtils.dateStringType2).create();
    private final Parser parser;
    private final HtmlRenderer renderer;
    private final String pageTemplate;
    private final String navbarHtml;

    public ArticleHtmlGenerator() throws Exception {
        // flexmark 0.42.6 使用 MutableDataSet + DataKey 配置扩展
        MutableDataSet options = new MutableDataSet();
        options.set(Parser.EXTENSIONS, Arrays.asList(
                TablesExtension.create(),
                StrikethroughExtension.create(),
                AutolinkExtension.create()));
        parser = Parser.builder(options).build();
        renderer = HtmlRenderer.builder(options).build();
        pageTemplate = JspTemplate.read(C.template_article_index_jsp);
        // 文章页位于 article/{id}/ 下，导航链接需回退两级；所有文章页共用，渲染一次即可
        navbarHtml = NavGenerator.render("../../");
    }

    public void action() throws Exception {
        File dataDir = new File(C.data);
        File[] list = dataDir.listFiles();
        if (list == null) {
            return;
        }
        scanDirectory(list);
    }

    /** 递归扫描 data 目录，处理每个符合「编号_标题」命名的文章目录 */
    private void scanDirectory(File[] list) throws Exception {
        for (File f : list) {
            if (!f.isDirectory()) {
                continue;
            }
            String[] parts = f.getName().split("_");
            if (parts.length <= 1) {
                // 非文章目录，仍继续向内查找
                File[] sub = f.listFiles();
                if (sub != null) {
                    scanDirectory(sub);
                }
                continue;
            }
            if (parts.length > 2 && "ignore".equals(parts[2])) {
                continue;
            }

            File infoFile = new File(f, "info.json");
            if (!infoFile.exists()) {
                File[] sub = f.listFiles();
                if (sub != null) {
                    scanDirectory(sub);
                }
                continue;
            }

            Article article = gson.fromJson(FileUtils.readFile(infoFile), Article.class);
            article.number = parts[0];
            article.title = parts[1];

            String sourceDir = f.getAbsolutePath();
            String targetDir = C.article + "/" + article.id;
            generateArticle(sourceDir, targetDir, article);

            // 目录内可能还有子目录文章，继续递归
            File[] sub = f.listFiles();
            if (sub != null) {
                File[] childDirs = sub;
                scanDirectory(childDirs);
            }
        }
    }

    /** 生成单篇文章：复制资源文件，并把 readme.md 渲染为 index.html */
    private void generateArticle(String src, String des, Article article) throws Exception {
        File sourceDir = new File(src);
        File target = new File(des);
        if (!target.exists()) {
            target.mkdirs();
        }

        File[] files = sourceDir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                // 文章内的图片等子目录原样复制
                FileUtils.copyDir(f.getPath(), des + "/" + f.getName());
                continue;
            }
            String name = f.getName();
            String lower = name.toLowerCase();
            if (lower.equals("readme.md") || lower.equals("index.md")) {
                String markdown = FileUtils.readFile(f);
                String bodyHtml = renderer.render(parser.parse(markdown));
                String html = buildPage(bodyHtml, article);
                FileUtils.writeFile(des + "/index.html", html);
            } else {
                FileUtils.copyFile(f.getPath(), des + "/" + name);
            }
        }
    }

    /** 套用页面模板，替换 JSP EL 标记位（导航栏、标题、正文） */
    private String buildPage(String bodyHtml, Article article) {
        return pageTemplate
                .replace("${navbar}", navbarHtml)
                .replace("${title}", article.title)
                .replace("${content}", bodyHtml);
    }
}
