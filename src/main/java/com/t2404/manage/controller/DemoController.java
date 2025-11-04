package com.t2404.manage.controller;

import com.t2404.manage.entity.Article;
import com.t2404.manage.repository.ArticleRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping(path = "api/v1/demo")
public class DemoController {

    @Autowired
    private ArticleRepository articleRepository;

    // Chuẩn hoá URL để tránh trùng lặp
    private String normalizeUrl(String url) {
        if (url == null || !url.startsWith("https://vnexpress.net/")) return null;
        url = url.split("#")[0].split("\\?")[0]; // bỏ anchor, query
        if (url.endsWith("/")) url = url.substring(0, url.length() - 1);
        return url;
    }

    @GetMapping("/crawl-vnexpress")
    public String crawlVnExpress(@RequestParam(defaultValue = "5000") int limit) {
        String[] categories = {
                "https://vnexpress.net/thoi-su",
                "https://vnexpress.net/the-gioi",
                "https://vnexpress.net/kinh-doanh",
                "https://vnexpress.net/giai-tri",
                "https://vnexpress.net/the-thao",
                "https://vnexpress.net/phap-luat",
                "https://vnexpress.net/giao-duc",
                "https://vnexpress.net/suc-khoe",
                "https://vnexpress.net/doi-song",
                "https://vnexpress.net/du-lich",
                "https://vnexpress.net/cong-nghe",
                "https://vnexpress.net/so-hoa",
                "https://vnexpress.net/oto-xe-may",
                "https://vnexpress.net/y-kien",
                "https://vnexpress.net/cuoi"
        };

        Set<String> articleLinks = new LinkedHashSet<>();
        List<Article> articlesToSave = new ArrayList<>();
        int savedCount = 0;

        try {
            // Lấy danh sách link bài
            for (String category : categories) {
                for (int page = 1; page <= 50; page++) {
                    String pageUrl = category + "-p" + page;
                    try {
                        Document doc = Jsoup.connect(pageUrl)
                                .userAgent("Mozilla/5.0")
                                .timeout(8000)
                                .get();

                        // Chỉ lấy link bài chính
                        Elements links = doc.select("article.item-news a.thumb[href], article a[href].thumb-art");
                        for (Element link : links) {
                            String href = link.attr("href");
                            String normalized = normalizeUrl(href);

                            if (normalized != null && normalized.contains(".html")) {
                                articleLinks.add(normalized);
                            }

                            if (articleLinks.size() >= limit) break;
                        }
                        if (articleLinks.size() >= limit) break;

                        Thread.sleep(300 + new Random().nextInt(700));
                    } catch (Exception e) {
                        System.out.println("Lỗi khi đọc trang: " + pageUrl);
                    }
                }
                if (articleLinks.size() >= limit) break;
            }

            System.out.println("Tổng số link hợp lệ lấy được: " + articleLinks.size());

            // Crawl nội dung từng bài
            for (String url : articleLinks) {
                if (articleRepository.existsById(url)) {
                    System.out.println("Bỏ qua trùng: " + url);
                    continue;
                }

                try {
                    Article article = parseArticle(url);
                    if (article != null) {
                        articlesToSave.add(article);
                    }
                } catch (Exception ex) {
                    System.out.println("Lỗi crawl: " + url);
                }

                // Batch insert mỗi 200 bài
                if (articlesToSave.size() >= 200) {
                    articleRepository.saveAll(articlesToSave);
                    savedCount += articlesToSave.size();
                    System.out.println("Đã lưu " + savedCount + " bài.");
                    articlesToSave.clear();
                }

                Thread.sleep(300 + new Random().nextInt(700)); // tránh bị chặn
                if (savedCount >= limit) break;
            }

            if (!articlesToSave.isEmpty()) {
                articleRepository.saveAll(articlesToSave);
                savedCount += articlesToSave.size();
            }

            return "Đã lưu tổng cộng " + savedCount + " bài vào database.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Lỗi khi crawl dữ liệu từ VnExpress.";
        }
    }

    private Article parseArticle(String url) throws IOException {
        Document document = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(8000)
                .get();

        Element titleElement = document.selectFirst("h1.title-detail");
        Element descElement = document.selectFirst("p.description");
        Element imgElement = document.selectFirst("figure.image img, picture img");
        Element contentElement = document.selectFirst("article.fck_detail");

        if (titleElement == null || contentElement == null) return null;

        Article article = new Article();
        article.setUrl(url);
        article.setTitle(titleElement.text());
        article.setDescription(descElement != null ? descElement.text() : "");
        article.setImageUrl(imgElement != null ? imgElement.attr("data-src") : "");
        article.setContent(contentElement.html());

        return article;
    }
}
