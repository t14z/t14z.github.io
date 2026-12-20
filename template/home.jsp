<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">

<head>
    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="format-detection" content="telephone=yes">
    <meta name="baidu-site-verification" content="xjJVwPCw94" />
    <meta name="description" content="尹伟杰的BLOG - 精选推荐内容">
    <meta name="author" content="yinweijie,尹伟杰">
    <meta name="Keywords" content="尹伟杰,技术,Android,Java,Spring,推荐">

    <title>尹伟杰的BLOG</title>

    <!-- Bootstrap core CSS -->
    <link href="https://cdn.bootcdn.net/ajax/libs/bootstrap/3.3.7/css/bootstrap.min.css" rel="stylesheet">

    <!-- IE10 viewport hack for Surface/desktop Windows 8 bug -->
    <link href="https://v3.bootcss.com/assets/css/ie10-viewport-bug-workaround.css" rel="stylesheet">

    <!-- HTML5 shim and Respond.js for IE8 support of HTML5 elements and media queries -->
    <!--[if lt IE 9]>
      <script src="https://cdn.bootcdn.net/ajax/libs/html5shiv/3.7.3/html5shiv.min.js"></script>
      <script src="https://cdn.bootcdn.net/ajax/libs/respond.js/1.4.2/respond.min.js"></script>
    <![endif]-->

    <link href="css/index.css" rel="stylesheet">
    <link href="css/home.css" rel="stylesheet">
</head>

<body>

    ${navbar}

    <div class="container home-main">
        <div class="row">
            <div class="col-md-10 col-md-offset-1">

                <section class="home-section">
                    <div class="row">
                        ${items}
                    </div>
                    ${empty}
                </section>

            </div>
        </div>
    </div>

    <footer class="home-footer">
        <div class="container">
            <p>&copy; 尹伟杰的BLOG</p>
        </div>
    </footer>

    <!-- Bootstrap core JavaScript
    ================================================== -->
    <!-- 放在文档末尾以加快加载；移动端导航栏的展开/收起依赖 collapse 插件 -->
    <!-- 加载顺序：jQuery -> Bootstrap -> 页面脚本，不能颠倒 -->
    <script src="https://cdn.bootcdn.net/ajax/libs/jquery/1.12.4/jquery.min.js"></script>
    <!-- CDN 失败时回退到本地 jQuery，保证导航栏仍能展开 -->
    <script>window.jQuery || document.write('<script src="js/jquery.min.js"><\/script>')</script>
    <script src="https://cdn.bootcdn.net/ajax/libs/bootstrap/3.3.7/js/bootstrap.min.js"></script>
    <script src="https://v3.bootcss.com/assets/js/ie10-viewport-bug-workaround.js"></script>
    <script src="js/index.js"></script>
</body>

</html>
