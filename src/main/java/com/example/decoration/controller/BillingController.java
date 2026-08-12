package com.example.decoration.controller;

import com.example.decoration.common.Result;
import com.example.decoration.mapper.FeeRuleMapper;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final FeeRuleMapper feeRuleMapper;

    public BillingController(FeeRuleMapper feeRuleMapper) {
        this.feeRuleMapper = feeRuleMapper;
    }

    @PostMapping("/base-fee")
    public Result<Map<String, Object>> calculateBaseFee(@RequestBody AreaRequest req) {
        Map<String, Object> rule = feeRuleMapper.findByTypeAndArea("base", req.getArea());
        Map<String, Object> data = new HashMap<>();
        if (rule != null) {
            data.put("fee", rule.get("FEE"));
        } else {
            data.put("fee", 0);
        }
        return Result.success(data);
    }

    @PostMapping("/supervision-fee")
    public Result<Map<String, Object>> calculateSupervisionFee(@RequestBody AreaRequest req) {
        Map<String, Object> rule = feeRuleMapper.findByTypeAndArea("supervision", req.getArea());
        Map<String, Object> data = new HashMap<>();
        if (rule != null) {
            data.put("fee", rule.get("FEE"));
        } else {
            data.put("fee", 0);
        }
        return Result.success(data);
    }

    @Data
    public static class AreaRequest {
        private double area;
    }
}
