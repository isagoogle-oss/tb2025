package com.example.tb2025;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * properties テーブルをJPAで扱うためのEntity。
 * 画面表示（一覧・詳細）で必要な物件情報をまとめて保持する。
 */
@Entity
@Table(name = "properties")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // DB側のAUTO_INCREMENT（自動採番）をJPAに連携する設定
    private Long id;

    @Column(name = "title", nullable = false)
    // タイトル（キャッチコピー or 建物名）
    private String title;

    @Column(name = "price", nullable = false)
    // 家賃（円）
    private int price;

    @Column(name = "address", nullable = false)
    // 住所（※学習/デモ用で架空住所を入れてもOK）
    private String address;

    @Column(name = "layout", nullable = false)
    // 間取り（例：1DK / 2LDK など）
    private String layout;

    @Column(name = "area_id", nullable = false)
    // 地域ID（1=北部 2=中部 3=南部）
    private int areaId;

    @Column(name = "floor_area", nullable = false)
    // 面積（㎡）
    private double floorArea;

    @Column(name = "description", nullable = false)
    // 物件説明（長文）
    private String description;

    @Column(name = "image_url", nullable = false)
    // 画像ファイル名（例：house1.jpg） ※HTML側で /images/ を付与して使う
    private String imageUrl;

    @Column(name = "sort_order", nullable = false)
    // 表示順（小さいほど上）
    private int sortOrder;

    // --- getter / setter ---
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getLayout() { return layout; }
    public void setLayout(String layout) { this.layout = layout; }

    public int getAreaId() { return areaId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }

    public double getFloorArea() { return floorArea; }
    public void setFloorArea(double floorArea) { this.floorArea = floorArea; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}