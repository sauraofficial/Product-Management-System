package com.example.demo.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.demo.dao.ProductDAO;
import com.example.demo.model.Product;

@Controller
public class ProductController {

    @Autowired
    private ProductDAO dao;

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";
        model.addAttribute("product", new Product());
        return "index";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute("product") Product p,
                              BindingResult binding, HttpSession session,
                              Model model, RedirectAttributes redirect) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";

        if (binding.hasErrors() || !valid(p)) {
            model.addAttribute("error", "Enter a positive ID, a valid name, price and quantity.");
            return "index";
        }

        try {
            dao.insertProduct(p);
        } catch (DuplicateKeyException e) {
            model.addAttribute("error", "This product ID already exists.");
            return "index";
        }

        redirect.addFlashAttribute("message", "Product registered successfully!");
        return "redirect:/success";
    }

    @GetMapping("/success")
    public String success(HttpSession session, Model model) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";
        if (!model.containsAttribute("message"))
            return "redirect:/view";
        return "success";
    }

    @GetMapping("/view")
    public String viewProducts(@RequestParam(name="q", defaultValue="") String q,
                               HttpSession session, Model model) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";

        List<Product> all = dao.getAllProducts();
        List<Product> products = new ArrayList<>();
        long totalUnits = 0;
        double stockValue = 0;
        String search = q.trim().toLowerCase(Locale.ROOT);

        for (Product p : all) {
            totalUnits += p.getQuantity();
            stockValue += p.getPrice() * p.getQuantity();
            if (p.getPname().toLowerCase(Locale.ROOT).contains(search)
                    || String.valueOf(p.getPid()).contains(search)) {
                products.add(p);
            }
        }

        model.addAttribute("products", products);
        model.addAttribute("totalProducts", all.size());
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("stockValue", stockValue);
        model.addAttribute("q", q);
        return "view";
    }

    @GetMapping("/edit")
    public String editProduct(@RequestParam("pid") int pid,
                              HttpSession session, Model model, RedirectAttributes redirect) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";

        Product p = dao.getProductById(pid);
        if (p == null) {
            redirect.addFlashAttribute("error", "Product not found.");
            return "redirect:/view";
        }
        model.addAttribute("product", p);
        return "update";
    }

    @PostMapping("/update")
    public String updateProduct(@ModelAttribute("product") Product p,
                                BindingResult binding, HttpSession session,
                                Model model, RedirectAttributes redirect) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";

        if (binding.hasErrors() || !valid(p)) {
            model.addAttribute("error", "Enter valid product details.");
            return "update";
        }

        int rows = dao.updateProduct(p);
        if (rows == 0 && dao.getProductById(p.getPid()) == null)
            redirect.addFlashAttribute("error", "Product not found.");
        else
            redirect.addFlashAttribute("message", "Product updated successfully!");
        return "redirect:/view";
    }

    @PostMapping("/delete")
    public String deleteProduct(@RequestParam("pid") int pid,
                                HttpSession session, RedirectAttributes redirect) {
        if (session.getAttribute("user") == null)
            return "redirect:/login";

        if (dao.deleteProduct(pid) == 0)
            redirect.addFlashAttribute("error", "Product not found.");
        else
            redirect.addFlashAttribute("message", "Product deleted successfully!");
        return "redirect:/view";
    }

    private boolean valid(Product p) {
        if (p.getPname() == null)
            return false;
        p.setPname(p.getPname().trim());
        return p.getPid() > 0 && !p.getPname().isEmpty()
                && p.getPname().length() <= 100 && Double.isFinite(p.getPrice())
                && p.getPrice() >= 0 && p.getQuantity() >= 0;
    }
}
