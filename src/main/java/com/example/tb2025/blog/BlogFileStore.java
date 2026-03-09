/*BlogFileStore 完全版（「全件保持」+ JSON保存）

ここが「ページング対応」の肝
保存時に5件で削らない（＝古い記事も残る）
*/
package com.example.tb2025.blog;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * DBの代わりに JSONファイルへ記事を保存・読込するストア
 *
 * 保存先：実行ディレクトリ基準 ./data/staff-blog.json
 * 形式： BlogPost の List を丸ごと保存
 *
 * ※学習用途のため synchronized で簡易排他（同時投稿対策）
 */
@Service
public class BlogFileStore {

    // 実行ディレクトリ基準: ./data/staff-blog.json
    private final Path path = Paths.get("data", "staff-blog.json");
    private final ObjectMapper mapper;

    public BlogFileStore() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule()); // OffsetDateTime 対応
    }

    /**
     * 全記事読み込み（新しい順の前提）
     */
    public synchronized List<BlogPost> load() {
        try {
            if (!Files.exists(path)) return new ArrayList<>();

            String json = Files.readString(path, StandardCharsets.UTF_8);
            if (json == null || json.isBlank()) return new ArrayList<>();

            List<BlogPost> posts = mapper.readValue(json, new TypeReference<List<BlogPost>>() {});
            return posts != null ? posts : new ArrayList<>();
        } catch (Exception e) {
            // 学習用：壊れていても落とさず空で返す
            return new ArrayList<>();
        }
    }

    /**
     * 新規投稿追加（先頭に追加＝新しい順）
     * ※ページングしたいので、ここでは古い記事を削除しない（全件保持）
     */
    public synchronized void add(String author, String title, String body, String imageUrl) {
        List<BlogPost> posts = load();

        BlogPost p = new BlogPost();
        p.id = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
        p.author = safe(author);
        p.title = safe(title);
        p.body = safe(body);
        p.imageUrl = (imageUrl == null || imageUrl.isBlank()) ? null : imageUrl.trim();
        p.createdAt = OffsetDateTime.now();

        // 新しい投稿を先頭へ（新しい順で保持）
        posts.add(0, p);

        save(posts);
    }

    /**
     * 指定IDの記事を削除
     */
    public synchronized void deleteById(String id) {
        List<BlogPost> posts = load();
        posts.removeIf(p -> p.id != null && p.id.equals(id));
        save(posts);
    }

    // ===============================
    // internal
    // ===============================
    private String safe(String s) {
        return (s == null) ? "" : s.trim();
    }

    /**
     * JSON上書き保存
     */
    private synchronized void save(List<BlogPost> posts) {
        try {
            Files.createDirectories(path.getParent());
            String out = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(posts);

            Files.writeString(
                    path,
                    out,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (Exception e) {
            throw new RuntimeException("ブログ保存に失敗しました: " + path.toAbsolutePath(), e);
        }
    }
}