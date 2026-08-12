package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Work;
import com.example.decoration.service.DesignService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/designs")
public class DesignController {

    private final DesignService designService;

    public DesignController(DesignService designService) {
        this.designService = designService;
    }

    @GetMapping
    public Result<PageResult<Work>> list(
            @RequestParam(required = false) String style,
            @RequestParam(required = false) String houseType,
            @RequestParam(required = false) Double areaMin,
            @RequestParam(required = false) Double areaMax,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Work> result = designService.listDesigns(style, houseType, areaMin, areaMax, status, page, pageSize, UserContext.getUserId());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Work> detail(@PathVariable Long id) {
        Work work = designService.getDesignDetail(id, UserContext.getUserId());
        return Result.success(work);
    }

    @PostMapping("/{id}/favorite")
    @RequireRole({"client"})
    public Result<Void> favorite(@PathVariable Long id) {
        designService.favorite(UserContext.getUserId(), id);
        return Result.success();
    }

    @DeleteMapping("/{id}/favorite")
    @RequireRole({"client"})
    public Result<Void> unfavorite(@PathVariable Long id) {
        designService.unfavorite(UserContext.getUserId(), id);
        return Result.success();
    }
}
