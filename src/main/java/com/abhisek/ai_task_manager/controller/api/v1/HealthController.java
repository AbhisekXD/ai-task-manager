package com.abhisek.ai_task_manager.controller.api.v1;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.dto.response.HealthResponse;
import com.abhisek.ai_task_manager.util.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponse>> health() {
        log.debug("Health check requested");
        HealthResponse response = HealthResponse.builder()
                .status("UP")
                .build();
        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.HEALTH_CHECK_PASSED)
        );
    }
}
