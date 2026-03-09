package com.example.tb2025.blog;

import java.time.OffsetDateTime;

/**
 * ブログ記事1件分のデータ
 * ※DBは使わず、JSONファイルへ保存する前提
 */
public class BlogPost {
    public String id;                 // 一意ID
    public String author;             // 投稿者名（今回は session から）
    public String title;              // タイトル
    public String body;               // 本文
    public String imageUrl;           // 画像URL（任意）
    public OffsetDateTime createdAt;  // 投稿日時
}