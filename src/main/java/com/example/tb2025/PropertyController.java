package com.example.tb2025;

import java.util.NoSuchElementException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



/**
 * 物件関連ページのController
 *
 * 機能：
 * 1. 一覧（絞り込み）
 * 2. 詳細表示
 * 3. お気に入りページ（localStorage表示）
 * 4. 履歴ページ（localStorage表示）
 *
 * ※お気に入り・履歴はDBを使わず、ブラウザ側で管理
 */
@Controller
public class PropertyController {

  private final PropertyRepository repo;

  public PropertyController(PropertyRepository repo) {
    this.repo = repo;
  }
  
  
  
  //ログインページ（今回はダミー）
  @GetMapping("/staff")
  public String staff() {
	  return "staff";
  }
  
  //お問い合わせフォーム（今回はダミー）
  @GetMapping("/contact")
  public String contact() {
	  return "contact";
  }
  
  //会社概要ページ
  @GetMapping("/about")
  public String about() {
	  return "about";
  }
  
  
  // 一覧（絞り込み）
  @GetMapping("/properties")
  public String properties(
      @RequestParam(required = false) Integer areaId,
      @RequestParam(required = false) String layout,
      @RequestParam(required = false) Integer minPrice,
      @RequestParam(required = false) Integer maxPrice,
      Model model
  ) {
    model.addAttribute("properties",
        repo.search(areaId, layout, minPrice, maxPrice));

    model.addAttribute("areaId", areaId);
    model.addAttribute("layout", layout);
    model.addAttribute("minPrice", minPrice);
    model.addAttribute("maxPrice", maxPrice);
    
    /* properties検索結果の物件数色指定 */
    model.addAttribute("color", "red");

    return "properties";
  }

  /**
   * 詳細ページ
   * - 物件情報表示
   * - 地図（area_idベース）
   * - 同エリアおすすめ3件
   */
  @GetMapping("/properties/{id}")
  public String detail(@PathVariable Long id, Model model) {

    Property p = repo.findById(id)
        .orElseThrow(() -> new NoSuchElementException("物件が見つかりません"));

    // 地図用：エリア代表地点
    double lat;
    double lng;

    switch (p.getAreaId()) {
      case 1 -> { lat = 26.5910; lng = 127.9770; }
      case 2 -> { lat = 26.3340; lng = 127.8050; }
      case 3 -> { lat = 26.2124; lng = 127.6792; }
      default -> { lat = 26.2124; lng = 127.6792; }
    }

    model.addAttribute("property", p);
    model.addAttribute("mapLat", lat);
    model.addAttribute("mapLng", lng);

    model.addAttribute("recommendations",
        repo.findTop3ByAreaIdAndIdNotOrderBySortOrderAscIdDesc(
            p.getAreaId(), p.getId()));

    return "property-detail";
  }

  // localStorage表示用ページ（DB未使用）
  @GetMapping("/favorites")
  public String favorites() {
    return "favorites";
  }

  @GetMapping("/history")
  public String history() {
    return "history";
  }
}