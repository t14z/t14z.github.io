package fun.yinwj.www.command;

import fun.yinwj.www.function.ArticleHtmlGenerator;
import fun.yinwj.www.function.CopyStaticFile;
import fun.yinwj.www.function.DeleteOut;
import fun.yinwj.www.function.IndexGenerator;
import fun.yinwj.www.function.ReadmeGenerator;
import fun.yinwj.www.function.RecipesGenerator;
import fun.yinwj.www.function.TechGenerator;


public class Build {
    public void action() throws Exception {

        System.out.println("delete article css js README.md");
        new DeleteOut().action();

        System.out.println("copy js css");
        new CopyStaticFile().action();

        System.out.println("generate article html");
        new ArticleHtmlGenerator().action();

        System.out.println("generate index files");
        new IndexGenerator().action();

        System.out.println("generate tech page");
        new TechGenerator().action();

        System.out.println("generate recipes page");
        new RecipesGenerator().action();

        System.out.println("generate README.md");
        new ReadmeGenerator().action();

    }
}
