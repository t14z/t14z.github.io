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
 * 生成博客首页 index.html（参考 Mundana 风格的图文推荐页）。
 *
 * <p>只展示 info.json 中 recommend=true 的文章，不区分技术/食谱分类，
 * 统一放入一个推荐区。每条 Item 取文章 image 目录下最多 3 张图片
 * （有几张显示几张，不补占位），以正方形图块由 CSS 排布。</p>
 *
 * <p>导航栏沿用公共 nav 模板，保持不变；完整文章列表由 tech.html 承载。</p>
 */
public class HomeGenerator {

    private static final String[] IMAGE_EXT = {".jpg", ".jpeg", ".png", ".webp", ".gif"};
    /** 每个 Item 最多显示的图片数 */
    private static final int MAX_IMAGES = 3;

    private final Gson gson = new GsonBuilder().setDateFormat(DateUtils.dateStringType2).create();
    private final List<Article> articles = new ArrayList<>();

    private String pageTemplate;
    private String itemTemplate;

    public void action() throws Exception {
        pageTemplate = JspTemplate.read(C.template_home_jsp);
        itemTemplate = JspTemplate.read(C.template_home_item_jsp);

        File dataDir = new File(C.data);
        File[] list = dataDir.listFiles();
        if (list != null) {
            scanDirectory(list);
        }

        Collections.sort(articles, new ArticleComparator());

        String itemsHtml = renderItems(articles);
        String empty = articles.isEmpty() ? emptyBox("暂无推荐内容。") : "";

        // 注入公共导航栏：首页位于站点根目录，base 为空
        String html = NavGenerator.inject(pageTemplate, "");
        html = html.replace("${items}", itemsHtml)
                .replace("${empty}", empty);

        FileUtils.writeFile(C.INDEX_HTML, html);
    }

    /** 递归扫描 data 目录，过滤规则与 ArticleHtmlGenerator 一致，仅收集 recommend=true 的文章 */
    private void scanDirectory(File[] list) throws Exception {
        for (File f : list) {
            if (!f.isDirectory()) {
                continue;
            }
            String[] parts = f.getName().split("_");
            File[] sub = f.listFiles();

            if (parts.length <= 1) {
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
                if (sub != null) {
                    scanDirectory(sub);
                }
                continue;
            }

            Article article = gson.fromJson(FileUtils.readFile(infoFile), Article.class);
            article.number = parts[0];
            article.title = parts[1];

            if (article.recommend) {
                article.covers = firstImages(new File(f, "image"), MAX_IMAGES);
                articles.add(article);
            }

            if (sub != null) {
                scanDirectory(sub);
            }
        }
    }

    /** 返回 image 目录下最多 limit 张图片文件名（按名称排序）；无图返回空列表，不补占位 */
    private List<String> firstImages(File imageDir, int limit) {
        List<String> all = new ArrayList<>();
        if (imageDir == null || !imageDir.isDirectory()) {
            return all;
        }
        File[] files = imageDir.listFiles();
        if (files == null) {
            return all;
        }
        for (File file : files) {
            String lower = file.getName().toLowerCase();
            for (String ext : IMAGE_EXT) {
                if (lower.endsWith(ext)) {
                    all.add(file.getName());
                    break;
                }
            }
        }
        Collections.sort(all);
        int end = Math.min(limit, all.size());
        return new ArrayList<>(all.subList(0, end));
    }

    /** 渲染全部 Item */
    private String renderItems(List<Article> articles) {
        StringBuilder sb = new StringBuilder();
        for (Article a : articles) {
            String datetime = a.datetime == null ? "" : DateUtils.dateToString(a.datetime, DateUtils.dateStringType2);
            sb.append(itemTemplate
                    .replace("${id}", a.id)
                    .replace("${title}", a.title)
                    .replace("${datetime}", datetime)
                    .replace("${gallery}", renderGallery(a)));
        }
        return sb.toString();
    }

    /**
     * 渲染图片画廊：covers 里有几张图就渲染几个图位（不补占位，
     * 最多 3 张已在探测阶段截断）；路径在构造时即拼好真实文章 id。
     */
    private String renderGallery(Article a) {
        List<String> covers = a.covers == null ? Collections.<String>emptyList() : a.covers;
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"home-card-gallery\">");
        for (String cover : covers) {
            if (cover == null || cover.trim().isEmpty()) {
                continue;
            }
            String url = "article/" + a.id + "/image/" + cover;
            sb.append("<div class=\"home-card-img\" style=\"background-image:url(")
                    .append(url)
                    .append(")\"></div>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String emptyBox(String message) {
        return "<div class=\"home-empty\">" + message + "</div>";
    }

    /** 按目录编号数值升序排序 */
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
