package com.example.tb2025;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Propertyに対するDBアクセスを担当するRepository。
 * - search(): 一覧ページの絞り込み
 * - findTop3By...(): 詳細ページの「こちらもチェック」用
 */
@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

  /**
   * 一覧（絞り込み）用の検索。
   * 条件が未指定（null/空）の場合は、その条件を無視して検索する。
   *
   * 発表での説明例：
   * 「SQLではなくJPQLを使って、条件が入力されているときだけ絞り込みしています」
   */
	@Query("""
			  SELECT p FROM Property p
			  WHERE (:areaId IS NULL OR p.areaId = :areaId)
			    AND (:layout IS NULL OR :layout = '' OR p.layout = :layout)
			    AND (:minPrice IS NULL OR p.price >= :minPrice)
			    AND (:maxPrice IS NULL OR p.price <= :maxPrice)
			  ORDER BY p.price ASC, p.sortOrder ASC, p.id DESC
			""")
			List<Property> search(
			    @Param("areaId") Integer areaId,
			    @Param("layout") String layout,
			    @Param("minPrice") Integer minPrice,
			    @Param("maxPrice") Integer maxPrice
			);

  /**
   * 詳細ページの「こちらもチェック」用：
   * - 同じareaIdの物件を
   * - 今見ている物件(id)は除外して
   * - 上位3件だけ取得
   *
   * ※メソッド名からSpring Data JPAがSQLを自動生成する（JPQL不要）
   */
  List<Property> findTop3ByAreaIdAndIdNotOrderBySortOrderAscIdDesc(int areaId, Long id);
}