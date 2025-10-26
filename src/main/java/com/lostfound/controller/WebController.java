package com.lostfound.controller;

import com.lostfound.dto.ItemForm;
import com.lostfound.dto.ItemLogForm;
import com.lostfound.dto.ItemStatusUpdateForm;
import com.lostfound.model.Item;
import com.lostfound.model.ItemLog;
import com.lostfound.model.ItemStatus;
import com.lostfound.model.User;
import com.lostfound.service.ItemLogService;
import com.lostfound.service.ItemService;
import com.lostfound.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class WebController {
    private final ItemService itemService;
    private final UserService userService;
    private final ItemLogService itemLogService;

    public WebController(ItemService itemService, UserService userService, ItemLogService itemLogService) {
        this.itemService = itemService;
        this.userService = userService;
        this.itemLogService = itemLogService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/items";
    }

    @GetMapping("/items")
    public String items(@RequestParam Optional<String> name,
                        @RequestParam Optional<String> category,
                        @RequestParam Optional<String> location,
                        @RequestParam Optional<ItemStatus> status,
                        Model model) {
        List<Item> items = itemService.searchItems(
                name.orElse(null),
                category.orElse(null),
                location.orElse(null),
                status.orElse(null)
        );
        model.addAttribute("items", items);
        model.addAttribute("newItem", new ItemForm());
        model.addAttribute("statusUpdateForm", new ItemStatusUpdateForm());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("statuses", ItemStatus.values());
        model.addAttribute("nameFilter", name.orElse(""));
        model.addAttribute("categoryFilter", category.orElse(""));
        model.addAttribute("locationFilter", location.orElse(""));
        model.addAttribute("statusFilter", status.map(Enum::name).orElse(""));
        model.addAttribute("totalLost", itemService.getByStatus(ItemStatus.LOST).size());
        model.addAttribute("totalFound", itemService.getByStatus(ItemStatus.FOUND).size());
        model.addAttribute("totalRecovered", itemService.getByStatus(ItemStatus.RECOVERED).size());
        return "items";
    }

    @PostMapping("/items")
    public String reportItem(@ModelAttribute("newItem") ItemForm form, RedirectAttributes redirectAttributes) {
        if (!StringUtils.hasText(form.getName())) {
            redirectAttributes.addFlashAttribute("error", "Item name is required");
            return "redirect:/items";
        }
        Item item = new Item();
        item.setName(form.getName());
        item.setCategory(form.getCategory());
        item.setDescription(form.getDescription());
        item.setLocation(form.getLocation());
        item.setRemarks(form.getRemarks());
        if (StringUtils.hasText(form.getStatus())) {
            try {
                item.setStatus(ItemStatus.valueOf(form.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                redirectAttributes.addFlashAttribute("error", "Unknown status: " + form.getStatus());
                return "redirect:/items";
            }
        }
        itemService.reportItem(item, form.getReporterId());
        redirectAttributes.addFlashAttribute("message", "Item reported successfully");
        return "redirect:/items";
    }

    @PostMapping("/items/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @ModelAttribute("statusUpdateForm") ItemStatusUpdateForm form,
                               RedirectAttributes redirectAttributes) {
        Item updates = new Item();
        updates.setStatus(form.getStatus());
        if (StringUtils.hasText(form.getRemarks())) {
            updates.setRemarks(form.getRemarks());
        }
        try {
            itemService.updateItem(id, updates);
            redirectAttributes.addFlashAttribute("message", "Item status updated");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Item not found");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/items";
    }

    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        itemService.deleteItem(id);
        redirectAttributes.addFlashAttribute("message", "Item deleted");
        return "redirect:/items";
    }

    @GetMapping("/items/{id}")
    public String itemDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Item> itemOpt = itemService.getById(id);
        if (itemOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Item not found");
            return "redirect:/items";
        }
        Item item = itemOpt.get();
        model.addAttribute("item", item);
        model.addAttribute("logs", itemLogService.getLogsForItem(id));
        model.addAttribute("logForm", new ItemLogForm());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("statuses", ItemStatus.values());
        return "item-details";
    }

    @PostMapping("/items/{id}/logs")
    public String addLog(@PathVariable Long id,
                         @ModelAttribute("logForm") ItemLogForm form,
                         RedirectAttributes redirectAttributes) {
        Optional<Item> itemOpt = itemService.getById(id);
        if (itemOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Item not found");
            return "redirect:/items";
        }
        ItemLog log = new ItemLog();
        log.setItem(itemOpt.get());
        log.setAction(form.getAction());
        log.setRemarks(form.getRemarks());
        if (form.getPerformedById() != null) {
            userService.getById(form.getPerformedById()).ifPresent(log::setPerformedBy);
        }
        itemLogService.addLog(log);
        redirectAttributes.addFlashAttribute("message", "Log entry added");
        return "redirect:/items/" + id;
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("newUser", new User());
        return "users";
    }

    @PostMapping("/users")
    public String createUser(@ModelAttribute("newUser") User user, RedirectAttributes redirectAttributes) {
        if (!StringUtils.hasText(user.getName()) || !StringUtils.hasText(user.getEmail())) {
            redirectAttributes.addFlashAttribute("error", "Name and email are required");
            return "redirect:/users";
        }
        user.setName(user.getName().trim());
        user.setEmail(user.getEmail().trim());
        try {
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("message", "User registered");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }
}
