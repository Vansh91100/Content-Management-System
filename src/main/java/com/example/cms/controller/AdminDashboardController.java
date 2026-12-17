package com.example.cms.controller;

import com.example.cms.model.CmsPage;
import com.example.cms.repo.CmsPageRepository;
import com.example.cms.repo.MediaFileRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {
    private final CmsPageRepository pages;
    private final MediaFileRepository media;

    public AdminDashboardController(CmsPageRepository pages, MediaFileRepository media) {
        this.pages = pages;
        this.media = media;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("total", pages.count());
        model.addAttribute("published", pages.countByStatus(CmsPage.Status.PUBLISHED));
        model.addAttribute("drafts", pages.countByStatus(CmsPage.Status.DRAFT));
        model.addAttribute("mediaCount", media.count());
        model.addAttribute("recent", pages.findAllByOrderByUpdatedAtDesc().stream().limit(5).toList());
        return "admin/dashboard";
    }
}
