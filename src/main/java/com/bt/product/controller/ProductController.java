package com.bt.product.controller;

import com.bt.product.model.Product;
import com.bt.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping("/products")
public class ProductController {

    private static final int PAGE_SIZE = 5;
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "productName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        String safeSortField = sanitizeSortField(sortField);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;

        int safePage = Math.max(page, 0);
        Page<Product> productPage = productService.searchProducts(
                keyword,
                PageRequest.of(safePage, PAGE_SIZE, Sort.by(direction, safeSortField))
        );

        if (safePage > 0 && productPage.getTotalPages() > 0 && safePage >= productPage.getTotalPages()) {
            safePage = productPage.getTotalPages() - 1;
            Pageable adjustedPageable = PageRequest.of(safePage, PAGE_SIZE, Sort.by(direction, safeSortField));
            productPage = productService.searchProducts(keyword, adjustedPageable);
        }

        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortField", safeSortField);
        model.addAttribute("sortDir", direction.name().toLowerCase());
        model.addAttribute("startIndex", safePage * PAGE_SIZE);
        model.addAttribute("productNameNextDir", nextSortDir(safeSortField, direction, "productName"));
        model.addAttribute("priceNextDir", nextSortDir(safeSortField, direction, "price"));
        model.addAttribute("stockNextDir", nextSortDir(safeSortField, direction, "stock"));

        return "products/list";
    }

    @GetMapping("/new")
    public String showCreateForm(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "productName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        if (!model.containsAttribute("product")) {
            model.addAttribute("product", new Product());
        }
        setupFormModel(model, "Thêm sản phẩm", false, keyword, page, sortField, sortDir);
        return "products/form";
    }

    @PostMapping
    public String createProduct(
            @Valid @ModelAttribute("product") Product product,
            BindingResult bindingResult,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "productName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            setupFormModel(model, "Thêm sản phẩm", false, keyword, page, sortField, sortDir);
            return "products/form";
        }

        productService.save(product);
        return "redirect:/products?page=0";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "productName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Product product = productService.findById(id).orElse(null);
        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sản phẩm không tồn tại.");
            return "redirect:/products";
        }

        if (!model.containsAttribute("product")) {
            model.addAttribute("product", product);
        }

        setupFormModel(model, "Cập nhật sản phẩm", true, keyword, page, sortField, sortDir);
        return "products/form";
    }

    @PostMapping("/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") Product product,
            BindingResult bindingResult,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "productName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (productService.findById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sản phẩm không tồn tại.");
            return "redirect:/products";
        }

        if (bindingResult.hasErrors()) {
            product.setId(id);
            setupFormModel(model, "Cập nhật sản phẩm", true, keyword, page, sortField, sortDir);
            return "products/form";
        }

        product.setId(id);
        productService.save(product);
        return "redirect:" + buildListUrl(keyword, page, sortField, sortDir);
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "productName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        productService.deleteById(id);
        return "redirect:" + buildListUrl(keyword, page, sortField, sortDir);
    }

    private void setupFormModel(
            Model model,
            String title,
            boolean editing,
            String keyword,
            int page,
            String sortField,
            String sortDir
    ) {
        model.addAttribute("formTitle", title);
        model.addAttribute("editing", editing);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", Math.max(page, 0));
        model.addAttribute("sortField", sanitizeSortField(sortField));
        model.addAttribute("sortDir", "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc");
    }

    private String sanitizeSortField(String sortField) {
        if ("price".equals(sortField) || "stock".equals(sortField) || "productName".equals(sortField)) {
            return sortField;
        }
        return "productName";
    }

    private String nextSortDir(String currentSortField, Sort.Direction currentDir, String targetField) {
        if (targetField.equals(currentSortField) && currentDir == Sort.Direction.ASC) {
            return "desc";
        }
        return "asc";
    }

    private String buildListUrl(String keyword, int page, String sortField, String sortDir) {
        return UriComponentsBuilder.fromPath("/products")
                .queryParam("page", Math.max(page, 0))
                .queryParam("keyword", keyword)
                .queryParam("sortField", sanitizeSortField(sortField))
                .queryParam("sortDir", "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc")
                .build()
                .encode()
                .toUriString();
    }
}
