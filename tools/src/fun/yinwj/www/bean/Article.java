package fun.yinwj.www.bean;

import java.util.Date;
import java.util.List;

public class Article {

    public String id;
    public String title;
    public Date datetime;
    public String number;
    /** 文章分类：tech / recipes */
    public String category;
    /** 是否推荐到首页（首页只展示 recommend=true 的文章） */
    public boolean recommend;
    /** 首页推荐卡片图片文件名列表（全部图片，由 HomeGenerator 探测 image 目录填入，非 json 字段） */
    public List<String> covers;
}
