package com.omnistore.controller;

import com.omnistore.dto.StoreConfigDto;
import com.omnistore.dto.UpdateStoreConfigRequest;
import com.omnistore.service.StoreConfigService;
import com.omnistore.service.StorePresetService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store")
public class StoreConfigController {

    private final StoreConfigService storeConfigService;
    private final StorePresetService storePresetService;

    public StoreConfigController(StoreConfigService storeConfigService,
                                 StorePresetService storePresetService) {
        this.storeConfigService = storeConfigService;
        this.storePresetService = storePresetService;
    }

    @GetMapping("/config")
    public StoreConfigDto getConfig() {
        return storeConfigService.getActiveConfig();
    }

    @PutMapping("/config")
    public StoreConfigDto updateConfig(@Valid @RequestBody UpdateStoreConfigRequest request) {
        return storeConfigService.updateConfig(request);
    }

    @PostMapping("/presets/{presetKey}")
    public StoreConfigDto applyPreset(@PathVariable String presetKey) {
        return storePresetService.applyPreset(presetKey);
    }
}
