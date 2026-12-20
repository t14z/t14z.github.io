<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">

<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title} | blog.256.cool</title>
    <meta name="description" content="${title}" />

    <!-- Bootstrap -->
    <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/bootstrap/3.3.7/css/bootstrap.min.css">
    <!-- markdown 正文样式（在 Bootstrap 之后加载，覆盖默认排版） -->
    <link rel="stylesheet" href="../css/index.css">
    <style>
        body { background: #f6f8fa; }
        .navbar-brand { font-weight: 600; }
        .article-card { background: #fff; border: 1px solid #e1e4e8; border-radius: 6px; padding: 30px 36px; box-shadow: 0 1px 3px rgba(27,31,35,.06); }
        .article-header { border-bottom: 1px solid #eaecef; padding-bottom: 16px; margin-bottom: 24px; }
        .article-header h1 { font-size: 30px; font-weight: 700; margin: 0 0 8px; line-height: 1.3; }
        #title { font-size: 38px; }
        .article-meta { color: #586069; font-size: 13px; }
        .markdown-body img { max-width: 100%; height: auto; }
        .markdown-body pre { background: #f6f8fa; border-radius: 6px; padding: 16px; overflow: auto; }
        .markdown-body table { width: 100%; border: 1px solid #dfe2e5; margin: 16px 0; }
        .markdown-body th, .markdown-body td { border: 1px solid #dfe2e5; padding: 6px 13px; }
        .markdown-body th { background: #f6f8fa; }
        .markdown-body blockquote { border-left: 4px solid #dfe2e5; padding: 0 16px; color: #6a737d; margin: 16px 0; }
        .footer { color: #6a737d; font-size: 12px; text-align: right; margin-top: 32px; padding-top: 16px; border-top: 1px solid #eaecef; }

        /* ===== 响应式修复：本段在内联 <style> 最后加载，优先级最高 =====
           问题：article/css/index.css 是整份 GitHub markdown 样式，其中
           .container { width: 980px } 为固定宽度，覆盖了 Bootstrap 的响应式
           .container，手机上页面被撑宽到 980px，必须左右滑动才能看完。
           下面把它改回响应式宽度，并兜底所有可能撑破视口的元素。 */
        html, body { max-width: 100%; overflow-x: hidden; }
        /* 覆盖 markdown CSS 的死宽 .container { width:980px }，恢复 Bootstrap 原生响应式栅格。
           导航栏 .container 与首页完全一致（宽屏 1170px），不受正文加宽影响。 */
        .container { width: auto; padding-right: 15px; padding-left: 15px; }
        @media (min-width: 768px) { .container { width: 750px; } }
        @media (min-width: 992px) { .container { width: 970px; } }
        @media (min-width: 1200px) { .container { width: 1170px; } }
        /* 正文容器单独放宽：导航栏不带此类，故保持 1170px 与首页一致 */
        @media (min-width: 992px) { .container.article-container { width: auto; max-width: 1600px; } }
        /* 栅格列在窄屏不留死宽 */
        .row { margin-right: -15px; margin-left: -15px; }
        [class*="col-"] { box-sizing: border-box; }
        /* 正文容器：限制任何子元素都不会超出卡片 */
        .article-card, .markdown-body { max-width: 100%; box-sizing: border-box; }
        /* 图片、表格、代码块一律限制在容器内并在必要时横向滚动（而非撑破页面） */
        .markdown-body img { max-width: 100% !important; height: auto; box-sizing: border-box; }
        .markdown-body pre, .markdown-body .highlight pre {
            max-width: 100%; overflow-x: auto; -webkit-overflow-scrolling: touch; word-wrap: normal;
        }
        .markdown-body table { display: block; max-width: 100%; width: 100%; overflow-x: auto; -webkit-overflow-scrolling: touch; }
        /* 长连续文本（长链接、无空格代码）强制换行，避免撑宽 */
        .markdown-body p, .markdown-body li, .markdown-body td, .markdown-body th,
        .markdown-body dd, .markdown-body dt {
            overflow-wrap: break-word; word-wrap: break-word; word-break: break-word;
        }
        .markdown-body a { overflow-wrap: anywhere; word-break: break-all; }
        /* 行内代码允许换行 */
        .markdown-body code, .markdown-body tt { overflow-wrap: break-word; word-break: break-word; }

        @media (max-width: 767px) {
            .article-card { padding: 20px 14px; }
            .article-header h1 { font-size: 24px; word-break: break-word; }
            #title { font-size: 30px; }
            /* 手机上有固定的顶部导航(约50px)，收紧留白 */
            .container { padding-right: 12px; padding-left: 12px; }
        }
    </style>
</head>

<body>
    ${navbar}

    <div class="container article-container" style="margin-top:80px; margin-bottom:60px;">
        <div class="row">
            <div class="col-md-10 col-md-offset-1">
                <div class="article-card markdown-body">
                    <div class="article-header">
                        <h1 id="title">${title}</h1>
                    </div>
                    ${content}
                </div>
                <div class="footer">This site is open source.</div>
            </div>
        </div>
    </div>

    <!-- 移动端导航栏的展开/收起依赖 Bootstrap 的 collapse 插件，而它强依赖 jQuery -->
    <!-- 加载顺序：jQuery -> Bootstrap -> anchor.js，不能颠倒 -->
    <script src="https://cdn.bootcdn.net/ajax/libs/jquery/1.12.4/jquery.min.js"></script>
    <!-- CDN 失败时回退到本地 jQuery（文章页位于 article/{id}/，故相对路径为 ../../js/） -->
    <script>window.jQuery || document.write('<script src="../../js/jquery.min.js"><\/script>')</script>
    <script src="https://cdn.bootcdn.net/ajax/libs/bootstrap/3.3.7/js/bootstrap.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/anchor-js/4.1.0/anchor.min.js"
        integrity="sha256-lZaRhKri35AyJSypXXs4o6OPFTbTmUoltBbDCbdzegg=" crossorigin="anonymous"></script>
    <script>anchors.add();</script>
</body>

</html>
