// Java：Controller（StaffBlogController.java）
// GET /staff/blog?page=1 でページング（5件/ページ）
// ログイン / 投稿 / ログアウト / 削除 含む

package com.example.tb2025.blog;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

/**
 * スタッフブログController
 *
 * - ログイン（超簡易固定）
 * - 投稿
 * - 一覧（ページング：5件/ページ）
 * - 削除
 * - ログアウト
 */
@Controller
public class StaffBlogController {

    private final BlogFileStore store;

    public StaffBlogController(BlogFileStore store) {
        this.store = store;
    }

    // ===============================
    // login
    // ===============================
    @GetMapping("/staff/login")
    public String loginPage() {
        return "staff-login";
    }

    @PostMapping("/staff/login")
    public String doLogin(
            @RequestParam String id,
            @RequestParam String pw,
            HttpSession session,
            Model model
    ) {
        // 学習用：固定ログイン（必要なら複数アカウントに拡張）
        if ("staff".equals(id) && "pass1234".equals(pw)) {
            session.setAttribute("staffName", "スタッフ");
            return "redirect:/staff/blog?page=1";
        }

        model.addAttribute("error", "IDまたはパスワードが違います");
        return "staff-login";
    }

    @PostMapping("/staff/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/staff/login";
    }

    // ===============================
    // blog list (paging)
    // ===============================
    @GetMapping("/staff/blog")
    public String blog(
            @RequestParam(defaultValue = "1") int page,
            Model model,
            HttpSession session
    ) {
        final int pageSize = 5;

        List<BlogPost> all = store.load(); // 新しい順
        int total = all.size();

        int totalPages = (int) Math.ceil(total / (double) pageSize);
        if (totalPages == 0) totalPages = 1;

        // page補正（範囲外防止）
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<BlogPost> posts = (fromIndex >= total) ? List.of() : all.subList(fromIndex, toIndex);

        model.addAttribute("posts", posts);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);

        // テンプレ側の表示制御用（ログイン名）
        Object staffName = session.getAttribute("staffName");
        model.addAttribute("staffName", staffName);

        return "staff-blog";
    }

    // ===============================
    // new post page
    // ===============================
    @GetMapping("/staff/blog/new")
    public String newPost(HttpSession session) {
        if (session.getAttribute("staffName") == null) return "redirect:/staff/login";
        return "staff-post";
    }

    // ===============================
    // create post
    // ===============================
    @PostMapping("/staff/blog")
    public String create(
            @RequestParam String title,
            @RequestParam String body,
            @RequestParam(required = false) String imageUrl,
            HttpSession session,
            Model model
    ) {
        Object staffName = session.getAttribute("staffName");
        if (staffName == null) return "redirect:/staff/login";

        // 最低限バリデーション（空投稿防止）
        if (title == null || title.isBlank() || body == null || body.isBlank()) {
            model.addAttribute("error", "タイトルと本文は必須です");
            model.addAttribute("title", title);
            model.addAttribute("body", body);
            model.addAttribute("imageUrl", imageUrl);
            return "staff-post";
        }

        store.add(staffName.toString(), title, body, imageUrl);

        // 最新が見えるページへ
        return "redirect:/staff/blog?page=1";
    }

    // ===============================
    // delete post
    // ===============================
    @PostMapping("/staff/blog/delete")
    public String delete(
            @RequestParam String id,
            @RequestParam(defaultValue = "1") int page,
            HttpSession session
    ) {
        Object staffName = session.getAttribute("staffName");
        if (staffName == null) return "redirect:/staff/login";

        store.deleteById(id);

        // 削除後は「今いたページ」に戻す（blog側で範囲補正されるのでOK）
        return "redirect:/staff/blog?page=" + page;
    }
}