// 代码生成时间: 2025-09-23 06:35:58
import io.javalin.Javalin;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class WebContentScraper {

    // 主方法，程序入口
    public static void main(String[] args) {
        Javalin app = Javalin.create().start(7000); // 启动Javalin服务器
        app.get("/scrape/:url", ctx -> {
            String url = ctx.pathParam("url"); // 从URL路径中获取网页地址
            scrapeWebContent(url).ifPresent(html -> ctx.result(html)); // 调用抓取方法并返回结果
        });
    }

    // 抓取网页内容的方法
    private static String scrapeWebContent(String urlString) {
        try {
            URL url = new URL(urlString); // 创建URL对象
            Document doc = Jsoup.connect(urlString).get(); // 使用Jsoup连接并获取网页文档
            return doc.toString(); // 返回整个网页的HTML文档
        } catch (IOException e) {
            e.printStackTrace(); // 打印错误堆栈信息
            return null; // 发生异常时返回null
        }
    }
}
