package com.example.cms.controller;

import com.example.cms.model.CmsPage;
import com.example.cms.repo.CmsPageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PublicController {
    private final CmsPageRepository pages;

    public PublicController(CmsPageRepository pages) {
        this.pages = pages;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pages", pages.findByStatusOrderByUpdatedAtDesc(CmsPage.Status.PUBLISHED));
        return "public/home";
    }

    @GetMapping("/p/{slug}")
    public String page(@PathVariable String slug, Model model) {
        CmsPage page = pages.findBySlugAndStatus(slug, CmsPage.Status.PUBLISHED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("page", page);
        return "public/page";
    }
}
