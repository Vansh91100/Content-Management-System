package com.example.cms.controller;

import com.example.cms.model.MediaFile;
import com.example.cms.repo.MediaFileRepository;
import com.example.cms.service.StorageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin/media")
public class AdminMediaController {
    private final MediaFileRepository repo;
    private final StorageService storage;

    public AdminMediaController(MediaFileRepository repo, StorageService storage) {
        this.repo = repo;
        this.storage = storage;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("files", repo.findAllByOrderByUploadedAtDesc());
        return "admin/media";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("files") MultipartFile[] files, RedirectAttributes flash) {
        int ok = 0;
        try {
            for (MultipartFile f : files) {
                if (!f.isEmpty()) {
                    storage.store(f);
                    ok++;
                }
            }
            if (ok == 0) {
                flash.addFlashAttribute("error", "Choose at least one image to upload.");
            } else {
                flash.addFlashAttribute("msg", ok + (ok == 1 ? " image uploaded." : " images uploaded."));
            }
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        } catch (IOException e) {
            flash.addFlashAttribute("error", "Upload failed. Try again.");
        }
        return "redirect:/admin/media";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) throws IOException {
        MediaFile m = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        storage.delete(m);
        flash.addFlashAttribute("msg", "Image deleted.");
        return "redirect:/admin/media";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(RedirectAttributes flash) {
        flash.addFlashAttribute("error", "That file is too large. The limit is 5 MB per image.");
        return "redirect:/admin/media";
    }
}
