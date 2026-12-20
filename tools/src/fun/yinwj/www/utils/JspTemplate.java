package fun.yinwj.www.utils;

/**
 * JSP 模板读取工具。
 *
 * <p>页面模板为 .jsp，用 JSP EL 表达式 ${xxx} 作为替换标记位，完整页面顶部还带有
 * JSP page 指令。当前站点仍由生成器做字符串替换产出静态 HTML，因此读取模板时需要
 * 剥掉仅供动态站点使用的 JSP 指令和 JSP 注释，避免它们泄漏到 .html 产物里。</p>
 *
 * <p>将来迁移到 Tomcat/Servlet 时，page 指令由容器解析，${xxx} 由 request 作用域
 * 属性提供，模板无需再改标记位；生成器可整体退场。</p>
 */
public final class JspTemplate {

    private JspTemplate() {
    }

    /** 读取 .jsp 模板并返回可用于静态生成的模板字符串 */
    public static String read(String path) throws Exception {
        String s = FileUtils.readFile(path);
        // 去掉整行的 JSP 指令（连同该行换行符），静态 HTML 中不应出现 <%@ ... %>
        s = s.replaceAll("(?m)^\\s*<%@[^%]*%>[ \\t]*\\r?\\n", "");
        // 去掉 JSP 注释
        s = s.replaceAll("(?s)<%--.*?--%>", "");
        return s;
    }
}
