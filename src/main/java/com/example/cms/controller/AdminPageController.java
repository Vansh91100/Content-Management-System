package com.example.cms.controller;

import com.example.cms.model.CmsPage;
import com.example.cms.repo.CmsPageRepository;
import com.example.cms.repo.MediaFileRepository;
import com.example.cms.service.SlugService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pages")
public class AdminPageController {
    private final CmsPageRepository pages;
    private final MediaFileRepository media;
    private final SlugService slugs;

    public AdminPageController(CmsPageRepository pages, MediaFileRepository media, SlugService slugs) {
        this.pages = pages;
        this.media = media;
        this.slugs = slugs;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pages", pages.findAllByOrderByUpdatedAtDesc());
        return "admin/pages";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("page", new CmsPage());
        model.addAttribute("media", media.findAllByOrderByUploadedAtDesc());
        return "admin/page-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("page", find(id));
        model.addAttribute("media", media.findAllByOrderByUploadedAtDesc());
        return "admin/page-form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("page") CmsPage form, BindingResult result,
                       Model model, RedirectAttributes flash) {
        if (form.getSlug() == null || form.getSlug().isBlank()) {
            form.setSlug(slugs.slugify(form.getTitle()));
        }
        pages.findBySlug(form.getSlug()).ifPresent(other -> {
            if (!other.getId().equals(form.getId())) {
                result.rejectValue("slug", "duplicate", "This slug is already used by another page");
            }
        });
        if (result.hasErrors()) {
            model.addAttribute("media", media.findAllByOrderByUploadedAtDesc());
            return "admin/page-form";
        }

        CmsPage target = form.getId() == null ? new CmsPage() : find(form.getId());
        target.setTitle(form.getTitle().trim());
        target.setSlug(form.getSlug());
        target.setContent(form.getContent());
        target.setStatus(form.getStatus() == null ? CmsPage.Status.DRAFT : form.getStatus());
        target.setFeaturedImage(form.getFeaturedImage() == null || form.getFeaturedImage().isBlank()
                ? null : form.getFeaturedImage());
        pages.save(target);

        flash.addFlashAttribute("msg", target.getStatus() == CmsPage.Status.PUBLISHED
                ? "Page published." : "Draft saved.");
        return "redirect:/admin/pages";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        CmsPage p = find(id);
        boolean publishing = p.getStatus() == CmsPage.Status.DRAFT;
        p.setStatus(publishing ? CmsPage.Status.PUBLISHED : CmsPage.Status.DRAFT);
        pages.save(p);
        flash.addFlashAttribute("msg", publishing ? "Page published." : "Page unpublished.");
        return "redirect:/admin/pages";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        pages.delete(find(id));
        flash.addFlashAttribute("msg", "Page deleted.");
        return "redirect:/admin/pages";
    }

    private CmsPage find(Long id) {
        return pages.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
